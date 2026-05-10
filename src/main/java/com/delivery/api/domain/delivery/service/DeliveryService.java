package com.delivery.api.domain.delivery.service;

import com.delivery.api.domain.delivery.dto.response.DeliveryTrackingResponse;
import com.delivery.api.domain.delivery.entity.Delivery;
import com.delivery.api.domain.delivery.repository.DeliveryRepository;
import com.delivery.api.shared.exception.AppException;
import com.delivery.api.shared.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;

    /**
     * Real-time tracking — available to customer once driver is assigned.
     */
    public DeliveryTrackingResponse trackOrder(UUID orderId) {
        Delivery delivery = deliveryRepository.findByOrderId(orderId)
                .orElseThrow(() -> AppException.of(ErrorCode.DELIVERY_NOT_FOUND));

        return DeliveryTrackingResponse.builder()
                .deliveryId(delivery.getId())
                .orderId(delivery.getOrder().getId())
                .status(delivery.getStatus())
                .driverName(delivery.getDriver().getUser().getFullName())
                .driverPhone(delivery.getDriver().getUser().getPhone())
                .vehiclePlate(delivery.getDriver().getVehiclePlate())
                .driverLat(delivery.getDriverCurrentLat())
                .driverLng(delivery.getDriverCurrentLng())
                .dropoffLat(delivery.getDropoffLat())
                .dropoffLng(delivery.getDropoffLng())
                .distanceKm(delivery.getDistanceKm())
                .estimatedMinutes(delivery.getEstimatedMinutes())
                .pickedUpAt(delivery.getPickedUpAt())
                .deliveredAt(delivery.getDeliveredAt())
                .build();
    }

    @Transactional
    public void updateDriverLocation(UUID orderId, UUID driverId, double lat, double lng) {
        Delivery delivery = deliveryRepository.findByOrderIdAndDriverId(orderId, driverId)
                .orElseThrow(() -> AppException.of(ErrorCode.DELIVERY_NOT_FOUND));

        if (delivery.getDeliveredAt() != null) {
            throw AppException.of(ErrorCode.DELIVERY_ALREADY_COMPLETED);
        }

        delivery.setDriverCurrentLat(lat);
        delivery.setDriverCurrentLng(lng);
        deliveryRepository.save(delivery);
    }
}
