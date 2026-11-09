package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.analysis.common.datatype.AnalysisTaskDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.analysis.facade.api.GeneratorMeasurementFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.GeometryService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.MeshCacheService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.MeshGeneratorScanner;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api.PathService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypePath;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.*;

/**
 * Implementation for GeometryService
 */
@Service
@Slf4j
public class GeometryServiceImpl implements GeometryService {
    @Value("${default.typedescriptor}")
    private String defaultTypeDescriptor;
    private final MeshCacheService meshCacheService;
    private final Set<Class<? extends HalfEdgeMeshGenerator>> availableGenerators;
    private final GeneratorMeasurementFacade  generatorMeasurementFacade;

    private final PathService pathService;

    //Introduces state to the service. Is not used for critical steps but rather user-friendliness.
    //State is therefore acceptable here
    @Value("${default.generator}")
    private String requestedGeneratorDescriptor;

    @Autowired
    public GeometryServiceImpl(MeshCacheService meshCacheService, MeshGeneratorScanner meshGeneratorScanner, PathService pathService, GeneratorMeasurementFacade generatorMeasurementFacade) {
        this.meshCacheService = meshCacheService;
        this.pathService = pathService;
        this.generatorMeasurementFacade = generatorMeasurementFacade;

        this.availableGenerators = meshGeneratorScanner.getConcreteMeshGenerators();
    }

    private HalfEdgeMesh measureCurrentlySelectedPerformance(HalfEdgeMesh mesh, SampleEntity sample){
        AnalysisTaskDTO  analysisTaskDTO = new AnalysisTaskDTO();
        analysisTaskDTO.setRuns(10000);
        analysisTaskDTO.setPath(sample.getSampleName());
        analysisTaskDTO.setGeneratorDescriptor(this.requestedGeneratorDescriptor);
        analysisTaskDTO.setMesh(mesh);
        analysisTaskDTO.setSample(sample);
        return this.generatorMeasurementFacade.analyzeGenerator(analysisTaskDTO);
    }

    @Override
    public HalfEdgeMesh generateNewMesh(HalfEdgeMesh mesh, SampleEntity sample) {
        log.info("Generating new Half Edge Meshes");

        if (sample.getSampleName().toLowerCase().contains("analysis")) return measureCurrentlySelectedPerformance(mesh, sample);

        if (!this.pathService.safeImagePath(sample.getSampleName())){
            log.warn("Sample uses an potentially hazardous name, stopping generation");
            return mesh;
        }

        this.meshCacheService.saveMesh(mesh, this.defaultTypeDescriptor);
        Map<String, HalfEdgeMesh> generatedMeshes = runGenerationForTransformers(mesh, sample);
        log.info("Generated Half Edge Meshes");

        if (generatedMeshes.isEmpty()) {
            return mesh;
        }

        HalfEdgeMesh requestedMesh = generatedMeshes.get(this.requestedGeneratorDescriptor);
        if (requestedMesh != null) return requestedMesh;

        List<HalfEdgeMesh> possibleMeshes = this.meshCacheService.getMeshesOfType(this.requestedGeneratorDescriptor);

        if (possibleMeshes.isEmpty()) {
            return mesh;
        }

        return possibleMeshes.getLast();
    }

    @Override
    public void setRequestedGenerator(String generatorDescriptor) {
        this.requestedGeneratorDescriptor = generatorDescriptor;
    }

    /**
     * Runs a generation for all specified transformer-classes in {@link this.transformers}
     * @param mesh the input mesh
     * @param sample the sample to adhere to
     * @return the last mesh that has finished generation
     */
    private Map<String, HalfEdgeMesh> runGenerationForTransformers(HalfEdgeMesh mesh, SampleEntity sample) {
        Map<String, HalfEdgeMesh> generatedMeshes = new HashMap<>();

        int cores = Runtime.getRuntime().availableProcessors();
        try (ExecutorService executor = Executors.newFixedThreadPool(Math.min(this.availableGenerators.size(), cores))) {
            Map<String, Future<HalfEdgeMesh>> futures = new HashMap<>();

            for (Class<? extends HalfEdgeMeshGenerator> generatorClass : this.availableGenerators) {
                Callable<HalfEdgeMesh> task = () -> this.generateNewMesh(generatorClass, mesh, sample);
                futures.put(TypePath.of(generatorClass).toString(), executor.submit(task));
            }

            for (String key : futures.keySet()) {
                Future<HalfEdgeMesh> future = futures.get(key);
                try {
                    HalfEdgeMesh result = future.get();
                    if (result != null) {
                        generatedMeshes.put(key, result);
                    }
                } catch (InterruptedException | ExecutionException e) {
                    log.error("Error while executing Half Edge Mesh transformation while using generator %s".formatted(key), e);
                }
            }
        }
        return generatedMeshes;
    }

    /**
     * generates a new mesh for a given sample and an input mesh.
     * @param representationClass the representation to use
     * @param mesh the mesh to transform
     * @param sample the sample to use
     * @return the newly generated mesh
     */
    private HalfEdgeMesh generateNewMesh(Class<? extends HalfEdgeMeshGenerator> representationClass, HalfEdgeMesh mesh, SampleEntity sample) {
        try {
            HalfEdgeMeshGenerator representation = representationClass.getConstructor(HalfEdgeMesh.class).newInstance(mesh);
            sample = sample.copy();
            sample.setSampleName(sample.getSampleName() + representationClass.getSimpleName());

            HalfEdgeMesh generated = representation.generate(sample, this.pathService.getImageOutDirectory());

            this.meshCacheService.saveMesh(generated, TypePath.of(representationClass).toString());
            return generated;

        } catch (NoSuchMethodException | InvocationTargetException | InstantiationException | IllegalAccessException e) {
            log.error("Cannot instantiate HalfEdgeMeshGenerator class: ", e);
            return mesh;
        }
    }
}
