package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.config.startup;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.MeshCacheService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.ObjectInputStream;

/**
 * Loads Meshes on startup.
 * WARNING: this component introduces a security risk as it tries to deserialize arbitrary byte-data.
 * this is a security vulnerability and should be addressed
 * TODO: security vulnerability
 */
@Slf4j
@Component
public class MeshLoaderComponent extends WFCResourceLoader {
    private final MeshCacheService meshCacheService;

    @Value("${load.meshes}")
    private String[] meshPaths;

    @Value("${verbose.loading.meshes}")
    private boolean verboseLoadingMeshes;

    public MeshLoaderComponent(MeshCacheService meshCacheService) {
        this.meshCacheService = meshCacheService;
    }

    /**
     * Loads Meshes from directories specified in application.properties
     */
    @Override
    public void afterSingletonsInstantiated() {
        log.info("loading samples");
        for (String samplePath : meshPaths) {
            loadFrom(samplePath);
        }
    }

    /**
     * Loads all Meshes in the specified location
     * @param location the location to scan for Meshes
     */
    protected void loadFrom(String location) {
        if (this.verboseLoadingMeshes) log.info("loading meshes from: {}", location);
        String root = this.basePath + "/" + location;
        String basePattern = "classpath*:" + root;

        Resource[] resources;
        try {
            resources = this.resolver.getResources(basePattern + "/**/*.mesh");
        } catch (IOException e) {
            log.error("Error while loading mesh from: {}", location, e);
            throw new RuntimeException(e);
        }

        for (Resource resource : resources) {
            try {
                String relativePath = getRelativePath(root, resource);
                String descriptor = relativePath.substring(0, relativePath.lastIndexOf('/')).replace('/', '.');

                ObjectInputStream ois = new ObjectInputStream(resource.getInputStream());
                HalfEdgeMesh mesh = (HalfEdgeMesh) ois.readObject();

                this.meshCacheService.saveMesh(mesh, descriptor);
            } catch (IOException e) {
                log.error("Error while loading mesh: {}", resource.getFilename(), e);
            } catch (ClassNotFoundException e) {
                log.error("Error while loading mesh: {}. ", resource.getFilename(), e);
                log.error("THIS ERROR INDICATES A POTENTIAL SECURITY THREAT, IT IS ADVISED TO DELETE THE DIRECTORY {}", location);
                log.error("SHUTTING DOWN TO MINIMISE EXPOSURE");
                System.exit(-1);
            }
        }
    }

    /**
     * Extracts the relative path as a String from a resource
     * @param root the root under which the resource lies
     * @param resource the resource to extract the relative path from
     * @return the relative path from root to the resource
     */
    private String getRelativePath(String root, Resource resource) throws IOException {
        String resourceUrl = resource.getURL().toExternalForm();

        String marker = "/" + root + "/";
        int index = resourceUrl.lastIndexOf(marker);

        if (index < 0) {
            throw new IOException("Could not determine relative path for resource: " + resourceUrl);
        }

        return resourceUrl.substring(index + marker.length());
    }
}
