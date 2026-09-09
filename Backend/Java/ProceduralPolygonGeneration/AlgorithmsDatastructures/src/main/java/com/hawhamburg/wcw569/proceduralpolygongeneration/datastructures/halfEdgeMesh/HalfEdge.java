package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethod;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethodGetter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethodSetter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Represents a persistent Half Edge
 */
@PublicClass
public class HalfEdge implements Serializable {
    private final HalfEdgeVertex startVertex;
    private final HalfEdge oppositeEdge;
    private HalfEdge next = null;

    private HalfEdge(HalfEdgeVertex startVertex, HalfEdge oppositeEdge) {
        this.startVertex = startVertex;
        this.oppositeEdge = oppositeEdge;
    }

    private HalfEdge(HalfEdgeVertex startVertex, HalfEdgeVertex endVertex) {
        this.startVertex = startVertex;
        this.oppositeEdge = new HalfEdge(endVertex, this);
    }

    /**
     * Creates a new Edge consisting of 2 Half Edges
     * @param startVertex the first Vertex
     * @param endVertex the second Vertex
     * @return the HalfEdge from startVertex to endVertex. To get the opposite, use HalfEdge.getOpposite()
     */
    @PublicMethod
    public static HalfEdge createEdge(HalfEdgeVertex startVertex, HalfEdgeVertex endVertex) {
        return new HalfEdge(startVertex, endVertex);
    }

    /**
     * Retrieves the Vertex this edge ends in
     * @return the ending vertex or null, if not found
     */
    @PublicMethod
    public HalfEdgeVertex getEndVertex() {
        return getOppositeEdge().getStartVertex();
    }

    /**
     * Gathers all edges that are forming the polygon represented this edge
     * @return A list of edges if the polygon is closed or an empty list otherwise
     */
    @PublicMethod
    public List<HalfEdge> getPolygon() {
        List<HalfEdge> polygon = new ArrayList<>();
        Set<HalfEdge> edgeSet = new HashSet<>();

        HalfEdge currentEdge = this;
        while (edgeSet.add(currentEdge) && (currentEdge != null)) {
            polygon.add(currentEdge);
            currentEdge = currentEdge.getNext();
        }

        if (currentEdge == null) polygon.clear();
        return polygon;
    }

    /**
     * Calculates the Vector from the starting point of this edge to its ending point
     * @return the Vector from edge start to end
     */
    @PublicMethod
    public Vector2D getVector() {
        Vector2D start, end;

        start = this.getStartVertex().getVector();
        end = this.getEndVertex().getVector();

        return end.sub(start);
    }

    /**
     * Checks, if this edge is part of a loop
     * @return true, if the edge is part of a loop, false otherwise
     */
    @PublicMethod
    public boolean isLoop(){
        HalfEdge current = this;
        do {
            current = current.getNext();
        } while (current != null && current != this);

        return current == this;
    }

    /**
     * Collects the chain of Edges after this edge
     * @return a list of edges following the starting edge
     */
    @PublicMethod
    public List<HalfEdge> collectChain(){
        List<HalfEdge> chain = new ArrayList<>();
        Set<HalfEdge> visited = new HashSet<>();

        HalfEdge current = this;

        while (visited.add(current) && current != null){
            chain.add(current);
            current = current.getNext();
        }

        return chain;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HalfEdge that)) return false;

        boolean sameStart = getStartVertex() == that.getStartVertex();                  //Equals?
        boolean sameEnd = getEndVertex() == that.getEndVertex();                        //Equals?
        boolean sameNext = getNext() == that.getNext();                                 //Equals?
        boolean mayBecomeSameNext = this.getNext() == null || that.getNext() == null;   //Is this line and sameNext really necessary?
        return sameStart && sameEnd && (sameNext || mayBecomeSameNext);
    }

    @Override
    public int hashCode() {
        int hash = 17;
        hash = 23 * hash + getStartVertex().hashCode();
        hash = 31 * hash + getEndVertex().hashCode();
        return hash;
    }

    @Override
    public String toString() {
        Vector2D start = getStartVertex().getVector();
        Vector2D end = getEndVertex().getVector();
        Vector2D start_op = getOppositeEdge().getStartVertex().getVector();
        Vector2D end_op = getOppositeEdge().getEndVertex().getVector();

        String nextString;
        if (this.next == null) {
            nextString = "N/A";
        }
        else {
            nextString = "%s-%s".formatted(this.next.getStartVertex().getVector(), this.next.getEndVertex().getVector());
        }
        return "From/to: %s-%s; op: %s-%s; next: %s".formatted(start, end, start_op, end_op, nextString);
    }


    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@ GETTER + SETTER @@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    public HalfEdgeVertex getStartVertex() {
        return startVertex;
    }

    @PublicMethodGetter
    public HalfEdge getOppositeEdge() {
        return oppositeEdge;
    }

    @PublicMethodGetter
    public HalfEdge getNext() {
        return next;
    }

    @PublicMethodSetter
    public void setNext(HalfEdge next) {
        this.next = next;
    }
}
