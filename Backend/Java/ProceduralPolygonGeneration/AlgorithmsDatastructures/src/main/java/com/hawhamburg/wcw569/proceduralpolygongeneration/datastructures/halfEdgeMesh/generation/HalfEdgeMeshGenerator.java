package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.PolygonSample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.state.GenerationResult;
import com.hawhamburg.wcw569.proceduralpolygongeneration.exception.FailedGenerationException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethod;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.nio.file.Path;
import java.util.Random;
import java.util.Set;

/**
 * Base class used to generate meshes for use in the simpletiled WFC Model. Transforms a {@link HalfEdgeMesh} into a
 * representation the simpletiled Model can work with.
 */
@TypeHierarchy("generator")
@PublicClass
public abstract class HalfEdgeMeshGenerator {
    private final static int RETRIES = 25;
    final static int SEED_RETRIES = 100;
    private final static int MAX_SEED = 100000;

    private final HalfEdgeMesh mesh;
    private final Random random;
    private final Vector2D center;

    HalfEdgeMeshGenerator(HalfEdgeMesh mesh) {
        this.mesh = mesh.copy();
        this.random = new Random();
        this.center = mesh.getVector();
    }

    /**
     * Generates a new {@link HalfEdgeMesh} on the basis of the initial HalfEdgeMesh
     *
     * @param sample the sample to use when generating the new mesh
     * @param path   where to store the generated files
     * @return a newly generated {@link HalfEdgeMesh} locally similar to {@link #mesh}
     */
    @PublicMethod
    public HalfEdgeMesh generate(PolygonSample sample, Path path) {
        for (int attempt = 0; attempt < RETRIES; attempt++) {
            GenerationResult result = tryGenerate(sample, path);
            if (result.isSuccessful()) return this.translateMesh(result.mesh());
            if (!result.shouldRetry()) throw new FailedGenerationException("Failed to generate after %d seed retries (%s)".formatted(SEED_RETRIES, this.getClass().getSimpleName()));
        }

        throw new FailedGenerationException("Failed to generate after %d retries (%s)".formatted(RETRIES, this.getClass().getSimpleName()));
    }

    /**
     * Retries the generation
     * @param sample the sample to use when generating the new mesh
     * @param path where to store the generated files
     * @return the newly generated mesh or the initial mesh if no solution could be found
     */
    abstract GenerationResult tryGenerate(PolygonSample sample, Path path);

    /**
     * Finds a seed that was not attempted yet
     * @param random the random number generator to use
     * @param attemptedSeeds a set of previously tried seeds
     * @return a new seed
     */
    int nextUnseenSeed(Random random, Set<Integer> attemptedSeeds) {
        int seed;
        do {
            seed = random.nextInt(MAX_SEED);
        } while (attemptedSeeds.contains(seed));

        return seed;
    }

    /**
     * Translates the generated mesh so that the center remains the same
     * resulting in <code>input.center.equals(output.center)</code>
     * @param generated the generated mesh
     * @return the translated mesh
     */
    private HalfEdgeMesh translateMesh(HalfEdgeMesh generated) {
        Vector2D generatedCenter = generated.getVector();
        generated.translate(this.getCenter().sub(generatedCenter));
        return generated;
    }

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@ GETTER + SETTER @@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    public HalfEdgeMesh getMesh() {
        return this.mesh;
    }

    protected Random getRandom() {
        return this.random;
    }

    private Vector2D getCenter() {
        return this.center;
    }
}
