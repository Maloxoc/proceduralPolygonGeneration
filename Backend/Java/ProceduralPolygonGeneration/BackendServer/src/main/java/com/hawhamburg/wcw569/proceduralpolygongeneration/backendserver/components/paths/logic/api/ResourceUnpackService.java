package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api;

import java.nio.file.Path;

/**
 * API for unpacking resources
 */
public interface ResourceUnpackService {
    /**
     * Unpacks a specified subdirectory of the resource directory
     * @param basePath the subdirectory to unpack
     * @param unpackedPath the path to unpack in
     */
    void unpack(Path basePath, Path unpackedPath);
}
