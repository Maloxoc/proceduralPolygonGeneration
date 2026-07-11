package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype.SampleDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.exception.ImageNotAvailableException;

import java.util.List;

/**
 * API for exposed WFC-related tasks
 */
@SuppressWarnings("unused")     //used despite suppression
public interface WFCFacade {
    /*List<List<Long>> generateGridFromExample(List<List<Long>> inputGrid, int gridWidth, int gridHeight, boolean wrapX, boolean wrapY);
    Graph<CoordinateVertex<Long>, DefaultEdge> generateFromExample(Graph<CoordinateVertex<Long>, DefaultEdge> inputGraph, Graph<CoordinateVertex<Long>, DefaultEdge> outputGraph);
    Graph<CoordinateVertex<Long>, DefaultEdge> generateFromExample(Graph<CoordinateVertex<Long>, DefaultEdge> inputGraph);*/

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
