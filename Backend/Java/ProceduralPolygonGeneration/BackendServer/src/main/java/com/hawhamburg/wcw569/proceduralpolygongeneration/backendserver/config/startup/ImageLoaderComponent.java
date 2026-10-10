package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.config.startup;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.ImagePreset;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.repo.ImagePresetRepository;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Objects;

/**
 * Loads PNG-images on startup
 */
@Slf4j
@Component
public class ImageLoaderComponent extends WFCResourceLoader {

    private final ImagePresetRepository imagePresetRepository;

    @Value("${load.image.preset}")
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
        String basePattern = "classpath*:" + this.basePath + "/" + location;

        Resource[] resources;
        try {
            resources = this.resolver.getResources(basePattern + "/**/*.png");
        } catch (IOException e) {
            log.error("Error while loading images from: {}", location, e);
            throw new RuntimeException(e);
        }

        for (Resource resource : resources) {
            try {
                ImagePreset imagePreset = getImage(resource);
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
     * @return the loaded image
     * @throws IOException if an error occurs while loading an image
     */
    private @NonNull ImagePreset getImage(Resource resource) throws IOException {
        String name = Objects.requireNonNull(resource.getFilename()).split("\\.")[0];

        ImagePreset imagePreset = new ImagePreset();
        imagePreset.setName(name);
        return imagePreset;
    }
}
