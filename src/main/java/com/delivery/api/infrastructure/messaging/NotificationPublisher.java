package com.delivery.api.infrastructure.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Abstraction over push notifications / WebSocket / FCM.
 * Swap implementation without touching domain code.
 */
@Slf4j
@Component
public class NotificationPublisher {

    public void notifyCustomer(UUID customerId, String message) {
        // TODO: Integrate with FCM / WebSocket / SMS
        log.info("[NOTIFY CUSTOMER {}] {}", customerId, message);
    }

    public void notifyRestaurant(UUID restaurantId, String message) {
        // TODO: Integrate with WebSocket for restaurant dashboard
        log.info("[NOTIFY RESTAURANT {}] {}", restaurantId, message);
    }

    public void notifyDriver(UUID driverId, String message) {
        // TODO: Integrate with FCM for driver mobile app
        log.info("[NOTIFY DRIVER {}] {}", driverId, message);
    }
}
