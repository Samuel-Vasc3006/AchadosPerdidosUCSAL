package com.example.achadosperdidosucsal;

import java.util.Locale;

public final class GeoUtils {

    private static final double RAIO_TERRA_KM = 6371.0088;

    private GeoUtils() { }

    public static double haversineKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double h = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.pow(Math.sin(dLng / 2), 2);
        return 2 * RAIO_TERRA_KM * Math.asin(Math.sqrt(h));
    }

    public static boolean coordenadasValidas(double lat, double lng) {
        return !Double.isNaN(lat) && !Double.isNaN(lng)
                && lat >= -90 && lat <= 90
                && lng >= -180 && lng <= 180;
    }

    public static String formatarCoordenada(double valor) {
        return String.format(Locale.US, "%.6f", valor);
    }

    public static String formatarDistancia(double km) {
        if (km < 1) {
            return Math.round(km * 1000) + " m";
        }
        return String.format(Locale.forLanguageTag("pt-BR"), "%.2f km", km);
    }
}
