package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.helper;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeVertexDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.Vector2D;

import java.util.*;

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
     * Retrieves the HalfEdge before a given HalfEdge
     * @param halfEdgeDTO the edge to consider
     * @return the edge before the edge or null, if none are present
     */
    public HalfEdgeDTO getPred(HalfEdgeDTO halfEdgeDTO) {
        HalfEdgeDTO pred = getOpposite(getNext(getOpposite(halfEdgeDTO)));
        if (pred == null) return null;

        int idx = getOpposite(getNext(getOpposite(halfEdgeDTO))).getNextIndex();
        if (idx == -1) {
            return null;
        }
        return this.halfEdgeMeshDTO.getEdges().get(idx);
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
     * Gets all edges that are forming the polygon represented by a given edge
     * @param halfEdgeDTO the representing Edge
     * @return A list of edges if the polygon is closed or an empty list otherwise
     */
    public List<HalfEdgeDTO> getPolygon(HalfEdgeDTO halfEdgeDTO) {
        Set<HalfEdgeDTO> edgeSet = new HashSet<>();
        List<HalfEdgeDTO> polygon = new ArrayList<>();

        HalfEdgeDTO next = halfEdgeDTO;
        while (next != null && edgeSet.add(next)){
            polygon.add(next);
            next = getNext(next);
        }

        if (next == null) {
            polygon.clear();
        }

        return polygon;
    }

    /**
     * Searches for the earliest Edge of a dangling edge-chain
     * @param halfEdgeDTO an edge in the chain
     * @return the edge itself if it has no predecessors, otherwise its earliest predecessor (in a loop its successor)
     */
    public HalfEdgeDTO getEarliest(HalfEdgeDTO halfEdgeDTO) {
        HalfEdgeDTO last = halfEdgeDTO;
        HalfEdgeDTO current = getPred(halfEdgeDTO);
        while (current != null && current != halfEdgeDTO) {
            last = current;
            current = getPred(current);
        }

        return last;
    }

    /**
     * Collects all Edges, that are starting at a given vertex
     * @param halfEdgeVertexDTO the Vertex to consider
     * @return a list of all edges starting in the given vertex
     */
    public List<HalfEdgeDTO> getOutgoingEdges(HalfEdgeVertexDTO halfEdgeVertexDTO) {
        List<HalfEdgeDTO> outgoingEdges = new ArrayList<>();

        HalfEdgeDTO first = this.halfEdgeMeshDTO.getEdges().get(halfEdgeVertexDTO.getRepresentationalEdgeIndex());
        HalfEdgeDTO current = first;
        do {
            outgoingEdges.add(current);
            current = getNext(getOpposite(current));
        } while (current != null && current != first);

        return outgoingEdges;
    }

    /**
     * Collects all Edges, that are ending at a given vertex
     * @param halfEdgeVertexDTO the Vertex to consider
     * @return a list of all edges ending in the given vertex
     */
    public List<HalfEdgeDTO> getIncomingEdges(HalfEdgeVertexDTO halfEdgeVertexDTO) {
        List<HalfEdgeDTO> incomingEdges = new ArrayList<>();

        HalfEdgeDTO first = this.halfEdgeMeshDTO.getEdges().get(halfEdgeVertexDTO.getRepresentationalEdgeIndex());
        first = getOpposite(first);
        HalfEdgeDTO current = first;
        do {
            incomingEdges.add(current);
            current = getNext(getOpposite(current));
        } while (current != null && current != first);

        return incomingEdges;
    }

    /**
     * Returns the positional Vector of a Vertex
     * @param vertex the Vertex to consider
     * @return the Vector from (0, 0) to the Vertex
     */
    public Vector2D getVector(HalfEdgeVertexDTO vertex) {
        return new Vector2D(vertex.getX(), vertex.getY());
    }

    /**
     * Calculates the Vector from the starting point of an edge to its ending point
     * @param edge the edge to consider
     * @return the Vector from edge start to end
     */
    public Vector2D getVector(HalfEdgeDTO edge) {
        Vector2D start, end;

        start = this.getVector(this.getStart(edge));
        end = this.getVector(this.getEnd(edge));

        return end.sub(start);
    }

    /**
     * Searches for the edge with the longest chain in the mesh
     * @return the start of the longest edge-chain
     */
    public HalfEdgeDTO getStartOfLongestChain(){
        Map<HalfEdgeDTO, Integer> chainLengths = new HashMap<>();

        HalfEdgeDTO longestEdge = null;
        int longestChainLength = 0;

        for (HalfEdgeDTO edge : this.halfEdgeMeshDTO.getEdges()){
            int currentLength = computeChainLength(edge, chainLengths, new HashSet<>());
            if (currentLength > longestChainLength){
                longestEdge = edge;
                longestChainLength = currentLength;
            }
        }

        return longestEdge;
    }

    /**
     * Calculates the Length of an Edge chain starting with a given edge
     * @param startingEdge the Edge to consider
     * @param chainLengths a map of already known chain lengths
     * @param visited a Set of all visited edges during a run
     * @return the chain length of an edge. A single Edge has a length of 1
     */
    private int computeChainLength(HalfEdgeDTO startingEdge, Map<HalfEdgeDTO, Integer> chainLengths, Set<HalfEdgeDTO> visited){
        if (startingEdge == null){
            return 0;
        }

        if (visited.contains(startingEdge)){
            return 0;
        }

        if (chainLengths.containsKey(startingEdge)){
            return chainLengths.get(startingEdge);
        }

        visited.add(startingEdge);
        int chainLength = computeChainLength(this.getNext(startingEdge), chainLengths, visited) + 1;
        chainLengths.put(startingEdge, chainLength);
        return chainLength;
    }

    /**
     * Collects the chain of Edges after a starting edge
     * @param startingEdge the edge to start at
     * @return a list of edges following the starting edge
     */
    public List<HalfEdgeDTO> collectChain(HalfEdgeDTO startingEdge){
        List<HalfEdgeDTO> chain = new ArrayList<>();
        Set<HalfEdgeDTO> visited = new HashSet<>();

        HalfEdgeDTO current = startingEdge;

        while (!visited.contains(current) && current != null){
            visited.add(current);
            chain.add(current);
            current = this.getNext(current);
        }

        return chain;
    }

    /**
     * Checks, if a given Edge is part of a loop
     * @param halfEdgeDTO the edge to check
     * @return true, if the edge is part of a loop, false otherwise
     */
    public boolean isLoop(HalfEdgeDTO halfEdgeDTO){
        HalfEdgeDTO current = halfEdgeDTO;
        do {
            current = getNext(current);
        } while (current != null && current != halfEdgeDTO);

        return current == halfEdgeDTO;
    }
}
