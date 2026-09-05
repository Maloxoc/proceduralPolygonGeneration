package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.api;

import java.util.List;

/**
 * API for exposed image-related tasks
 */
public interface AvailableImageFacade {

    /**
     * queries all standalone images
     * @return a list of all image-names
     */
    @SuppressWarnings("unused")     //used despite suppression
    List<String> getStandaloneImageNames();
}
