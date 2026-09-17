package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.helper;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;

/**
 * Represents a geometric class in 2D space.
 */
public interface Geometric {

    /**
     * calculates a Vector that can be used to represent the instance
     * @return a Vector2D representing the instance
     */
    Vector2D getVector();
}
