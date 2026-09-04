package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers.datamap;

import java.nio.file.Path;

/**
 * Utility methods shared by map file readers and writers.
 */
public final class DataMapIO {

    private DataMapIO() {
        // Utility class.
    }

    /**
     * Resolves a map name against a directory and ensures that it has
     * the supplied file extension.
     *
     * <p>If {@code name} already ends with the extension, it is not added
     * a second time.</p>
     *
     * @param directory directory containing the map
     * @param name map file name
     * @param extension file extension, including the leading dot. Can be empty
     * @return the resolved file path
     * @throws IllegalArgumentException if {@code name} or {@code extension}
     *         is invalid
     */
    public static Path resolve(
            Path directory,
            String name,
            String extension) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("File name must not be blank.");
        }

        if (extension == null) {
            extension = "";
        }

        String normalizedExtension =
                extension.startsWith(".") || extension.isEmpty()
                        ? extension
                        : "." + extension;


        String fileName = name.endsWith(normalizedExtension)
                ? name
                : name + normalizedExtension;

        return directory.resolve(fileName);
    }
}
