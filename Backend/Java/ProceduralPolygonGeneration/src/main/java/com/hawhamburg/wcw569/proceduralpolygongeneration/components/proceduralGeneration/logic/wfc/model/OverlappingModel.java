// Copyright (C) 2016 Maxim Gumin, The MIT License (MIT)

package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.helpers.BitmapHelper;
import lombok.extern.slf4j.Slf4j;
import org.yaml.snakeyaml.util.Tuple;

import java.io.IOException;
import java.util.*;
import java.util.function.BiFunction;

/**
 * OverlappingModel class ported from <a href="https://github.com/mxgmn/WaveFunctionCollapse/blob/master/OverlappingModel.cs">OverlappingModel.cs</a>
 * TODO: Add more documentation, e.g. Algorithm parts and where they can be found
 */
@Slf4j
public class OverlappingModel extends Model{
    private final List<byte[]> patterns;
    private final List<Integer> colors;

    public OverlappingModel(String name, int N, int width, int height, boolean periodicInput, boolean periodic, int symmetry, boolean ground, Heuristic heuristic, BitmapHelper bitmapHelper) throws IOException {
        this(name, N, width, height, periodicInput, periodic, symmetry, ground, heuristic, bitmapHelper, "wfc/out/");
    }

    public OverlappingModel(String name, int N, int width, int height, boolean periodicInput, boolean periodic, int symmetry, boolean ground, Heuristic heuristic, BitmapHelper bitmapHelper, String outPath) throws IOException {
        super(width, height, N, periodic, heuristic, bitmapHelper, outPath);

        Tuple<int[][], Long> loaded = bitmapHelper.loadBitmap(name);
        int[][] bitmapData = loaded._1();
        int SX = bitmapData[0].length;
        int SY = bitmapData.length;
        int length = SX * SY;
        int offset = 0;

        int[] bitmap = new int[length];
        for (int[] x : bitmapData){
            System.arraycopy(x, 0, bitmap, offset, SX);
            offset += SX;
        }

        byte[] sample = new byte[bitmap.length];
        colors = new ArrayList<>();
        for (int i = 0; i < sample.length; i++){
            int color = bitmap[i];
            int k = 0;
            for (; k < colors.size(); k++){
                if (colors.get(k) == color){
                    break;
                }
            }
            if (k == colors.size()){
                colors.add(color);
            }
            sample[i] = (byte) k;
        }

        patterns = new ArrayList<>();
        Map<Long, Integer> patternIndices = new HashMap<>();
        List<Double> weightList = new ArrayList<>();

        int C = colors.size();
        int xmax = periodicInput ? SX : SX - N + 1;
        int ymax = periodicInput ? SY : SY - N + 1;

        for (int y = 0; y < ymax; y++){
            for (int x = 0; x < xmax; x++){
                byte[][] ps = new byte[8][];
                final int fx = x, fy = y;

                ps[0] = pattern((dx, dy) -> sample[(fx + dx) % SX + (fy + dy) % SY * SX], N);
                ps[1] = reflect(ps[0], N);
                ps[2] = rotate(ps[0], N);
                ps[3] = reflect(ps[2], N);
                ps[4] = rotate(ps[2], N);
                ps[5] = reflect(ps[4], N);
                ps[6] = rotate(ps[4], N);
                ps[7] = reflect(ps[6], N);

                for (int k = 0; k < symmetry; k++){
                    byte[] p = ps[k];
                    long h = hash(p, C);
                    if (patternIndices.containsKey(h)){
                        int index = patternIndices.get(h);
                        weightList.set(index, weightList.get(index) + 1);
                    }
                    else{
                        patternIndices.put(h, weightList.size());
                        weightList.add(1.0);
                        patterns.add(p);
                    }
                }
            }
        }

        weights = weightList.stream().mapToDouble(Double::doubleValue).toArray();
        T = weights.length;
        this.ground = ground;

        propagator = new int[4][][];
        for (int d = 0; d < 4; d++){
            propagator[d] = new int[T][];
            for (int t = 0; t < T; t++){
                List<Integer> list = new ArrayList<>();
                for (int t2 = 0; t2 < T; t2++){
                    if (agrees(patterns.get(t), patterns.get(t2), dx[d], dy[d], N)){
                        list.add(t2);
                    }
                }
                propagator[d][t] = new int[list.size()];
                for (int c = 0; c < list.size(); c++){
                    propagator[d][t][c] = list.get(c);
                }
            }
        }
    }

