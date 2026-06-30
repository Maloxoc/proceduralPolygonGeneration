package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype.SampleDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Sample;

import java.util.List;

public interface SampleService {
    List<Sample> getSamples();
    Sample getSample(String sampleName);
    boolean existsSample(String sampleName);
    void storeSample(SampleDTO sample);
}
