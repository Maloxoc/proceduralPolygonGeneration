package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype.CoordinateVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype.SampleDTO;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultEdge;

import java.util.List;

public interface WFCFacade {
    List<List<Long>> generateGridFromExample(List<List<Long>> inputGrid, int gridWidth, int gridHeight, boolean wrapX, boolean wrapY);
    Graph<CoordinateVertex<Long>, DefaultEdge> generateFromExample(Graph<CoordinateVertex<Long>, DefaultEdge> inputGraph, Graph<CoordinateVertex<Long>, DefaultEdge> outputGraph);
    Graph<CoordinateVertex<Long>, DefaultEdge> generateFromExample(Graph<CoordinateVertex<Long>, DefaultEdge> inputGraph);
    byte[] generateFromSample(String name);
    byte[] generateFromSample(SampleDTO sample);
}
