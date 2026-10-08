package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;

import java.util.List;

/**
 * API for Sample-related tasks
 */
public interface SampleService {

    /**
     * queries all known samples
     * @return a list of all samples
     */
    List<SampleEntity> getSamples();

    /**
     * checks if a sample exists
     * @param sampleName the name of the sample
     * @return true if exists, false otherwise
     */
    boolean existsSample(String sampleName);

    /**
     * adds a sample to known samples
     * @param sample the sample to add
     */
    void addSample(SampleEntity sample);
}
