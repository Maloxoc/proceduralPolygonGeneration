package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.helper.Translatable;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethodGetter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethodSetter;

import java.io.Serializable;
import java.util.*;

/**
 * Represents a persistent Half Edge Vertex
 */
@PublicClass
public class HalfEdgeVertex implements Serializable, Translatable {
    private Vector2D position;
    private HalfEdge representative;

    // needed to recalculate the next pointers
    private final NavigableMap<Double, HalfEdge> absoluteAngleToOutgoingEdge;
    private boolean dynamicUpdates;

    HalfEdgeVertex(double x, double y) {
        this(new Vector2D(x, y));
    }

    HalfEdgeVertex(Vector2D position) {
        this.position = position;
        this.absoluteAngleToOutgoingEdge = new TreeMap<>();
        this.setDynamicUpdates(true);
    }

    /**
     * Documentation improved by generative AI
     * Informs this vertex that a new outgoing edge has been added.
     *
     * <p>The edge must start at this vertex. The edge is registered as an
     * outgoing edge and, when dynamic updates are enabled, the {@code next}
     * pointers of the affected half-edges are updated so that the outgoing
     * edges remain linked in angular order around this vertex.</p>
     *
     * <p>If this is the first outgoing edge of the vertex, it becomes the
     * representative edge and forms a self-loop in the local edge cycle.
     * Subsequent edges are inserted into the existing circular ordering.</p>
     *
     * @param edge the outgoing edge that was added to this vertex
     * @throws IllegalArgumentException if {@code edge} does not start at this
     *         vertex
     */
    public void informAboutEdge(HalfEdge edge) {
        if (!(edge.getStartVertex() == this)) throw new IllegalArgumentException("Edge must start with this vertex");
        if (this.representative == null) {
            this.representative = edge;
        }

        if (this.isDynamicUpdates()) this.updateEdges(edge);
    }

    /**
     * Documentation improved by generative AI
     * Inserts an outgoing edge into the angular ordering around this vertex.
     *
     * <p>Outgoing edges are ordered by their absolute angle around the vertex.
     * The ordering is circular, so the edge immediately before the first
     * angular edge is the last angular edge, and vice versa. The method updates
     * the {@code next} pointers of the affected half-edges such that traversing
     * through opposite edges and their {@code next} pointers follows this
     * circular angular ordering.</p>
     *
     * <p>For example, when an edge is inserted between a lower-angle edge and a
     * higher-angle edge, the local topology is updated from:</p>
     *
     * <pre>
     * lowerEdge.opposite.next -> higherEdge
     * </pre>
     *
     * <p>to:</p>
     *
     * <pre>
     * lowerEdge.opposite.next -> edge
     * edge.opposite.next        -> higherEdge
     * </pre>
     *
     * <p>The angular ordering wraps around at {@code 0} / {@code 2π}, making the
     * first and last entries adjacent.</p>
     *
     * @param edge the outgoing edge to insert into the angular ordering
     */
    private void updateEdges(HalfEdge edge) {
        double angle = Vector2D.RIGHT.angleTo(edge.getVector());
        this.absoluteAngleToOutgoingEdge.put(angle, edge);

        Map.Entry<Double, HalfEdge> lower = this.absoluteAngleToOutgoingEdge.lowerEntry(angle);
        Map.Entry<Double, HalfEdge> upper = this.absoluteAngleToOutgoingEdge.higherEntry(angle);

        if (upper == null) upper = this.absoluteAngleToOutgoingEdge.firstEntry();
        if (lower == null) lower = this.absoluteAngleToOutgoingEdge.lastEntry();

        HalfEdge lowerEdge = lower.getValue();
        HalfEdge upperEdge = upper.getValue();
        lowerEdge.getOppositeEdge().setNext(edge);

        edge.getOppositeEdge().setNext(upperEdge);
    }

    /**
     * Returns the positional Vector of this Vertex
     * @return the Vector from (0, 0) to the Vertex
     */
    @PublicMethodGetter
    public Vector2D getVector() {
        return this.getPosition();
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
     * Collects all adjacent vertices to this vertex
     * @return a set of adjacent vertices
     */
    public Set<HalfEdgeVertex> getAdjacentVertices() {
        Set<HalfEdgeVertex> neighbouringVertices = new HashSet<>();
        HalfEdge first = this.getRepresentative();
        if (first == null) return neighbouringVertices;

        HalfEdge current = first.getOppositeEdge();
        while (current.getNext() != null && neighbouringVertices.add(current.getStartVertex())) {
            current = current.getNext().getOppositeEdge();
        }

        return neighbouringVertices;
    }

    @Override
    public boolean translate(Vector2D vector) {
        if (vector.equals(Vector2D.ZERO)) return false;
        this.position = this.position.add(vector);
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HalfEdgeVertex that)) return false;
        return this.getVector().equals(that.getPosition());
    }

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
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@ GETTER + SETTER @@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    private Vector2D getPosition() {
        return position;
    }

    @PublicMethodGetter
    public HalfEdge getRepresentative() {
        return representative;
    }

    private boolean isDynamicUpdates() {
        return dynamicUpdates;
    }

    @PublicMethodSetter
    public void setDynamicUpdates(boolean dynamicUpdates) {
        this.dynamicUpdates = dynamicUpdates;
    }
}
