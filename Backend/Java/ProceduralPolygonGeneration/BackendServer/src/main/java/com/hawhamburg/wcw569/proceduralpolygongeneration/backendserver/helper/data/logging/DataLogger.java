package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class used to log {@link Loggable} data into different data formats
 * @param <T> The data to log
 *           TODO: remove T instance from constructor
 */
public abstract class DataLogger<T extends Loggable> implements AutoCloseable{
    protected final BufferedWriter writer;
    private final Map<String, List<String>> values;
    private final int writeThreshold;
    private int size = 0;

    public DataLogger(Path path, Class<T> template) throws IOException {
        this(path, template, 100);
    }

    private DataLogger(Path path, Class<T> template, int writeThreshold) throws IOException {
        this.values = new LinkedHashMap<>();
        this.writeThreshold = writeThreshold;

        Path parent = path.getParent();
        if (!parent.toFile().exists() && !parent.toFile().mkdirs()) throw new IOException("Couldn't create directory");
        this.writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        this.init(template);
    }

    /**
     * Initializes the Logger
     */
    private void init(Class<T> template) throws IOException {
        for (String header : Loggable.getDataHeaders(template)){
            this.values.put(header, new ArrayList<>());
        }

        this.prepareFile();
    }

    /**
     * Prepares the file, e.g. by adding initial values
     */
    protected abstract void prepareFile() throws IOException;

    /**
     * Adds a new entry to the logger. If at least {@link #writeThreshold} elements have accumulated,
     * the logger will be {@link #flush}ed
     * @param loggable the new entry
     */
    public void log(T loggable) throws IOException {
        Map<String, String> data = loggable.getData();
        for (String key : data.keySet()){
            this.values.get(key).add(data.get(key));
        }

        size++;
        if (this.size > this.writeThreshold){
            flush();
        }
    }

    /**
     * Writes all accumulated data to the designated output file
     */
    private void flush() throws IOException {

        int i = 0;
        while (i++ < this.size){
            for (String key : this.values.keySet()) {
                String value = this.values.get(key).get(i - 1);
                this.writeEntry(key, value);
            }

            this.endLine();
        }

        for (List<String> value : this.values.values()){
            value.clear();
        }
        this.size = 0;
    }

    /**
     * Adds the key-value-pair to the file
     * @param key the key
     * @param value the value
     */
    protected abstract void writeEntry(String key, String value) throws IOException;

    /**
     * Ends the current line
     */
    protected abstract void endLine() throws IOException;

    @Override
    public void close() throws IOException {
        flush();
        finish();
        this.writer.close();
    }

    /**
     * finishes the file
     */
    protected abstract void finish() throws IOException;

    /**
     * @return a list of all attribute's names handled by this logger
     */
    protected List<String> getHeaders(){
        return new ArrayList<>(this.values.keySet());
    }
}
