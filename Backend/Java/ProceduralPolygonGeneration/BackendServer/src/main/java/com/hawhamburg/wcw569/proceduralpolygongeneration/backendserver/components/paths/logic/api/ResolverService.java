package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api;

import java.nio.file.Path;

/**
 * API for resolving internal and external paths
 */
public interface ResolverService {
    /**
     * @return the path to the sample presets
     */
    Path getSamplePresetPath();

    /**
     * @return the path to the custom sample file
     */
    Path getSampleCustomPath();

    /**
     * @return the path to the sample images
     */
    Path getSampleImagePath();

    /**
     * @return the path to the tilesets
     */
    Path getTilesetPath();

    /**
     * Resolves a path externally
     * @param path the path to resolve
     * @return the resolved path
     */
    Path resolveOut(Path path);
}
