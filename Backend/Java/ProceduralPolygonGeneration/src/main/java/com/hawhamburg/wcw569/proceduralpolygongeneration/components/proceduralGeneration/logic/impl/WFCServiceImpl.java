package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.exception.ImageNotAvailableException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.WFCService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.EntryPoint;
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

    @Autowired
    public WFCServiceImpl(EntryPoint entryPoint) {
        this.entryPoint = entryPoint;
    }

    @Override
    public byte[] generationFromSample(Sample sample) throws ImageNotAvailableException {
        try {
            String storedIn = entryPoint.run(sample) + ".png";

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BufferedImage img = ImageIO.read(new File(imageStorage + "/" + storedIn));
            ImageIO.write(img, "png", outputStream);

            return outputStream.toByteArray();

        } catch (IOException e) {
            throw new ImageNotAvailableException("<new Image>");
        }
    }
}
