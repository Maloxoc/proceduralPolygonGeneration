package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.wip;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.Helper;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.DirectionOrientedTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.DirectionOrientedTileManager;
import org.yaml.snakeyaml.util.Tuple;

import java.util.Random;

/**
 * TODO: Write documentation
 */
public class GraphModel {
    private final Heuristic heuristic;
    private final DirectionOrientedTileManager directionOrientedTileManager;
    private HalfEdgeMesh currentMesh;           //TODO: wird das benötigt?

    GraphModel(Heuristic heuristic) {
        this.heuristic = heuristic;
        this.directionOrientedTileManager = new DirectionOrientedTileManager(heuristic, Math.toRadians(0.1));
    }

    /**
     * initializes the Model with the desired preset
     */
    public void init(HalfEdgeMesh mesh){
        this.currentMesh = mesh;
        this.directionOrientedTileManager.build(this.currentMesh);
    }

    /**
     * runs the algorithm. If not initialized, throws IllegalStateException
     * @param seed the seed for the random generator
     * @param limit how many iterations are allowed before returning the state of the wave/ returning a success
     * @return true, if the algorithm succeeds, false otherwise
     */
    public boolean run(int seed, int limit){
        if (!this.directionOrientedTileManager.isBuilt()) throw new IllegalStateException("Model is not initialized");

        clear();
        Random random = new Random(seed);
        this.directionOrientedTileManager.startGeneration(random);

        for (int l = 0; l < limit || limit < 0; l++){
            DirectionOrientedTile tile = nextUnobservedTile();
            if (tile != null){
                observe(tile, random);
                boolean success = propagate();
                if (!success) return false;
            }
            else {
                return this.directionOrientedTileManager.getNodeCount() > 0;
            }
        }

        return true;
    }

    /**
     * searches for the next unobserved tile and returns it
     * @return the chosen tile or {@code null} if no nodes are available
     */
    private DirectionOrientedTile nextUnobservedTile(){
        return this.directionOrientedTileManager.nextUnobservedTile();
    }

    /**
     * Observes the node on a specified index
     * @param tile the tile to observe
     * @param random an RNG for collapsing the superposition
     */
    private void observe(DirectionOrientedTile tile, Random random){
        this.directionOrientedTileManager.observe(tile, random);
    }

    /**
     * propagates information that was put on the stack
     * @return true if no contradiction was detected, false otherwise
     */
    private boolean propagate(){
        while (!stack.isEmpty()){
            Tuple<Integer, Integer> pair = stack.pop();

            int x1 = pair._1() % MX;
            int y1 = pair._1() / MX;
            int t1 = pair._2();

            for (int d = 0; d < 4; d++){
                int x2 = x1 + dx[d];
                int y2 = y1 + dy[d];

                if (!periodic && (x2 < 0 || y2 < 0 || x2 + N > MX || y2 + N > MY)) continue;

                if (x2 < 0) x2 += MX;
                else if (x2 >= MX) x2 -= MX;
                if (y2 < 0) y2 += MY;
                else if (y2 >= MY) y2 -= MY;

                int i2 = x2 + y2 * MX;
                int[] p = propagator[d][t1];
                int[][] compat = compatible[i2];

                for (int t2 : p) {
                    int[] comp = compat[t2];

                    comp[d]--;
                    if (comp[d] == 0) ban(i2, t2);
                }
            }
        }

        return sumsOfOnes[0] > 0;
    }

    /**
     * bans a tile from a specified position
     * @param i the index of the tile in the wave
     * @param t the tile to ban
     */
    private void ban(int i, int t){
        wave[i][t] = false;

        int[] comp = compatible[i][t];
        for (int d = 0; d < 4; d++) comp[d] = 0;
        stack.add(new Tuple<>(i, t));

        sumsOfOnes[i] -= 1;
        sumsOfWeights[i] -= weights[t];
        sumsOfWeightLogWeights[i] -= weightLogWeights[t];

        double sum = sumsOfWeights[i];
        entropies[i] = Math.log(sum) - sumsOfWeightLogWeights[i] / sum;
    }

    /**
     * cleans the Model and returns to its initial state
     */
    private void clear(){
        this.directionOrientedTileManager.clear();
        if (!stack.isEmpty()) propagate();
    }

    /**
     * saves the generated image to a file
     * @param filename the name of the file
     * @param path the desired path
     */
    //public abstract void save(String filename, Path path) throws IOException;
}