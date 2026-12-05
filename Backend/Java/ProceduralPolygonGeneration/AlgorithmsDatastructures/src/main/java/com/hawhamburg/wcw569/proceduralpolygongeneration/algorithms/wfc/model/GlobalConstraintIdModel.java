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
    private double outerAngleSum = 0.0;
    private double currentAngle = 0.0;


    public GlobalConstraintIdModel(int width, boolean completePolygon, Set<IdTile> tilesParameter, NumberIdDictionary directions){
        super(width, 1, completePolygon, Heuristic.SCANLINE, tilesParameter);
        this.directions = directions;
    }

    @Override
    void observe(int node, Random random){
        boolean[] w = wave[node];
        for (int t = 0; t < T; t++) distribution[t] = getWeight(w, t);

        int r = Helper.random(distribution, random.nextDouble());

        this.outerAngleSum += getOuterAngle(r);
        this.currentAngle = directions.getValue(r);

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
        double possibleSum = outerAngleSum + getOuterAngle(t);

        if (w[t]) return weights[t] * easeOut(possibleSum);
        else return 0.0;
    }

    /**
     * Calculates the outer angle
     * @param t the id of the direction to use next
     * @return the outer angle between the current and next direction
     */
    private double getOuterAngle(int t) {
        double nextAngle = directions.getValue(t);
        if (nextAngle < currentAngle) nextAngle += Math.TAU;
        return nextAngle - currentAngle - Math.PI;
    }

    /**
     * Clamps the possible direction between 0 and 1. If it exits the safe are (-360° - 360°), the weight begins to drop quadratically
     * @param possibleDirection the possibleDirection to clamp between 0 and 1
     * @return the clamped possibleDirection
     */
    private static double easeOut(double possibleDirection){
        possibleDirection = Math.abs(possibleDirection);
        if (possibleDirection <= Math.TAU) return 1;
        if (possibleDirection <= 2 * Math.TAU) {
            double divergence = 1 - ((Math.abs(possibleDirection) - Math.TAU) / Math.TAU);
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

    @Override
    public boolean run(int seed, int limit){
        outerAngleSum = 0.0;
        currentAngle = 0.0;
        return super.run(seed, limit);
    }
}