package com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils.geometry;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;

/**
 * Exposes functionality for polygon-related tasks
 */
class PolygonMath {

    /**
     * checks, if a point is inside a polygon, but may have trouble finding points directly on the edges
     * @param polygon the ordered vertices of the polygon
     * @param point the point to test
     * @return true, if the point lies in the polygon, false otherwise
     */
    static boolean raycastAlgorithm(Vector2D[] polygon, Vector2D point) {
        boolean inside = false;

        for (int i = 0; i < polygon.length; i++) {
            Vector2D a = polygon[i];
            Vector2D b = polygon[(i + 1) % polygon.length];

            double ax = a.x();
            double ay = a.y();
            double bx = b.x();
            double by = b.y();

            // Uses '<' deliberately rather than '<=', GeometryHelper#contains already checks edge cases
            boolean crossesY = (ay > point.y()) != (by > point.y());

            if (crossesY) {
                double intersectionX = ax + (point.y() - ay) * (bx - ax) / (by - ay);

                if (point.x() < intersectionX) {
                    inside = !inside;
                }
            }
        }

        return inside;
    }

    /**
     * Calculates the signed area of a polygon
     * @param polygon the polygon as an ordered array of vertices
     * @return the signed area of the specified polygon
     * @throws IllegalArgumentException if any coordinate is {@code NaN}
     *         or infinite
     */
    static double signedArea(Vector2D[] polygon) {
        int n = polygon.length;
        double area = 0.0;

        for (int i = 0; i < n; i++) {
            Vector2D a = polygon[i];
            Vector2D b = polygon[(i + 1) % n];

            area += a.x() * b.y() - b.x() * a.y();
        }

        return area * 0.5;
    }
}
