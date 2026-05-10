package com.delivery.api.domain.order.entity;

public enum OrderStatus {
    PENDING,            // Just placed, awaiting restaurant confirmation
    CONFIRMED,          // Restaurant confirmed
    PREPARING,          // Kitchen is preparing
    READY_FOR_PICKUP,   // Food ready, waiting for driver
    DRIVER_ASSIGNED,    // Driver accepted the order
    PICKED_UP,          // Driver picked up food
    ON_THE_WAY,         // Driver en route to customer
    DELIVERED,          // Order delivered
    CANCELLED           // Cancelled by customer or restaurant
}
