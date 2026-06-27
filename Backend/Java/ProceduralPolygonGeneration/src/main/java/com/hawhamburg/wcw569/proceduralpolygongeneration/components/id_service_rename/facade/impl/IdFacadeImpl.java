package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.dataaccess.entity.Edge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.dataaccess.entity.EdgeDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.facade.api.IdFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.logic.api.IdService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/ids/")
class IdFacadeImpl implements IdFacade {
    private final IdService idService;

    @Autowired
    public IdFacadeImpl(IdService idService) {
        this.idService = idService;
    }


    @Override
    @GetMapping("/edges")
    public List<EdgeDTO> getAllEdges() {
        List<Edge> edges = idService.getAllEdges();
        List<EdgeDTO> edgeDTOs = new ArrayList<>();
        for (Edge edge : edges) {
            edgeDTOs.add(new EdgeDTO(edge));
        }
        idService.getAllEdges();

        return edgeDTOs;
    }

    @Override
    @PostMapping("/edges")
    public boolean registerEdge(@RequestBody EdgeDTO edgeDTO) {
        Edge edge = new Edge(edgeDTO.getX1(),  edgeDTO.getX2(), edgeDTO.getY1(), edgeDTO.getY2());
        return idService.registerEdge(edge);
    }
}
