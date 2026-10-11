package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api.PathService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.exception.ImageNotAvailableException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.WFCService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.EntryPoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

/**
 * Implementation of WFCService
 */
@Service
@Slf4j
public class WFCServiceImpl implements WFCService {
    private final EntryPoint entryPoint;
    private final PathService pathService;

    private static final String IMAGE_FORMAT = "png";

    @Autowired
    public WFCServiceImpl(EntryPoint entryPoint, PathService pathService) {
        this.entryPoint = entryPoint;
        this.pathService = pathService;
    }

    @Override
    public byte[] generationFromSample(SampleEntity sample) throws ImageNotAvailableException {
        try {
            if (!this.pathService.safeImagePath(sample.getSampleName())) throw new ImageNotAvailableException("Image containing illegal references");
            String storedIn = this.entryPoint.run(sample) + "." + IMAGE_FORMAT;

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            File imageFile = this.pathService.getImageOutDirectory().resolve(storedIn).toFile();
            BufferedImage img = ImageIO.read(imageFile);
            ImageIO.write(img, IMAGE_FORMAT, outputStream);

            return outputStream.toByteArray();

        } catch (IOException e) {
            throw new ImageNotAvailableException("<new Image>");
        }
    }
}
