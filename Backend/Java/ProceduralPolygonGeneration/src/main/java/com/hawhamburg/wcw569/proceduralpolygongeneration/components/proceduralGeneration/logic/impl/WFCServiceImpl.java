package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Image;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.WFCService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.EntryPoint;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.Model;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultEdge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class WFCServiceImpl implements WFCService {
    private static final Logger log = LoggerFactory.getLogger(WFCServiceImpl.class);
    private final EntryPoint entryPoint;

    @Autowired
    public WFCServiceImpl(EntryPoint entryPoint) {
        this.entryPoint = entryPoint;
    }

    @Override
    public Graph<Long, DefaultEdge> generateFromExample(Graph<Long, DefaultEdge> inputGraph, Graph<Long, DefaultEdge> outputGraph) {
        log.error("Method generateFromExample(input, output) not implemented yet");
        return null;
    }

    @Override
    public Graph<Long, DefaultEdge> generateFromExample(Graph<Long, DefaultEdge> inputGraph) {
        return null;
    }


    //TODO: implement generic, not fixed way.
    @Override
    public boolean test(Image image) {
        log.info("Testing Overlapping Model");
        try {
            return entryPoint.run(Model.Available.OVERLAPPING, -1, 100, 100, 100, true, Heuristic.ENTROPY, 3, true, 2, true, image.getName(), -1);
        } catch (IOException e) {
            return false;
        }
    }


    //TODO: implement generic, not fixed way.
    @Override
    public boolean test2() {
        log.info("Testing Simple Model");
        try {
            return entryPoint.run(Model.Available.SIMPLE, -1, 10, 10, 10, false, Heuristic.ENTROPY, 1, false, 2, false, "Summer", -1);
        } catch (IOException e){
            return false;
        }
    }
}
