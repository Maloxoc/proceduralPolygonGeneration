package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity.Color;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.repo.ColorRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.logic.api.ColorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Implementation of ColorService
 */
@Service
class ColorServiceImpl implements ColorService {
    private final ColorRepository colorRepository;

    @Autowired
    public ColorServiceImpl(ColorRepository colorRepository) {
        this.colorRepository = colorRepository;
    }


    @Override
    public Color getColorById(long id) {
        return colorRepository.findById(id).orElse(null);
    }

    @Override
    public Color getColor(Color color) {
        return colorRepository.findColorByRedAndGreenAndBlueAndAlpha(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
    }

    @Override
    public boolean existsColor(Color color) {
        return colorRepository.existsColorByRedAndGreenAndBlueAndAlpha(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
    }

    @Override
    public long saveColor(Color color) {
        Color stored = colorRepository.save(color);
        return stored.getId();
    }
}
