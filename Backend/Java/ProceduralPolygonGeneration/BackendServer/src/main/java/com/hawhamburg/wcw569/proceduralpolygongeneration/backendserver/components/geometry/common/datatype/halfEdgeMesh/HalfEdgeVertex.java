package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * Represents a persistent Half Edge Vertex
 */
@Getter
@Setter
public class HalfEdgeVertex implements Serializable {
    private final Vector2D position;
    private HalfEdge representative;

    public HalfEdgeVertex(Vector2D position) {
        this.position = position;
    }

    public HalfEdgeVertex(double x, double y) {
        this.position = new Vector2D(x, y);
    }

    public void setRepresentative(HalfEdge representative) {
        if (this.representative == null) {
            this.representative = representative;
        }
    }

    /**
     * Returns the positional Vector of this Vertex
     * @return the Vector from (0, 0) to the Vertex
     */
    public Vector2D getVector() {
        return getPosition();
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof HalfEdgeVertex that)) return false;
        return this.getPosition().equals(that.getPosition());
    }

    @Override
    public int hashCode() {
        int hashCode = 17;
        hashCode = 31 * hashCode + getPosition().hashCode();
        return hashCode;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Half Edge Vertex at %s represented by ".formatted(getPosition()));
        HalfEdge representative = this.getRepresentative();
        if (representative == null)  sb.append("null");
        else {
            Vector2D vectorTo = getRepresentative().getEndVertex().getVector();
            sb.append("Edge to %s".formatted(vectorTo));
        }
        return sb.toString();
    }
}
