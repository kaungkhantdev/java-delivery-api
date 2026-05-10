package com.delivery.api.domain.menu.repository;

import com.delivery.api.domain.menu.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, UUID> {

    List<MenuItem> findByRestaurantIdAndAvailableTrue(UUID restaurantId);

    List<MenuItem> findByRestaurantId(UUID restaurantId);

    Optional<MenuItem> findByIdAndRestaurantId(UUID id, UUID restaurantId);

    List<MenuItem> findByRestaurantIdAndCategory(UUID restaurantId, String category);
}
