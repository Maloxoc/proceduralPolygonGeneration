package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Implements means to load images
 */
public class ImageLoader implements FileLoader<BufferedImage>{
    @Override
    public BufferedImage loadFile(Path file) throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void storeFile(BufferedImage data, Path path) throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
