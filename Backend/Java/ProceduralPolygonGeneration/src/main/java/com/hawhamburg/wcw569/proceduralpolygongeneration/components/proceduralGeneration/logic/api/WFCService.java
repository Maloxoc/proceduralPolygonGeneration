package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.exception.ImageNotAvailableException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Sample;

/**
 * API for exposed WFC-related tasks
 */
public interface WFCService {
    /*Graph<Long, DefaultEdge> generateFromExample(Graph<Long, DefaultEdge> inputGraph, Graph<Long, DefaultEdge> outputGraph);
    Graph<Long, DefaultEdge> generateFromExample(Graph<Long, DefaultEdge> inputGraph);*/

    /**
     * generates an png image based on a sample
     * @param sample the sample
     * @return the png as a byte array
     * @throws ImageNotAvailableException if the generation failed
     */
    byte[] generationFromSample(Sample sample) throws ImageNotAvailableException;
}
