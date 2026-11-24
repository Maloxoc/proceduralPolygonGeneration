// Copyright (C) 2016 Maxim Gumin, The MIT License (MIT)

package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.Helper;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary.NumberIdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;

import java.util.Random;
import java.util.Set;

/**
 * Model class ported from <a href="https://github.com/mxgmn/WaveFunctionCollapse/blob/master/Model.cs">Model.cs</a>
 */
@PublicClass
public class GlobalConstraintIdModel extends SimpleTiledIdModel {
    private final NumberIdDictionary directions;
    private double currentDirection = 0.0;
    private double startDirection = Double.NaN;


    public GlobalConstraintIdModel(int width, boolean completePolygon, Heuristic heuristic, Set<IdTile> tilesParameter, NumberIdDictionary directions){
        super(width, 1, completePolygon, heuristic, tilesParameter);
        this.directions = directions;
    }

    @Override
    void observe(int node, Random random){
        boolean[] w = wave[node];
        for (int t = 0; t < T; t++) distribution[t] = getWeight(w, t);

        int r = Helper.random(distribution, random.nextDouble());

        double nextDirection = directions.getValue(r);
        if (Double.isNaN(startDirection)) startDirection = nextDirection;
        this.currentDirection += nextDirection - Math.PI;

        for (int t = 0; t < T; t++) {
            if (conditionFunction(w, r, t)) ban(node, t);
        }
    }

    /**
     * Calculates the weight f
     * @param w an excerpt from the wave
     * @param t the id of the element to calculate the weight for
     * @return the weight of the element represented by t
     */
    private double getWeight(boolean[] w, int t) {
        double possibleDirection = currentDirection + directions.getValue(t) - Math.PI;
        if (!Double.isNaN(this.startDirection)) possibleDirection += this.startDirection;

        if (w[t]) return weights[t] * easeOut(possibleDirection);
        else return 0.0;
    }

    /**
     * Clamps the possible direction between 0 and 1. If it exits the safe are (-360° - 360°), the weight begins to drop quadratically
     * @param possibleDirection the possibleDirection to clamp between 0 and 1
     * @return the clamped possibleDirection
     */
    private static double easeOut(double possibleDirection){
        possibleDirection = Math.abs(possibleDirection);
        if (possibleDirection <= Math.PI) return 1;
        if (possibleDirection <= Math.TAU) {
            double divergence = 1 - ((Math.abs(possibleDirection) - Math.PI) / Math.PI);
            return divergence * divergence;
        }
        else return 0;
    }

    /**
     * checks, if the element t has to be banned from w
     * @param w an excerpt from the wave
     * @param r the index of the current cell
     * @param t the id of the current element
     * @return true, if the element must be banned, false otherwise
     */
    private boolean conditionFunction(boolean[] w, int r, int t) {
        return w[t] != (t == r);
    }
}