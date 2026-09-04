package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers.datamap;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Reads and writes a particular file representation.
 *
 * @param <T> the in-memory representation handled by this handler
 */
public interface FileHandler <T>{
    /**
     * Loads data from a file.
     *
     * @param file the file to read
     * @return the deserialized data
     * @throws IOException if the file cannot be read or parsed
     */
    T load(Path file) throws IOException;

    /**
     * Stores data in a file.
     *
     * @param data the data to serialize
     * @param file the file to write
     * @throws IOException if the file cannot be written
     */
    void save(T data, Path file) throws IOException;
}
