package com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.idmap;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.DataMapIO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethod;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads and saves maps whose cells contain one or more numeric IDs.
 *
 * <p>The text format uses commas to separate cells and {@code |} to
 * separate multiple IDs within a cell. For example:</p>
 *
 * <pre>
 * 1,2,3
 * 4|5,6,7
 * 8,9|10|11,12
 * </pre>
 */
@PublicClass
public final class IdMapIO {
    private static final String EXTENSION = ".txt";
    private static final IdFileHandler FILE_HANDLER = new IdFileHandler();

    private IdMapIO() {
        // Utility class.
    }

    /**
     * Loads an ID map from a text file.
     * Currently only supports returning strict maps (all values are known).
     * If more than one id is possible, the first will be chosen
     *
     * @return the loaded map
     * @throws IOException if the file cannot be read or contains invalid data
     */
    @PublicMethod
    public static List<List<Long>> load(Path filePath) throws IOException {
        if (!filePath.toString().endsWith(EXTENSION)) filePath =Path.of(filePath + EXTENSION);
        List<List<List<Long>>> loaded = FILE_HANDLER.load(filePath);
        return shaveOff(loaded);
    }

    /**
     * See {@link IdMapIO#load(Path)}
     */
    @PublicMethod
    public static List<List<Long>> load(Path directory, String name) throws IOException {
        Path file = DataMapIO.resolve(directory, name, EXTENSION);
        return load(file);
    }

    /**
     * Saves an ID map as a text file.
     *
     * @param data map data
     * @param directory directory in which to create the map
     * @param name map file name, with or without the {@code .txt} extension
     * @throws IOException if the file cannot be written
     */
    @PublicMethod       //is not used in the backend project, but should remain @PublicMethod
    public static void save(
            long[][][] data,
            Path directory,
            String name) throws IOException {

        Path file = DataMapIO.resolve(directory, name, EXTENSION);
        FILE_HANDLER.save(convert(data), file);
    }

    /**
     * Converts a 3d array to a 2d list of arrays
     * @param data the array to convert
     * @return a compatible 3d map
     */
    private static List<List<List<Long>>> convert(long[][][] data) {
        List<List<List<Long>>> list = new ArrayList<>();

        for (long[][] row : data) {
            List<List<Long>> rowList = new ArrayList<>();
            list.add(rowList);
            for (long[] col : row) {
                List<Long> colList = new ArrayList<>();
                rowList.add(colList);
                for (long v : col) {
                    colList.add(v);
                }
            }
        }

        return list;
    }

    /**
     * shaves off all unknown cells by selecting their first id
     * @param data the data to shave off
     * @return a converted list
     */
    private static List<List<Long>> shaveOff(List<List<List<Long>>> data) {
        List<List<Long>> list = new ArrayList<>();
        for (List<List<Long>> row : data) {
            List<Long> rowList = new ArrayList<>();
            list.add(rowList);
            for (List<Long> longs : row) {
                rowList.add(longs.getFirst());
            }
        }

        return list;
    }
}
