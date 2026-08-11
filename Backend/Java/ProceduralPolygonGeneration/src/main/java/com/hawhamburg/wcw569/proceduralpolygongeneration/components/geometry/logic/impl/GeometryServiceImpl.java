package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.api.FrontendAdapter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.representation.edgeChain.EdgeChainRepresentation;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.helper.hierarchicalNaming.TypePath;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.facade.api.MeshCacheFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.api.GeometryService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.api.MeshTransformerScanner;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.EntryPoint;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.helpers.BitmapHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;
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
    private final FrontendAdapter frontendAdapter;
    private final MeshCacheFacade meshCacheFacade;

    private final EntryPoint entryPoint;
    private final BitmapHelper helper;

    private final Set<Class<EdgeChainRepresentation>> transformers;

    @Autowired
    public GeometryServiceImpl(FrontendAdapter frontendAdapter, MeshCacheFacade meshCacheFacade, MeshTransformerScanner meshTransformerScanner, EntryPoint entryPoint, BitmapHelper helper) {
        this.frontendAdapter = frontendAdapter;
        this.meshCacheFacade = meshCacheFacade;
        this.entryPoint = entryPoint;
        this.helper = helper;

        this.transformers = meshTransformerScanner.getConcreteMeshTransformersForTypeAs(Long.class, EdgeChainRepresentation.class);
    }

    @Override
    public void testConnection(int responseID) {
        log.info("INCOMING CONNECTION SUCCESSFULLY RECEIVED WITH RESPONSE ID: {}", responseID);
        frontendAdapter.testConnection(responseID);
    }

    @Override
    public HalfEdgeMesh generateNewMesh(HalfEdgeMesh mesh, Sample sample) {
        log.info("Transforming Half Edge Mesh");
        this.meshCacheFacade.saveMesh(mesh, "input");

        List<HalfEdgeMesh> generatedMeshes = runGenerationForTransformers(mesh, sample);

        if (generatedMeshes.isEmpty()) {
            return mesh;
        }

        return generatedMeshes.getLast();
    }

    /**
     * Runs a generation for all specified transformer-classes in {@link this.transformers}
     * @param mesh the input mesh
     * @param sample the sample to adhere to
     * @return the last mesh that has finished generation
     */
    private List<HalfEdgeMesh> runGenerationForTransformers(HalfEdgeMesh mesh, Sample sample) {
        List<HalfEdgeMesh> results = new ArrayList<>();
        try (ExecutorService executor = Executors.newFixedThreadPool(this.transformers.size())) {
            List<Future<HalfEdgeMesh>> futures = new ArrayList<>();

            for (Class<? extends EdgeChainRepresentation> edgeChainRepresentationClass : this.transformers) {
                Callable<HalfEdgeMesh> task = () -> this.generateNewMesh(edgeChainRepresentationClass, mesh, sample);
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
    private HalfEdgeMesh generateNewMesh(Class<? extends EdgeChainRepresentation> representationClass, HalfEdgeMesh mesh, Sample sample) {
        try {
            EdgeChainRepresentation representation = representationClass.getConstructor(HalfEdgeMesh.class).newInstance(mesh);

            sample = sample.copy();
            sample.setSampleName(sample.getSampleName() + representationClass.getSimpleName());
            sample.setPeriodicInput(representation.representsLoop());

            List<Integer> ids = representation.getRepresentation().stream()
                    .mapToInt(Long::intValue)
                    .boxed()
                    .toList();

            Path generatedOutput = entryPoint.getOutPath().resolve(entryPoint.runIdModel(sample, List.of(ids)) + ".txt");

            List<List<Integer>> generatedInt = helper.loadIdMap(generatedOutput.toString());
            if (generatedInt == null || generatedInt.isEmpty()) {
                return null;
            }
            List<Long> generated = generatedInt.getFirst().stream().map(Integer::longValue).toList();

            HalfEdgeMesh decoded = representation.decode(generated);
            this.meshCacheFacade.saveMesh(decoded, TypePath.of(representationClass));
            return decoded;
        } catch (NoSuchMethodException | InvocationTargetException | InstantiationException | IllegalAccessException e) {
            log.error("Cannot instantiate EdgeChainRepresentation class: ", e);
            return null;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
