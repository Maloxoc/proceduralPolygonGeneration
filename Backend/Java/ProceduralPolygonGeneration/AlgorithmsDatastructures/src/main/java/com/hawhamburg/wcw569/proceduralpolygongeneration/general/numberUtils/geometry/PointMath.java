package com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils.geometry;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;

/**
 * Exposes functionality for point-related tasks
 */
public class PointMath {
    private PointMath() {// utility class
    }


    /**
     * Returns the cross product of AB and AC.
     */
    public static double cross(Vector2D a, Vector2D b, Vector2D c) {
        Vector2D ab = b.sub(a);
        Vector2D ac = c.sub(a);
        return ab.cross(ac);
    }
}
