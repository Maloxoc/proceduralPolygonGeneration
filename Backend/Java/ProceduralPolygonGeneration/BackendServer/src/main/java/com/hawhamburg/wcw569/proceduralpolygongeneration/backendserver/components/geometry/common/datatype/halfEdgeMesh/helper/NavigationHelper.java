package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.helper;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.dto.HalfEdgeDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.dto.HalfEdgeVertexDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;

/**
 * Defines functions for easier access of HalfEdgeMeshes.
 */
public class NavigationHelper {
    private final HalfEdgeMeshDTO halfEdgeMeshDTO;
    public NavigationHelper(HalfEdgeMeshDTO halfEdgeMeshDTO) {
        this.halfEdgeMeshDTO = halfEdgeMeshDTO;
    }

    /**
     * Retrieves the HalfEdge marked as next for a given HalfEdge
     * @param halfEdgeDTO the edge to consider
     * @return the edges next edge or null, if none are present
     */
    public HalfEdgeDTO getNext(HalfEdgeDTO halfEdgeDTO) {
        int nextIndex = halfEdgeDTO.getNextIndex();
        if (nextIndex == -1) {
            return null;
        }

        return this.halfEdgeMeshDTO.getEdges().get(nextIndex);
    }

    /**
     * Retrieves the HalfEdge marked as opposite for a given HalfEdge
     * @param halfEdgeDTO the edge to consider
     * @return the edges opposite edge or null, if none are present
     */
    public HalfEdgeDTO getOpposite(HalfEdgeDTO halfEdgeDTO) {
        if (halfEdgeDTO == null) return null;

        int oppositeIndex = halfEdgeDTO.getOppositeIndex();
        if (oppositeIndex == -1) {
            return null;
        }
        return this.halfEdgeMeshDTO.getEdges().get(oppositeIndex);
    }

    /**
     * Retrieves the Starting Vertex of a given edge
     * @param halfEdgeDTO the edge to consider
     * @return the starting vertex or null, if not found
     */
    public HalfEdgeVertexDTO getStart(HalfEdgeDTO halfEdgeDTO) {
        if (halfEdgeDTO == null) return null;
        int startingVertex = halfEdgeDTO.getStartingVertex();
        if (startingVertex == -1) {
            return null;
        }
        return this.halfEdgeMeshDTO.getVertices().get(startingVertex);
    }

    /**
     * Retrieves the Vertex a given edge ends in
     * @param halfEdgeDTO the edge to consider
     * @return the ending vertex or null, if not found
     */
    public HalfEdgeVertexDTO getEnd(HalfEdgeDTO halfEdgeDTO) {
        HalfEdgeDTO oppositeHalfEdgeDTO = getOpposite(halfEdgeDTO);
        return getStart(oppositeHalfEdgeDTO);
    }

    /**
     * Returns the positional Vector of a Vertex
     * @param vertex the Vertex to consider
     * @return the Vector from (0, 0) to the Vertex
     */
    public Vector2D getVector(HalfEdgeVertexDTO vertex) {
        return new Vector2D(vertex.getX(), vertex.getY());
    }
}
