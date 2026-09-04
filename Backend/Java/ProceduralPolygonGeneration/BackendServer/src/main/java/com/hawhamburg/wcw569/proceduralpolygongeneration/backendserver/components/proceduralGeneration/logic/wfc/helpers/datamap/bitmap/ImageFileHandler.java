package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers.datamap.bitmap;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers.datamap.FileHandler;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Reads and writes bitmap images using {@link ImageIO}.
 */
final class ImageFileHandler implements FileHandler<BufferedImage> {

    @Override
    public BufferedImage load(Path file) throws IOException {
        BufferedImage image = ImageIO.read(file.toFile());

        if (image == null) {
            throw new IOException("File is not a supported image: " + file);
        }

        return image;
    }

    @Override
    public void save(BufferedImage image, Path file) throws IOException {
        if (!ImageIO.write(image, "png", file.toFile())) {
            throw new IOException("No PNG writer available.");
        }
    }
}
