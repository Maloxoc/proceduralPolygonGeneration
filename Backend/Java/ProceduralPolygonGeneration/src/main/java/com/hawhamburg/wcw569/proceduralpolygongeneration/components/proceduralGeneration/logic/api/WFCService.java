package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Image;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Sample;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultEdge;

public interface WFCService {
    Graph<Long, DefaultEdge> generateFromExample(Graph<Long, DefaultEdge> inputGraph, Graph<Long, DefaultEdge> outputGraph);
    Graph<Long, DefaultEdge> generateFromExample(Graph<Long, DefaultEdge> inputGraph);
    byte[] generationFromSample(Sample sample);
}
