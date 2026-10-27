package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api;

import org.jspecify.annotations.NonNull;

import java.nio.file.Path;

/**
 * API for resolving internal and external paths
 */
public interface PathService {

    /**
     * @return the path to the sample images
     */
    Path getSampleImagePath();

    /**
     * @return the path to the tilesets
     */
    Path getTilesetPath();

    /**
     * @return the common output directory
     */
    Path getImageOutDirectory();

    /**
     * @return the common output directory
     */
    Path getDataOutDirectory();

    /**
     * @return the zip output directory
     */
    Path getZIPOutDirectory();

    /**
     * resolves a relative internal (resource) path to the equivalent path of unpacked files
     * @param path the path to resolve
     * @return the path to the unpacked resource
     */
    Path resolveUnpackedPath(Path path);

    /**
     * Checks, if the resulting path of a String could potentially reference any directory outside the image directory.
     * @param toCheck the String representation of a Path
     * @return true, if the given String is safe (the path is not absolute and not leaving the designated location), false otherwise
     */
    boolean safeImagePath(@NonNull String toCheck);

    /**
     * Checks, if the resulting path of a String could potentially reference any directory outside the data directory.
     * @param toCheck the String representation of a Path
     * @return true, if the given String is safe (the path is not absolute and not leaving the designated location), false otherwise
     */
    boolean safeDataPath(@NonNull String toCheck);

    /**
     * Checks, if a given path could potentially reference any directory outside the image directory.
     * @param toCheck the path to check
     * @return true, if the given String is safe (the path is not absolute and not leaving the designated location), false otherwise
     */
    boolean isSafe(@NonNull Path toCheck);


    /**
     * Returns a unique name
     * @return a unique name
     */
    String getUniqueName();
}
