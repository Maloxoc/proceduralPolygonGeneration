package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.wip.GraphModel;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.PolygonSample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.state.GenerationResult;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicConstructor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@PublicClass
@TypeHierarchy("graph")
public class GraphMeshGenerator extends HalfEdgeMeshGenerator{
    private final GraphModel model;

    @PublicConstructor
    public GraphMeshGenerator(HalfEdgeMesh mesh) {
        super(mesh);
        this.model = new GraphModel();
        this.model.init(mesh);
    }

    @Override
    GenerationResult tryGenerate(PolygonSample sample, Path path) {
        this.model.setHeuristic(sample.getHeuristic());
        this.model.setI(sample.getI());
        this.model.setJ(sample.getJ());
        this.model.setClosurePriority(sample.getClosurePriority());
        Optional<Integer> successfulSeed = findSuccessfulSeed(model, sample);

        if (successfulSeed.isEmpty()) {
            return GenerationResult.fail();
        }

        return GenerationResult.success(model.getMesh());
    }

    /**
     * Runs a {@link GraphModel} and tries to find a working seed
     * @param model the model to use
     * @param sample the sample to use
     * @return the successful seed, should it be found
     */
    private Optional<Integer> findSuccessfulSeed(GraphModel model, PolygonSample sample) {
        int fixedSeed = sample.getSeed();
        boolean useFixed = fixedSeed >= 0;
        int attempts = useFixed ? 1 : SEED_RETRIES;
        Set<Integer> tried = new HashSet<>();

        for (int i = 0; i < attempts; i++) {
            int seed = useFixed ? fixedSeed : nextUnseenSeed(getRandom(), tried);
            tried.add(seed);
            if (model.generate(seed, sample.getSampleLimit(), 1)) return Optional.of(seed);
        }
        return Optional.empty();
    }
}
