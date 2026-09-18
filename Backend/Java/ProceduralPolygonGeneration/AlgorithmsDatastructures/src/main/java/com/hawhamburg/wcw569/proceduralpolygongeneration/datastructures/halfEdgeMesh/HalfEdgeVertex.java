package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.helper.Translatable;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethodGetter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a persistent Half Edge Vertex
 */
@PublicClass
public class HalfEdgeVertex implements Serializable, Translatable {
    private final Vector2D position;
    private HalfEdge representative;

    private Vector2D offset;

    HalfEdgeVertex(double x, double y) {
        this(new Vector2D(x, y));
    }

    HalfEdgeVertex(Vector2D position) {
        this(position, new Vector2D(0, 0));
    }

    HalfEdgeVertex(Vector2D position, Vector2D offset) {
        this.position = position;
        this.offset = offset;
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
    @PublicMethodGetter
    public Vector2D getVector() {
        return getPosition().add(this.offset);
    }

    /**
     * Collects all Edges, that are starting from this vertex.
     * Incoming Edges can be collected using
     *      getOutgoingEdges().stream()
     *                 .map(HalfEdge::getOppositeEdge)
     *                 .toList();
     *
     * @return a list of all edges starting in the given vertex
     */
    public List<HalfEdge> getOutgoingEdges() {
        List<HalfEdge> outgoingEdges = new ArrayList<>();
        HalfEdge first = this.getRepresentative();
        if (first == null) return outgoingEdges;

        HalfEdge current = first;
        do {
            outgoingEdges.add(current);
            current = current.getOppositeEdge().getNext();
        } while (current != null && current != first);

        return outgoingEdges;
    }

    /**
     * @implNote The current implementation does not hold the invariant
     *      a.equals(b) -> a.hashCode() == b.hashCode().
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HalfEdgeVertex that)) return false;
        return this.getVector().equals(that.getVector());
    }

    /**
     * @implNote The current implementation does not hold the invariant
     *      a.equals(b) -> a.hashCode() == b.hashCode()
     */
    @Override
    public int hashCode() {
        int hashCode = 17;
        hashCode = 31 * hashCode + getPosition().hashCode();
        return hashCode;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Half Edge Vertex at %s represented by ".formatted(getVector()));
        HalfEdge representative = this.getRepresentative();
        if (representative == null)  sb.append("null");
        else {
            Vector2D vectorTo = getRepresentative().getEndVertex().getVector();
            sb.append("Edge to %s".formatted(vectorTo));
        }
        return sb.toString();
    }

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@ GETTER @@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    // TODO implement rehash method
    private Vector2D getPosition() {
        return position;
    }

    @PublicMethodGetter
    public HalfEdge getRepresentative() {
        return representative;
    }

    @Override
    public boolean translate(Vector2D vector) {
        if (vector.equals(new Vector2D(0, 0))) return false;
        this.offset = this.offset.add(vector);
        return true;
    }
}
