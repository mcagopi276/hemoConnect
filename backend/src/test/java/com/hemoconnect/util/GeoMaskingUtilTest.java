package com.hemoconnect.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class GeoMaskingUtilTest {

    @Test
    void maskCoordinate_shouldCoarsenToTwoDecimalPlaces() {
        BigDecimal exact = new BigDecimal("18.530820");
        BigDecimal masked = GeoMaskingUtil.maskCoordinate(exact);
        assertThat(masked).isEqualByComparingTo("18.5300");
    }

    @Test
    void calculateHaversineKm_shouldReturnExpectedDistanceBetweenPuneLandmarks() {
        // Deccan Gymkhana (18.516726, 73.841520) to Kothrud (18.507350, 73.807650) ~ 3.7 km
        double km = GeoMaskingUtil.calculateHaversineKm(
                new BigDecimal("18.516726"), new BigDecimal("73.841520"),
                new BigDecimal("18.507350"), new BigDecimal("73.807650")
        );
        assertThat(km).isBetween(3.0, 4.5);
    }
}
