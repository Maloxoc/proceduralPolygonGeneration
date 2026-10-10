package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api;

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
     * @return the zip output directory
     */
    Path getZIPOutDirectory();

    /**
     * resolves a relative internal (resource) path to the equivalent path of unpacked files
     * @param path the path to resolve
     * @return the path to the unpacked resource
     */
    Path resolveUnpackedPath(Path path);


}
