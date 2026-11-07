package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.builder;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.DirectionOrientedTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.NotNull;

import java.util.*;
import java.util.function.Supplier;

/**
 * Tries to build a concrete graph drawing from a logical angle graph represented by a nucleus tile
 */
public class DirectionOrientedTileMeshBuilder {
    public DirectionOrientedTileMeshBuilder(DirectionOrientedTile nucleus) {
    }

    /**
     * Builds the concrete graph
     * @return a half edge mesh representation of the graph
     */
    public HalfEdgeMesh build() {
        return null;
    }

    /**
     * Iterator over each vertex of the angle graph. Has two modes defined by {@link TileIterator.Mode}
     */
    private class TileIterator implements Iterator<DirectionOrientedTile>{
        private final Deque<DirectionOrientedTile> openedElements;
        private final Supplier<DirectionOrientedTile> nextElement;
        private final Set<DirectionOrientedTile> knownElements;


        public TileIterator(DirectionOrientedTile nucleus, @NotNull Mode mode) {
            this.openedElements = new LinkedList<>();
            this.knownElements = Collections.newSetFromMap(new IdentityHashMap<>());

            this.nextElement = switch (mode){
                case DFS -> openedElements::pollLast;
                case BFS -> openedElements::poll;
            };

            this.knownElements.add(nucleus);
            this.openedElements.add(nucleus);
        }

        @Override
        public boolean hasNext() {
            return !this.openedElements.isEmpty();
        }

        @Override
        public DirectionOrientedTile next() {
            if(!this.hasNext()) throw new NoSuchElementException();

            DirectionOrientedTile nextTile = this.nextElement.get();
            this.addElement(nextTile);
            return nextTile;
        }

        /**
         * Expands the currently visited node
         * @param element the element to expand
         */
        private void addElement(DirectionOrientedTile element){
            for (DirectionOrientedTile surroundingTile : element.getSurroundingTiles()){
                if (this.knownElements.add(surroundingTile)) this.openedElements.add(surroundingTile);
            }
        }

        /**
         * Represents the mode of the iterator. Either Depth-first-search or Breadth-first-search.
         * IDDFS may be added in the future
         */
        enum Mode {
            DFS,
            BFS,
        }
    }
}
