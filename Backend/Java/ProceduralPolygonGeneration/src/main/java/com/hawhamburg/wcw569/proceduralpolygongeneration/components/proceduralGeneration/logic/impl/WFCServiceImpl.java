package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Image;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.WFCService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.EntryPoint;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.Model;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultEdge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

@Service
public class WFCServiceImpl implements WFCService {
    private static final Logger log = LoggerFactory.getLogger(WFCServiceImpl.class);
    private final EntryPoint entryPoint;

    @Value("${image.storage}")
    private String imageStorage;

    @Autowired
    public WFCServiceImpl(EntryPoint entryPoint) {
        this.entryPoint = entryPoint;
    }

    @Override
    public Graph<Long, DefaultEdge> generateFromExample(Graph<Long, DefaultEdge> inputGraph, Graph<Long, DefaultEdge> outputGraph) {
        log.error("Method generateFromExample(input, output) not implemented yet");
        return null;
    }

    @Override
    public Graph<Long, DefaultEdge> generateFromExample(Graph<Long, DefaultEdge> inputGraph) {
        return null;
    }

    @Override
    public byte[] generationFromSample(Sample sample) {
        try {
            String storedIn = entryPoint.run(sample) + ".png";

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BufferedImage img = ImageIO.read(new File(imageStorage + "/" + storedIn));
            ImageIO.write(img, "png", outputStream);

            return outputStream.toByteArray();

        } catch (IOException e) {
            return new byte[0];
        }
    }
}
