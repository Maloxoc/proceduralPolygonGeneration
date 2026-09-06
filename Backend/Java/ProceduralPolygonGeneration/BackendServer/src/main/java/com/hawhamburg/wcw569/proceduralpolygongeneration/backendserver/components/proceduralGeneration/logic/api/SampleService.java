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
     * queries a sample with a name
     * @param sampleName the name
     * @return the sample with name sampleName or null, if it does not exist
     */
    SampleEntity getSample(String sampleName);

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

    /**
     * stores a sample in the custom sample file
     * @param sample the sample to store
     */
    void storeSample(SampleEntity sample);

    /**
     * deletes a sample from the DB and the storage
     * @param sampleName the sample to delete
     * @return true if successful, false otherwise
     */
    boolean deleteSample(String sampleName);
}
