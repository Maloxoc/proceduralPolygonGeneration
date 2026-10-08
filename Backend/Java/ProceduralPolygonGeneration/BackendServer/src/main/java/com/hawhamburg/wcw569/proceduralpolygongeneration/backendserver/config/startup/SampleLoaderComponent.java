package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.config.startup;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.dataloader.SampleLoader;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.SampleService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Sample;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Loads Samples on startup
 */
@Slf4j
@Component
public class SampleLoaderComponent extends WFCResourceLoader {

    private final SampleService sampleService;

    @Value("${sample.load.preset}")
    private String samplePath;

    @Value("${sample.load.custom}")
    private String sampleCustom;

    @Value("${verbose.loading.samples}")
    private boolean verboseLoadingSamples;

    public SampleLoaderComponent(SampleService sampleService) {
        this.sampleService = sampleService;
    }

    /**
     * Loads Samples from directories specified in application.properties
     */
    @Override
    public void afterSingletonsInstantiated() {
        log.info("loading samples");
        loadFrom(this.samplePath);
        loadFrom(this.sampleCustom);
    }

    /**
     * Loads all Samples in the specified location
     * @param location the location to scan for Samples
     */
    protected void loadFrom(String location) {
        if (this.verboseLoadingSamples) log.info("loading samples from: {}", location);
        Resource resource = this.resolver.getResource("classpath:" + location);

        try {
            Path xmlFile = resource.getFilePath();
            List<Sample> samples = SampleLoader.loadSamples(xmlFile);

            for (Sample sample : samples) {
                SampleEntity sampleEntity = new SampleEntity();
                sampleEntity.copyValues(sample);
                this.sampleService.addSample(sampleEntity);
            }

        } catch (SAXException | IOException e) {
            log.error(e.getMessage());
        }
    }
}
