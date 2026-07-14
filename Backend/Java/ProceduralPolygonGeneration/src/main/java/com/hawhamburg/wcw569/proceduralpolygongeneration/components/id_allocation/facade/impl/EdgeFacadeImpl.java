package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity.Edge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.common.datatype.EdgeDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.facade.api.EdgeFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.logic.api.EdgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of EdgeFacade. Exposes endpoints for Edge-related tasks
 */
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

    // TODO: Fix similarity
    @Override
    @PostMapping
    public boolean registerEdge(@RequestBody EdgeDTO edgeDTO) {
        Edge edge = new Edge(edgeDTO.getX1(),  edgeDTO.getX2(), edgeDTO.getY1(), edgeDTO.getY2());
        return edgeService.registerEdge(edge);
    }
}
