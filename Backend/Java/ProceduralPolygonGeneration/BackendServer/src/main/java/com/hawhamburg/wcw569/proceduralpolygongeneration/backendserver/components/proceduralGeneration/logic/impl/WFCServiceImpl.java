package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.exception.ImageNotAvailableException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.WFCService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.EntryPoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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

    @Value("${image.storage}")
    private String imageStorage;

    private static final String IMAGE_FORMAT = "png";

    @Autowired
    public WFCServiceImpl(EntryPoint entryPoint) {
        this.entryPoint = entryPoint;
    }

    @Override
    public byte[] generationFromSample(SampleEntity sample) throws ImageNotAvailableException {
        try {
            String storedIn = this.entryPoint.run(sample) + "." + IMAGE_FORMAT;

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BufferedImage img = ImageIO.read(new File(this.imageStorage + "/" + storedIn));
            ImageIO.write(img, IMAGE_FORMAT, outputStream);

            return outputStream.toByteArray();

        } catch (IOException e) {
            throw new ImageNotAvailableException("<new Image>");
        }
    }
}
