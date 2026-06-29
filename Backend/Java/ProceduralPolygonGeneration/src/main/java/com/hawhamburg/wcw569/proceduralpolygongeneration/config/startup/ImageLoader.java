package com.hawhamburg.wcw569.proceduralpolygongeneration.config.startup;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Image;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.repo.ImageRepository;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ImageLoader implements CommandLineRunner {

    private final ImageRepository imageRepository;

    public ImageLoader(ImageRepository imageRepository) {
        this.imageRepository = imageRepository;
    }

    @Override
    public void run(String @NonNull ... args) throws Exception {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources("classpath:wfc/samples/*.*");
        for (Resource resource : resources) {
            String fileName = resource.getFilename();
            String path = "/wfc/samples/" + fileName;

            Image image = new Image();
            image.setImagePath(path);
            image.setName(fileName);
            imageRepository.save(image);

            log.info("load image: {}", image.getName());
        }

        //TODO: implement generic, not fixed way.
        resources = resolver.getResources("classpath:wfc/tilesets/Summer/*.*");
        for (Resource resource : resources) {
            String fileName = "tilesets/Summer/" + resource.getFilename();
            String path = "/wfc/" + fileName;
            Image image = new Image();
            image.setImagePath(path);
            image.setName(fileName);
            imageRepository.save(image);
            log.info("load image: {}", image.getName());
        }
    }
}
