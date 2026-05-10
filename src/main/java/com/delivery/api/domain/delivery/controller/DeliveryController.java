package com.delivery.api.domain.delivery.controller;

import com.delivery.api.domain.delivery.dto.response.DeliveryTrackingResponse;
import com.delivery.api.domain.delivery.service.DeliveryService;
import com.delivery.api.shared.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/orders/{orderId}/tracking")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    /**
     * GET /orders/{orderId}/tracking
     * Customer polls this (or subscribes via WebSocket) to see driver location.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<DeliveryTrackingResponse>> track(@PathVariable UUID orderId) {
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.trackOrder(orderId)));
    }
}
