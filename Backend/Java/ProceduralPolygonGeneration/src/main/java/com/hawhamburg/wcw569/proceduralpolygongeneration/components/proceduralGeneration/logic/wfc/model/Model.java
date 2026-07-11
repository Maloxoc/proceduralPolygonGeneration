// Copyright (C) 2016 Maxim Gumin, The MIT License (MIT)

package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.helpers.BitmapHelper;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.helpers.Helper;
import lombok.extern.slf4j.Slf4j;
import org.yaml.snakeyaml.util.Tuple;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Stack;

/**
 * Model class ported from <a href="https://github.com/mxgmn/WaveFunctionCollapse/blob/master/Model.cs">Model.cs</a>
 * TODO: Add more documentation, e.g. Algorithm parts and where they can be found
 */
@Slf4j
public abstract class Model {
    protected boolean[][] wave;

    protected int[][][] propagator;
    private int[][][] compatible;
    protected int[] observed;

    private Stack<Tuple<Integer, Integer>> stack;
    private int stackSize, observedSoFar;

    protected int MX, MY, T, N;
    protected boolean periodic, ground;

    protected double[] weights;
    private double[] weightLogWeights, distribution;

    protected int[] sumsOfOnes;
    double sumOfWeights, sumOfWeightLogWeights, startingEntropy;
    protected double[] sumsOfWeights, sumsOfWeightLogWeights, entropies;

    // Custom fields
    Heuristic heuristic;

    protected final BitmapHelper bitmapHelper;
    protected final String outPath;

    protected static String defaultOutPath = "wfc/out/";

    protected Map<Integer, Long> globalIds = new HashMap<>();

    protected Model(int width, int height, int N, boolean periodic, Heuristic heuristic, BitmapHelper bitmapHelper, String outPath) {
        this.MX = width;
        this.MY = height;
        this.N = N;
        this.periodic = periodic;
        this.heuristic = heuristic;
        this.bitmapHelper = bitmapHelper;   // needed for correct image interaction
        this.outPath = outPath;
    }

    /**
     * initializes the Model.
     */
    private void init(){
        wave = new boolean[MX * MY][];
        compatible = new int[wave.length][][];

        for (int i = 0; i < wave.length; i++) {
            wave[i] = new boolean[T];
            compatible[i] = new int[T][];
            for (int t = 0; t < T; t++) compatible[i][t] = new int[4];
        }
        distribution = new double[T];
        observed = new int[MX * MY];

        weightLogWeights = new double[T];
        sumOfWeights = 0;
        sumOfWeightLogWeights = 0;

        for (int t = 0; t < T; t++){
            weightLogWeights[t] = weights[t] * Math.log(weights[t]);
            sumOfWeights += weights[t];
            sumOfWeightLogWeights += weightLogWeights[t];
        }

        startingEntropy = Math.log(sumOfWeights) - sumOfWeightLogWeights / sumOfWeights;

        sumsOfOnes = new int[MX * MY];
        sumsOfWeights = new double[MX * MY];
        sumsOfWeightLogWeights = new double[MX * MY];
        entropies = new double[MX * MY];

        stack = new Stack<>();
        stackSize = 0;
    }

    /**
     * runs the algorithm. If not initialized, runs init()
     * @param seed the seed for the random generator
     * @param limit TODO: determine, what limit is used for
     * @return true, if the algorithm succeeds, false otherwise
     */
    public boolean run(int seed, int limit){
        if (wave == null) init();

        clear();
        Random random = new Random(seed);

        for (int l = 0; l < limit || limit < 0; l++){
            int node = nextUnobservedNode(random);
            if (node >= 0){
                observe(node, random);
                boolean success = propagate();
                if (!success) return false;
            }
            else {
                for (int i = 0; i < wave.length; i++){
                    for (int t = 0; t < T; t++){
                        if (wave[i][t]) {
                            observed[i] = t;
                            break;
                        }

                    }
                }
                return true;
            }
        }

        return true;
    }

    /**
     * searches for the next unobserved node and returns its index
     * @param random a random generator for when multiple nodes can be chosen
     * @return the index of the chosen node or -1 if no nodes are unobserved
     */
    private int nextUnobservedNode(Random random){
        if (heuristic == Heuristic.SCANLINE){
            for (int i = observedSoFar; i < wave.length; i++){
                if (!periodic && (i % MX + N > MX || i / MX + N > MY)) continue;
                if (sumsOfOnes[i] > 1) {
                    observedSoFar = i + 1;
                    return i;
                }
            }
            return -1;
        }

        double min = 1E+4;
        int argmin = -1;
        for (int i = 0; i < wave.length; i++){
            if (!periodic && (i % MX + N > MX || i / MX + N > MY)) continue;
            int remainingValues = sumsOfOnes[i];
            double entropy = heuristic == Heuristic.ENTROPY ? entropies[i] : remainingValues;
            if (remainingValues > 1 && entropy <= min){
                double noise = 1E-6 * random.nextDouble();
                if (entropy + noise < min){
                    min = entropy + noise;
                    argmin = i;
                }
            }
        }
        return argmin;
    }

