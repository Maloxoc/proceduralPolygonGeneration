// Copyright (C) 2016 Maxim Gumin, The MIT License (MIT)

package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper;

import java.awt.*;
import java.util.Arrays;
import java.util.Map;

/**
 * Helper class ported from <a href="https://github.com/mxgmn/WaveFunctionCollapse/blob/master/Helper.cs">Helper.cs</a>
 * Utility class providing helper methods for common operations.
 */
public final class Helper {

    private Helper() {     //no instantiation
    }

    /**
     * Selects a random index based on the provided weights and a random value
     * @param weights Array of weights for each index.
     * @param r Random value between [0, 1].
     * @return The selected index based on the weights.
     */
    public static int random(double[] weights, double r){
        double sum = Arrays.stream(weights).sum();
        double threshold = r * sum;

        double partialSum = 0;
        for (int i = 0; i < weights.length; i++) {
            partialSum += weights[i];
            if (partialSum > threshold) return i;
        }

        return 0;
    }

    /**
     * Fills a Map mapping Longs to RGB-Values
     * @param colourMap the map to fill
     */
    public static void fillColourMap(Map<Long, Integer> colourMap){
        int n = colourMap.size();
        Color[] colors = new Color[n];

        float separation = 1.0f / n;
        for (int i = 0; i < n; i++){
            float h = separation * i;
            colors[i] = Color.getHSBColor(h, 1, 1);
        }

        int counter = 0;
        for (Long id : colourMap.keySet()){
            colourMap.put(id, colors[counter++].getRGB());
        }
    }
}
