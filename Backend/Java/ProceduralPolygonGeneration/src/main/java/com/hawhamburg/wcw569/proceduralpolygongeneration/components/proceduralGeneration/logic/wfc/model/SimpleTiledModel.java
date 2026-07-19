// Copyright (C) 2016 Maxim Gumin, The MIT License (MIT)

package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.NeighbourEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.TileInformation;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.helpers.BitmapHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.yaml.snakeyaml.util.Tuple;

import java.io.IOException;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * SimpleTiledModel class ported from <a href="https://github.com/mxgmn/WaveFunctionCollapse/blob/master/SimpleTiledModel.cs">SimpleTiledModel.cs</a>
 * TODO: Add documentation
 */
@Slf4j
public class SimpleTiledModel extends Model{
    @Value("${verbose.wfc.neighbours}")
    private boolean verboseNeighbours;

    private final List<int[]> tiles;
    private int tileSize;
    private final boolean blackBackground;

    private final Map<Integer, Long> globalIds = new HashMap<>();

    public SimpleTiledModel(String name, int width, int height, boolean periodic, boolean blackBackground, Heuristic heuristic, Set<TileInformation> tilesParameter, Set<NeighbourEntity> neighbours, BitmapHelper bitmapHelper) throws IOException {
        this(name, width, height, periodic, blackBackground, heuristic, tilesParameter, neighbours, bitmapHelper, defaultOutPath);
    }

