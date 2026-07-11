package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.api;

import java.util.List;

/**
 * API for exposed image-related tasks
 */
public interface AvailableImageFacade {
    /**
     * queries all images
     * @return a list of all image-names
     */
    @SuppressWarnings("unused")     //used despite suppression
    List<String> getAvailableImageNames();

    /**
     * queries all standalone images
     * @return a list of all image-names
     */
    @SuppressWarnings("unused")     //used despite suppression
    List<String> getStandaloneImageNames();

    /**
     * queries an image by its name
     * @param name the name of the image
     * @return a byte-array containing the image as a png
     */
    @SuppressWarnings("unused")     //used despite suppression
    byte[] getImage(String name);

    //byte[] getImageFromIDArray(long[][] ids) throws IOException;
}
