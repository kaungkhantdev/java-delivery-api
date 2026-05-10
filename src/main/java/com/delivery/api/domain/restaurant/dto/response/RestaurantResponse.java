package com.delivery.api.domain.restaurant.dto.response;

import com.delivery.api.domain.restaurant.entity.RestaurantStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@Builder
public class RestaurantResponse {
    private UUID id;
    private String name;
    private String description;
    private String address;
    private Double latitude;
    private Double longitude;
    private String phone;
    private String imageUrl;
    private String cuisineType;
    private BigDecimal minimumOrderAmount;
    private LocalTime openTime;
    private LocalTime closeTime;
    private RestaurantStatus status;
    private double rating;
    private int totalRatings;
    private boolean open;
    private Double distanceKm;    // populated when user passes location
}
