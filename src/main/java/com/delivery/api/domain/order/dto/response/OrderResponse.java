package com.delivery.api.domain.order.dto.response;

import com.delivery.api.domain.order.entity.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class OrderResponse {
    private UUID id;
    private OrderStatus status;
    private RestaurantSummary restaurant;
    private DriverSummary driver;
    private List<OrderItemResponse> items;
    private BigDecimal subtotal;
    private BigDecimal deliveryFee;
    private BigDecimal totalAmount;
    private String deliveryAddress;
    private Double deliveryLat;
    private Double deliveryLng;
    private String customerNote;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter @Builder
    public static class RestaurantSummary {
        private UUID id;
        private String name;
        private String address;
        private String phone;
    }

    @Getter @Builder
    public static class DriverSummary {
        private UUID id;
        private String fullName;
        private String phone;
        private String vehicleType;
        private String vehiclePlate;
        private Double currentLat;
        private Double currentLng;
    }

    @Getter @Builder
    public static class OrderItemResponse {
        private UUID id;
        private UUID menuItemId;
        private String menuItemName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;
        private String specialInstructions;
    }
}
