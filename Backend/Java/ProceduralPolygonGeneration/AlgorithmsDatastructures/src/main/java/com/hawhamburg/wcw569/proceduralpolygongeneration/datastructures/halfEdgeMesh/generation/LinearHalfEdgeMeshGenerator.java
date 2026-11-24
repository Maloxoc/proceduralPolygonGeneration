package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.SimpleTiledIdModel;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.PolygonSample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.state.GenerationResult;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.idmap.IdMapIO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary.IdGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@TypeHierarchy("linear")
public abstract class LinearHalfEdgeMeshGenerator extends HalfEdgeMeshGenerator {
    private final IdGenerator generator;

    protected LinearHalfEdgeMeshGenerator(HalfEdgeMesh mesh) {
        super(mesh);
        this.generator = new IdGenerator();
    }

    /**
     * Extracts the specific representation from a HalfEdgeMesh
     * @param generation the generation-specific data
     * @return the representations as a set of {@link IdTile}s
     */
    protected abstract Set<IdTile> extractRepresentation(Generation generation);

    @Override
    GenerationResult tryGenerate(PolygonSample sample, Path path) {
        Generation generation = createGeneration(sample, path);
        SimpleTiledIdModel model = createModel(generation);

        Optional<Integer> successfulSeed = findSuccessfulSeed(model, sample);

        if (successfulSeed.isEmpty()) {
            return GenerationResult.fail();
        }

        return loadGeneratedStructure(model, generation, successfulSeed.get());
    }

    /**
     * Creates the {@link Generation} instance
     * @param sample the sample to be used
     * @return an {@link Generation} instance storing the information needed for a single generation run
     */
    protected Generation createGeneration(PolygonSample sample, Path path) {
        return new Generation(sample, path);
    }

    /**
     * Creates the {@link SimpleTiledIdModel}
     * @param generation the {@link Generation} to use
     * @return the model
     */
    protected SimpleTiledIdModel createModel(Generation generation) {
        Set<IdTile> representation = this.extractRepresentation(generation);

        PolygonSample sample = generation.getSample();
        return new SimpleTiledIdModel(sample.getWidth(), 1, sample.isPeriodic(), sample.getHeuristic(), representation);
    }

    /**
     * Runs a {@link SimpleTiledIdModel} and tries to find a working seed
     * @param model the model to use
     * @param sample the sample to use
     * @return the successful seed, should it be found
     */
    private Optional<Integer> findSuccessfulSeed(SimpleTiledIdModel model, PolygonSample sample) {
        int fixedSeed = sample.getSeed();
        boolean useFixed = fixedSeed >= 0;
        int attempts = useFixed ? 1 : SEED_RETRIES;
        Set<Integer> tried = new HashSet<>();

        for (int i = 0; i < attempts; i++) {
            int seed = useFixed ? fixedSeed : nextUnseenSeed(getRandom(), tried);
            tried.add(seed);
            if (model.run(seed, sample.getSampleLimit())) return Optional.of(seed);
        }
        return Optional.empty();
    }

    /**
     * Loads and parses the generated HalfEdgeMesh still stored in the model
     * @param model The used model that already generated the polygon
     * @param generation the generation-specific data
     * @param seed the used seed
     * @return the {@link GenerationResult} containing the generated {@link HalfEdgeMesh}
     */
    private GenerationResult loadGeneratedStructure(SimpleTiledIdModel model, Generation generation, int seed) {
        PolygonSample sample = generation.getSample();
        Path path = generation.getPath();

        String generationName = "%s-%s".formatted(sample.getSampleName(), seed);

        Path generatedPath = path.resolve(generationName);

        try {
            model.save(generationName, path);
            List<List<Long>> generatedOutput = IdMapIO.load(generatedPath);

            return buildMesh(generatedOutput, generation);
        } catch (IOException e){
            throw new RuntimeException(e);
        }
    }

    /**
     * Builds the mesh from the generated output
     * @param generatedOutput the output of the {@link SimpleTiledIdModel}
     * @param generation the generation-specific data
     * @return the newly generated mesh
     */
    protected abstract GenerationResult buildMesh(List<List<Long>> generatedOutput, Generation generation);

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@ GETTER + SETTER @@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    protected IdGenerator getGenerator() {
        return this.generator;
    }

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@ Sub-classes @@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    /**
     * Utility class responsible for storing per-generation parameters
     */
    protected static class Generation{
        private final PolygonSample sample;
        private final Path path;

        protected Generation(PolygonSample sample, Path path) {
            this.sample = sample;
            this.path = path;
        }

        public PolygonSample getSample() {
            return sample;
        }

        Path getPath() {
            return path;
        }
    }
}