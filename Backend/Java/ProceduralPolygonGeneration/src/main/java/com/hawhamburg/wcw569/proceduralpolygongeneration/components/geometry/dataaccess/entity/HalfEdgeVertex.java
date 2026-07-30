package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.dataaccess.entity;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.Vector2D;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a persistent Half Edge Vertex
 */
@Getter
@Setter
public class HalfEdgeVertex {
    private final Vector2D position;
    private HalfEdge representative;

    public HalfEdgeVertex(Vector2D position) {
        this.position = position;
    }

    /**
     * Collects all Edges, that are starting from this vertex
     * @return a list of all edges starting in the given vertex
     */
    public List<HalfEdge> getOutgoingEdges() {
        List<HalfEdge> outgoingEdges = new ArrayList<>();

        HalfEdge first = this.getRepresentative();
        HalfEdge current = first;
        do {
            outgoingEdges.add(current);
            current = current.getOppositeEdge().getNext();
        } while (current != null && current != first);

        return outgoingEdges;
    }

    /**
     * Collects all Edges, that are ending at a given vertex
     * @return a list of all edges ending in the given vertex
     */
    public List<HalfEdge> getIncomingEdges() {
        List<HalfEdge> incomingEdges = new ArrayList<>();

        HalfEdge first = this.getRepresentative();
        first = first.getOppositeEdge();
        HalfEdge current = first;
        do {
            incomingEdges.add(current);
            current = current.getOppositeEdge().getNext();
        } while (current != null && current != first);

        return incomingEdges;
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
        double x, y, l_x, l_y;
        x = getPosition().x();
        y = getPosition().y();
        Vector2D vector = getRepresentative().getVector();

        l_x = vector.x();
        l_y = vector.y();
        return "Half Edge Vertex at (%f, %f) represented by Edge to (%f, %f)".formatted(x, y, l_x, l_y);
    }
}
