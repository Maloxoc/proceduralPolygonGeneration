package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.datatypes;

import lombok.Getter;
import org.jgrapht.alg.util.Triple;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

@Getter
public class Tile {

    private final String tileName;
    private final Symmetry symmetry;
    private final Function<Integer, Integer> rotationFunction;
    private final Function<Integer, Integer> reflectionFunction;
    private final int cardinality;
    private final boolean unique;
    private final double weight;
    private final Set<Tile> rightNeighbours;

    Tile(String tileName) {
        this(tileName, 1.0, false, Symmetry.NONE);
    }

    Tile(String tileName, boolean unique) {
        this(tileName, 1.0, unique, Symmetry.NONE);
    }

    Tile(String tileName, Symmetry symmetry) {
        this(tileName, 1.0, false, symmetry);
    }

    Tile(String tileName, double weight) {
        this(tileName, weight, false, Symmetry.NONE);
    }

    Tile(String tileName, boolean unique, Symmetry symmetry) {
        this(tileName, 1.0, unique, symmetry);
    }

    Tile(String tileName, double weight, Symmetry symmetry) {
        this(tileName, weight, false, symmetry);
    }

    Tile(String tileName, double weight, boolean unique) {
        this(tileName, weight, unique, Symmetry.NONE);
    }

    Tile(String tileName, double weight, boolean unique, Symmetry symmetry) {
        this.tileName = tileName;
        this.symmetry = symmetry;
        Triple<Function<Integer, Integer>, Function<Integer, Integer>, Integer> symmetryFunctions = getSymmetryFunctions();
        this.rotationFunction = symmetryFunctions.getFirst();
        this.reflectionFunction = symmetryFunctions.getSecond();
        this.cardinality = symmetryFunctions.getThird();
        this.unique = unique;

        this.weight = weight;
        this.rightNeighbours = new HashSet<>();
    }

    private Triple<Function<Integer, Integer>, Function<Integer, Integer>, Integer> getSymmetryFunctions(){
        Function<Integer, Integer> a, b; // a is 90 degrees rotation, b is reflection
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

        return Triple.of(a, b, cardinality);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Tile tile)) return false;
        return getCardinality() == tile.getCardinality() && Objects.equals(getTileName(), tile.getTileName()) && getSymmetry() == tile.getSymmetry();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getTileName(), getSymmetry(), getCardinality());
    }

    public void addRightNeighbour(Tile tile){
        rightNeighbours.add(tile);
    }
}
