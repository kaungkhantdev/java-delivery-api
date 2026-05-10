package com.delivery.api.domain.order.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class PlaceOrderRequest {

    @NotNull(message = "Restaurant is required")
    private UUID restaurantId;

    @NotEmpty(message = "Order must have at least one item")
    @Valid
    private List<OrderItemRequest> items;

    @NotBlank(message = "Delivery address is required")
    private String deliveryAddress;

    @NotNull @DecimalMin("-90") @DecimalMax("90")
    private Double deliveryLat;

    @NotNull @DecimalMin("-180") @DecimalMax("180")
    private Double deliveryLng;

    private String customerNote;

    @Getter
    @Setter
    public static class OrderItemRequest {
        @NotNull private UUID menuItemId;
        @Min(1) private int quantity;
        private String specialInstructions;
    }
}
