package com.delivery.api.domain.order.controller;

import com.delivery.api.domain.order.dto.request.PlaceOrderRequest;
import com.delivery.api.domain.order.dto.response.OrderResponse;
import com.delivery.api.domain.order.service.OrderService;
import com.delivery.api.domain.user.entity.UserPrincipal;
import com.delivery.api.shared.response.ApiResponse;
import com.delivery.api.shared.response.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // ── Customer ────────────────────────────────────────────────

    @PostMapping("/orders")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PlaceOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(
                        orderService.placeOrder(principal.getEmail(), request),
                        "Order placed successfully"
                ));
    }

    @GetMapping("/orders")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> getMyOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.from(orderService.getMyOrders(principal.getEmail(), pageable))
        ));
    }

    @GetMapping("/orders/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<OrderResponse>> getMyOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(
                orderService.getMyOrder(id, principal.getEmail())
        ));
    }

    @PatchMapping("/orders/{id}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<OrderResponse>> cancel(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(
                orderService.cancelOrder(id, principal.getEmail()),
                "Order cancelled"
        ));
    }

    // ── Restaurant Owner ────────────────────────────────────────

    @GetMapping("/restaurant-owner/restaurants/{restaurantId}/orders")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> getRestaurantOrders(
            @PathVariable UUID restaurantId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.from(orderService.getRestaurantOrders(restaurantId, pageable))
        ));
    }

    @PatchMapping("/restaurant-owner/orders/{id}/confirm")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> confirm(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.confirmOrder(id), "Order confirmed"));
    }

    @PatchMapping("/restaurant-owner/orders/{id}/preparing")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> preparing(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.markPreparing(id)));
    }

    @PatchMapping("/restaurant-owner/orders/{id}/ready")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> ready(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(
                orderService.markReadyForPickup(id),
                "Order ready — driver search initiated"
        ));
    }

    // ── Driver ──────────────────────────────────────────────────

    @GetMapping("/driver/orders")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> getDriverOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.from(orderService.getDriverOrders(principal.getEmail(), pageable))
        ));
    }

    @PatchMapping("/driver/orders/{id}/picked-up")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<ApiResponse<OrderResponse>> pickedUp(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.markPickedUp(id, principal.getEmail())));
    }

    @PatchMapping("/driver/orders/{id}/on-the-way")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<ApiResponse<OrderResponse>> onTheWay(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.markOnTheWay(id, principal.getEmail())));
    }

    @PatchMapping("/driver/orders/{id}/delivered")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<ApiResponse<OrderResponse>> delivered(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(
                orderService.markDelivered(id, principal.getEmail()),
                "Delivery completed!"
        ));
    }

    // ── Admin ───────────────────────────────────────────────────

    @GetMapping("/admin/orders")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> getAllOrders(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.from(orderService.getAllOrders(pageable))
        ));
    }
}
