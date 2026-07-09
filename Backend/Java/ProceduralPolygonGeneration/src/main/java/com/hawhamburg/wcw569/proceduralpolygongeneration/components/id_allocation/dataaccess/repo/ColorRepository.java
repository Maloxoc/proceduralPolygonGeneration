package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity.Color;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ColorRepository extends JpaRepository<Color, Long> {
    Color getColorById(long id);
    boolean existsColorByRedAndGreenAndBlueAndAlpha(byte red, byte green, byte blue, byte alpha);
    Color findColorByRedAndGreenAndBlueAndAlpha(byte red, byte green, byte blue, byte alpha);
}
