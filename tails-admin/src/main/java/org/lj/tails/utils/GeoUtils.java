package org.lj.tails.utils;

public final class GeoUtils {

    private static final double EARTH_RADIUS_METERS = 6371000D;
    private static final double GCJ_A = 6378245.0D;
    private static final double GCJ_EE = 0.00669342162296594323D;

    private GeoUtils() {
    }

    public static int distanceMeters(double lat1, double lng1, double lat2, double lng2) {
        double latRad1 = Math.toRadians(lat1);
        double latRad2 = Math.toRadians(lat2);
        double deltaLat = latRad2 - latRad1;
        double deltaLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(latRad1) * Math.cos(latRad2)
                * Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return (int) Math.round(EARTH_RADIUS_METERS * c);
    }

    public static Coordinate wgs84ToGcj02(double longitude, double latitude) {
        if (outOfChina(longitude, latitude)) {
            return new Coordinate(longitude, latitude);
        }

        double dLat = transformLat(longitude - 105.0D, latitude - 35.0D);
        double dLng = transformLng(longitude - 105.0D, latitude - 35.0D);
        double radLat = latitude / 180.0D * Math.PI;
        double magic = Math.sin(radLat);
        magic = 1 - GCJ_EE * magic * magic;
        double sqrtMagic = Math.sqrt(magic);
        dLat = (dLat * 180.0D) / ((GCJ_A * (1 - GCJ_EE)) / (magic * sqrtMagic) * Math.PI);
        dLng = (dLng * 180.0D) / (GCJ_A / sqrtMagic * Math.cos(radLat) * Math.PI);
        return new Coordinate(longitude + dLng, latitude + dLat);
    }

    private static boolean outOfChina(double longitude, double latitude) {
        return longitude < 72.004D || longitude > 137.8347D || latitude < 0.8293D || latitude > 55.8271D;
    }

    private static double transformLat(double longitude, double latitude) {
        double ret = -100.0D + 2.0D * longitude + 3.0D * latitude + 0.2D * latitude * latitude
                + 0.1D * longitude * latitude + 0.2D * Math.sqrt(Math.abs(longitude));
        ret += (20.0D * Math.sin(6.0D * longitude * Math.PI) + 20.0D * Math.sin(2.0D * longitude * Math.PI)) * 2.0D / 3.0D;
        ret += (20.0D * Math.sin(latitude * Math.PI) + 40.0D * Math.sin(latitude / 3.0D * Math.PI)) * 2.0D / 3.0D;
        ret += (160.0D * Math.sin(latitude / 12.0D * Math.PI) + 320.0D * Math.sin(latitude * Math.PI / 30.0D)) * 2.0D / 3.0D;
        return ret;
    }

    private static double transformLng(double longitude, double latitude) {
        double ret = 300.0D + longitude + 2.0D * latitude + 0.1D * longitude * longitude
                + 0.1D * longitude * latitude + 0.1D * Math.sqrt(Math.abs(longitude));
        ret += (20.0D * Math.sin(6.0D * longitude * Math.PI) + 20.0D * Math.sin(2.0D * longitude * Math.PI)) * 2.0D / 3.0D;
        ret += (20.0D * Math.sin(longitude * Math.PI) + 40.0D * Math.sin(longitude / 3.0D * Math.PI)) * 2.0D / 3.0D;
        ret += (150.0D * Math.sin(longitude / 12.0D * Math.PI) + 300.0D * Math.sin(longitude / 30.0D * Math.PI)) * 2.0D / 3.0D;
        return ret;
    }

    public static final class Coordinate {
        private final double longitude;
        private final double latitude;

        private Coordinate(double longitude, double latitude) {
            this.longitude = longitude;
            this.latitude = latitude;
        }

        public double getLongitude() {
            return longitude;
        }

        public double getLatitude() {
            return latitude;
        }
    }
}
