package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.facade.api.GeometryFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.api.GeometryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * Implementation of GeometryFacade. Exposes endpoints for Geometry-related tasks
 */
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
}
