package com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.bitmap;


import com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.DataMapIO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethod;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Loads and saves maps represented as PNG bitmap images.
 *
 * <p>Each map cell contains an ARGB pixel value as returned by
 * {@link BufferedImage#getRGB(int, int)}.</p>
 */
public final class BitmapMapIO {
    private static final String EXTENSION = ".png";
    private static final ImageFileHandler FILE_HANDLER = new ImageFileHandler();

    private BitmapMapIO() {
        // Utility class.
    }

    /**
     * Loads a PNG bitmap into a two-dimensional ARGB pixel array.
     *
     * <p>The first dimension represents the y-coordinate (row), and the
     * second dimension represents the x-coordinate (column).</p>
     *
     * @param directory directory containing the bitmap
     * @param name bitmap file name, with or without the {@code .png} extension
     * @return a {@code [height][width]} array of ARGB pixel values
     * @throws IOException if the image cannot be read
     */
    @PublicMethod       //is not used in the backend project, but should remain @PublicMethod
    public static int[][] load(Path directory, String name) throws IOException {
         Path file = DataMapIO.resolve(directory, name, EXTENSION);
         BufferedImage image = FILE_HANDLER.load(file);
         int width = image.getWidth();
         int height = image.getHeight();
         int[][] result = new int[height][width];
         for (int y = 0; y < height; y++) {
             for (int x = 0; x < width; x++) {
                 result[y][x] = image.getRGB(x, y);
             }
         }
         return result;
    }

    /**
     * Saves a two-dimensional ARGB pixel array as a PNG bitmap.
     *
     * @param data pixel data in {@code [height][width]} order
     * @param directory directory in which to create the bitmap
     * @param name bitmap file name, with or without the {@code .png} extension
     * @throws IOException if the image cannot be written
     * @throws IllegalArgumentException if the data array is null, empty,
     */
    @PublicMethod       //is not used in the backend project, but should remain @PublicMethod
    public static void save(int[][] data, Path directory, String name) throws IOException {
        int height = data.length;
        int width = data[0].length;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setRGB(x, y, data[y][x]);
            }
        }
        Path file = DataMapIO.resolve(directory, name, EXTENSION);
        FILE_HANDLER.save(image, file);
    }
}
