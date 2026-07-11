package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Image;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;

/**
 * API for persistent image-related tasks
 */
public interface ImageStoreService {

    /**
     * loads an specified image from the disk and returns it
     * @param imageName the name of the image
     * @return the specified image
     * @throws IOException if the path can not be resolved or file-access is restricted
     */
    BufferedImage loadImage(String imageName) throws IOException;

    /**
     * Stores an Image in a specified location on the disk
     * @param image the Image to store
     * @param imageName the name of the file
     * @param path the path to the image
     * @throws IOException if file-access is restricted
     */
    void storeImage(BufferedImage image, String imageName, String path) throws IOException;

    /**
     * returns the global ID of an image
     * @param imageName the name to query the id for
     * @return the global ID of the image
     */
    long getGlobalId(String imageName);

    /**
     * lists all known images in the database, not necessarily the disk
     * @return a list of all known images
     */
    List<Image> getImages();

    /**
     * returns all images that are marked as standalone (not in a subdirectory)
     * @return a list of all standalone images
     */
    List<Image> getStandaloneImages();
}
