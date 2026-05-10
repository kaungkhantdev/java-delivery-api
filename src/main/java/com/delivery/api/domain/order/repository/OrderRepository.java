package com.delivery.api.domain.order.repository;

import com.delivery.api.domain.order.entity.Order;
import com.delivery.api.domain.order.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    // Customer view
    Page<Order> findByCustomerId(UUID customerId, Pageable pageable);

    // Restaurant view
    Page<Order> findByRestaurantId(UUID restaurantId, Pageable pageable);

    List<Order> findByRestaurantIdAndStatus(UUID restaurantId, OrderStatus status);

    // Driver view
    Page<Order> findByDriverId(UUID driverId, Pageable pageable);

    List<Order> findByStatus(OrderStatus status);

    // Fetch with all relations in one query (avoids N+1)
    @Query("""
        SELECT o FROM Order o
        JOIN FETCH o.customer
        JOIN FETCH o.restaurant
        JOIN FETCH o.items i
        JOIN FETCH i.menuItem
        WHERE o.id = :id
        """)
    Optional<Order> findByIdWithDetails(UUID id);

    @Query("""
        SELECT o FROM Order o
        JOIN FETCH o.customer
        JOIN FETCH o.restaurant
        JOIN FETCH o.items i
        JOIN FETCH i.menuItem
        WHERE o.id = :id AND o.customer.id = :customerId
        """)
    Optional<Order> findByIdAndCustomerId(UUID id, UUID customerId);

    @Query("""
        SELECT o FROM Order o
        JOIN FETCH o.customer
        JOIN FETCH o.restaurant
        JOIN FETCH o.items i
        JOIN FETCH i.menuItem
        WHERE o.id = :id AND o.driver.id = :driverId
        """)
    Optional<Order> findByIdAndDriverId(UUID id, UUID driverId);
}
