package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for HalfEdgeVertices
 */
@Getter
@Setter
public class HalfEdgeVertexDTO {
    private double x;
    private double y;

    private int representationalEdgeIndex;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof HalfEdgeVertexDTO that)) return false;
        return Double.compare(getX(), that.getX()) == 0 && Double.compare(getY(), that.getY()) == 0;
    }

    @Override
    public int hashCode() {
        int hashCode = Double.hashCode(x);
        hashCode = 31 * hashCode + Double.hashCode(y);
        return hashCode;
    }

    @Override
    public String toString() {
        return "Half Edge Vertex at (%f, %f) represented by %d".formatted(x, y, representationalEdgeIndex);
    }
}
