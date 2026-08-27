package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;

import java.io.Serializable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Helper-Class that rounds float and double values toward a given amount of decimals. Keeps track of its own instances
 */
public class Rounder implements Serializable {
    private static final Map<Integer, Rounder> instances = new ConcurrentHashMap<>();

    private final double decimalPrecisionMultiplier;
    private Rounder(int decimalPrecision) {
        this.decimalPrecisionMultiplier = Math.pow(10, decimalPrecision);
    }

    public static Rounder get(int decimalPrecision){
        return Rounder.instances.computeIfAbsent(decimalPrecision, k -> new Rounder(decimalPrecision));
    }

    /**
     * Rounds a value toward the initially specified precision
     * @param value the value to round
     * @return the rounded value
     */
    public double round(double value){
        return (double) Math.round(value * this.decimalPrecisionMultiplier) / this.decimalPrecisionMultiplier;
    }

    /**
     * Rounds a Vector toward the initially specified precision
     * @param value the value to round
     * @return the rounded value
     */
    public Vector2D round(Vector2D value){
        return new Vector2D(round(value.x()), round(value.y()));
    }
}
