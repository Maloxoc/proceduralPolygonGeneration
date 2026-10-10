package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.config.startup;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.dataloader.SampleLoader;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api.PathService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.SampleService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.config.helper.Relativizer;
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
    private final PathService pathService;

    @Value("${load.sample.preset}")
    private String[] samplePaths;

    @Value("${verbose.loading.samples}")
    private boolean verboseLoadingSamples;

    public SampleLoaderComponent(SampleService sampleService, PathService pathService) {
        this.sampleService = sampleService;
        this.pathService = pathService;
    }

    /**
     * Loads Samples from directories specified in application.properties
     */
    @Override
    public void afterSingletonsInstantiated() {
        log.info("loading samples");
        for (String samplePath : samplePaths) {
            loadFrom(samplePath);
        }
    }

    /**
     * Loads all Samples in the specified location
     * @param location the location to scan for Samples
     */
    protected void loadFrom(String location) {
        if (this.verboseLoadingSamples) log.info("loading samples from: {}", location);
        Resource resource = this.resolver.getResource("classpath:" + this.basePath + "/" + location);

        try {
            Path xmlFile = this.pathService.resolveUnpackedPath(Relativizer.relativePath(resource, this.basePath));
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
