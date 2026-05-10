package com.delivery.api.domain.delivery.entity;

import com.delivery.api.domain.driver.entity.Driver;
import com.delivery.api.domain.order.entity.Order;
import com.delivery.api.shared.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "deliveries")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Delivery extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", nullable = false)
    private Driver driver;

    private Double pickupLat;
    private Double pickupLng;

    private Double dropoffLat;
    private Double dropoffLng;

    // Live driver position snapshot
    private Double driverCurrentLat;
    private Double driverCurrentLng;

    private LocalDateTime pickedUpAt;
    private LocalDateTime deliveredAt;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private DeliveryStatus status = DeliveryStatus.ASSIGNED;

    private Double distanceKm;
    private Integer estimatedMinutes;
}
