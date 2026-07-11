package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.common.datatype.Datatypes;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.facade.api.IdRegistryFacade;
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
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Implementation of ImageStoreService
 */
@Slf4j
@Service
class ImageStoreServiceImpl implements ImageStoreService {

    @Value("${image.storage}")
    private Path storageDir;

    @Value("${verbose.storing.images}")
    private boolean verboseStoringImages;

    @Value("${verbose.loading.images}")
    private boolean verboseLoadingImages;

    private final ResourceLoader resourceLoader;
    private final ImageRepository imageRepository;
    private final IdRegistryFacade idRegistryFacade;

    @Autowired
    public ImageStoreServiceImpl(ImageRepository imageRepository, ResourceLoader resourceLoader, IdRegistryFacade idRegistryFacade) {
        this.imageRepository = imageRepository;
        this.resourceLoader = resourceLoader;
        this.idRegistryFacade = idRegistryFacade;
    }

    @Override
    public BufferedImage loadImage(String imageName) throws IOException {
        if (verboseLoadingImages) log.info("Loading image from {}", imageName);
        Image img = imageRepository.findByName(imageName);
        if  (img == null) {
            log.warn("Image {} not found", imageName);
            throw new IOException("Image not found");
        }
        Resource resource = resourceLoader.getResource("classpath:" + img.getImagePath());
        return ImageIO.read(resource.getInputStream());
    }

    @Override
    public void storeImage(BufferedImage image, String imageName, String path) throws IOException {
        Path fullPath = storageDir.resolve(imageName);
        if (verboseStoringImages) log.info("Saving image to {}", fullPath);

        Files.createDirectories(fullPath.getParent());
        try (BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(fullPath.toFile()))) {
            ImageIO.write(image, "png", out);
        }
    }

    @Override
    public long getGlobalId(String imageName) {
        Image img = imageRepository.findByName(imageName);
        if (img == null) {
            log.warn("Image {} has no global ID", imageName);
            return -1;
        }
        return idRegistryFacade.registerEntry(img.getId(), Datatypes.IMAGE);
    }

    @Override
    public List<Image> getImages() {
        return imageRepository.findAll();
    }

    @Override
    public List<Image> getStandaloneImages() {
        return imageRepository.findAllByNameNotContaining("/");
    }
}
