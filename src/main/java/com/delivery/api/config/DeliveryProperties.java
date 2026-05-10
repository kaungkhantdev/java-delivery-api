package com.delivery.api.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.delivery")
public class DeliveryProperties {
    private double baseDeliveryFee;
    private double feePerKm;
    private double maxDeliveryRadiusKm;
    private double driverSearchRadiusKm;
}
