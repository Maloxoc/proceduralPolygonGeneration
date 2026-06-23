package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.facade.api.GeometryFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.api.GeometryService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.impl.GeometryServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/geometry/")
class GeometryRESTController implements GeometryFacade {
    private final GeometryService geometryService;

    @Autowired
    public GeometryRESTController(GeometryServiceImpl geometryService) {
        this.geometryService = geometryService;
    }

    @Override
    @PostMapping("test")
    public void testConnection(@RequestBody int responseID) {
        geometryService.testConnection(responseID);
    }
}
