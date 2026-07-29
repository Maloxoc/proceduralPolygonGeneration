package com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.dataaccess.entity.Edge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.common.datatype.EdgeDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.facade.api.EdgeFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.facade.api.IdRegistryFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.logic.api.EdgeService;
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
    private final IdRegistryFacade idRegistryFacade;

    @Autowired
    public EdgeFacadeImpl(EdgeService edgeService, IdRegistryFacade idRegistryFacade) {
        this.edgeService = edgeService;
        this.idRegistryFacade = idRegistryFacade;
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
        idRegistryFacade.deleteEdges();
    }
}
