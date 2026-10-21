package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.GeometryService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.MeshCacheService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.MeshGeneratorScanner;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api.PathService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.generator.OuterPolygonGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.generator.TwoStepPolygonGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypePath;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils.geometry.GeometryHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.lang.reflect.InvocationTargetException;
import java.text.DecimalFormat;
import java.util.*;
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

    private final PathService pathService;

    //Introduces state to the service. Is not used for critical steps but rather user-friendliness.
    //State is therefore acceptable here
    @Value("${default.generator}")
    private String requestedGeneratorDescriptor;

    @Autowired
    public GeometryServiceImpl(MeshCacheService meshCacheService, MeshGeneratorScanner meshGeneratorScanner, PathService pathService) {
        this.meshCacheService = meshCacheService;
        this.pathService = pathService;

        this.availableGenerators = meshGeneratorScanner.getConcreteMeshGenerators();
    }

    //TODO: hard coded to OuterPolygonGenerator
    //TODO: Für Online Generation nicht geeignet, offline vielleicht schon
    //TODO: Analysieren, was mit und ohne Globalem Constraint passiert
    //TODO: Unendlichkeitslinien
    //TODO: Vector2D.lenght == 0?
    private HalfEdgeMesh measureCurrentlySelectedPerformance(HalfEdgeMesh mesh, SampleEntity sample){
        sample.setSampleName((this.pathService.getUniqueName() + "/" + sample.getSampleName()));

        int max = 10000;
        int iterationCounter = 0;
        int simpleCount = 0;
        int unchangedCount = 0;
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        HalfEdgeMesh lastGeneratedMesh = null;
        HalfEdgeMesh lastGeneratedChangedSimpleMesh = null;
        for(int i = 0; i < max; i++) {
            TwoStepPolygonGenerator generator = new OuterPolygonGenerator(mesh);

            try {
                lastGeneratedMesh = generator.generate(sample, this.pathService.getImageOutDirectory());
            } catch (ArithmeticException e) {
                log.error("Error while generating Half Edge Meshes", e);
                continue;
            }

            iterationCounter++;
            boolean simple = true;

            Set<HalfEdge> halfEdges = new HashSet<>();
            for (HalfEdge polygon : lastGeneratedMesh.getEdges()){
                if (halfEdges.contains(polygon)) continue;

                List<HalfEdge> polygonList = polygon.getPolygon();
                halfEdges.addAll(polygonList);
                Vector2D[] vertices = polygonList.stream().map(HalfEdge::getStartVertex).map(HalfEdgeVertex::getVector).toArray(Vector2D[]::new);
                if (!GeometryHelper.isSimplePolygon(vertices)) {
                    simple = false;
                    break;
                }
            }

            if (simple){
                simpleCount++;

                if (lastGeneratedMesh.equals(mesh)) unchangedCount++;
                else lastGeneratedChangedSimpleMesh = lastGeneratedMesh;
            }
        }
        stopWatch.stop();

        DecimalFormat df = new DecimalFormat("#.##");
        log.info("stopped generation after {} ms", stopWatch.getTotalTimeMillis());
        log.info("{} of {} generated meshes are completely simple ({}%)", simpleCount, iterationCounter, df.format((double) simpleCount / iterationCounter * 100.0));
        log.info("{} of {} simple meshes remain unchanged ({}%)", unchangedCount, simpleCount, df.format((double) unchangedCount / simpleCount * 100.0));
        return lastGeneratedChangedSimpleMesh != null ? lastGeneratedChangedSimpleMesh : lastGeneratedMesh;
    }

    @Override
    public HalfEdgeMesh generateNewMesh(HalfEdgeMesh mesh, SampleEntity sample) {
        log.info("Generating new Half Edge Meshes");

        if (sample.getSampleName().equals("analyse")) return measureCurrentlySelectedPerformance(mesh, sample);

        if (!this.pathService.safeImagePath(sample.getSampleName())){
            log.warn("Sample uses an potentially hazardous name, stopping generation");
            return mesh;
        }

        this.meshCacheService.saveMesh(mesh, this.defaultTypeDescriptor);
        Map<String, HalfEdgeMesh> generatedMeshes = runGenerationForTransformers(mesh, sample);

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
        try (ExecutorService executor = Executors.newFixedThreadPool(this.availableGenerators.size())) {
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
