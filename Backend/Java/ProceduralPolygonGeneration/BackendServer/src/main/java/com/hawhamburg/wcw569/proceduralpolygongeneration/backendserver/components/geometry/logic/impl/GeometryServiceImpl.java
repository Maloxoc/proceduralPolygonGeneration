package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.AnalysisSolution;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.TimeSum;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.GeometryService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.MeshCacheService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.MeshGeneratorScanner;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api.PathService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.concrete.CSVDataLogger;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.generator.OuterPolygonGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypePath;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.io.IOException;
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
    //TODO: Analysieren, was mit und ohne Globalem Constraint passiert
    private HalfEdgeMesh measureCurrentlySelectedPerformance(HalfEdgeMesh mesh, SampleEntity sample){
        log.info("analysing performance of generation");
        sample.setSampleName((this.pathService.getUniqueName() + "/" + sample.getSampleName()));

        int max = 10000;
        int threads = Runtime.getRuntime().availableProcessors();

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();


        List<Future<AnalysisSolution>> futures = new ArrayList<>(max);

        try (ExecutorService executorService = Executors.newFixedThreadPool(threads)) {
            for (int i = 0; i < max; i++) {
                futures.add(executorService.submit(() -> {
                    SampleEntity copy = sample.copy();
                    copy.setSampleName(sample.getSampleName() + UUID.randomUUID());
                    return new AnalysisSolution(mesh, copy, this.pathService.getImageOutDirectory(), OuterPolygonGenerator.class);
                }));
            }
        }


        int iterationCounter = 0;
        int simpleCount = 0;
        int unchangedCount = 0;

        TimeSum successfulTime = new TimeSum("successful execution time");
        TimeSum simpleTime = new TimeSum("generation time for simple generations");
        TimeSum changedTime = new TimeSum("generation time for changed, simple meshes");

        HalfEdgeMesh lastGeneratedMesh = null;
        HalfEdgeMesh lastGeneratedChangedSimpleMesh = null;

        try (CSVDataLogger<AnalysisSolution> logger = new CSVDataLogger<>(this.pathService.getZIPOutDirectory().resolve(this.pathService.getUniqueName()), AnalysisSolution.class)) {
            for (Future<AnalysisSolution> future : futures) {
                AnalysisSolution current = future.get();
                logger.log(current);
                if (!current.isSuccessful()) continue;
                iterationCounter++;
                successfulTime.addTime(current.getGenerationTime());

                if (!current.isSimpleMesh()) continue;
                simpleCount++;
                lastGeneratedMesh = current.getGeneratedMesh();
                simpleTime.addTime(current.getGenerationTime());

                if (current.isRemainsUnchanged()) unchangedCount++;
                else {
                    changedTime.addTime(current.getGenerationTime());
                    lastGeneratedChangedSimpleMesh = current.getGeneratedMesh();
                }
            }
        } catch (ExecutionException e) {
            throw new IllegalStateException("Interrupted while waiting for generation tasks", e);
        } catch (InterruptedException e) {
            throw new IllegalStateException("Generation task failed", e.getCause());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        stopWatch.stop();

        DecimalFormat df = new DecimalFormat("#.##");
        log.info("stopped generation after {} ms", stopWatch.getTotalTimeMillis());
        log.info("{} of {} generations were successful ({}%)", iterationCounter, max, df.format((double) iterationCounter / max * 100.0));
        log.info("{} of {} generated meshes are completely simple ({}%)", simpleCount, iterationCounter, df.format((double) simpleCount / iterationCounter * 100.0));
        log.info("{} of {} simple meshes remain unchanged ({}%)", unchangedCount, simpleCount, df.format((double) unchangedCount / simpleCount * 100.0));
        log.info("{}", successfulTime);
        log.info("{}", simpleTime);
        log.info("{}", changedTime);
        return lastGeneratedChangedSimpleMesh != null ? lastGeneratedChangedSimpleMesh : lastGeneratedMesh;
    }

    @Override
    public HalfEdgeMesh generateNewMesh(HalfEdgeMesh mesh, SampleEntity sample) {
        log.info("Generating new Half Edge Meshes");

        if (sample.getSampleName().contains("analysis")) return measureCurrentlySelectedPerformance(mesh, sample);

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
