package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.api;


import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype.ImagePresetDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype.SampleDTO;

import java.util.List;

@SuppressWarnings("unused")
public interface SampleFacade {
    List<SampleDTO> getSamples();
    boolean storeSample(SampleDTO sample);
    boolean deleteSample(String sampleName);

    List<ImagePresetDTO> getImagePresets();
}
