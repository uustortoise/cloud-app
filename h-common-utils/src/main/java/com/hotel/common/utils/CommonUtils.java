package com.hotel.common.utils;

public class CommonUtils {

    public static int linearInt(double x, double x1, double x2, int y1, int y2) {
        return (int) Math.round(
                linearDouble(x, x1, x2, y1, y2)
        );
    }

    public static double linearDouble(double x, double x1, double x2, int y1, int y2) {

        if (Double.compare(x1, x2) == 0) {
            return clampToRange(x < x1 ? y1 : y2, y1, y2);
        }

        double xmin = Math.min(x1, x2);
        double xmax = Math.max(x1, x2);
        double xc = Math.max(xmin, Math.min(xmax, x));

        double ratio = (xc - x1) / (x2 - x1); // 允许 x2 < x1
        double y = y1 + ratio * (y2 - y1);

        return clampToRange(Math.round(y), y1, y2);
    }

    public static double clampToRange(double v, double a, double b) {
        double min = Math.min(a, b);
        double max = Math.max(a, b);
        return Math.max(min, Math.min(max, v));
    }

}
