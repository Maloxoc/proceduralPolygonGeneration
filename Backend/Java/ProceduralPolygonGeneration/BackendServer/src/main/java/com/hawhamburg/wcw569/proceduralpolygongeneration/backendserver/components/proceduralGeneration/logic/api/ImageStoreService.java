package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.Image;

import java.util.List;

/**
 * API for persistent image-related tasks
 */
public interface ImageStoreService {

    /**
     * returns all images that are marked as standalone (not in a subdirectory)
     * @return a list of all standalone images
     */
    List<Image> getStandaloneImages();
}
