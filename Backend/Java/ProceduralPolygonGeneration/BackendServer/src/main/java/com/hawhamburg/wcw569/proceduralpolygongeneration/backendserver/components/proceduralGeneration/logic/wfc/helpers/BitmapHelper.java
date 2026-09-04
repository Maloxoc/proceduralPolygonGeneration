// Copyright (C) 2016 Maxim Gumin, The MIT License (MIT)

package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

/**
 * BitmapHelper class ported from <a href="https://github.com/mxgmn/WaveFunctionCollapse/blob/master/Helper.cs">Helper.cs</a>
 * Utility class for loading and saving bitmaps
 */
//TODO: mit IdMapHelper eine Superklasse/ Interface bilden
//TODO: simplifizieren
public class BitmapHelper extends DataMapHelper {
    private static final FileLoader<BufferedImage> fileLoader = new ImageLoader();
    static {
        setFiletype(".png");
    }

    /**
     * Loads a bitmap image from a file. Changed signature
     *
     * @param filename name of the image file.
     * @param path the path to the image
     * @return Array of pixel data
     * @throws IOException If the file cannot be read or is not a valid image.
     */
    public static int[][] loadBitmap(String filename, Path path) throws IOException {
        Path file = path.resolve(resolve(filename));
        BufferedImage image = fileLoader.loadFile(file);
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
     * Saves pixel data as a bitmap image to a file
     * @param data 2D array of pixel data.
     * @param width Width of the image.
     * @param height height of the image.
     * @param filename Path to save the image file.
     * @param path the path of the image.
     * @throws IOException If the file cannot be written.
     * @throws IllegalArgumentException If the dimensions do not match the data size.
     */
    public static void saveBitmap(int[][] data, int width, int height, String filename, Path path) throws IOException {
        Path file = path.resolve(resolve(filename));
        if (width <= 0 || height <= 0 || data.length != height || data[0].length != width) {
            throw new IllegalArgumentException(String.format("wrong image dimensions %dx%d (WxH) vs. %dx%d", width, height,  data.length, data[0].length));
        }

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setRGB(x, y, data[y][x]);
            }
        }

        BitmapHelper.fileLoader.storeFile(image, file);
    }
}
