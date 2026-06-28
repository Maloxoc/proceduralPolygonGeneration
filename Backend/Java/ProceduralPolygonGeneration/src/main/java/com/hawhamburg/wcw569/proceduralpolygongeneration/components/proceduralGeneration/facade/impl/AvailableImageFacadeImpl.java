package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Image;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.api.AvailableImageFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.ImageStoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@RestController
@RequestMapping("/images")
class AvailableImageFacadeImpl implements AvailableImageFacade {
    private final ImageStoreService imageStoreService;

    @Autowired
    public AvailableImageFacadeImpl(ImageStoreService imageStoreService) {
        this.imageStoreService = imageStoreService;
    }

    @GetMapping
    public List<String> getAvailableImageNames(){
        return imageStoreService.getImages().parallelStream().map(Image::getName).toList();
    }
}
