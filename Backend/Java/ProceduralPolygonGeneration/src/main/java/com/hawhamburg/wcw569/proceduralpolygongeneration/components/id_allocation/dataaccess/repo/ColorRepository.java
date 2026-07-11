package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity.Color;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data-access-layer for Colors. Is a JPA Repository.
 */
public interface ColorRepository extends JpaRepository<Color, Long> {
    /**
     * Checks, if the DB contains a color with the given values
     * @param red the red channel
     * @param green the green channel
     * @param blue the blue channel
     * @param alpha the alpha channel
     * @return true, if such a color exists, false otherwise
     */
    boolean existsColorByRedAndGreenAndBlueAndAlpha(byte red, byte green, byte blue, byte alpha);

    /**
     * Queries a color with given values
     * @param red the red channel
     * @param green the green channel
     * @param blue the blue channel
     * @param alpha the alpha channel
     * @return the color, if it exists, null otherwise
     */
    Color findColorByRedAndGreenAndBlueAndAlpha(byte red, byte green, byte blue, byte alpha);
}
