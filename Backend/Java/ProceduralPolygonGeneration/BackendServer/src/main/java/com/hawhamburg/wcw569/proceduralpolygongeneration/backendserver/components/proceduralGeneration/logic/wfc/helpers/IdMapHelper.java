package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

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
//TODO: mit BitmapHelper eine Superklasse/ Interface bilden
@Slf4j
@Component
public class IdMapHelper {

    @Value("${verbose.storing.bitmaps}")
    private boolean verboseStoring;

    @Value("${text.storage}")
    private String textStorage;

    @Value("${text.format.filetype}")
    private String filetype;

    /**
     * Saves ID data as an int-grid to a file
     * @param data 2D array of possibly multiple IDs.
     * @param width Width of the image.
     * @param height height of the image.
     * @param filename Path to save the file.
     * @throws IllegalArgumentException If the dimensions do not match the data size.
     */
    public void saveIdMap(long[][][] data, int width, int height, String filename){
        filename += "." + this.filetype;
        if (this.verboseStoring) log.info("Saving id-map to {}", filename);
        if (width <= 0 || height <= 0 || data.length != height || data[0].length != width) {
            log.error("wrong dimensions {}x{} (WxH) vs. {}", width, height,  data.length);
            throw new IllegalArgumentException();
        }
        Path textPath = Paths.get(this.textStorage, filename);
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
        path += "." + this.filetype;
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
