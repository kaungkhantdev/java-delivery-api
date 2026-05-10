package com.delivery.api.shared.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    // Auth
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Invalid email or password"),
    TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "Token is invalid or expired"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Unauthorized access"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "You don't have permission to perform this action"),

    // User
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "User not found"),
    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "Email is already registered"),
    PHONE_ALREADY_EXISTS(HttpStatus.CONFLICT, "Phone number already in use"),

    // Restaurant
    RESTAURANT_NOT_FOUND(HttpStatus.NOT_FOUND, "Restaurant not found"),
    RESTAURANT_CLOSED(HttpStatus.BAD_REQUEST, "Restaurant is currently closed"),
    RESTAURANT_NOT_OWNED(HttpStatus.FORBIDDEN, "You do not own this restaurant"),

    // Menu
    MENU_ITEM_NOT_FOUND(HttpStatus.NOT_FOUND, "Menu item not found"),
    MENU_ITEM_UNAVAILABLE(HttpStatus.BAD_REQUEST, "Menu item '%s' is currently unavailable"),
    MENU_ITEM_WRONG_RESTAURANT(HttpStatus.BAD_REQUEST, "Menu items must belong to the same restaurant"),

    // Cart
    CART_NOT_FOUND(HttpStatus.NOT_FOUND, "Cart not found"),
    CART_EMPTY(HttpStatus.BAD_REQUEST, "Cart is empty"),
    CART_MIXED_RESTAURANTS(HttpStatus.BAD_REQUEST, "Cart can only contain items from one restaurant"),

    // Order
    ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, "Order not found"),
    ORDER_CANNOT_BE_CANCELLED(HttpStatus.BAD_REQUEST, "Order cannot be cancelled at this stage"),
    ORDER_NOT_READY_FOR_PICKUP(HttpStatus.BAD_REQUEST, "Order is not ready for pickup yet"),

    // Driver
    DRIVER_NOT_FOUND(HttpStatus.NOT_FOUND, "Driver not found"),
    DRIVER_NOT_AVAILABLE(HttpStatus.BAD_REQUEST, "Driver is not available"),
    DRIVER_NOT_ASSIGNED(HttpStatus.BAD_REQUEST, "No driver has been assigned to this order"),
    NO_DRIVERS_AVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "No drivers available in your area"),
    DRIVER_PROFILE_EXISTS(HttpStatus.CONFLICT, "Driver profile already exists for this user"),

    // Delivery
    DELIVERY_NOT_FOUND(HttpStatus.NOT_FOUND, "Delivery not found"),
    DELIVERY_ALREADY_COMPLETED(HttpStatus.BAD_REQUEST, "Delivery is already completed"),

    // Payment
    PAYMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "Payment not found"),
    PAYMENT_FAILED(HttpStatus.PAYMENT_REQUIRED, "Payment processing failed"),
    PAYMENT_ALREADY_PROCESSED(HttpStatus.CONFLICT, "Payment has already been processed"),

    // General
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Validation failed"),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public String formatMessage(Object... args) {
        return String.format(this.message, args);
    }
}
