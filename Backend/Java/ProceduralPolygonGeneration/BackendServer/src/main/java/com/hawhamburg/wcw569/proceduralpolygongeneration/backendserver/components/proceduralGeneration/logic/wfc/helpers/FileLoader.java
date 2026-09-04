package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers;


import java.io.IOException;
import java.nio.file.Path;

/**
 * Handles IO with files for custom serialization implementations
 * @param <T> the Class used during (de-) serialization
 */
public interface FileLoader <T> {

    /**
     * deserializes data from a given file.
     * @param file the file to deserialize.
     * @return a deserialized instance of T
     * @throws IOException if an error occurs while reading the file
     */
    T loadFile(Path file) throws IOException;

    /**
     * serializes
     * @param data the object to serialize
     * @param path the path to the file
     * @throws IOException if an error occurs while saving the file
     */
    void storeFile(T data, Path path) throws IOException;
}
