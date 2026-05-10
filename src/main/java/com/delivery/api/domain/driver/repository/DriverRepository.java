package com.delivery.api.domain.driver.repository;

import com.delivery.api.domain.driver.entity.Driver;
import com.delivery.api.domain.driver.entity.DriverStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DriverRepository extends JpaRepository<Driver, UUID> {

    Optional<Driver> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);

    List<Driver> findByStatus(DriverStatus status);

    // Bounding-box pre-filter for nearby ONLINE drivers
    @Query("""
        SELECT d FROM Driver d
        WHERE d.status = 'ONLINE'
        AND d.currentLatitude BETWEEN :minLat AND :maxLat
        AND d.currentLongitude BETWEEN :minLng AND :maxLng
        """)
    List<Driver> findOnlineDriversNearby(
            double minLat, double maxLat,
            double minLng, double maxLng);
}
