package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.concrete;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.DataLogger;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.Loggable;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Logs data in a CSV file
 */
public class CSVDataLogger<T extends Loggable> extends DataLogger<T> {
    private static final char DEFAULT_SEPARATOR = ';';
    private boolean firstInLine = true;

    public CSVDataLogger(Path path, Class<T> template) throws IOException {
        super(getCSVPath(path), template);
    }

    /**
     * Checks if the path ends with ".csv". If not, appends it to the path
     * @param path the path to check
     * @return a path ending with ".csv"
     */
    private static Path getCSVPath(Path path) {
        if (!path.getFileName().toString().toLowerCase().endsWith(".csv")) path = Paths.get(path + ".csv");
        return path;
    }

    @Override
    protected void prepareFile() throws IOException {
        this.firstInLine = true;
        for(String header : this.getHeaders()) {
            this.addString(header);
        }

        this.endLine();
    }

    /**
     * Writes a single value into the file
     * @param string the value to write
     * @throws IOException if an error occurs while writing
     */
    private void addString(String string) throws IOException {
        if (firstInLine) firstInLine = false;
        else this.writer.write(DEFAULT_SEPARATOR);
        this.writer.write(string);
    }

    @Override
    protected void writeEntry(String key, String value) throws IOException {
        this.addString(value);
    }

    @Override
    protected void endLine() throws IOException {
        this.writer.newLine();
        this.firstInLine = true;
    }

    @Override
    protected void finish() throws IOException {
        endLine();
    }
}
