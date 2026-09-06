package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.exception.ImageNotAvailableException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;

/**
 * API for exposed WFC-related tasks
 */
public interface WFCService {

    /**
     * generates a png image based on a sample
     * @param sample the sample
     * @return the png as a byte array
     * @throws ImageNotAvailableException if the generation failed
     */
    byte[] generationFromSample(SampleEntity sample) throws ImageNotAvailableException;
}
