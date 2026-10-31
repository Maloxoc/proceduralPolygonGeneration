package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.CircularTreeMap;

import java.util.Iterator;
import java.util.List;
import java.util.NavigableMap;
import java.util.Objects;

/**
 * Represents a Vertex with direction-stubs that can be connected to
 */
public class DirectionOrientedTile {
    private static final double EQUALITY_THRESHOLD = 1e-5;

    private final double weight;
    private final NavigableMap<Double, DirectionOrientedTile> directionStubs;

    DirectionOrientedTile(List<Double> directions){
        this(directions, 1);
    }

    DirectionOrientedTile getClearInstance(){
        return new DirectionOrientedTile(this.directionStubs.keySet().stream().toList(), this.weight);
    }

    private DirectionOrientedTile(List<Double> directions, double weight){
        this.weight = weight;
        this.directionStubs = new CircularTreeMap<>();

        for (Double direction : directions){
            this.directionStubs.put(direction, null);
        }

        for (Double direction : this.directionStubs.keySet()){
            System.out.println(direction);
        }
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DirectionOrientedTile other)) return false;

        if (this.directionStubs.size() != other.directionStubs.size()) return false;

        Iterator<Double> iterator = other.directionStubs.keySet().iterator();
        for (Double direction : this.directionStubs.keySet()){
            if (Math.abs(direction - iterator.next()) > EQUALITY_THRESHOLD) return false;
        }

        return true;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.directionStubs);
    }

}
