package com.delivery.api.domain.driver.controller;

import com.delivery.api.domain.driver.dto.request.UpdateLocationRequest;
import com.delivery.api.domain.driver.dto.response.DriverResponse;
import com.delivery.api.domain.driver.service.DriverService;
import com.delivery.api.domain.user.entity.UserPrincipal;
import com.delivery.api.shared.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/driver")
@PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<DriverResponse>> getMyProfile(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(driverService.getMyProfile(principal.getEmail())));
    }

    @PatchMapping("/me/online")
    public ResponseEntity<ApiResponse<DriverResponse>> goOnline(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                driverService.goOnline(principal.getEmail()), "You are now online"));
    }

    @PatchMapping("/me/offline")
    public ResponseEntity<ApiResponse<DriverResponse>> goOffline(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                driverService.goOffline(principal.getEmail()), "You are now offline"));
    }

    @PatchMapping("/me/location")
    public ResponseEntity<ApiResponse<Void>> updateLocation(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateLocationRequest request) {
        driverService.updateLocation(principal.getEmail(), request);
        return ResponseEntity.ok(ApiResponse.ok(null, "Location updated"));
    }
}
