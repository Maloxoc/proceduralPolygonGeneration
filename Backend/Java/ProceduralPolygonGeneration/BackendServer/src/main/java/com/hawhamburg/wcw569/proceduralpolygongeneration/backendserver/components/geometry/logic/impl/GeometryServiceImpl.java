package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.WIPPackage.WIPTransformer;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.WIPPackage.WIPTransformer2;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.edgeChain.EdgeChainRepresentation;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.hierarchicalNaming.TypePath;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.facade.api.MeshCacheFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.GeometryService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.MeshTransformerScanner;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.EntryPoint;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers.BitmapHelper;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers.IdMapHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
    //TODO: remove bitmapHelper
    private final BitmapHelper bitmapHelper;
    @Value("${typedescription.default}")
    private String defaultTypeDescriptor;

    private final MeshCacheFacade meshCacheFacade;

    private final EntryPoint entryPoint;
    private final IdMapHelper helper;

    private final Set<Class<EdgeChainRepresentation>> transformers;

    @Autowired
    public GeometryServiceImpl(MeshCacheFacade meshCacheFacade, MeshTransformerScanner meshTransformerScanner, EntryPoint entryPoint, IdMapHelper helper, BitmapHelper bitmapHelper) {
        this.meshCacheFacade = meshCacheFacade;
        this.entryPoint = entryPoint;
        this.helper = helper;

        this.transformers = meshTransformerScanner.getConcreteMeshTransformersForTypeAs(Long.class, EdgeChainRepresentation.class);
        this.bitmapHelper = bitmapHelper;
    }

    @Override
    public HalfEdgeMesh generateNewMesh(HalfEdgeMesh mesh, Sample sample) {
        log.info("Transforming Half Edge Mesh");
        this.meshCacheFacade.saveMesh(mesh, this.defaultTypeDescriptor);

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

        //TODO: remove WIPTransformers
        results.add(new WIPTransformer(mesh, bitmapHelper, helper).decode(null));
        results.add(new WIPTransformer2(mesh, bitmapHelper, helper).decode(null));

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

            Path generatedOutput = this.entryPoint.getOutPath().resolve(this.entryPoint.runIdModel(sample, List.of(ids)));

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
