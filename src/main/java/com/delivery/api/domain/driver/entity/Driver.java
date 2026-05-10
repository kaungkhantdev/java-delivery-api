package com.delivery.api.domain.driver.entity;

import com.delivery.api.domain.user.entity.User;
import com.delivery.api.shared.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "drivers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Driver extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private String vehicleType;       // MOTORCYCLE, CAR, BICYCLE
    private String vehiclePlate;
    private String vehicleColor;
    private String nationalIdNumber;
    private String licenseNumber;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private DriverStatus status = DriverStatus.OFFLINE;

    // Live location (updated via WebSocket or periodic ping)
    private Double currentLatitude;
    private Double currentLongitude;

    @Builder.Default
    private double rating = 5.0;

    @Builder.Default
    private int totalDeliveries = 0;

    @Builder.Default
    private boolean verified = false;

    public boolean isAvailable() {
        return status == DriverStatus.ONLINE;
    }
}
