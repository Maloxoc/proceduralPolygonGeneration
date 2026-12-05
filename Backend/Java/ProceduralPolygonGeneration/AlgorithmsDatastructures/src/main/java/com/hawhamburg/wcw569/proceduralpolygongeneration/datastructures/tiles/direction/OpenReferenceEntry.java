package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction;

import java.util.*;

/**
 * Represents a collection of tiles, that have an open connection in a specific direction.
 * Each entry in the {@link OpenReferenceEntry#openReferences} list is equivalent to a single array entry in the original {@link com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Model} implementation
 */
class OpenReferenceEntry {
    private final List<DirectionOrientedTile> openReferences = new ArrayList<>();
    private final List<Integer> possibleNeighbours = new ArrayList<>();
    private final List<Double> entropies = new ArrayList<>();

    List<DirectionOrientedTile> getCompatibleTiles(DirectionOrientedTile original) {
        Set<DirectionOrientedTile> excluded = Collections.newSetFromMap(new IdentityHashMap<>());
        excluded.add(original);
        excluded.addAll(original.getSurroundingTiles());    // no double edges between the same two tiles
        return this.openReferences.stream().filter(t -> !excluded.contains(t)).toList();
    }

    /**
     * Adds a new tile to the entry
     * @param tile the tile to add
     * @param neighbours the neighbors the tile can have
     */
    void add(DirectionOrientedTile tile, List<DirectionOrientedTile> neighbours) {
        this.add(this.openReferences.size(), tile, neighbours);
    }

    /**
     * Adds a new tile to the entry in a specific position
     * @param index the index of the new tile
     * @param tile the tile to add
     * @param neighbours the amount of neighbors of the tile
     */
    void add(int index, DirectionOrientedTile tile, List<DirectionOrientedTile> neighbours){
        this.openReferences.add(index, tile);
        this.possibleNeighbours.add(index, neighbours.size());

        double sumOfWeights = neighbours.stream().mapToDouble(DirectionOrientedTile::getWeight).sum();
        double sumOfWeightLogWeights = neighbours.stream().mapToDouble(t -> t.getWeight() * Math.log(t.getWeight())).sum();
        double entropy = Math.log(sumOfWeights) - sumOfWeightLogWeights / sumOfWeights;
        this.entropies.add(index, entropy);
    }

    /**
     * Returns an iterator of the list of open references
     * @return the iterator
     */
    Iterator<DirectionOrientedTile> getListIterator(){
        return this.openReferences.iterator();
    }

    /**
     * Returns the amount of values remaining for a single open entry (index required)
     * @param index the index of the open reference
     * @return the amount of possible neighbors
     */
    int getRemainingValues(int index){
        return this.possibleNeighbours.get(index);
    }

    /**
     * Returns the entropy for a single open entry (index required)
     * @param index the index of the open reference
     * @return the entropy
     */
    double getEntropy(int index) {
        return this.entropies.get(index);
    }

    /**
     * Removes the tile from the reference
     * @param tile the tile to remove
     * @return the index the tile had
     */
    int remove(DirectionOrientedTile tile){
        int index = this.indexOfInstance(tile);
        if (index < 0) throw new IllegalStateException("tile is not an open reference");
        this.openReferences.remove(index);
        this.possibleNeighbours.remove(index);
        this.entropies.remove(index);
        return index;
    }

    /**
     * Calculates the index of the instance given.
     * @param tile the instance to search for
     * @return the index of the instance or -1, if it is not inside this reference
     */
    private int indexOfInstance(DirectionOrientedTile tile) {
        Iterator<DirectionOrientedTile> iterator = this.getListIterator();
        int index = 0;
        while (iterator.hasNext()) {
            if (iterator.next() == tile) return index;
            index++;
        }

        return -1;
    }

    void clear() {
        this.openReferences.clear();
        this.possibleNeighbours.clear();
        this.entropies.clear();
    }
}
