package com.hemoconnect.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Provides Haversine distance calculations and privacy-preserving coordinate masking.
 * Exact donor coordinates are never returned to map endpoints; coordinates are
 * coarsened to ~1.1 km grid cells (2 decimal places).
 */
public final class GeoMaskingUtil {

    private static final double EARTH_RADIUS_KM = 6371.0088;

    private GeoMaskingUtil() {}

    public static BigDecimal maskCoordinate(BigDecimal exactCoordinate) {
        if (exactCoordinate == null) {
            return null;
        }
        return exactCoordinate.setScale(2, RoundingMode.HALF_UP).setScale(4, RoundingMode.UNNECESSARY);
    }

    public static double calculateHaversineKm(BigDecimal lat1, BigDecimal lon1, BigDecimal lat2, BigDecimal lon2) {
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) {
            return Double.MAX_VALUE;
        }
        return calculateHaversineKm(lat1.doubleValue(), lon1.doubleValue(), lat2.doubleValue(), lon2.doubleValue());
    }

    public static double calculateHaversineKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.round(EARTH_RADIUS_KM * c * 100.0) / 100.0;
    }
}
