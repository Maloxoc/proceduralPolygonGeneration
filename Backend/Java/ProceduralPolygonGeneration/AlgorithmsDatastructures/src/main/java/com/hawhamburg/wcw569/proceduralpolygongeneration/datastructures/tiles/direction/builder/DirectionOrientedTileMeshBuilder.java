package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.builder;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.DirectionOrientedTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.NotNull;

import java.util.*;
import java.util.function.Supplier;

public class DirectionOrientedTileMeshBuilder {
    public DirectionOrientedTileMeshBuilder(DirectionOrientedTile nucleus) {
    }

    public HalfEdgeMesh build() {
        return null;
    }

    private class TileIterator implements Iterator<DirectionOrientedTile>{
        private final Deque<DirectionOrientedTile> openedElements;
        private final Supplier<DirectionOrientedTile> nextElement;
        private final Set<DirectionOrientedTile> knownElements;


        public TileIterator(DirectionOrientedTile nucleus, @NotNull Mode mode) {
            this.openedElements = new LinkedList<>();
            this.knownElements = Collections.newSetFromMap(new IdentityHashMap<>());

            this.nextElement = switch (mode){
                case DFS -> openedElements::pop;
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

        private void addElement(DirectionOrientedTile element){
            if (!this.knownElements.add(element)) return;
            for (DirectionOrientedTile surroundingTile : element.getSurroundingTiles()){
                if (this.knownElements.add(surroundingTile)) this.openedElements.add(surroundingTile);
            }
        }

        enum Mode {
            DFS,
            BFS,
        }
    }
}
