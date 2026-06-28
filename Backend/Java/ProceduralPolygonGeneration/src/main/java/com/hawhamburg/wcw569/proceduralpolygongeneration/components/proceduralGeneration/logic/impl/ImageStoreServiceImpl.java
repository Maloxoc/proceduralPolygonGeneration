package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Image;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.repo.ImageRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.ImageStoreService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Slf4j
@Service
class ImageStoreServiceImpl implements ImageStoreService {

    @Value("${image.storage}")
    private Path storageDir;
    private final ResourceLoader resourceLoader;
    private final ImageRepository imageRepository;

    @Autowired
    public ImageStoreServiceImpl(ImageRepository imageRepository, ResourceLoader resourceLoader) {
        this.imageRepository = imageRepository;
        this.resourceLoader = resourceLoader;
    }

    @Override
    public BufferedImage loadImage(String imageName) throws IOException {
        log.info("Loading image from {}", imageName);
        Image img = imageRepository.findByName(imageName);
        if  (img == null) {
            log.info("Image {} not found", imageName);
            throw new IOException("Image not found");
        }
        Resource resource = resourceLoader.getResource("classpath:" + img.getImagePath());
        return ImageIO.read(resource.getInputStream());
    }

    @Override
    public void storeImage(BufferedImage image, String imageName, String path) throws IOException {
        Path fullPath = storageDir.resolve(imageName);
        log.info("Saving image to {}", fullPath);

        Files.createDirectories(fullPath.getParent());
        try (BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(fullPath.toFile()))) {
            ImageIO.write(image, "png", out);
        }
    }

    @Override
    public List<Image> getImages() {
        return imageRepository.findAll();
    }

    @Override
    public Image getImage(String imageName) {
        return imageRepository.findByName(imageName);
    }
}
