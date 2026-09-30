package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethodGetter;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents Tiles by nothing but an arbitrary ID.
 */
@PublicClass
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
     * @param direction the {@link IdTileManager.Direction}
     * @param neighbour the Neighbor to add
     */
    void addNeighbour(IdTileManager.Direction direction, IdTile neighbour){
        Map<IdTile, AtomicInteger> directedNeighbours = getNeighbours(direction);
        directedNeighbours.putIfAbsent(neighbour, new AtomicInteger(0));
        directedNeighbours.get(neighbour).incrementAndGet();
    }

    /**
     * returns the neighbors this tile has in a certain direction
     * @param direction the {@link IdTileManager.Direction}
     */
    public Map<IdTile, AtomicInteger> getNeighbours(IdTileManager.Direction direction){
        return switch (direction){
            case UP -> this.neighboursUp;
            case RIGHT -> this.neighboursRight;
            case DOWN -> this.neighboursDown;
            case LEFT -> this.neighboursLeft;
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
    public double getWeight() {
        return weight;
    }

    /**
     * Setter
     * @param weight new weight
     */
    void setWeight(double weight) {
        this.weight = weight;
    }
}
