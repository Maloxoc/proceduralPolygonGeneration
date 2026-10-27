package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.analysis.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.analysis.common.datatype.AnalysisTaskDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.analysis.facade.api.GeneratorMeasurementFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.analysis.logic.api.GeneratorMeasurementService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.MeshGeneratorScanner;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api.PathService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.nio.file.Path;
import java.util.NoSuchElementException;

@Controller
class GeneratorMeasurementFacadeImpl implements GeneratorMeasurementFacade {
    private final MeshGeneratorScanner meshGeneratorScanner;
    private final PathService pathService;
    private final GeneratorMeasurementService generatorMeasurementService;

    @Autowired
    public GeneratorMeasurementFacadeImpl(MeshGeneratorScanner meshGeneratorScanner, PathService pathService, GeneratorMeasurementService generatorMeasurementService) {
        this.meshGeneratorScanner = meshGeneratorScanner;
        this.pathService = pathService;
        this.generatorMeasurementService = generatorMeasurementService;
    }

    @Override
    public HalfEdgeMesh analyzeGenerator(AnalysisTaskDTO analysisTaskDTO) throws NoSuchElementException {
        String generatorDescriptor = analysisTaskDTO.getGeneratorDescriptor();
        String path = analysisTaskDTO.getPath();
        int runs  = analysisTaskDTO.getRuns();

        if (!this.pathService.safeDataPath(path)) throw new IllegalArgumentException("Path not found");

        Class<? extends HalfEdgeMeshGenerator> generator = this.meshGeneratorScanner.getMeshGenerator(generatorDescriptor);
        Path dataPath = this.pathService.getDataOutDirectory().resolve(path).resolve(generatorDescriptor.replace('.', '/')).resolve(this.pathService.getUniqueName());
        Path imagePath = this.pathService.getImageOutDirectory();

        HalfEdgeMesh template = analysisTaskDTO.getMesh();
        SampleEntity sample = analysisTaskDTO.getSample();

        return generatorMeasurementService.analyzeGenerator(generator, dataPath, imagePath, runs, template, sample);
    }
}
