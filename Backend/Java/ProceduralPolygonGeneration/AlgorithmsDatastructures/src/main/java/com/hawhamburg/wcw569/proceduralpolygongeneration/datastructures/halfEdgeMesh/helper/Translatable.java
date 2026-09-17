package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.helper;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;

/**
 * Represents a geometric class, that can be translated arbitrarily
 */
public interface Translatable extends Geometric {

    /**
     * Translates the instance.
     * @param vector the vector used to translate the instance
     * @return true, if the translation has changed the instance, false otherwise
     */
    boolean translate(Vector2D vector);
}
