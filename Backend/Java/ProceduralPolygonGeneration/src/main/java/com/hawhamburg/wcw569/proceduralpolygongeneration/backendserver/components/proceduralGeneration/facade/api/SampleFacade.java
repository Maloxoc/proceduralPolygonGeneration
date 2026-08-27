package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.api;


import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype.ImagePresetDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype.SampleDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.exception.SampleWithNameAlreadyExistsException;

import java.util.List;

/**
 * API for exposed sample-related tasks
 */
@SuppressWarnings("unused")                     //used despite suppression
public interface SampleFacade {
    /**
     * queries all available samples
     * @return a list of all available samples
     */
    List<SampleDTO> getSamples();

    /**
     * tries to store a sample
     * @param sample the sample to store
     * @return true, if sample could be stored, false otherwise
     * @throws SampleWithNameAlreadyExistsException if a sample with the same name already exists
     */
    boolean storeSample(SampleDTO sample)throws SampleWithNameAlreadyExistsException;

    /**
     * tries to delete a sample
     * @param sampleName the sample to delete
     * @return true if successful, false otherwise
     */
    boolean deleteSample(String sampleName);

    /**
     * queries all image presets
     * @return a list of image presets
     */
    List<ImagePresetDTO> getImagePresets();
}
