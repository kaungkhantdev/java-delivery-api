package com.delivery.api.shared.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("GeoUtils Tests")
class GeoUtilsTest {

    @Test
    @DisplayName("should calculate distance between two Bangkok locations")
    void distanceKm_bangkokLocations() {
        // Silom to Sukhumvit — roughly 3.4km
        double dist = GeoUtils.distanceKm(13.7274, 100.5352, 13.7563, 100.5018);
        assertThat(dist).isBetween(3.0, 4.0);
    }

    @Test
    @DisplayName("should return 0 for same coordinates")
    void distanceKm_samePoint() {
        double dist = GeoUtils.distanceKm(13.7274, 100.5352, 13.7274, 100.5352);
        assertThat(dist).isLessThan(0.001);
    }

    @Test
    @DisplayName("should calculate delivery fee correctly")
    void calculateDeliveryFee_correctTotal() {
        // 3km * 5 THB/km + 25 base = 40 THB
        double fee = GeoUtils.calculateDeliveryFee(3.0, 25.0, 5.0);
        assertThat(fee).isEqualTo(40.0);
    }
}
