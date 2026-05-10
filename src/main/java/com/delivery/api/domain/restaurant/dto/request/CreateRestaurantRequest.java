package com.delivery.api.domain.restaurant.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalTime;

@Getter
@Setter
public class CreateRestaurantRequest {

    @NotBlank(message = "Restaurant name is required")
    private String name;

    private String description;

    @NotBlank(message = "Address is required")
    private String address;

    @NotNull @DecimalMin("-90") @DecimalMax("90")
    private Double latitude;

    @NotNull @DecimalMin("-180") @DecimalMax("180")
    private Double longitude;

    @NotBlank
    private String phone;

    private String imageUrl;
    private String cuisineType;

    @DecimalMin("0")
    private BigDecimal minimumOrderAmount;

    private LocalTime openTime;
    private LocalTime closeTime;
}
