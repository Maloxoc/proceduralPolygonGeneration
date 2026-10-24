package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.concrete;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.DataLogger;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.writer.CSVRowWriter;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Logs data in a CSV file. Appends ".csv" to the path if it is missing, creates missing
 * directories and writes the header only into new or empty files.
 */
public class CSVDataLogger<T> extends DataLogger<T> {

    public CSVDataLogger(Path path, Class<T> type) throws IOException {
        this(path, type, CSVRowWriter.DEFAULT_SEPARATOR);
    }

    private CSVDataLogger(Path path, Class<T> type, char separator) throws IOException {
        super(type, CSVRowWriter.open(withCSVExtension(path), separator));
    }

    /**
     * Checks if the path ends with ".csv". If not, appends it to the path
     * @param path the path to check
     * @return a path ending with ".csv"
     */
    private static Path withCSVExtension(Path path) {
        String name = path.getFileName().toString();
        return name.toLowerCase(Locale.ROOT).endsWith(".csv") ? path : path.resolveSibling(name + ".csv");
    }
}