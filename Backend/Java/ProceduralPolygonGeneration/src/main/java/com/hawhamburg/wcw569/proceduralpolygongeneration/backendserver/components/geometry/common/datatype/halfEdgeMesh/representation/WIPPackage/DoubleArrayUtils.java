package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.WIPPackage;

import java.util.Arrays;

public class DoubleArrayUtils {
    public static double max(double[] numbers){
        if (numbers == null || numbers.length == 0) return 0;
        return Arrays.stream(numbers).max().getAsDouble();
    }

    public static double[] scale(double[] numbers, double value){
        if (numbers == null) return null;
        return Arrays.stream(numbers).map(n -> n * value).toArray();
    }

}
