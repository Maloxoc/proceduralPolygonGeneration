package com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.conversion;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;

import java.util.Arrays;

/**
 * Helps scale Arrays of double or similar values
 */
public class ScaleUtils {

    /**
     * Finds the highest number in a double Array
     * @param numbers the double array to search
     * @return the highest number in the array
     */
    public static double max(double[] numbers){
        if (numbers == null || numbers.length == 0) return 0;
        return Arrays.stream(numbers).max().getAsDouble();
    }

    /**
     * scales the double array with a specified scalar
     * @param numbers the array to scale
     * @param value the scalar
     * @return the scaled array
     */
    public static double[] scale(double[] numbers, double value){
        if (numbers == null) return null;
        return Arrays.stream(numbers).map(n -> n * value).toArray();
    }

    /**
     * scales the Vector2D array with a specified scalar
     * @param vectors the array to scale
     * @param value the scalar
     * @return the scaled array
     */
    public static Vector2D[] scale(Vector2D[] vectors, double value){
        if (vectors == null) return null;
        return Arrays.stream(vectors).map(v -> v.mul(value)).toArray(Vector2D[]::new);
    }

    /**
     * Normalizes each vector in the array
     * @param vectors the vector array to normalize
     * @return the normalized Vector array
     */
    public static Vector2D[] normalize(Vector2D[] vectors){
        if (vectors == null) return null;
        return Arrays.stream(vectors).map(Vector2D::normalize).toArray(Vector2D[]::new);
    }
}
