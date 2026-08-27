package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.dto;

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
        return Double.compare(this.getX(), that.getX()) == 0 && Double.compare(this.getY(), that.getY()) == 0;
    }

    @Override
    public int hashCode() {
        int hashCode = Double.hashCode(this.x);
        hashCode = 31 * hashCode + Double.hashCode(this.y);
        return hashCode;
    }

    @Override
    public String toString() {
        return "Half Edge Vertex at (%f, %f) represented by %d".formatted(this.x, this.y, this.representationalEdgeIndex);
    }
}
