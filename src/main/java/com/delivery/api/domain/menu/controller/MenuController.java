package com.delivery.api.domain.menu.controller;

import com.delivery.api.domain.menu.dto.request.CreateMenuItemRequest;
import com.delivery.api.domain.menu.dto.response.MenuItemResponse;
import com.delivery.api.domain.menu.service.MenuService;
import com.delivery.api.domain.user.entity.UserPrincipal;
import com.delivery.api.shared.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    // ── Public ──────────────────────────────────────────────────

    @GetMapping("/restaurants/{restaurantId}/menu")
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> getMenu(@PathVariable UUID restaurantId) {
        return ResponseEntity.ok(ApiResponse.ok(menuService.getMenuByRestaurant(restaurantId)));
    }

    // ── Restaurant Owner ────────────────────────────────────────

    @PostMapping("/restaurant-owner/restaurants/{restaurantId}/menu")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemResponse>> createItem(
            @PathVariable UUID restaurantId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateMenuItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(menuService.create(restaurantId, principal.getEmail(), request)));
    }

    @PatchMapping("/restaurant-owner/menu/{id}/toggle")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> toggleAvailability(@PathVariable UUID id) {
        menuService.toggleAvailability(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Availability updated"));
    }

    @DeleteMapping("/restaurant-owner/menu/{id}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        menuService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Menu item deleted"));
    }
}
