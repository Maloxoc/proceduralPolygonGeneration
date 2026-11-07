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
    private final List<Double> entropies = new ArrayList<>();

    boolean hasCompatibleTile(DirectionOrientedTile tile) {
        if (this.openReferences.isEmpty()) return false;
        List<DirectionOrientedTile> neighbours = tile.getSurroundingTiles();

        //do only already-neighboring elements exist?
        return !this.onlySameInstancesExist(neighbours);
    }

    List<DirectionOrientedTile> getCompatibleTiles(DirectionOrientedTile original) {
        List<DirectionOrientedTile> openReferencesWithout = new ArrayList<>(this.openReferences);
        int originalIndex = this.indexOfInstance(original);
        List<Integer> incompatibleIndices = original.getSurroundingTiles().stream().mapToInt(this::indexOfInstance).filter(i->i>=0).boxed().toList();

        openReferencesWithout.remove(originalIndex);
        for (int index : incompatibleIndices) {
            openReferencesWithout.remove(index);
        }

        return openReferencesWithout;
    }

    void add(DirectionOrientedTile tile, List<DirectionOrientedTile> neighbours){
        this.openReferences.add(tile);
        this.possibleNeighbours.add(neighbours);

        double sumOfWeights = neighbours.stream().mapToDouble(DirectionOrientedTile::getWeight).sum();
        double sumOfWeightLogWeights = sumOfWeights * Math.log(sumOfWeights);
        double entropy = Math.log(sumOfWeights) - sumOfWeightLogWeights / sumOfWeights;
        this.entropies.add(entropy);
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
        int index = this.indexOfInstance(tile);
        this.openReferences.remove(index);
        this.possibleNeighbours.remove(index);
        this.entropies.remove(index);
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

    private boolean onlySameInstancesExist(List<DirectionOrientedTile> neighbours){
        if (this.openReferences.size() > neighbours.size()) return false;
        for (DirectionOrientedTile tile : neighbours){
            if (this.indexOfInstance(tile) != -1) return false;
        }
        return true;
    }
}
