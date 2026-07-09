package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity.Color;

public interface ColorService {
    Color getColorById(long id);
    Color getColor(Color color);
    boolean existsColor(Color color);
    long saveColor(Color color);
}
