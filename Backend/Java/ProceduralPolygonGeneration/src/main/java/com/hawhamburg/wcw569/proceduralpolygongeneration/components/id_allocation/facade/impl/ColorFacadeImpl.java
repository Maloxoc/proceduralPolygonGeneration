package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.common.datatype.Datatypes;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity.Color;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.facade.api.ColorFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.facade.api.IdRegistryFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.logic.api.ColorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

/**
 * Implementation of ColorFacade.
 */
@Controller
class ColorFacadeImpl implements ColorFacade {
    private final ColorService colorService;
    private final IdRegistryFacade idRegistryFacade;

    @Autowired
    public ColorFacadeImpl(ColorService colorService, IdRegistryFacade idRegistryFacade) {
        this.colorService = colorService;
        this.idRegistryFacade = idRegistryFacade;
    }

    @Override
    public int getColor(long id) {
        Color color = colorService.getColorById(id);
        return color != null ? color.getRGBA() : 0;
    }

    @Override
    public long registerColor(byte red, byte green, byte blue, byte alpha) {
        Color color = new Color();
        color.setRed(red);
        color.setGreen(green);
        color.setBlue(blue);
        color.setAlpha(alpha);

        if (!colorService.existsColor(color)) {
            long pointer = colorService.saveColor(color);
            return idRegistryFacade.registerEntry(pointer, Datatypes.COLOR);
        }

        return idRegistryFacade.getColorPointer(colorService.getColor(color).getId());
    }
}
