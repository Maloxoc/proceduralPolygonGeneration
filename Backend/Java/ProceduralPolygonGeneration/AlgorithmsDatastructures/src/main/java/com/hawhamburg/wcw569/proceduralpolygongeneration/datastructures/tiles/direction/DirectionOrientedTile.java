package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.CircularTreeMap;

import java.util.*;

/**
 * Represents a Vertex with direction-stubs that can be connected to.
 * Exact direction values are needed. To ensure correct calls, normalize the directions beforehand.
 * Floating point rounding errors are not tolerated by this implementation.
 */
public class DirectionOrientedTile {

    private final double weight;
    private final NavigableMap<Double, DirectionOrientedTile> directionStubs;
    private int openStubs = 0;

    DirectionOrientedTile(List<Double> directions){
        this(directions, 1);
    }

    private DirectionOrientedTile(List<Double> directions, double weight){
        this.weight = weight;
        this.directionStubs = new CircularTreeMap<>();

        for (Double direction : directions){
            this.directionStubs.put(direction, null);
            this.openStubs++;
        }

        for (Double direction : this.directionStubs.keySet()){
            System.out.println(direction);
        }
    }

    /**
     * creates a new instance of this prototype tile. May be used on concrete tiles as well
     * @return a new instance with the same, emptied direction stubs.
     */
    DirectionOrientedTile getClearInstance(){
        return new DirectionOrientedTile(this.directionStubs.keySet().stream().toList(), this.weight);
    }

    /**
     * @param direction the direction to check
     * @return true, if the specified direction has not been connected, false otherwise
     */
    boolean hasOpenStub(double direction){
        return this.directionStubs.get(direction) == null;
    }

    /**
     * @return true, if all stubs have been connected, false otherwise
     */
    boolean isSatisfied(){
        return this.openStubs <= 0;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DirectionOrientedTile other)) return false;

        if (this.directionStubs.size() != other.directionStubs.size()) return false;

        Iterator<Double> iterator = other.directionStubs.keySet().iterator();
        for (Double direction : this.directionStubs.keySet()){
            if (!Objects.equals(direction, iterator.next())) return false;
        }

        return true;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.directionStubs.keySet());
    }

    /**
     * @return the weight of this tile
     */
    public double getWeight() {
        return weight;
    }

    /**
     * @return a List of open stubs in CCW order
     */
    List<Double> getOpenDirections() {
        return this.directionStubs.entrySet().stream()
                .filter((e) -> e.getValue() == null)
                .map(Map.Entry::getKey)
                .toList();
    }

    /**
     * @return a map of all connected directions and the tiles they are connected to
     */
    public Map<Double, DirectionOrientedTile> getConnections(){
        Map<Double, DirectionOrientedTile> connections = new LinkedHashMap<>();
        for (Map.Entry<Double, DirectionOrientedTile> e : this.directionStubs.entrySet()){
            if (e.getValue() != null) connections.put(e.getKey(), e.getValue());
        }
        return connections;
    }

    /**
     * connects another tile to this tile in the specified connection
     * @param other the tile to connect to
     * @param direction the direction of the stub to occupy
     */
    void connect(DirectionOrientedTile other, double direction) {
        if (other == null || other == this) throw new IllegalArgumentException("other must be a different instance");
        if (!this.directionStubs.containsKey(direction)) throw new IllegalArgumentException("direction (%f) doesn't exist".formatted(direction));
        if (this.directionStubs.get(direction) != null) throw new IllegalArgumentException("connection to direction %f already exist".formatted(direction));

        this.openStubs--;
        this.directionStubs.put(direction, other);
    }

    /**
     * @return a List of tiles connected to this tile in CCW order
     */
    public List<DirectionOrientedTile> getSurroundingTiles() {
        return this.directionStubs.values().stream().filter(Objects::nonNull).toList();
    }

    /**
     * disconnects a tile in a specified direction from this tile
     * @param direction the direction to erase
     */
    void disconnect(double direction) {
        if (!this.directionStubs.containsKey(direction)) throw new IllegalArgumentException("direction (%f) doesn't exist".formatted(direction));
        if (this.directionStubs.get(direction) == null) throw new IllegalStateException("direction %f is not connected".formatted(direction));

        this.directionStubs.put(direction, null);
        this.openStubs++;
    }
}