    public SimpleTiledModel(String name, int width, int height, boolean periodic, boolean blackBackground, Heuristic heuristic, Set<TileInformation> tilesParameter, Set<NeighbourEntity> neighbours, BitmapHelper bitmapHelper, String outPath) throws IOException {
        super(width, height, 1, periodic, heuristic, bitmapHelper, outPath);

        this.blackBackground = blackBackground;

        tiles = new ArrayList<>();
        List<String> tileNames = new ArrayList<>();
        List<Double> weightList = new ArrayList<>();

        List<int[]> action = new ArrayList<>();
        Map<String, Integer> firstOccurrence = new HashMap<>();

        for (TileInformation tile : tilesParameter) {
            String tileName = tile.getTileName();

            T = action.size();
            firstOccurrence.put(tileName, T);

            Function<Integer, Integer> rotation = tile.getRotationFunction();
            Function<Integer, Integer> reflection = tile.getReflectionFunction();

            int[][] map = new int[tile.getCardinality()][];
            for (int t = 0; t < tile.getCardinality(); t++) {
                map[t] = new int[8];

                map[t][0] = t;
                map[t][1] = rotation.apply(t);
                map[t][2] = rotation.apply(rotation.apply(t));
                map[t][3] = rotation.apply(rotation.apply(rotation.apply(t)));
                map[t][4] = reflection.apply(t);
                map[t][5] = reflection.apply(rotation.apply(t));
                map[t][6] = reflection.apply(rotation.apply(rotation.apply(t)));
                map[t][7] = reflection.apply(rotation.apply(rotation.apply(rotation.apply(t))));

                for (int s = 0; s < 8; s++){
                    map[t][s] += T;
                }

                action.add(map[t]);
            }

            if (tile.isUnique()){
                for (int t = 0; t < tile.getCardinality(); t++){
                    Tuple<int[][], Long> loaded = bitmapHelper.loadBitmap("%s/%s %d".formatted(name, tileName, t));

                    int[][] bitmapData = loaded._1();
                    this.tileSize = bitmapData.length;
                    int length = tileSize * tileSize;
                    int offset = 0;

                    int[] bitmap = new int[length];
                    for (int[] x : bitmapData){
                        System.arraycopy(x, 0, bitmap, offset, this.tileSize);
                        offset += tileSize;
                    }

                    tiles.add(bitmap);
                    tileNames.add(tile.getTileName() + " " + t);
                    globalIds.put(tiles.size() - 1, loaded._2());
                }
            }
            else {
                Tuple<int[][], Long> loaded = bitmapHelper.loadBitmap("%s/%s".formatted(name, tileName));
                int[][] bitmapData = loaded._1();
                this.tileSize = bitmapData.length;
                int length = tileSize * tileSize;
                int offset = 0;

                int[] bitmap = new int[length];
                for (int[] x : bitmapData){
                    System.arraycopy(x, 0, bitmap, offset, bitmapData.length);
                    offset += tileSize;
                }

                tiles.add(bitmap);
                tileNames.add(tile.getTileName() + 0);
                globalIds.put(tiles.size() - 1, loaded._2());

                for (int t = 1; t < tile.getCardinality(); t++){
                    if (t <= 3) {
                        tiles.add(rotate(tiles.get(T + t - 1), tileSize));
                        globalIds.put(tiles.size() - 1, loaded._2());
                    }
                    if (t >= 4) {
                        tiles.add(reflect(tiles.get(T + t - 4), tileSize));
                        globalIds.put(tiles.size() - 1, loaded._2());
                    }
                    tileNames.add(tile.getTileName() + " " + t);
                }
            }

            for (int t = 0; t < tile.getCardinality(); t++){
                weightList.add(tile.getWeight());
            }
        }

        T = action.size();
        weights = weightList.stream().mapToDouble(Double::doubleValue).toArray();

        propagator = new int[4][][];
        boolean[][][] densePropagator = new boolean[4][][];
        for (int d = 0; d < 4; d++) {
            densePropagator[d] = new boolean[T][];
            propagator[d] = new int[T][];
            for (int t = 0; t < T; t++) {
                densePropagator[d][t] = new boolean[T];
            }
        }

        for (NeighbourEntity leftNeighbour : neighbours) {
            for(NeighbourEntity rightNeighbour : leftNeighbour.getNeighbours()) {
                String[] left = leftNeighbour.getName().split(" ");
                String[] right = rightNeighbour.getName().split(" ");

                int L = action.get(firstOccurrence.get(left[0]))[left.length == 1 ? 0 : Integer.parseInt(left[1])], D = action.get(L)[1];
                int R = action.get(firstOccurrence.get(right[0]))[right.length == 1 ? 0 : Integer.parseInt(right[1])], U = action.get(R)[1];

                densePropagator[0][R][L] = true;
                densePropagator[0][action.get(R)[6]][action.get(L)[6]] = true;
                densePropagator[0][action.get(L)[4]][action.get(R)[4]] = true;
                densePropagator[0][action.get(L)[2]][action.get(R)[2]] = true;

                densePropagator[1][U][D] = true;
                densePropagator[1][action.get(D)[6]][action.get(U)[6]] = true;
                densePropagator[1][action.get(U)[4]][action.get(D)[4]] = true;
                densePropagator[1][action.get(D)[2]][action.get(U)[2]] = true;
            }
        }

        for (int t2 = 0; t2 < T; t2++) {
            for (int t1 = 0; t1 < T; t1++) {
                densePropagator[2][t2][t1] = densePropagator[0][t1][t2];
                densePropagator[3][t2][t1] = densePropagator[1][t1][t2];
            }
        }

        // Original implementation uses List<Integer>[][]
        List<List<List<Integer>>> sparsePropagator = new ArrayList<>();
        for (int d = 0; d < 4; d++) {
            List<List<Integer>> lst = new ArrayList<>();
            sparsePropagator.add(lst);
            for (int t = 0; t < T; t++){
                lst.add(new ArrayList<>());
            }
        }

        for (int d = 0; d < 4; d++) {
            for (int t1 = 0; t1 < T; t1++) {
                List<Integer> sp = sparsePropagator.get(d).get(t1);
                boolean[] tp = densePropagator[d][t1];

                for (int t2 = 0; t2 < T; t2++) {
                    if (tp[t2]) sp.add(t2);
                }

                int ST = sp.size();
                if (ST == 0){
                    if (verboseNeighbours) log.warn("{} has no neighbors in direction {}", tileNames.get(t1), d);
                }
                propagator[d][t1] = new int[ST];
                for (int st = 0; st < ST; st++){
                    propagator[d][t1][st] = sp.get(st);
                }
            }
        }
    }

    /**
     * generates a new bitmap for a tile
     * @param f a function determining a transformation from a 2d input tile
     * @param size the size of the new tile
     * @return the new pattern as int array
     */
    static int[] tile(BiFunction<Integer, Integer, Integer> f, int size){
        int[] result = new int[size * size];
        for(int y = 0; y < size; y++){
            for(int x = 0; x < size; x++){
                result[x + y * size] =  f.apply(x, y);
            }
        }
        return result;
    }

