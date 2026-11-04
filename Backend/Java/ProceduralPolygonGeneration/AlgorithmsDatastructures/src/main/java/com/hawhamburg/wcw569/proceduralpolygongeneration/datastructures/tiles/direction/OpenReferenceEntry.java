package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * TODO: Each entry in the openReferences list is to be treated as a single array entry in the original implementation
 */
class OpenReferenceEntry {
    private final List<DirectionOrientedTile> openReferences = new ArrayList<>();
    private final List<List<DirectionOrientedTile>> possibleNeighbours = new ArrayList<>();
    private final List<Double> sumsOfWeights = new ArrayList<>();
    private final List<Double> sumsOfWeightLogWeights = new ArrayList<>();
    private final List<Double> entropies = new ArrayList<>();

    public boolean isEmpty() {
        return this.openReferences.isEmpty();
    }

    public void add(DirectionOrientedTile tile, List<DirectionOrientedTile> neighbours){
        this.openReferences.add(tile);
        this.possibleNeighbours.add(neighbours);

        //TODO: ???
        this.sumsOfWeights.add(neighbours.stream().mapToDouble(DirectionOrientedTile::getWeight).sum());
        this.sumsOfWeightLogWeights.add(neighbours.stream().mapToDouble(e -> {
            double weight = sumsOfWeights.getLast();
            return weight * Math.log(weight);
        }).sum());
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
        return this.possibleNeighbours.get(index).size();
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
     */
    void remove(DirectionOrientedTile tile){
        int index = this.openReferences.indexOf(tile);
        this.openReferences.remove(index);
        this.possibleNeighbours.remove(index);
        this.sumsOfWeights.remove(index);
        this.sumsOfWeightLogWeights.remove(index);
        this.entropies.remove(index);
    }
}