    @Override
    public void save(String filename) {
        int [] bitmap = new int[MX * MY];
        if (observed[0] >= 0){
            for (int y = 0; y < MY; y++){
                int dy = y < MY - N + 1 ? 0 : N - 1;
                for (int x = 0; x < MX; x++){
                    int dx = x < MX - N + 1 ? 0 : N - 1;
                    bitmap[x + y * MX] = colors.get(patterns.get(observed[x - dx + (y - dy) * MX])[dx + dy * N]);
                }
            }
        }
        else {
            for (int i = 0; i < wave.length; i++){
                int contributors = 0, r = 0, g  = 0, b = 0;
                int x = i % MX, y = i / MX;
                for (int dy = 0; dy < N; dy++) {
                    for (int dx = 0; dx < N; dx++) {
                        int sx = x - dx;
                        if (sx < 0) sx += MX;

                        int sy = y - dy;
                        if (sy < 0) sy += MY;

                        int s = sx + sy * MX;
                        if (!periodic && (sx + N > MX || sy + N > MY || sx < 0 | sy < 0)) continue;
                        for (int t = 0; t < T; t++) {
                            if (wave[s][t]) {
                                contributors++;
                                int argb = colors.get(patterns.get(t)[dx + dy * N]);
                                r += (argb & 0xff0000) >> 16;
                                g += (argb & 0x00ff00) >> 8;
                                b += (argb & 0x0000ff);
                            }
                        }
                    }
                }
                bitmap[i] =  (0xff000000 | ((r / contributors) << 16) | ((g / contributors) << 8) | b / contributors);
            }
        }

        int[][] bitmapData = new int[MY][MX];
        int prev = 0;
        int counter = 0;
        for (int pack = MX; counter < MY; pack += MX){
            System.arraycopy(bitmap, prev, bitmapData[counter], 0, MX);
            counter++;
            prev = pack;
        }
        try {
            bitmapHelper.saveBitmap(bitmapData, MX, MY, filename, outPath);
        } catch (IOException e) {
            log.error("Failed to save bitmap {}. Error: {}", filename, e.getMessage());
        }
    }

    /**
     * generates a new pattern
     * @param function a function determining a transformation from a 2d input pattern
     * @param N the size of the new pattern
     * @return the new pattern as byte array
     */
    private static byte[] pattern(BiFunction<Integer, Integer, Byte> function, int N) {
        byte[] result = new byte[N * N];
        for (int y = 0; y < N; y++){
            for (int x = 0; x < N; x++){
                result[x + y * N] = function.apply(x, y);
            }
        }
        return result;
    }

    /**
     * rotates an input pattern 90°
     * @param p the pattern to rotate
     * @param N the size of the pattern
     * @return the rotated pattern
     */
    static byte[] rotate(byte[] p, int N){
        return pattern((x, y) -> p[N - 1 - y + x * N], N);
    }

    /**
     * reflects an input pattern on the x-axis
     * @param p the pattern to reflect
     * @param N the size of the pattern
     * @return the reflected pattern
     */
    static byte[] reflect(byte[] p, int N){
        return pattern((x, y) -> p[N - 1 - x + y * N], N);
    }

    /**
     * calculates a hash value for a pattern p
     * @param p the pattern
     * @param c an integer base
     * @return the hash
     */
    static long hash(byte[] p, int c){
        long result = 0, power = 1;
        for (int i = 0; i < p.length; i++){
            result += (p[p.length - 1 - i] & 0xFFL) * power;    // Java bytes are signed
            power *= c;
        }

        return result;
    }

    /**
     * checks, if 2 patterns with an offset are compatible with another
     * @param p1 the first pattern
     * @param p2 the second pattern
     * @param dx the offset in x direction
     * @param dy the offset in y direction
     * @param N the pattern size
     * @return true if compatible, false otherwise
     */
    private static boolean agrees(byte[] p1, byte[] p2, int dx, int dy, int N){
        int xmin = Math.max(dx, 0), xmax = dx < 0 ? dx + N : N, ymin = Math.max(dy, 0), ymax = dy < 0 ? dy + N : N;
        for (int y = ymin; y < ymax; y++) {
            for (int x = xmin; x < xmax; x++) {
                if (p1[x + N * y] != p2[x - dx + N * (y - dy)]) return false;
            }
        }
        return true;
    }

    /**
     * Not implemented and therefore hollowed out
     * @param filename the name of the file
     */
    @Override
    public void saveIds(String filename){
    }
}
