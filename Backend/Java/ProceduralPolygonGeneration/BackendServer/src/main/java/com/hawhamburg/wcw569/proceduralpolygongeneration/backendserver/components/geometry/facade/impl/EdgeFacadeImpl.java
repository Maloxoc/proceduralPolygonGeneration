package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.EdgeDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.dataaccess.entity.Edge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.facade.api.EdgeFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.EdgeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of EdgeFacade. Exposes endpoints for Edge-related tasks
 */
@Slf4j
@RestController
@RequestMapping("/edges")
class EdgeFacadeImpl implements EdgeFacade {
    private final EdgeService edgeService;

    @Autowired
    public EdgeFacadeImpl(EdgeService edgeService) {
        this.edgeService = edgeService;
    }


    @Override
    @GetMapping
    public List<EdgeDTO> getAllEdges() {
        List<Edge> edges = edgeService.getAllEdges();
        List<EdgeDTO> edgeDTOs = new ArrayList<>();
        for (Edge edge : edges) {
            edgeDTOs.add(new EdgeDTO(edge));
        }
        edgeService.getAllEdges();

        return edgeDTOs;
    }

    @Override
    @PostMapping
    public boolean registerEdge(@RequestBody EdgeDTO edgeDTO) {
        Edge edge = new Edge(edgeDTO.getX1(),  edgeDTO.getY1(), edgeDTO.getX2(), edgeDTO.getY2());
        return edgeService.registerEdge(edge);
    }

    @Override
    @DeleteMapping
    public void reset() {
        log.info("Deleting all edges");
        edgeService.deleteAllEdges();
    }
}
