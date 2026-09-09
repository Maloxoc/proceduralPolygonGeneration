package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethod;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethodGetter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a persistent Half Edge Vertex
 */
@PublicClass
public class HalfEdgeVertex implements Serializable {
    private Vector2D position;
    private HalfEdge representative;

    HalfEdgeVertex(Vector2D position) {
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
    @PublicMethod
    public Vector2D getVector() {
        return getPosition();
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
    @PublicMethod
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

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@ GETTER + SETTER @@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    @PublicMethodGetter
    public Vector2D getPosition() {
        return position;
    }

    void setPosition(Vector2D position) {
        this.position = position;
    }

    @PublicMethodGetter
    public HalfEdge getRepresentative() {
        return representative;
    }
}
