package com.delivery.api.domain.order.event;

import com.delivery.api.domain.order.entity.Order;
import com.delivery.api.domain.order.entity.OrderStatus;
import com.delivery.api.infrastructure.mail.MailService;
import com.delivery.api.infrastructure.messaging.NotificationPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final MailService mailService;
    private final NotificationPublisher notificationPublisher;

    @Async
    @EventListener
    public void onOrderPlaced(OrderPlacedEvent event) {
        Order order = event.getOrder();
        log.info("Order placed: {}", order.getId());

        // Notify customer
        mailService.sendOrderConfirmation(
                order.getCustomer().getEmail(),
                order.getCustomer().getFullName(),
                order.getId().toString(),
                order.getTotalAmount()
        );

        // Push notification to restaurant
        notificationPublisher.notifyRestaurant(
                order.getRestaurant().getId(),
                "New order received! Order #" + order.getId()
        );
    }

    @Async
    @EventListener
    public void onOrderStatusChanged(OrderStatusChangedEvent event) {
        Order order = event.getOrder();
        OrderStatus newStatus = event.getNewStatus();

        log.info("Order {} status changed: {} -> {}", order.getId(), event.getPreviousStatus(), newStatus);

        String message = switch (newStatus) {
            case CONFIRMED  -> "Your order has been confirmed by the restaurant!";
            case PREPARING  -> "The restaurant is preparing your food.";
            case DRIVER_ASSIGNED -> "A driver has been assigned to your order.";
            case PICKED_UP  -> "Your driver has picked up your food!";
            case ON_THE_WAY -> "Your order is on the way!";
            case DELIVERED  -> "Your order has been delivered. Enjoy your meal!";
            case CANCELLED  -> "Your order has been cancelled.";
            default -> null;
        };

        if (message != null) {
            notificationPublisher.notifyCustomer(order.getCustomer().getId(), message);
        }
    }
}