    /**
     * Observes the node on a specified index
     * @param node the node to observe
     * @param random a RNG for collapsing the superposition
     */
    private void observe(int node, Random random){
        boolean[] w = wave[node];
        for (int t = 0; t < T; t++) distribution[t] = w[t] ? weights[t] : 0.0;

        int r = Helper.random(distribution, random.nextDouble());
        for (int t = 0; t < T; t++) if (w[t] != (t == r)) ban(node, t);
    }

    /**
     * propagates information that was put on the stack
     * @return true if no contradiction was detected, false otherwise
     */
    boolean propagate(){
        while (stackSize > 0){
            Tuple<Integer, Integer> pair = stack.pop();
            stackSize--;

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
        stackSize++;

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
        for (int i = 0; i < wave.length; i++){
            for (int t = 0; t < T; t++){
                wave[i][t] = true;
                for (int d = 0; d < 4; d++) compatible[i][t][d] = propagator[opposite[d]][t].length;
            }
            sumsOfOnes[i] = weights.length;
            sumsOfWeights[i] = sumOfWeights;
            sumsOfWeightLogWeights[i] = sumOfWeightLogWeights;
            entropies[i] = startingEntropy;
            observed[i] = -1;
        }

        observedSoFar = 0;

        for (int y = 0; y < MY; y++) {
            for (int x = 0; x < MX; x++) {
                if (!periodic && (x + N > MX || y + N > MY)) continue;

                int i = x + y * MX;
                for (int t = 0; t < T; t++) {
                    boolean noNeighborsRight = (periodic || x < MX - N) && propagator[2][t].length == 0;
                    boolean noNeighborsTop = (periodic || y > 0) && propagator[3][t].length == 0;
                    boolean noNeighborsLeft = (periodic || x > 0) && propagator[0][t].length == 0;
                    boolean noNeighborsBottom = (periodic || y < MY - N) && propagator[1][t].length == 0;

                    if (noNeighborsRight || noNeighborsTop || noNeighborsLeft || noNeighborsBottom) ban(i, t);
                }
            }
        }

        if (ground){
            for (int x = 0; x < MX; x++){
                int bottom = x + (MY - 1) * MX;
                for (int t = 0; t < T - 1; t++) if (wave[bottom][t]) ban(bottom, t);
                for (int y = 0; y < MY - 1; y++){
                    int i = x + y * MX;
                    if (wave[i][T - 1]) ban(i, T-1);
                }
            }
        }

        if (stackSize > 0) propagate();
    }

    /**
     * saves the generated image to a file
     * @param filename the name of the file
     */
    public abstract void save(String filename);

    //Custom Method

    /**
     * saves the IDs of the tiles to a file
     * @param filename the name of the file
     */
    public void saveIds(String filename) {
        if (observed[0] >= 0) {
            int[][] ids = new int[MY][MY];
            for (int y = 0; y < MY; y++) {
                System.arraycopy(observed, y * MX, ids[y], 0, MY);
            }
            bitmapHelper.saveIdMap(getGlobalIds(ids), MX, MY, filename);
        }
        else {
            bitmapHelper.saveIdMap(new long[][] {{-1}}, 1, 1, filename);
        }
    }

    //Custom Method

    /**
     * resolves local IDs (indices) to global IDs (e.g. Image-IDs in the IdEntry Database) in an 2D Grid
     * @param ids the IDs to resolve
     * @return the resolved IDs in a 2D Grid
     */
    private long[][] getGlobalIds(int[][] ids) {
        long[][] globalIds = new long[MY][MY];
        for (int y = 0; y < MY; y++) {
            for (int x = 0; x < MY; x++) {
                globalIds[y][x] = this.globalIds.get(ids[y][x]);
            }
        }
        return globalIds;
    }

    /**
     * set the defaultOutPath (location of Images and ID-Maps)
     * @param outPath the new defaultOutPath
     */
    public static void setDefaultOutPath(String outPath){
        Model.defaultOutPath = outPath;
    }

    protected static int[] dx = {-1, 0, 1, 0};
    protected static int[] dy = {0, 1, 0, -1};
    static int[] opposite = {2, 3, 0, 1};

    //added Enum

    /**
     * Stores Models that are available
     */
    public enum Available{
        SIMPLE,
        OVERLAPPING,
        GRAPH;

        public String tagName(){
            return switch (this) {
                case SIMPLE -> "simpletiled";
                case OVERLAPPING -> "overlapping";
                case GRAPH -> "graph";
            };
        }
    }
}