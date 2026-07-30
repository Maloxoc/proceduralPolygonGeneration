package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.dataaccess.entity;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a persistent Half Edge
 */
@Getter
@Setter
public class HalfEdge {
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
    public static HalfEdge createEdge(HalfEdgeVertex startVertex, HalfEdgeVertex endVertex) {
        return new HalfEdge(startVertex, endVertex);
    }
}
