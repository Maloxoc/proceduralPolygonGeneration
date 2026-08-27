// Copyright (C) 2016 Maxim Gumin, The MIT License (MIT)

package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.ImageStoreService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.io.*;

/**
 * BitmapHelper class ported from <a href="https://github.com/mxgmn/WaveFunctionCollapse/blob/master/Helper.cs">Helper.cs</a>
 * Utility class for loading and saving bitmaps
 */
//TODO: mit IdMapHelper eine Superklasse/ Interface bilden
@Slf4j
@Component
public class BitmapHelper {
    private final ImageStoreService imageStoreService;

    @Value("${verbose.loading.bitmaps}")
    private boolean verboseLoading;

    @Value("${verbose.storing.bitmaps}")
    private boolean verboseStoring;

    @Value("${image.format.filetype}")
    private String filetype;

    @Autowired
    public BitmapHelper(ImageStoreService imageStoreService) {
        this.imageStoreService = imageStoreService;
    }

    /**
     * Loads a bitmap image from a file. Changed signature
     *
     * @param filename Path to the image file.
     * @return Array of pixel data
     * @throws IOException If the file cannot be read or is not a valid image.
     */
    public int[][] loadBitmap(String filename) throws IOException {
        if (this.verboseLoading) log.info("Loading bitmap from file {}", filename);
        BufferedImage image = this.imageStoreService.loadImage(filename);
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
     * @throws IOException If the file cannot be written.
     * @throws IllegalArgumentException If the dimensions do not match the data size.
     */
    public void saveBitmap(int[][] data, int width, int height, String filename, String path) throws IOException {
        filename += "." + this.filetype;
        if (this.verboseStoring) log.info("Saving bitmap to {}", filename);
        if (width <= 0 || height <= 0 || data.length != height || data[0].length != width) {
            log.error("wrong image dimensions {}x{} (WxH) vs. {}x{} (data-dimensions)", width, height,  data.length, data[0].length);
            throw new IllegalArgumentException();
        }

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setRGB(x, y, data[y][x]);
            }
        }

        this.imageStoreService.storeImage(image, filename, path);
    }
}
