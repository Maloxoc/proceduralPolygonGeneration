package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.SimpleTiledIdModel;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.idmap.IdMapIO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary.IdGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethod;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/**
 * Base class used to generate meshes for use in the simpletiled WFC Model. Transforms a {@link HalfEdgeMesh} into a
 * representation the simpletiled Model can work with.
 */
@TypeHierarchy("transformer")
@PublicClass
public abstract class HalfEdgeMeshGenerator {
    private final static int RETRIES = 100;
    private final static int MAX_SEED = 10000;

    private final HalfEdgeMesh mesh;
    private final IdGenerator generator;
    private final Random random;

    private final Vector2D center;
    private Sample currentSample = null;
    private Path currentPath = null;
    private int triesLeft = 0;

    protected HalfEdgeMeshGenerator(HalfEdgeMesh mesh) {
        this.mesh = mesh.copy();
        this.generator = new IdGenerator();

        this.center = mesh.getVector();
        this.random = new Random();
    }

    /**
     * Extracts the specific representation from a {@link #mesh}
     * @return the representations as a set of {@link IdTile}s
     */
    protected abstract Set<IdTile> extractRepresentation();

    /**
     * Generates a new {@link HalfEdgeMesh} on the basis of the initial HalfEdgeMesh
     * @param sample the sample to use when generating the new mesh
     * @param path where to store the generated files
     * @return a newly generated {@link HalfEdgeMesh} locally similar to {@link #mesh}
     */
    @PublicMethod
    public HalfEdgeMesh generate(Sample sample, Path path) {
        if (triesLeft > 0) throw new RuntimeException("No support for concurrent calls");
        this.currentSample = sample;
        this.currentPath = path;
        this.triesLeft = 100;
        return this.retry();
    }

    /**
     * Retries the generation
     * @return the newly generated mesh or the initial mesh if no solution could be found
     */
    protected HalfEdgeMesh retry() {
        this.triesLeft--;
        if (this.triesLeft <= 0) {
            System.out.println("No feasible solution found, returning initial mesh");
            return this.getMesh();
        }

        SimpleTiledIdModel model = createModel(this.getCurrentSample());

        Optional<Integer> successfulSeed = findSuccessfulSeed(model, this.getCurrentSample());

        if (successfulSeed.isEmpty()) {
            return new HalfEdgeMesh();
        }

        HalfEdgeMesh generated = loadGeneratedStructure(model, this.getCurrentSample(), this.getCurrentPath(), successfulSeed.get());
        return this.translateMesh(generated);
    }

    /**
     * Creates the {@link SimpleTiledIdModel}
     * @param sample the sample to use
     * @return the model
     */
    private SimpleTiledIdModel createModel(Sample sample) {
        Set<IdTile> representation = this.extractRepresentation();

        return new SimpleTiledIdModel(sample.getWidth(), 1, sample.isPeriodic(), sample.getHeuristic(), representation);
    }

    /**
     * Runs a {@link SimpleTiledIdModel} and tries to find a working seed
     * @param model the model to use
     * @param sample the sample to use
     * @return the successful seed, should it be found
     */
    private Optional<Integer> findSuccessfulSeed(SimpleTiledIdModel model, Sample sample) {
        int seed = sample.getSeed();

        if (seed >= 0) return singleSeedRun(model, sample, seed);
        else return multiSeedRun(model, sample);
    }

    /**
     * Runs a {@link SimpleTiledIdModel} a single time with a fixed seed
     *
     * @param model  the model to run
     * @param sample the sample to use
     * @param seed   the seed to use
     * @return the used seed or an empty optional if the run failed
     */
    private Optional<Integer> singleSeedRun(SimpleTiledIdModel model, Sample sample, int seed) {
        if (model.run(seed, sample.getSampleLimit())) return Optional.of(seed);
        else return Optional.empty();
    }

    /**
     * Runs a {@link SimpleTiledIdModel} multiple times with random seeds
     *
     * @param model  the model to run
     * @param sample the sample to use
     * @return the first successful seed or an empty optional, if no solution was found
     */
    private Optional<Integer> multiSeedRun(SimpleTiledIdModel model, Sample sample) {
        Random random = this.getRandom();
        Set<Integer> attemptedSeeds = new HashSet<>();

        int seed = random.nextInt(MAX_SEED);

        while (attemptedSeeds.size() < RETRIES) {
            attemptedSeeds.add(seed);

            if (model.run(seed, sample.getSampleLimit())) return Optional.of(seed);

            seed = nextUnseenSeed(random, attemptedSeeds);
        }

        return Optional.empty();
    }

    /**
     * Finds a seed that was not attempted yet
     * @param random the random number generator to use
     * @param attemptedSeeds a set of previously tried seeds
     * @return a new seed
     */
    private int nextUnseenSeed(Random random, Set<Integer> attemptedSeeds) {
        int seed;
        do {
            seed = random.nextInt(MAX_SEED);
        } while (attemptedSeeds.contains(seed));

        return seed;
    }

    /**
     * Loads and parses the generated HalfEdgeMesh still stored in the model
     * @param model The used model that already generated the polygon
     * @param sample the used sample
     * @param path the path to the temporary files
     * @param seed the used seed
     * @return the generated HalfEdgeMesh
     */
    private HalfEdgeMesh loadGeneratedStructure(SimpleTiledIdModel model, Sample sample, Path path, int seed) {
        String generationName = "%s-%s".formatted(sample.getSampleName(), seed);

        Path generatedPath = path.resolve(generationName);

        try {
            model.save(generationName, path);
            List<List<Integer>> generatedOutput = IdMapIO.load(generatedPath);

            return buildMesh(generatedOutput);
        } catch (IOException e){
            throw new RuntimeException(e);
        }
    }

    /**
     * Translates the generated mesh so that the center remains the same (input.center == output.center)
     * @param generated the generated mesh
     * @return the translated mesh
     */
    private HalfEdgeMesh translateMesh(HalfEdgeMesh generated) {
        Vector2D generatedCenter = generated.getVector();
        generated.translate(this.getCenter().sub(generatedCenter));
        return generated;
    }

    /**
     * Builds the mesh from the generated output
     * @param generatedOutput the output of the {@link SimpleTiledIdModel}
     * @return the newly generated mesh
     */
    protected abstract HalfEdgeMesh buildMesh(List<List<Integer>> generatedOutput);

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@ GETTER + SETTER @@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    public HalfEdgeMesh getMesh() {
        return this.mesh;
    }

    protected IdGenerator getGenerator() {
        return this.generator;
    }

    private Vector2D getCenter() {
        return this.center;
    }

    protected Random getRandom() {
        return this.random;
    }

    private Sample getCurrentSample() {
        return currentSample;
    }

    private Path getCurrentPath() {
        return currentPath;
    }
}