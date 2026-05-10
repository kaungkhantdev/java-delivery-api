package com.delivery.api.domain.order.service;

import com.delivery.api.config.DeliveryProperties;
import com.delivery.api.domain.driver.entity.Driver;
import com.delivery.api.domain.driver.entity.DriverStatus;
import com.delivery.api.domain.driver.repository.DriverRepository;
import com.delivery.api.domain.driver.service.DriverService;
import com.delivery.api.domain.menu.entity.MenuItem;
import com.delivery.api.domain.menu.repository.MenuItemRepository;
import com.delivery.api.domain.order.dto.request.PlaceOrderRequest;
import com.delivery.api.domain.order.dto.response.OrderResponse;
import com.delivery.api.domain.order.entity.Order;
import com.delivery.api.domain.order.entity.OrderItem;
import com.delivery.api.domain.order.entity.OrderStatus;
import com.delivery.api.domain.order.event.OrderPlacedEvent;
import com.delivery.api.domain.order.event.OrderStatusChangedEvent;
import com.delivery.api.domain.order.mapper.OrderMapper;
import com.delivery.api.domain.order.repository.OrderRepository;
import com.delivery.api.domain.restaurant.entity.Restaurant;
import com.delivery.api.domain.restaurant.service.RestaurantService;
import com.delivery.api.domain.user.entity.User;
import com.delivery.api.domain.user.repository.UserRepository;
import com.delivery.api.shared.exception.AppException;
import com.delivery.api.shared.exception.ErrorCode;
import com.delivery.api.shared.util.GeoUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final MenuItemRepository menuItemRepository;
    private final RestaurantService restaurantService;
    private final DriverService driverService;
    private final DriverRepository driverRepository;
    private final OrderMapper orderMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final DeliveryProperties deliveryProps;

    // ── Customer actions ────────────────────────────────────────

    @Transactional
    public OrderResponse placeOrder(String email, PlaceOrderRequest request) {
        User customer = findUserByEmail(email);
        Restaurant restaurant = restaurantService.findActiveById(request.getRestaurantId());

        if (!restaurant.isOpen()) {
            throw AppException.of(ErrorCode.RESTAURANT_CLOSED);
        }

        // Validate and build items
        List<OrderItem> items = request.getItems().stream().map(req -> {
            MenuItem menuItem = menuItemRepository.findById(req.getMenuItemId())
                    .orElseThrow(() -> AppException.of(ErrorCode.MENU_ITEM_NOT_FOUND));

            if (!menuItem.isAvailable()) {
                throw AppException.of(ErrorCode.MENU_ITEM_UNAVAILABLE, menuItem.getName());
            }

            if (!menuItem.getRestaurant().getId().equals(restaurant.getId())) {
                throw AppException.of(ErrorCode.MENU_ITEM_WRONG_RESTAURANT);
            }

            return OrderItem.builder()
                    .menuItem(menuItem)
                    .quantity(req.getQuantity())
                    .unitPrice(menuItem.getPrice())
                    .specialInstructions(req.getSpecialInstructions())
                    .build();
        }).toList();

        // Calculate fees
        BigDecimal subtotal = items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        double distanceKm = GeoUtils.distanceKm(
                restaurant.getLatitude(), restaurant.getLongitude(),
                request.getDeliveryLat(), request.getDeliveryLng());

        BigDecimal deliveryFee = BigDecimal.valueOf(
                GeoUtils.calculateDeliveryFee(distanceKm,
                        deliveryProps.getBaseDeliveryFee(),
                        deliveryProps.getFeePerKm()))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal total = subtotal.add(deliveryFee);

        Order order = Order.builder()
                .customer(customer)
                .restaurant(restaurant)
                .deliveryAddress(request.getDeliveryAddress())
                .deliveryLat(request.getDeliveryLat())
                .deliveryLng(request.getDeliveryLng())
                .customerNote(request.getCustomerNote())
                .subtotal(subtotal)
                .deliveryFee(deliveryFee)
                .totalAmount(total)
                .build();

        items.forEach(item -> item.setOrder(order));
        order.getItems().addAll(items);

        Order saved = orderRepository.save(order);
        eventPublisher.publishEvent(new OrderPlacedEvent(this, saved));

        log.info("Order {} placed by {}", saved.getId(), email);
        return orderMapper.toResponse(saved);
    }

    public OrderResponse getMyOrder(UUID orderId, String email) {
        User customer = findUserByEmail(email);
        return orderMapper.toResponse(
                orderRepository.findByIdAndCustomerId(orderId, customer.getId())
                        .orElseThrow(() -> AppException.of(ErrorCode.ORDER_NOT_FOUND)));
    }

    public Page<OrderResponse> getMyOrders(String email, Pageable pageable) {
        User customer = findUserByEmail(email);
        return orderRepository.findByCustomerId(customer.getId(), pageable)
                .map(orderMapper::toResponse);
    }

    @Transactional
    public OrderResponse cancelOrder(UUID orderId, String email) {
        User customer = findUserByEmail(email);
        Order order = orderRepository.findByIdAndCustomerId(orderId, customer.getId())
                .orElseThrow(() -> AppException.of(ErrorCode.ORDER_NOT_FOUND));

        if (!order.isCancellable()) {
            throw AppException.of(ErrorCode.ORDER_CANNOT_BE_CANCELLED);
        }

        return advanceStatus(order, OrderStatus.CANCELLED);
    }

    // ── Restaurant actions ──────────────────────────────────────

    public Page<OrderResponse> getRestaurantOrders(UUID restaurantId, Pageable pageable) {
        return orderRepository.findByRestaurantId(restaurantId, pageable)
                .map(orderMapper::toResponse);
    }

    @Transactional
    public OrderResponse confirmOrder(UUID orderId) {
        Order order = findWithDetails(orderId);
        return advanceStatus(order, OrderStatus.CONFIRMED);
    }

    @Transactional
    public OrderResponse markPreparing(UUID orderId) {
        Order order = findWithDetails(orderId);
        return advanceStatus(order, OrderStatus.PREPARING);
    }

    @Transactional
    public OrderResponse markReadyForPickup(UUID orderId) {
        Order order = findWithDetails(orderId);
        OrderResponse response = advanceStatus(order, OrderStatus.READY_FOR_PICKUP);

        // Auto-assign nearest available driver
        driverService.findNearestAvailableDriver(
                order.getRestaurant().getLatitude(),
                order.getRestaurant().getLongitude(),
                deliveryProps.getDriverSearchRadiusKm()
        ).ifPresent(driver -> assignDriver(order, driver));

        return response;
    }

    // ── Driver actions ──────────────────────────────────────────

    public Page<OrderResponse> getDriverOrders(String email, Pageable pageable) {
        User user = findUserByEmail(email);
        Driver driver = driverRepository.findByUserId(user.getId())
                .orElseThrow(() -> AppException.of(ErrorCode.DRIVER_NOT_FOUND));
        return orderRepository.findByDriverId(driver.getId(), pageable)
                .map(orderMapper::toResponse);
    }

    @Transactional
    public OrderResponse markPickedUp(UUID orderId, String email) {
        User user = findUserByEmail(email);
        Driver driver = driverRepository.findByUserId(user.getId())
                .orElseThrow(() -> AppException.of(ErrorCode.DRIVER_NOT_FOUND));
        Order order = orderRepository.findByIdAndDriverId(orderId, driver.getId())
                .orElseThrow(() -> AppException.of(ErrorCode.ORDER_NOT_FOUND));

        if (order.getStatus() != OrderStatus.DRIVER_ASSIGNED) {
            throw AppException.of(ErrorCode.ORDER_NOT_READY_FOR_PICKUP);
        }

        return advanceStatus(order, OrderStatus.PICKED_UP);
    }

    @Transactional
    public OrderResponse markOnTheWay(UUID orderId, String email) {
        Order order = findDriverOrder(orderId, email);
        return advanceStatus(order, OrderStatus.ON_THE_WAY);
    }

    @Transactional
    public OrderResponse markDelivered(UUID orderId, String email) {
        Order order = findDriverOrder(orderId, email);
        OrderResponse response = advanceStatus(order, OrderStatus.DELIVERED);

        // Free up driver
        Driver driver = order.getDriver();
        driver.setStatus(DriverStatus.ONLINE);
        driver.setTotalDeliveries(driver.getTotalDeliveries() + 1);
        driverRepository.save(driver);

        return response;
    }

    // ── Admin actions ───────────────────────────────────────────

    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable).map(orderMapper::toResponse);
    }

    // ── Internal helpers ────────────────────────────────────────

    private void assignDriver(Order order, Driver driver) {
        order.setDriver(driver);
        order.setStatus(OrderStatus.DRIVER_ASSIGNED);
        driver.setStatus(DriverStatus.BUSY);
        driverRepository.save(driver);
        orderRepository.save(order);
        log.info("Driver {} assigned to order {}", driver.getId(), order.getId());
    }

    private OrderResponse advanceStatus(Order order, OrderStatus newStatus) {
        OrderStatus previous = order.getStatus();
        order.setStatus(newStatus);
        Order saved = orderRepository.save(order);
        eventPublisher.publishEvent(new OrderStatusChangedEvent(this, saved, previous, newStatus));
        return orderMapper.toResponse(saved);
    }

    private Order findWithDetails(UUID orderId) {
        return orderRepository.findByIdWithDetails(orderId)
                .orElseThrow(() -> AppException.of(ErrorCode.ORDER_NOT_FOUND));
    }

    private Order findDriverOrder(UUID orderId, String email) {
        User user = findUserByEmail(email);
        Driver driver = driverRepository.findByUserId(user.getId())
                .orElseThrow(() -> AppException.of(ErrorCode.DRIVER_NOT_FOUND));
        return orderRepository.findByIdAndDriverId(orderId, driver.getId())
                .orElseThrow(() -> AppException.of(ErrorCode.ORDER_NOT_FOUND));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> AppException.of(ErrorCode.USER_NOT_FOUND));
    }
}
