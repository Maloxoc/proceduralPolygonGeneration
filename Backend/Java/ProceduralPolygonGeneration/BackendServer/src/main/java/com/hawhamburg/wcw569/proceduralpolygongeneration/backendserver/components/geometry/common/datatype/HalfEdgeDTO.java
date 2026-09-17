package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for half edges
 */
@Getter
@Setter
public class HalfEdgeDTO {
    private int startingVertex = -1;
    private int oppositeIndex = -1;
    private int nextIndex = -1;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof HalfEdgeDTO that)) return false;
        return getStartingVertex() == that.getStartingVertex() && getOppositeIndex() == that.getOppositeIndex() && getNextIndex() == that.getNextIndex();
    }

    @Override
    public int hashCode() {
        int hash = 17;
        hash = 23 * hash + this.startingVertex;
        hash = 31 * hash + this.oppositeIndex;
        hash = 41 * hash + this.nextIndex;
        return hash;
    }

    @Override
    public String toString() {
        return "Half Edge starting at %d. Next pointer: %d. Opposite: %d".formatted(this.startingVertex, this.nextIndex, this.oppositeIndex);
    }
}
