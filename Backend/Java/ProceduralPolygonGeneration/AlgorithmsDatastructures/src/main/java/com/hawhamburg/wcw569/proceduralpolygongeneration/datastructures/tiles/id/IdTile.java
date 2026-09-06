package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.annotations.PublicMethodGetter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.annotations.PublicMethodSetter;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents Tiles by nothing but an arbitrary ID.
 */
public class IdTile {
    private final long id;
    private double weight;

    private final Map<IdTile, AtomicInteger> neighboursUp;      //counts how many times a neighbor is above this tile
    private final Map<IdTile, AtomicInteger> neighboursRight;   //counts how many times a neighbor is to the right of this tile
    private final Map<IdTile, AtomicInteger> neighboursDown;    //counts how many times a neighbor is below this tile
    private final Map<IdTile, AtomicInteger> neighboursLeft;    //counts how many times a neighbor is to the left of this tile

    IdTile(long id) {
        this.id = id;
        this.weight = 1.0;
        this.neighboursUp = new HashMap<>();
        this.neighboursRight = new HashMap<>();
        this.neighboursLeft = new HashMap<>();
        this.neighboursDown = new HashMap<>();
    }

    /**
     * increments the counter for a neighbor to a specific direction or sets it, if it was not added before
     *  0
     * 3#1
     *  2
     * @param direction 0 -> up; 1 -> right; 2 -> down; 3 -> left
     * @param neighbour the Neighbor to add
     */
    //TODO: public?
    void addNeighbour(int direction, IdTile neighbour){
        Map<IdTile, AtomicInteger> directedNeighbours = getNeighbours(direction);
        directedNeighbours.putIfAbsent(neighbour, new AtomicInteger(0));
        directedNeighbours.get(neighbour).incrementAndGet();
    }

    /**
     * returns the neighbors this tile has in a certain direction
     *  0
     * 3#1
     *  2
     * @param direction 0 -> up; 1 -> right; 2 -> down; 3 -> left
     */
    public Map<IdTile, AtomicInteger> getNeighbours(int direction){
        return switch (direction){
            case 0 -> this.neighboursUp;
            case 1 -> this.neighboursRight;
            case 2 -> this.neighboursDown;
            case 3 -> this.neighboursLeft;
            default -> throw new IllegalArgumentException("Invalid direction");
        };
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof IdTile idTile)) return false;
        return getId() == idTile.getId();
    }

    @Override
    public int hashCode() {
        return Long.hashCode(getId());
    }

    /**
     * Getter
     * @return id
     */
    @PublicMethodGetter
    public long getId() {
        return id;
    }

    /**
     * Getter
     * @return weight
     */
    @PublicMethodGetter
    public double getWeight() {
        return weight;
    }

    /**
     * Setter
     * @param weight new weight
     */
    @PublicMethodSetter
    public void setWeight(double weight) {
        this.weight = weight;
    }
}
