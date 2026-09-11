package com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.bitmap;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.FileHandler;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Reads and writes bitmap images using {@link ImageIO}.
 */
final class ImageFileHandler extends FileHandler<BufferedImage> {

    @Override
    public BufferedImage load(Path file) throws IOException {
        BufferedImage image = ImageIO.read(file.toFile());

        if (image == null) {
            throw new IOException("File is not a supported image: " + file);
        }

        return image;
    }

    @Override
    public void save(BufferedImage image, File file) throws IOException {
        if (!ImageIO.write(image, "png", file)) {
            throw new IOException("No PNG writer available.");
        }
    }
}
