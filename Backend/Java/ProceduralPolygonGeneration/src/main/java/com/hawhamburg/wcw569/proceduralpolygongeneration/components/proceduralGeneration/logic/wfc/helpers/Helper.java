package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.helpers;

/**
 * Helper class ported from <a href="https://github.com/mxgmn/WaveFunctionCollapse/blob/master/Helper.cs">Helper.cs</a>
 */
public class Helper {
    public static int random(double[] weights, double r){
        double sum = 0;
        for (double weight : weights) {
            sum += weight;
        }

        double threshold = r * sum;

        double partialSum = 0;
        for (int i = 0; i < weights.length; i++) {
            partialSum += weights[i];
            if (partialSum > threshold) return i;
        }

        return 0;
    }

    public static long toPower(int a, int n){
        long product = 1;
        for (int i = 0; i < n; i++) {
            product *= a;
        }
        return product;
    }
}
