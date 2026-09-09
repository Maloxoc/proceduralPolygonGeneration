package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.representation.WIPPackage;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;

import java.util.Arrays;

//TODO: rename
class DoubleArrayUtils {
    static double max(double[] numbers){
        if (numbers == null || numbers.length == 0) return 0;
        return Arrays.stream(numbers).max().getAsDouble();
    }

    static double[] scale(double[] numbers, double value){
        if (numbers == null) return null;
        return Arrays.stream(numbers).map(n -> n * value).toArray();
    }

    static Vector2D[] scale(Vector2D[] vectors, double value){
        if (vectors == null) return null;
        return Arrays.stream(vectors).map(v -> v.mul(value)).toArray(Vector2D[]::new);
    }
}
