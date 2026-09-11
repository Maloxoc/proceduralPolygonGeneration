package com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads and writes a particular file representation.
 *
 * @param <T> the in-memory representation handled by this handler
 */
public abstract class FileHandler <T>{
    /**
     * Loads data from a file.
     *
     * @param file the file to read
     * @return the deserialized data
     * @throws IOException if the file cannot be read or parsed
     */
    public abstract T load(Path file) throws IOException;

    /**
     * Stores data in a file.
     *
     * @param data the data to serialize
     * @param file the file to write
     * @throws IOException if the file cannot be written
     */
    public void save(T data, Path file) throws IOException{
        Path parent = file.getParent();
        if(parent == null) throw new IOException("specified path has no parent directory");

        if (!Files.exists(parent)) Files.createDirectories(parent);

        save(data, file.toFile());
    }

    /**
     * @see FileHandler#save(Object, Path)
     */
    protected abstract void save(T data, File file) throws IOException;
}
