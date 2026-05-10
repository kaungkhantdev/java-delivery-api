package com.delivery.api.domain.driver.service;

import com.delivery.api.domain.driver.dto.request.UpdateLocationRequest;
import com.delivery.api.domain.driver.dto.response.DriverResponse;
import com.delivery.api.domain.driver.entity.Driver;
import com.delivery.api.domain.driver.entity.DriverStatus;
import com.delivery.api.domain.driver.mapper.DriverMapper;
import com.delivery.api.domain.driver.repository.DriverRepository;
import com.delivery.api.domain.user.entity.User;
import com.delivery.api.domain.user.repository.UserRepository;
import com.delivery.api.shared.exception.AppException;
import com.delivery.api.shared.exception.ErrorCode;
import com.delivery.api.shared.util.GeoUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DriverService {

    private final DriverRepository driverRepository;
    private final UserRepository userRepository;
    private final DriverMapper driverMapper;

    private static final double LAT_PER_KM = 1.0 / 111.0;
    private static final double LNG_PER_KM = 1.0 / 111.0;

    public DriverResponse getMyProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> AppException.of(ErrorCode.USER_NOT_FOUND));
        Driver driver = driverRepository.findByUserId(user.getId())
                .orElseThrow(() -> AppException.of(ErrorCode.DRIVER_NOT_FOUND));
        return driverMapper.toResponse(driver);
    }

    @Transactional
    public DriverResponse goOnline(String email) {
        return updateStatus(email, DriverStatus.ONLINE);
    }

    @Transactional
    public DriverResponse goOffline(String email) {
        return updateStatus(email, DriverStatus.OFFLINE);
    }

    @Transactional
    public void updateLocation(String email, UpdateLocationRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> AppException.of(ErrorCode.USER_NOT_FOUND));
        Driver driver = driverRepository.findByUserId(user.getId())
                .orElseThrow(() -> AppException.of(ErrorCode.DRIVER_NOT_FOUND));
        driver.setCurrentLatitude(request.getLatitude());
        driver.setCurrentLongitude(request.getLongitude());
        driverRepository.save(driver);
    }

    /**
     * Finds the nearest available driver within the given radius of the restaurant.
     */
    public Optional<Driver> findNearestAvailableDriver(double restaurantLat, double restaurantLng,
                                                       double radiusKm) {
        double delta = radiusKm * LAT_PER_KM;
        List<Driver> candidates = driverRepository.findOnlineDriversNearby(
                restaurantLat - delta, restaurantLat + delta,
                restaurantLng - delta, restaurantLng + delta);

        return candidates.stream()
                .filter(d -> d.getCurrentLatitude() != null && d.getCurrentLongitude() != null)
                .filter(d -> GeoUtils.distanceKm(
                        restaurantLat, restaurantLng,
                        d.getCurrentLatitude(), d.getCurrentLongitude()) <= radiusKm)
                .min(Comparator.comparingDouble(d ->
                        GeoUtils.distanceKm(restaurantLat, restaurantLng,
                                d.getCurrentLatitude(), d.getCurrentLongitude())));
    }

    private DriverResponse updateStatus(String email, DriverStatus status) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> AppException.of(ErrorCode.USER_NOT_FOUND));
        Driver driver = driverRepository.findByUserId(user.getId())
                .orElseThrow(() -> AppException.of(ErrorCode.DRIVER_NOT_FOUND));
        driver.setStatus(status);
        return driverMapper.toResponse(driverRepository.save(driver));
    }

    public Driver findEntityById(UUID id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> AppException.of(ErrorCode.DRIVER_NOT_FOUND));
    }
}
