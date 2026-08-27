package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.exception;

/**
 * Exception indicating an image with a name was not found.
 */
public class ImageNotAvailableException extends RuntimeException {
    public ImageNotAvailableException(String name) {
        super("Image " + name + " not available");
    }
}
