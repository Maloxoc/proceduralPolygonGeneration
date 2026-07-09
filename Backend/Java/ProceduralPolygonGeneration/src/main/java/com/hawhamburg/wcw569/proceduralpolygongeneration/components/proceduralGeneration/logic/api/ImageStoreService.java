package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Image;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;

public interface ImageStoreService {
    BufferedImage loadImage(String imageName) throws IOException;
    void storeImage(BufferedImage image, String imageName, String path) throws IOException;
    long getGlobalId(String imageName);
    List<Image> getImages();
    List<Image> getStandaloneImages();
    BufferedImage getImageFromIDArray(long[][] ids) throws IOException;
    long[][] resolveIDs(long[][] ids);
}
