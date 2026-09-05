package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.exception.ImageNotAvailableException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.Image;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.api.AvailableImageFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.ImageStoreService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Implementation for AvailableImageFacade. Exposes endpoints for Image-related tasks
 */
@Slf4j
@RestController
@RequestMapping("/images")
class AvailableImageFacadeImpl implements AvailableImageFacade {
    private final ImageStoreService imageStoreService;

    private final static String IMAGE_FORMAT = "png";

    @Autowired
    public AvailableImageFacadeImpl(ImageStoreService imageStoreService) {
        this.imageStoreService = imageStoreService;
    }

    @Override
    public List<String> getStandaloneImageNames() {
        return this.imageStoreService.getStandaloneImages().parallelStream().map(Image::getName).toList();
    }

    @ExceptionHandler(ImageNotAvailableException.class)
    public boolean handleImageNotAvailableException(ImageNotAvailableException e) {
        log.warn(e.getMessage());
        return false;
    }
}
