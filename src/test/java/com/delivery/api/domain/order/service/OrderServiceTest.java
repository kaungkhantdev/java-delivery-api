package com.delivery.api.domain.order.service;

import com.delivery.api.config.DeliveryProperties;
import com.delivery.api.domain.driver.repository.DriverRepository;
import com.delivery.api.domain.driver.service.DriverService;
import com.delivery.api.domain.menu.entity.MenuItem;
import com.delivery.api.domain.menu.repository.MenuItemRepository;
import com.delivery.api.domain.order.dto.request.PlaceOrderRequest;
import com.delivery.api.domain.order.entity.Order;
import com.delivery.api.domain.order.entity.OrderStatus;
import com.delivery.api.domain.order.mapper.OrderMapper;
import com.delivery.api.domain.order.repository.OrderRepository;
import com.delivery.api.domain.restaurant.entity.Restaurant;
import com.delivery.api.domain.restaurant.service.RestaurantService;
import com.delivery.api.domain.user.entity.User;
import com.delivery.api.domain.user.repository.UserRepository;
import com.delivery.api.fixture.DriverFixture;
import com.delivery.api.fixture.RestaurantFixture;
import com.delivery.api.fixture.UserFixture;
import com.delivery.api.shared.exception.AppException;
import com.delivery.api.shared.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Tests")
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private UserRepository userRepository;
    @Mock private MenuItemRepository menuItemRepository;
    @Mock private RestaurantService restaurantService;
    @Mock private DriverService driverService;
    @Mock private DriverRepository driverRepository;
    @Mock private OrderMapper orderMapper;
    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private DeliveryProperties deliveryProps;

    @InjectMocks
    private OrderService orderService;

    private User customer;
    private Restaurant restaurant;
    private MenuItem menuItem;

    @BeforeEach
    void setUp() {
        customer = UserFixture.aCustomer();
        restaurant = RestaurantFixture.anActiveRestaurant();
        menuItem = RestaurantFixture.aMenuItem(restaurant);

        when(deliveryProps.getBaseDeliveryFee()).thenReturn(25.0);
        when(deliveryProps.getFeePerKm()).thenReturn(5.0);
        when(deliveryProps.getDriverSearchRadiusKm()).thenReturn(5.0);
    }

    @Test
    @DisplayName("should place order successfully")
    void placeOrder_success() {
        PlaceOrderRequest request = buildOrderRequest();

        when(userRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(customer));
        when(restaurantService.findActiveById(restaurant.getId())).thenReturn(restaurant);
        when(menuItemRepository.findById(menuItem.getId())).thenReturn(Optional.of(menuItem));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));
        when(driverService.findNearestAvailableDriver(any(), any(), any())).thenReturn(Optional.empty());
        when(orderMapper.toResponse(any())).thenReturn(null);

        orderService.placeOrder(customer.getEmail(), request);

        verify(orderRepository).save(any(Order.class));
        verify(eventPublisher).publishEvent(any());
    }

    @Test
    @DisplayName("should throw RESTAURANT_CLOSED when restaurant is not open")
    void placeOrder_restaurantClosed() {
        Restaurant closedRestaurant = RestaurantFixture.anActiveRestaurant();
        closedRestaurant.setOpenTime(java.time.LocalTime.of(0, 0));
        closedRestaurant.setCloseTime(java.time.LocalTime.of(0, 1));

        PlaceOrderRequest request = buildOrderRequest();
        request.setRestaurantId(closedRestaurant.getId());

        when(userRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(customer));
        when(restaurantService.findActiveById(closedRestaurant.getId())).thenReturn(closedRestaurant);

        assertThatThrownBy(() -> orderService.placeOrder(customer.getEmail(), request))
                .isInstanceOf(AppException.class)
                .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.RESTAURANT_CLOSED));
    }

    @Test
    @DisplayName("should throw MENU_ITEM_UNAVAILABLE when item is not available")
    void placeOrder_menuItemUnavailable() {
        MenuItem unavailable = RestaurantFixture.anUnavailableMenuItem(restaurant);
        PlaceOrderRequest request = buildOrderRequest();
        request.getItems().get(0).setMenuItemId(unavailable.getId());

        when(userRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(customer));
        when(restaurantService.findActiveById(restaurant.getId())).thenReturn(restaurant);
        when(menuItemRepository.findById(unavailable.getId())).thenReturn(Optional.of(unavailable));

        assertThatThrownBy(() -> orderService.placeOrder(customer.getEmail(), request))
                .isInstanceOf(AppException.class)
                .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.MENU_ITEM_UNAVAILABLE));
    }

    @Test
    @DisplayName("should throw ORDER_CANNOT_BE_CANCELLED for shipped orders")
    void cancelOrder_cannotCancel() {
        Order shippedOrder = Order.builder()
                .id(java.util.UUID.randomUUID())
                .customer(customer)
                .status(OrderStatus.ON_THE_WAY)
                .build();

        when(userRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(customer));
        when(orderRepository.findByIdAndCustomerId(shippedOrder.getId(), customer.getId()))
                .thenReturn(Optional.of(shippedOrder));

        assertThatThrownBy(() -> orderService.cancelOrder(shippedOrder.getId(), customer.getEmail()))
                .isInstanceOf(AppException.class)
                .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.ORDER_CANNOT_BE_CANCELLED));
    }

    private PlaceOrderRequest buildOrderRequest() {
        PlaceOrderRequest.OrderItemRequest itemReq = new PlaceOrderRequest.OrderItemRequest();
        itemReq.setMenuItemId(menuItem.getId());
        itemReq.setQuantity(2);

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setRestaurantId(restaurant.getId());
        request.setItems(List.of(itemReq));
        request.setDeliveryAddress("123 Sukhumvit, Bangkok");
        request.setDeliveryLat(13.7563);
        request.setDeliveryLng(100.5018);
        return request;
    }
}
