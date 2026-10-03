package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.GeometryService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.MeshCacheService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.MeshGeneratorScanner;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.EntryPoint;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypePath;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;

/**
 * Implementation for GeometryService
 */
@Service
@Slf4j
public class GeometryServiceImpl implements GeometryService {
    @Value("${typedescription.default}")
    private String defaultTypeDescriptor;
    private final MeshCacheService meshCacheService;
    private final EntryPoint entryPoint;
    private final Set<Class<? extends HalfEdgeMeshGenerator>> generator;

    //Introduces state to the service. Is not used for critical steps but rather user-friendliness.
    //State is therefore acceptable here
    private String requestedGeneratorDescriptor = null;

    @Autowired
    public GeometryServiceImpl(MeshCacheService meshCacheService, MeshGeneratorScanner meshGeneratorScanner, EntryPoint entryPoint) {
        this.meshCacheService = meshCacheService;
        this.entryPoint = entryPoint;

        this.generator = meshGeneratorScanner.getConcreteMeshGenerators();
    }

    @Override
    public HalfEdgeMesh generateNewMesh(HalfEdgeMesh mesh, SampleEntity sample) {
        log.info("Generating new Half Edge Meshes");

        this.meshCacheService.saveMesh(mesh, this.defaultTypeDescriptor);
        List<HalfEdgeMesh> generatedMeshes = runGenerationForTransformers(mesh, sample);

        if (!this.requestedGeneratorDescriptor.isEmpty()) {
            List<HalfEdgeMesh> meshes = this.meshCacheService.getMeshesOfType(this.requestedGeneratorDescriptor);
            if (!meshes.isEmpty()) return meshes.getLast();
        }

        if (generatedMeshes.isEmpty()) {
            return mesh;
        }

        return generatedMeshes.getLast();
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
    private List<HalfEdgeMesh> runGenerationForTransformers(HalfEdgeMesh mesh, SampleEntity sample) {
        List<HalfEdgeMesh> results = new ArrayList<>();
        try (ExecutorService executor = Executors.newFixedThreadPool(this.generator.size())) {
            List<Future<HalfEdgeMesh>> futures = new ArrayList<>();

            for (Class<? extends HalfEdgeMeshGenerator> generatorClass : this.generator) {
                Callable<HalfEdgeMesh> task = () -> this.generateNewMesh(generatorClass, mesh, sample);
                futures.add(executor.submit(task));
            }

            for (Future<HalfEdgeMesh> future : futures) {
                try {
                    HalfEdgeMesh result = future.get();
                    if (result != null) {
                        results.add(result);
                    }
                } catch (InterruptedException | ExecutionException e) {
                    log.error("Error while executing Half Edge Mesh transformation", e);
                }
            }
        }
        return results;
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

            HalfEdgeMesh generated = representation.generate(sample, this.entryPoint.getOutPath());

            this.meshCacheService.saveMesh(generated, TypePath.of(representationClass).toString());
            return generated;

        } catch (NoSuchMethodException | InvocationTargetException | InstantiationException | IllegalAccessException e) {
            log.error("Cannot instantiate HalfEdgeMeshGenerator class: ", e);
            return mesh;
        }
    }
}
