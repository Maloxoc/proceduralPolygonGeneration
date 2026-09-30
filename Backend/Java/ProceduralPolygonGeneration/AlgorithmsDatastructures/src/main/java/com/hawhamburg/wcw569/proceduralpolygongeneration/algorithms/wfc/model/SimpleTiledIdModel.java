// Copyright (C) 2016 Maxim Gumin, The MIT License (MIT)

package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.Helper;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTileManager;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.bitmap.BitmapMapIO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.idmap.IdMapIO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicConstructor;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/**
 * SimpleTiledIdModel class ported from <a href="https://github.com/mxgmn/WaveFunctionCollapse/blob/master/SimpleTiledModel.cs">SimpleTiledModel.cs</a>
 * Implements the simple tiled WFC Model but only for ID maps, not Bitmaps
 */

@PublicClass
public class SimpleTiledIdModel extends Model{
    private final Map<Long, Integer> firstOccurrence;

    @PublicConstructor
    public SimpleTiledIdModel(int width, int height, boolean periodic, Heuristic heuristic, Set<IdTile> tilesParameter){
        super(width, height, 1, periodic, heuristic);

        List<Double> weightList = new ArrayList<>();
        firstOccurrence = new HashMap<>();

        for (IdTile tile : tilesParameter) {
            long tileId = tile.getId();
            firstOccurrence.put(tileId, T++);
            weightList.add(tile.getWeight());
        }

        weights = weightList.stream().mapToDouble(Double::doubleValue).toArray();

        propagator = new int[4][][];

        //densePropagator[0] = horizontal constraints (l/r); densePropagator[1] = vertical constraints (u/d)
        boolean[][][] densePropagator = new boolean[4][][];
        for (int d = 0; d < 4; d++) {
            densePropagator[d] = new boolean[T][];
            propagator[d] = new int[T][];
            for (int t = 0; t < T; t++) {
                densePropagator[d][t] = new boolean[T];
            }
        }

        for (IdTile tile : tilesParameter) {
            int idx = firstOccurrence.get(tile.getId());

            for (IdTile n : tile.getNeighbours(IdTileManager.Direction.UP).keySet()){
                densePropagator[1][idx][firstOccurrence.get(n.getId())] = true;
            }

            for (IdTile n : tile.getNeighbours(IdTileManager.Direction.DOWN).keySet()){
                densePropagator[1][firstOccurrence.get(n.getId())][idx] = true;
            }

            for (IdTile n : tile.getNeighbours(IdTileManager.Direction.LEFT).keySet()){
                densePropagator[0][idx][firstOccurrence.get(n.getId())] = true;
            }

            for (IdTile n : tile.getNeighbours(IdTileManager.Direction.RIGHT).keySet()){
                densePropagator[0][firstOccurrence.get(n.getId())][idx] = true;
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
                propagator[d][t1] = new int[ST];
                for (int st = 0; st < ST; st++){
                    propagator[d][t1][st] = sp.get(st);
                }
            }
        }
    }

    @Override
    public void save(String filename, Path path) throws IOException {
        long[][][] idData = new long[this.MY][this.MX][];
        if (observed[0] >= 0){
            for (int y = 0; y < MY; y++){
                for (int x = 0; x < MX; x++){
                    idData[y][x] = new long[]{observed[y * MX + x]};
                }
            }
        }
        else {
            for (int i = 0; i < wave.length; i++){
                int x = i % MX, y = i / MX;
                if (sumsOfOnes[i] == T){
                    idData[y][x] = new long[]{observed[y * MX + x]};
                }
                else {
                    boolean[] w = wave[i];
                    List<Integer> possibleIdsList = new ArrayList<>();
                    for (int t = 0; t < T; t++){
                        if (w[t]){
                            possibleIdsList.add(t);
                        }
                    }

                    long[] possibleIds = new long[possibleIdsList.size()];
                    for (int t = 0; t < possibleIds.length; t++){
                        possibleIds[t] = possibleIdsList.get(t);
                    }

                    idData[y][x] = possibleIds;
                }
            }
        }

        int[][] bitmap = generateBitmapFromIds(idData);
        try {
            IdMapIO.save(idData, path, filename);
            BitmapMapIO.save(bitmap, path, filename);
        } catch (IOException e) {
            throw new IOException("Failed to save bitmap %s".formatted(filename), e);
        }
    }

    /**
     * Generates a simple BitMap from an IDMap.
     * @param idData the IDs to transform into a bitmap
     * @return a bitmap with distinct colors for each ID
     */
    private int[][] generateBitmapFromIds(long[][][] idData){
        Map<Long, Integer> colourMap = new HashMap<>();
        for (long[][] y : idData){
            for (long[] x : y){
                for (long ids : x){
                    colourMap.put(ids, 0);
                }
            }
        }

        Helper.fillColourMap(colourMap);

        int[][] bitmap = new int[MY][MX];
        for (int y = 0; y < MY; y++){
            for (int x = 0; x < MX; x++){
                double r = 0, g = 0, b = 0;

                double normalization = 1.0 / idData[y][x].length;
                for (long id : idData[y][x]) {
                    int argb = colourMap.get(id);

                    r += ((argb & 0xff0000) >> 16) * normalization;
                    g += ((argb & 0xff00) >> 8) * normalization;
                    b += ((argb & 0xff)) * normalization;
                }

                bitmap[y][x] = (0xff000000 | (int) r << 16 | (int) g << 8 | (int) b);
            }
        }

        return bitmap;
    }

    /**
     * Added, not part of original implementation
     * Observes a specified state on a specified node characterized with x and y coordinates
     * @param x the x coordinate
     * @param y the y coordinate
     * @param id the id of the state to observe
     */
    public void observe(int x, int y, long id){
        int index = firstOccurrence.getOrDefault(id, -1);
        if (index < 0 || index >= T) return;
        if (wave == null) init();
        int node = MX * y + x;
        boolean[] w = wave[node];

        for (int t = 0; t < T; t++) distribution[t] = w[t] ? weights[t] : 0.0;
        for (int t = 0; t < T; t++) if (w[t] != (t == index)) ban(node, t);
    }
}
