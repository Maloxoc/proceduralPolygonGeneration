package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.WFCService;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultEdge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WFCServiceImpl implements WFCService {
    private static final Logger log = LoggerFactory.getLogger(WFCServiceImpl.class);

    @Override
    public Graph<Long, DefaultEdge> generateFromExample(Graph<Long, DefaultEdge> inputGraph, Graph<Long, DefaultEdge> outputGraph) {
        log.error("Method generateFromExample(input, output) not implemented yet");
        return null;
    }

    @Override
    public Graph<Long, DefaultEdge> generateFromExample(Graph<Long, DefaultEdge> inputGraph) {
        return null;
    }
}
