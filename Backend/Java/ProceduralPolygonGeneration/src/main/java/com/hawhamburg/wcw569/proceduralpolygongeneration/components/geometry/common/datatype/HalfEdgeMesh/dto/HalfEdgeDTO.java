package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for half edges
 */
@Getter
@Setter
public class HalfEdgeDTO {
    private int startingVertex;
    private int oppositeIndex;
    private int nextIndex;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof HalfEdgeDTO that)) return false;
        return getStartingVertex() == that.getStartingVertex() && getOppositeIndex() == that.getOppositeIndex() && getNextIndex() == that.getNextIndex();
    }

    @Override
    public int hashCode() {
        int hash = 17;
        hash = 23 * hash + startingVertex;
        hash = 31 * hash + oppositeIndex;
        hash = 41 * hash + nextIndex;
        return hash;
    }

    @Override
    public String toString() {
        return "Half Edge starting at %d. Next pointer: %d. Opposite: %d".formatted(startingVertex, nextIndex, oppositeIndex);
    }
}
