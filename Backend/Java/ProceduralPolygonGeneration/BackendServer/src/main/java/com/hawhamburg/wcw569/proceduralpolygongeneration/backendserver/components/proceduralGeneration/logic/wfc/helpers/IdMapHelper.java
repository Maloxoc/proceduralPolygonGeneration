package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers;

import org.jspecify.annotations.NonNull;

import java.io.*;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Modeled after BitmapHelper class ported from <a href="https://github.com/mxgmn/WaveFunctionCollapse/blob/master/Helper.cs">Helper.cs</a>
 * Utility class for loading and saving IdMaps
 */
//TODO: merge with BitmapHelper to superclass/ Interface
public class IdMapHelper extends DataMapHelper{
    static {
        setFiletype(".txt");
    }

    /**
     * Saves ID data as an int-grid to a file
     * @param data 2D array of possibly multiple IDs.
     * @param width Width of the image.
     * @param height height of the image.
     * @param filename Path to save the file.
     * @throws IllegalArgumentException If the dimensions do not match the data size.
     * @throws IOException If saving the map fails
     */
    public static void saveIdMap(long[][][] data, int width, int height, String filename, Path path) throws IOException {
        if (width <= 0 || height <= 0 || data.length != height || data[0].length != width) {
            throw new IllegalArgumentException(String.format("wrong dimensions %dx%d (WxH) vs. %d", width, height,  data.length));
        }

        filename = resolve(filename);
        Path textPath = path.resolve(filename);
        String outString = buildOutputString(data, width, height);
        try (FileOutputStream out = new FileOutputStream(textPath.toFile())) {
            out.write(outString.getBytes());
        }
    }

    /**
     * loads a strict (all values are known) ID Map
     * @param path the path of the maps file
     * @return an ID-Map
     */
    public static List<List<Integer>> loadIdMap(Path path) throws IOException {
        File file = new File(path.toUri());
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
            throw new IOException("Failed to load ID-representations %s".formatted(path), e);
        }
        return ids;
    }

    /**
     * loads a strict (all values are known) ID Map
     * @param name the name of the map file
     * @param path the location to the directory of the map
     * @return an ID-Map
     */
    public static List<List<Integer>> loadIdMap(String name, Path path) throws IOException {
        path = path.resolve(resolve(name));
        return loadIdMap(path);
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
