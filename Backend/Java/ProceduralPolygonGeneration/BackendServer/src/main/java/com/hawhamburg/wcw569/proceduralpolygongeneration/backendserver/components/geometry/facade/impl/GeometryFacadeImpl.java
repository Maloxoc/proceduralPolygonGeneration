package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Model;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.PolygonSampleDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.HalfEdgeMeshDTOConverter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.facade.api.GeometryFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.GeometryService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.conversion.TypeConverter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    @PostMapping("mesh")
    public HalfEdgeMeshDTO generateNewMesh(@RequestBody PolygonSampleDTO polygonSampleDTO) {
        HalfEdgeMesh inMesh = HalfEdgeMeshDTOConverter.meshFromDTO(polygonSampleDTO.getMesh());

        SampleEntity sample = new SampleEntity();
        sample.setName("");
        sample.setHeight(1);
        sample.setSize(-1);
        sample.setN(1);
        sample.setSampleLimit(-1);
        sample.setSymmetry(0);
        sample.setBlackBackground(false);
        sample.setDeletable(true);
        sample.setGround(false);

        sample.setSampleName(polygonSampleDTO.getSampleName());
        sample.setWidth((int) (inMesh.getEdges().size() * polygonSampleDTO.getSizeChange()));
        sample.setSeed(polygonSampleDTO.getSeed());
        sample.setHeuristic(TypeConverter.convert(polygonSampleDTO.getHeuristic(), Heuristic.ENTROPY));
        sample.setModelType(Model.Available.SIMPLEID);
        sample.setPeriodicInput(false);
        sample.setPeriodic(false);

        HalfEdgeMesh outMesh = this.geometryService.generateNewMesh(inMesh, sample);

        return HalfEdgeMeshDTOConverter.dtoFromMesh(outMesh);
    }

    @Override
    @PostMapping("request/generator")
    public void setRequestedGenerator(@RequestBody String generatorDescriptor) {
        this.geometryService.setRequestedGenerator(generatorDescriptor);
    }
}
