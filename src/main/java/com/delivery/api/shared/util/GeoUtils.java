package com.delivery.api.shared.util;

public class GeoUtils {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private GeoUtils() {}

    /**
     * Calculates the distance between two coordinates using the Haversine formula.
     * @return distance in kilometers
     */
    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    /**
     * Estimates delivery fee based on distance.
     * @param distanceKm distance in km
     * @param baseFee base delivery fee
     * @param feePerKm additional fee per km
     * @return total delivery fee
     */
    public static double calculateDeliveryFee(double distanceKm, double baseFee, double feePerKm) {
        return baseFee + (distanceKm * feePerKm);
    }
}
