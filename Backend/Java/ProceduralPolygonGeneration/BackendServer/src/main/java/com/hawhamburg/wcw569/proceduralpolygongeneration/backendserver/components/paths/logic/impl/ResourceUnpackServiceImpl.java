package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api.ResourceUnpackService;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.util.UriUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Set;

@Slf4j
@Service
public class ResourceUnpackServiceImpl implements ResourceUnpackService {
    private final Set<Path> paths = new HashSet<>();

    @Override
    public void unpack(Path basePath, Path unpackedPath) {
        File directory = unpackedPath.toFile();
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IllegalStateException("Directory " + unpackedPath + " does not exist and cannot be created.");
        }

        if (!directory.isDirectory()) throw new IllegalStateException("Directory " + unpackedPath + " is not a directory.");

        this.paths.add(unpackedPath);
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

        try {
            Resource[] resources = resolver.getResources("classpath*:" + basePath + "/**/*");
            for (Resource resource : resources) {
                if (!resource.isReadable()) {
                    continue;
                }

                String relativePath = relativePathOf(resource, basePath);
                Path targetPath = unpackedPath.resolve(relativePath);
                Files.createDirectories(targetPath.getParent());

                try (InputStream is = resource.getInputStream()) {
                    Files.copy(is, targetPath, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to unpack resources from " + basePath + ".", e);
        }
    }

    /**
     * Reconstructs the relative path of a resource
     * @param resource the resource to consider
     * @param root the root of the resource path
     * @return the relative path to the root
     * @throws IOException if an error occurs while converting the URI
     */
    private String relativePathOf(Resource resource, Path root) throws IOException {
        String uri = resource.getURI().toString();
        String marker = "/" + decodeURI(root.toString()) + "/";
        int idx = uri.lastIndexOf(marker);
        if (idx == -1) throw new IllegalStateException("Resource " + resource + " has no marker " + marker);

        String encoded = uri.substring(idx + marker.length());
        String decoded = decodeURI(encoded);

        return root.resolve(decoded).toString();
    }

    /**
     * Decodes a URI-String using the UTF8 Charset
     * @param uri the uri to decode
     * @return the decoded URI as String
     */
    private String decodeURI(String uri) {
        return UriUtils.decode(uri, StandardCharsets.UTF_8);
    }

    /**
     * Clears the previously unpacked files
     */
    @PreDestroy
    private void cleanup() throws IOException {
        for (Path path : this.paths) {
            FileSystemUtils.deleteRecursively(path);
        }
    }
}
