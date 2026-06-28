package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.exception;

public class ImageNotAvailableException extends RuntimeException {
    public ImageNotAvailableException(String name) {
        super("Image " + name + " not available");
    }
}
