package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity.Color;

/**
 * API for color-related tasks
 */
public interface ColorService {
    /**
     * finds a color by ID
     * @param id the ID to look for
     * @return the color or null, if it does not exist
     */
    Color getColorById(long id);

    /**
     * finds a color by its RGBA-value
     * @param color the color to look for
     * @return the color, if it exists, null otherwise
     */
    Color getColor(Color color);

    /**
     * checks, if the color already exists
     * @param color the color to check.
     * @return true, if the color already exists, false otherwise
     */
    boolean existsColor(Color color);

    /**
     * Stores a color
     * @param color the color to store
     * @return the global ID of the color
     */
    long saveColor(Color color);
}
