package com.delivery.api.domain.delivery.dto.response;

import com.delivery.api.domain.delivery.entity.DeliveryStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class DeliveryTrackingResponse {
    private UUID deliveryId;
    private UUID orderId;
    private DeliveryStatus status;
    private String driverName;
    private String driverPhone;
    private String vehiclePlate;
    private Double driverLat;
    private Double driverLng;
    private Double dropoffLat;
    private Double dropoffLng;
    private Double distanceKm;
    private Integer estimatedMinutes;
    private LocalDateTime pickedUpAt;
    private LocalDateTime deliveredAt;
}
