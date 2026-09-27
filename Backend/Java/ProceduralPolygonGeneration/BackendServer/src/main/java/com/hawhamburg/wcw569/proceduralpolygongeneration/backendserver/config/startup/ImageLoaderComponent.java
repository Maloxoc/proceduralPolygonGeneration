package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.config.startup;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.Image;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.repo.ImageRepository;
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

    private final ImageRepository imageRepository;

    @Value("${image.base.load}")
    private String[] loadOnStartup;

    @Value("${verbose.loading.images}")
    private boolean verboseLoadingImages;

    public ImageLoaderComponent(ImageRepository imageRepository) {
        this.imageRepository = imageRepository;
    }

    /**
     * Loads images from directories specified in application.properties
     * @param args incoming main method arguments
     * @throws IOException if an error occurred while loading an image
     */
    @Override
    public void run(String @NonNull ... args) throws IOException {
        if (this.verboseLoadingImages) log.info("Loading images");
        for (String path : this.loadOnStartup) {
            loadFrom(path);
        }
    }

    /**
     * Loads all images in the specified location and recursive subdirectories
     * @param location the location to scan for images
     * @throws IOException if an error occurred while loading an image
     */
    protected void loadFrom(String location) throws IOException {
        if (this.verboseLoadingImages) log.info("loading images from: {}", location);
        String root = this.basePath + "/" + location;
        String basePattern = "classpath*:" + root;

        Resource[] resources = this.resolver.getResources(basePattern + "/**/*.png");
        for (Resource resource : resources) {
            String fullPath = resource.getURI().getPath();
            int start = fullPath.indexOf(root) + 1;
            int end = fullPath.lastIndexOf('.');

            String extension = fullPath.substring(end);

            String fileName = fullPath.substring(start + root.length(), end);
            String path = "/" + this.basePath + "/" + location + "/" + fileName + extension;

            Image image = new Image();
            image.setImagePath(path);
            image.setName(fileName);
            if (this.verboseLoadingImages) log.info("loading image: {}", image.getName());
            this.imageRepository.save(image);
        }
    }
}
