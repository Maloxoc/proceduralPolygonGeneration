package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.config.helper;

import org.jspecify.annotations.NonNull;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Utility class exposing functionality to relativize resource paths
 */
public class Relativizer {

    /**
     * Calculates the relative path of a given {@link Resource} instance
     * @param resource the resource to retrieve the relative path from
     * @param root the root used in the pattern to scan for the resource
     * @return the relative path to the resource
     */
    public static Path relativePath(@NonNull Resource resource, @NonNull String root) throws IOException {
        if (resource instanceof ClassPathResource classPathResource) return Path.of(classPathResource.getPath());

        return Path.of(getRelativePathString(resource, root));
    }

    /**
     * Extracts the relative path as a String from a resource
     * @param resource the resource to extract the relative path from
     * @param root the root under which the resource lies
     * @return the relative path from root to the resource
     */
    private static String getRelativePathString(@NonNull Resource resource, @NonNull String root) throws IOException {
        String resourceUrl = resource.getURL().toExternalForm();

        String marker = "/" + root + "/";
        int index = resourceUrl.lastIndexOf(marker);

        if (index < 0) {
            throw new IOException("Could not determine relative path for resource: " + resourceUrl);
        }

        return resourceUrl.substring(index + marker.length());
    }
}
