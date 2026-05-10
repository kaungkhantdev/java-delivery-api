package com.delivery.api.domain.restaurant.controller;

import com.delivery.api.domain.restaurant.dto.request.CreateRestaurantRequest;
import com.delivery.api.domain.restaurant.dto.response.RestaurantResponse;
import com.delivery.api.domain.restaurant.service.RestaurantService;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    // ── Public ──────────────────────────────────────────────────

    @GetMapping("/restaurants")
    public ResponseEntity<ApiResponse<PageResponse<RestaurantResponse>>> getAll(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.from(restaurantService.getActiveRestaurants(pageable))
        ));
    }

    @GetMapping("/restaurants/nearby")
    public ResponseEntity<ApiResponse<List<RestaurantResponse>>> getNearby(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "5.0") double radius) {
        return ResponseEntity.ok(ApiResponse.ok(restaurantService.getNearby(lat, lng, radius)));
    }

    @GetMapping("/restaurants/search")
    public ResponseEntity<ApiResponse<PageResponse<RestaurantResponse>>> search(
            @RequestParam String keyword,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.from(restaurantService.searchRestaurants(keyword, pageable))
        ));
    }

    @GetMapping("/restaurants/{id}")
    public ResponseEntity<ApiResponse<RestaurantResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(restaurantService.getById(id)));
    }

    // ── Restaurant Owner ────────────────────────────────────────

    @PostMapping("/restaurant-owner/restaurants")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<RestaurantResponse>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateRestaurantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(
                        restaurantService.create(principal.getEmail(), request),
                        "Restaurant submitted for approval"
                ));
    }

    // ── Admin ───────────────────────────────────────────────────

    @PatchMapping("/admin/restaurants/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RestaurantResponse>> approve(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(restaurantService.approve(id), "Restaurant approved"));
    }
}
