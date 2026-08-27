package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype.SampleDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.exception.ImageNotAvailableException;

/**
 * API for exposed WFC-related tasks
 */
@SuppressWarnings("unused")     //used despite suppression
public interface WFCFacade {

    /**
     * generates a PNG from a stored sample
     * @param name the sample name
     * @return the generated image as a byte array
     */
    byte[] generateFromSample(String name);

    /**
     * generates a PNG from a custom sample
     * @param sample the sample
     * @return the generated image as a byte array
     * @throws ImageNotAvailableException if the generation fails
     */
    byte[] generateFromSample(SampleDTO sample) throws ImageNotAvailableException;
}
