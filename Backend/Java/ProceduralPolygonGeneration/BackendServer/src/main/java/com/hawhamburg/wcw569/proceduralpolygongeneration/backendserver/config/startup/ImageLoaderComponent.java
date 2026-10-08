package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.config.startup;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.ImagePreset;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.repo.ImagePresetRepository;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Loads PNG-images on startup
 */
@Slf4j
@Component
public class ImageLoaderComponent extends WFCResourceLoader {

    private final ImagePresetRepository imagePresetRepository;

    @Value("${image.preset.load}")
    private String[] loadOnStartup;

    @Value("${verbose.loading.images}")
    private boolean verboseLoadingImages;

    public ImageLoaderComponent(ImagePresetRepository imagePresetRepository) {
        this.imagePresetRepository = imagePresetRepository;
    }

    /**
     * Loads images from directories specified in application.properties
     */
    @Override
    public void afterSingletonsInstantiated() {
        log.info("Loading images");
        for (String path : this.loadOnStartup) {
            loadFrom(path);
        }
    }

    /**
     * Loads all images in the specified location and recursive subdirectories
     * @param location the location to scan for images
     */
    protected void loadFrom(String location) {
        if (this.verboseLoadingImages) log.info("loading images from: {}", location);
        String root = this.basePath + "/" + location;
        String basePattern = "classpath*:" + root;

        Resource[] resources;
        try {
            resources = this.resolver.getResources(basePattern + "/**/*.png");
        } catch (IOException e) {
            log.error("Error while loading images from: {}", location, e);
            throw new RuntimeException(e);
        }

        for (Resource resource : resources) {
            try {
                ImagePreset imagePreset = getImage(resource, root);
                if (this.verboseLoadingImages) log.info("loading image: {}", imagePreset.getName());
                this.imagePresetRepository.save(imagePreset);
            } catch (IOException e) {
                log.error("Error while loading image: {}", resource.getFilename(), e);
            }
        }
    }

    /**
     * Loads a specified image
     * @param resource the concrete resource to load
     * @param root the common root of all resources
     * @return the loaded image
     * @throws IOException if an error occurs while loading an image
     */
    private @NonNull ImagePreset getImage(Resource resource, String root) throws IOException {
        String fullPath = resource.getURI().getPath();
        int start = fullPath.indexOf(root) + 1;
        int end = fullPath.lastIndexOf('.');

        String fileName = fullPath.substring(start + root.length(), end);

        ImagePreset imagePreset = new ImagePreset();
        imagePreset.setName(fileName);
        return imagePreset;
    }
}
