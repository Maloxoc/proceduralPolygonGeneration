// Copyright (C) 2016 Maxim Gumin, The MIT License (MIT)

package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.helpers;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.ImageStoreService;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.util.Tuple;

import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * BitmapHelper class ported from <a href="https://github.com/mxgmn/WaveFunctionCollapse/blob/master/Helper.cs">Helper.cs</a>
 * Utility class for loading and saving bitmaps
 */
@Slf4j
@Component
public class BitmapHelper {
    private final ImageStoreService imageStoreService;

    @Value("${verbose.loading.bitmaps}")
    private boolean verboseLoading;

    @Value("${verbose.storing.bitmaps}")
    private boolean verboseStoring;

    @Value("${text.storage}")
    private String textStorage;

    @Autowired
    public BitmapHelper(ImageStoreService imageStoreService) {
        this.imageStoreService = imageStoreService;
    }

    /**
     * Loads a bitmap image from a file. Changed signature
     *
     * @param filename Path to the image file.
     * @return Array of pixel data and the global ID of the loaded image.
     * @throws IOException If the file cannot be read or is not a valid image.
     */
    public Tuple<int[][], Long> loadBitmap(String filename) throws IOException {
        if (verboseLoading) log.info("Loading bitmap from file {}", filename);
        BufferedImage image = imageStoreService.loadImage(filename);
        int width = image.getWidth();
        int height = image.getHeight();

        int[][] result = new int[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                result[y][x] = image.getRGB(x, y);
            }
        }

        return new Tuple<>(result, imageStoreService.getGlobalId(filename));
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
        if (verboseStoring) log.info("Saving bitmap to {}", filename);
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

        imageStoreService.storeImage(image, filename, path);
    }

    /**
     * Saves ID data as an int-grid to a file
     * @param data 2D array of possibly multiple IDs.
     * @param width Width of the image.
     * @param height height of the image.
     * @param filename Path to save the file.
     * @throws IllegalArgumentException If the dimensions do not match the data size.
     */
    public void saveIdMap(long[][][] data, int width, int height, String filename){
        if (verboseStoring) log.info("Saving id-map to {}", filename);
        if (width <= 0 || height <= 0 || data.length != height || data[0].length != width) {
            log.error("wrong dimensions {}x{} (WxH) vs. {}", width, height,  data.length);
            throw new IllegalArgumentException();
        }
        Path textPath = Paths.get(textStorage, filename);
        String outString = buildOutputString(data, width, height);
        try (FileOutputStream out = new FileOutputStream(textPath.toFile())) {
            out.write(outString.getBytes());
        } catch (IOException e) {
            log.error("Failed to save ID-representations {}. Error: {}", filename, e.getMessage());
        }
    }

    /**
     * loads a strict (all values are known) ID Map
     * @param path the location of the map
     * @return an ID-Map
     */
    public List<List<Integer>> loadIdMap(String path){
        File file = new File(path);
        List<List<Integer>> ids = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                List<Integer> y = new ArrayList<>();
                ids.add(y);
                for (String nr : line.split(",")) {
                    y.add(Integer.parseInt(nr));
                }
            }
        } catch (IOException e) {
            log.error("Failed to load ID-representations {}. Error: {}", path, e.getMessage());
            return null;
        }
        return ids;
    }

    /**
     * Builds a String containing a 2D Array of ints. Coordinates may have multiple values (use Array)
     * @param data the 2D data with Arrays of ints as Values.
     * @param width the width of the Array
     * @param height the height of the Array
     * @return the built String
     */
    private static @NonNull String buildOutputString(long[][][] data, int width, int height) {
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                long[] ids = data[y][x];
                if (ids.length == 1) {
                    sb.append(data[y][x][0]);
                } else {
                    sb.append(Arrays.toString(data[y][x]));
                }
                sb.append(",");
            }
            sb.deleteCharAt(sb.length() - 1);
            sb.append("\n");
        }
        return sb.toString();
    }
}
