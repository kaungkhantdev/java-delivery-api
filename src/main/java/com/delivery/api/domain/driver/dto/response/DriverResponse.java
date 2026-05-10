package com.delivery.api.domain.driver.dto.response;

import com.delivery.api.domain.driver.entity.DriverStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class DriverResponse {
    private UUID id;
    private UUID userId;
    private String fullName;
    private String phone;
    private String vehicleType;
    private String vehiclePlate;
    private String vehicleColor;
    private DriverStatus status;
    private Double currentLatitude;
    private Double currentLongitude;
    private double rating;
    private int totalDeliveries;
    private boolean verified;
}
