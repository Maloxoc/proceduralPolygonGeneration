package com.hawhamburg.wcw569.proceduralpolygongeneration.datastore;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.Symmetry;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.Triple;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;

import java.util.Objects;
import java.util.function.Function;

/**
 * Represents a Tile used in the simple-tiled WFC model.
 * Consists of {@link Tile} and its metadata.
 * Separate implementation because symmetryFunctions relies on Tile-data which is not set by default
 */
@PublicClass
public class TileInformation {
    private final Tile entity;

    private final Function<Integer, Integer> rotationFunction;
    private final Function<Integer, Integer> reflectionFunction;
    private final int cardinality;

    public TileInformation(Tile entity) {
        this.entity = entity;

        Triple<Function<Integer, Integer>, Function<Integer, Integer>, Integer> symmetryFunctions = calculateSymmetryFunctions();
        this.rotationFunction = symmetryFunctions.getFirst();
        this.reflectionFunction = symmetryFunctions.getSecond();
        this.cardinality = symmetryFunctions.getThird();

    }

    /**
     * calculates the symmetry functions
     * @return a rotation and reflection function for the tiles neighbors and the cardinality.
     */
    private Triple<Function<Integer, Integer>, Function<Integer, Integer>, Integer> calculateSymmetryFunctions(){
        Function<Integer, Integer> a, b; // A is 90 degrees rotation, B is reflection
        int cardinality;

        switch (getSymmetry()){
            case L -> {
                cardinality = 4;
                a = i -> (i + 1) % 4;
                b = i -> i % 2 == 0 ? i + 1 : i - 1;
            }
            case T -> {
                cardinality = 4;
                a = i -> (i + 1) % 4;
                b = i -> i % 2 == 0 ? i : 4 - i;
            }
            case I -> {
                cardinality = 2;
                a = i -> 1 - i;
                b = i -> i;
            }
            case DIAGONAL ->  {
                cardinality = 2;
                a = i -> 1 - i;
                b = i -> 1 - i;
            }
            case F -> {
                cardinality = 8;
                a = i -> i < 4 ? (i + 1) % 4 : 4 + (i - 1) % 4;
                b = i -> i < 4 ? i + 4 : i - 4;
            }
            default -> {
                cardinality = 1;
                a = i -> i;
                b = i -> i;
            }
        }

        return new Triple<>(a, b, cardinality);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof TileInformation tileInformation)) return false;
        return getCardinality() == tileInformation.getCardinality() && Objects.equals(getTileName(), tileInformation.getTileName()) && getSymmetry() == tileInformation.getSymmetry();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getTileName(), getSymmetry(), getCardinality());
    }

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@ GETTER + SETTER @@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    public String getTileName(){
        return getEntity().getTileName();
    }

    private Symmetry getSymmetry(){
        return getEntity().getSymmetry();
    }

    public double getWeight(){
        return getEntity().getWeight();
    }

    public boolean isUnique(){
        return getEntity().isUniqueField();
    }

    private Tile getEntity() {
        return entity;
    }

    public Function<Integer, Integer> getRotationFunction() {
        return rotationFunction;
    }

    public Function<Integer, Integer> getReflectionFunction() {
        return reflectionFunction;
    }

    public int getCardinality() {
        return cardinality;
    }
}