    /**
     * rotates an input bitmap 90°
     * @param array the bitmap to rotate
     * @param size the size of the bitmap
     * @return the rotated bitmap
     */
    static int[] rotate(int[] array, int size){
        return tile((x, y) -> array[size - 1 - y + x * size], size);
    }

    /**
     * reflects an input bitmap on the x-axis
     * @param array the bitmap to reflect
     * @param size the size of the bitmap
     * @return the reflected bitmap
     */
    static int[] reflect(int[] array, int size){
        return tile((x, y) -> array[size - 1 - x + y * size], size);
    }

    @Override
    public void save(String filename) {
        filename += ".png";
        int[] bitmapData = new int[MX * MY * tileSize * tileSize];
        if (observed[0] >= 0){
            for (int x = 0; x < MX; x++){
                for (int y = 0; y < MY; y++){
                    int[] tile = tiles.get(observed[x + y * MX]);
                    for (int dy = 0; dy < tileSize; dy++){
                        for (int dx = 0; dx < tileSize; dx++){
                            bitmapData[x * tileSize + dx + (y * tileSize + dy) * MX * tileSize] = tile[dx + dy * tileSize];
                        }
                    }
                }
            }
        }
        else {
            for (int i = 0; i < wave.length; i++){
                int x = i % MX, y = i / MX;
                if (blackBackground && sumsOfOnes[i] == T){
                    for (int yt = 0; yt < tileSize; yt++){
                        for (int xt = 0; xt < tileSize; xt++){
                            bitmapData[x * tileSize + xt + (y * tileSize + yt) * MX * tileSize] = 255 << 24;
                        }
                    }
                }
                else {
                    boolean[] w = wave[i];
                    double normalization = 1.0 / sumsOfWeights[i];
                    for (int yt = 0; yt < tileSize; yt++){
                        for (int xt = 0; xt < tileSize; xt++){
                            int idi = x * tileSize + xt + (y * tileSize + yt) * MX * tileSize;
                            double r = 0, g = 0, b = 0;
                            for (int t = 0; t < T; t++){
                                if (w[t]){
                                    int argb = tiles.get(t)[xt + yt * tileSize];
                                    r += ((argb & 0xff0000) >> 16) * weights[t] * normalization;
                                    g += ((argb & 0xff00) >> 8) * weights[t] * normalization;
                                    b += ((argb & 0xff)) * weights[t] * normalization;
                                }
                            }

                            bitmapData[idi] = (0xff000000 | (int) r << 16 | (int) g << 8 | (int) b);
                        }
                    }
                }
            }
        }
        int[][] bitmap = new int[MY * tileSize][MX * tileSize];
        int prev = 0;
        int counter = 0;
        for (int pack = MX * tileSize; counter < MY * tileSize ;pack += MX * tileSize){
            System.arraycopy(bitmapData, prev, bitmap[counter], 0, MX * tileSize);
            counter++;
            prev = pack;
        }
        try {
            bitmapHelper.saveBitmap(bitmap, MX * tileSize, MY * tileSize, filename, outPath);
        } catch (IOException e) {
            log.error("Failed to save bitmap {}. Error: {}", filename, e.getMessage());
        }

        saveIds(filename);
    }

    //Custom Method

    /**
     * saves the IDs of the tiles to a file
     * @param filename the name of the file
     */
    private void saveIds(String filename) {
        filename += ".txt";
        if (observed[0] >= 0) {
            int[][] ids = new int[MY][MX];
            for (int y = 0; y < MY; y++) {
                System.arraycopy(observed, y * MX, ids[y], 0, MX);
            }
            bitmapHelper.saveIdMap(getGlobalIds(ids), MX, MY, filename);
        }
        else {
            bitmapHelper.saveIdMap(new long[][][] {{{-1}}}, 1, 1, filename);
        }
    }

    // Custom Method

    /**
     * resolves local IDs (indices) to global IDs (e.g. Image-IDs in the IdEntry Database) in an 2D Grid
     * @param ids the IDs to resolve
     * @return the resolved IDs in a 2D Grid
     */
    private long[][][] getGlobalIds(int[][] ids) {
        long[][][] globalIds = new long[MY][MX][1];
        for (int y = 0; y < MY; y++) {
            for (int x = 0; x < MX; x++) {
                globalIds[y][x] = new long[]{this.globalIds.get(ids[y][x])};
            }
        }
        return globalIds;
    }
}
