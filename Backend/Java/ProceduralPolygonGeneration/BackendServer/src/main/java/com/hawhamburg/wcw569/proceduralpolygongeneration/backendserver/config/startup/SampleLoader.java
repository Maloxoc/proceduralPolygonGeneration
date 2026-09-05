package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.config.startup;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype.SampleDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.SampleService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers.Helper;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

import java.io.File;
import java.io.IOException;

/**
 * Loads Samples on startup
 */
@Slf4j
@Component
public class SampleLoader extends WFCResourceLoader {

    private final SampleService sampleService;

    @Value("${path.samples}")
    private String samplePath;

    @Value("${path.samples.custom}")
    private String sampleCustom;

    @Value("${verbose.loading.samples}")
    private boolean verboseLoadingSamples;

    public SampleLoader(SampleService sampleService) {
        this.sampleService = sampleService;
    }

    /**
     * Loads Samples from directories specified in application.properties
     * @param args incoming main method arguments
     * @throws IOException if an error occurred while loading a resources
     */
    @Override
    public void run(String @NonNull ... args) throws IOException {
        if (this.verboseLoadingSamples) log.info("loading samples from: {}", this.basePath);
        loadFrom(this.samplePath);
        loadFrom(this.sampleCustom);
    }

    /**
     * Loads all Samples in the specified location
     * @param location the location to scan for Samples
     * @throws IOException if an error occurred while loading a Sample
     */
    protected void loadFrom(String location) throws IOException {
        Resource resource = this.resolver.getResource("classpath:" + location);

        try {
            File xmlFile = resource.getFile();
            Element root = Helper.getRoot(xmlFile);
            for (Element sample : Helper.elements(root, "simpletiled", "overlapping", "simpletiled_id")){
                SampleDTO sampleDTO = new SampleDTO();
                sampleDTO.setName(sample.getAttribute("name"));
                sampleDTO.setSampleName(Helper.get(sample, "sampleName", sampleDTO.getName()));
                sampleDTO.setN(Helper.get(sample, "N", 3));
                sampleDTO.setLimit(Helper.get(sample, "limit", -1));
                sampleDTO.setPeriodic(Helper.get(sample, "periodic", false));
                sampleDTO.setPeriodicInput(Helper.get(sample, "periodicInput", true));
                sampleDTO.setGround(Helper.get(sample, "ground", false));
                sampleDTO.setSize(Helper.get(sample, "size", 48));
                sampleDTO.setHeight(Helper.get(sample, "height", sampleDTO.getSize()));
                sampleDTO.setWidth(Helper.get(sample, "width", sampleDTO.getSize()));
                sampleDTO.setSeed(Helper.get(sample, "seed", -1));
                sampleDTO.setBlackBackground(Helper.get(sample, "blackBackground", false));
                sampleDTO.setSymmetry(Helper.get(sample, "symmetry", 8));
                sampleDTO.setDeletable(Helper.get(sample, "deletable", false));
                sampleDTO.setHeuristic(sample.getAttribute("heuristic"));
                sampleDTO.setModelType(sample.getTagName());

                this.sampleService.addSample(sampleDTO.toSampleEntity());
            }

        } catch (SAXException e) {
            log.error(e.getMessage());
        }
    }
}
