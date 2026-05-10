package com.delivery.api.fixture;

import com.delivery.api.domain.driver.entity.Driver;
import com.delivery.api.domain.driver.entity.DriverStatus;

import java.util.UUID;

public class DriverFixture {

    public static Driver anOnlineDriver() {
        return Driver.builder()
                .id(UUID.randomUUID())
                .user(UserFixture.aDriver())
                .vehicleType("MOTORCYCLE")
                .vehiclePlate("กข 1234")
                .vehicleColor("Red")
                .status(DriverStatus.ONLINE)
                .currentLatitude(13.7300)
                .currentLongitude(100.5300)
                .rating(4.8)
                .totalDeliveries(350)
                .verified(true)
                .build();
    }

    public static Driver anOfflineDriver() {
        return Driver.builder()
                .id(UUID.randomUUID())
                .user(UserFixture.aDriver())
                .vehicleType("MOTORCYCLE")
                .vehiclePlate("คง 5678")
                .status(DriverStatus.OFFLINE)
                .rating(4.5)
                .verified(true)
                .build();
    }
}
