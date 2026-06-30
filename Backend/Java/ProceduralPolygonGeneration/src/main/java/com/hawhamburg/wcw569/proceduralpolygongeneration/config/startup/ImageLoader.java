package com.hawhamburg.wcw569.proceduralpolygongeneration.config.startup;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Image;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.repo.ImageRepository;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class ImageLoader extends WFCResourceLoader {

    private final ImageRepository imageRepository;
    private final ResourcePatternResolver resolver;

    @Value("${image.base.load}")
    private String[] loadOnStartup;

    public ImageLoader(ImageRepository imageRepository) {
        this.imageRepository = imageRepository;
        this.resolver = new PathMatchingResourcePatternResolver();
    }

    @Override
    public void run(String @NonNull ... args) throws IOException {
        for (String path : loadOnStartup) {
            loadFrom(path);
        }
    }

    protected void loadFrom(String location) throws IOException {
        log.info("loading images from: {}", location);
        String root = basePath + "/" + location;
        String basePattern = "classpath*:" + root;

        Resource[] resources = resolver.getResources(basePattern + "/**/*.png");
        for (Resource resource : resources) {
            String fullPath = resource.getURI().getPath();
            int start = fullPath.indexOf(root) + 1;
            int end = fullPath.lastIndexOf('.');

            String extension = fullPath.substring(end);

            String fileName = fullPath.substring(start + root.length(), end);
            String path = "/" + basePath + "/" + location + "/" + fileName + extension;

            Image image = new Image();
            image.setImagePath(path);
            image.setName(fileName);
            log.info("loading image: {}", image.getName());
            imageRepository.save(image);
        }
    }
}
