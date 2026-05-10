package com.delivery.api.domain.restaurant.repository;

import com.delivery.api.domain.restaurant.entity.Restaurant;
import com.delivery.api.domain.restaurant.entity.RestaurantStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, UUID> {

    Page<Restaurant> findByStatus(RestaurantStatus status, Pageable pageable);

    Page<Restaurant> findByStatusAndCuisineType(RestaurantStatus status, String cuisineType, Pageable pageable);

    @Query("""
        SELECT r FROM Restaurant r
        WHERE r.status = 'ACTIVE'
        AND LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
        """)
    Page<Restaurant> searchByName(String keyword, Pageable pageable);

    List<Restaurant> findByOwnerId(UUID ownerId);

    Optional<Restaurant> findByIdAndOwnerId(UUID id, UUID ownerId);

    // Find restaurants within a radius using bounding box (fast pre-filter before Haversine)
    @Query("""
        SELECT r FROM Restaurant r
        WHERE r.status = 'ACTIVE'
        AND r.latitude BETWEEN :minLat AND :maxLat
        AND r.longitude BETWEEN :minLng AND :maxLng
        """)
    List<Restaurant> findNearby(double minLat, double maxLat, double minLng, double maxLng);
}
