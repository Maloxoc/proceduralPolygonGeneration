package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.api.FrontendAdapter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.representation.edgeChain.EdgeChainRepresentation;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.helper.hierarchicalNaming.TypePath;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.facade.api.MeshCacheFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.MeshTransformerScanner;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.api.GeometryService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.EntryPoint;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.helpers.BitmapHelper;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.Model;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * Implementation for GeometryService
 */
@Service
@Slf4j
public class GeometryServiceImpl implements GeometryService {
    private final FrontendAdapter frontendAdapter;
    private final MeshCacheFacade meshCacheFacade;

    //TODO: remove EntryPoint from here
    private final EntryPoint entryPoint;
    //TODO: remove BitMapHelper from here
    private final BitmapHelper helper;

    private final Collection<Class<? extends EdgeChainRepresentation>> transformers;

    @Autowired
    public GeometryServiceImpl(FrontendAdapter frontendAdapter, MeshCacheFacade meshCacheFacade, MeshTransformerScanner meshTransformerScanner, EntryPoint entryPoint, BitmapHelper helper) {
        this.frontendAdapter = frontendAdapter;
        this.meshCacheFacade = meshCacheFacade;
        this.entryPoint = entryPoint;
        this.helper = helper;

        // No unchecked cast here because filter(isAssignable...) already removes uncastable elements
        //noinspection unchecked
        this.transformers = meshTransformerScanner
                .getConcreteMeshTransformersForClass(Long.class)
                .stream()
                .filter(EdgeChainRepresentation.class::isAssignableFrom)
                .map(c -> (Class<? extends EdgeChainRepresentation>) c)
                .collect(Collectors.toSet());
    }

    @Override
    public void testConnection(int responseID) {
        log.info("INCOMING CONNECTION SUCCESSFULLY RECEIVED WITH RESPONSE ID: {}", responseID);
        frontendAdapter.testConnection(responseID);
    }

    @Override
    public HalfEdgeMesh transformHalfEdgeMesh(HalfEdgeMesh mesh) {
        log.info("Transforming Half Edge Mesh");
        this.meshCacheFacade.saveMesh(mesh, "input");

        return runTransformers(mesh).getLast();
    }

    private List<HalfEdgeMesh> runTransformers(HalfEdgeMesh mesh) {
        List<HalfEdgeMesh> results = new ArrayList<>();
        try (ExecutorService executor = Executors.newFixedThreadPool(this.transformers.size())) {
            List<Future<HalfEdgeMesh>> futures = new ArrayList<>();

            for (Class<? extends EdgeChainRepresentation> edgeChainRepresentationClass : this.transformers) {
                Callable<HalfEdgeMesh> task = () -> runEdgeChainTransformation(edgeChainRepresentationClass, mesh);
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
     * transforms a mesh into a representation and back.
     * @param representationClass the representation to use
     * @param mesh the mesh to transform
     * @return the encoded and decoded mesh
     */
    private HalfEdgeMesh runEdgeChainTransformation(Class<? extends EdgeChainRepresentation> representationClass, HalfEdgeMesh mesh) {
        try {
            EdgeChainRepresentation representation = representationClass.getConstructor(HalfEdgeMesh.class).newInstance(mesh);

            //TODO: REMOVE SAMPLE CREATION, UNTIL
            Sample sample = new Sample();
            sample.setSampleName(representationClass.getSimpleName());
            sample.setName("test");
            sample.setHeight(1);
            sample.setWidth(representation.getRepresentation().size() * 2);
            sample.setN(1);
            sample.setModelType(Model.Available.SIMPLEID);
            sample.setPeriodicInput(representation.representsLoop());
            sample.setPeriodic(false);
            sample.setBlackBackground(false);
            sample.setDeletable(true);
            sample.setGround(false);
            sample.setSampleLimit(-1);
            sample.setSeed(-1);
            sample.setSize(-1);
            sample.setSymmetry(0);
            sample.setHeuristic(Heuristic.ENTROPY);

            List<Integer> ids = representation.getRepresentation().stream()
                    .mapToInt(Long::intValue)
                    .boxed()
                    .toList();

            String generatedOutput = "src/main/resources/wfc/out/" + entryPoint.runIdModel(sample, List.of(ids)) + ".txt";

            List<List<Integer>> generatedInt = helper.loadIdMap(generatedOutput);
            List<Long> generated = generatedInt.getFirst().stream().map(Integer::longValue).toList();

            //TODO: HERE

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
