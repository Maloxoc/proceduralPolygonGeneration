package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype.ImagePresetDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Sample;

import java.util.List;

public interface SampleService {
    List<Sample> getSamples();
    Sample getSample(String sampleName);
    boolean existsSample(String sampleName);
    void addSample(Sample sample);
    void storeSample(Sample sample);
    boolean deleteSample(String sampleName);
}
