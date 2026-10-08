package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.api;


import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype.SampleDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype.SelectableDTO;

import java.util.List;

/**
 * API for exposed sample-related tasks
 */
public interface SampleFacade {
    /**
     * queries all available samples
     * @return a list of all available samples
     */
    List<SampleDTO> getSamples();

    /**
     * queries all image presets
     * @return a list of image presets
     */
    List<SelectableDTO> getImagePresets();
}
