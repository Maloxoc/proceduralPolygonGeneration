package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.facade.api.GeometryFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.api.GeometryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * Implementation of GeometryFacade. Exposes endpoints for Geometry-related tasks
 */
@Slf4j
@RestController
@RequestMapping("/geometry/")
class GeometryFacadeImpl implements GeometryFacade {
    private final GeometryService geometryService;

    @Autowired
    public GeometryFacadeImpl(GeometryService geometryService) {
        this.geometryService = geometryService;
    }

    @Override
    @PostMapping("test")
    public void testConnection(@RequestBody int responseID) {
        geometryService.testConnection(responseID);
    }

    @Override
    @PostMapping("mesh")
    public HalfEdgeMeshDTO testHalfEdgeMesh(@RequestBody HalfEdgeMeshDTO halfEdgeMeshDTO) {
        log.info("testHalfEdgeMesh");
        return geometryService.transformHalfEdgeMesh(HalfEdgeMesh.fromDTO(halfEdgeMeshDTO)).toDTO();
        //return halfEdgeMeshDTO;
    }
}
