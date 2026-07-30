package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.dataaccess.entity;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeMeshDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

/**
 * Represents Half Edge Mesh. TODO: Move to com/hawhamburg/wcw569/proceduralpolygongeneration/components/geometry/common/datatype/HalfEdgeMesh and use in Representations and stuff.
 */
@Getter
@Setter
public class HalfEdgeMesh {

    private final List<HalfEdge> edges;
    private final Set<HalfEdgeVertex> vertices;
    private final Set<HalfEdge> polygons;

    public HalfEdgeMesh() {
        this.edges = new ArrayList<>();
        this.vertices = new HashSet<>();
        this.polygons = new HashSet<>();
    }

    /**
     * Searches for the edge with the longest chain in the mesh
     * @return the start of the longest edge-chain
     */
    public HalfEdge getStartOfLongestChain(){
        Map<HalfEdge, Integer> chainLengths = new HashMap<>();

        HalfEdge longestEdge = null;
        int longestChainLength = 0;

        for (HalfEdge edge : this.getEdges()){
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
    private int computeChainLength(HalfEdge startingEdge, Map<HalfEdge, Integer> chainLengths, Set<HalfEdge> visited){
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
        int chainLength = computeChainLength(startingEdge.getNext(), chainLengths, visited) + 1;
        chainLengths.put(startingEdge, chainLength);
        return chainLength;
    }

    /**
     * Parses an {@link HalfEdgeMeshDTO} instance into a HalfEdgeMesh. Checks for inconsistencies and logs them.
     * @param dto the instance to parse
     * @return a HalfEdgeMesh
     */
    public static HalfEdgeMesh fromDTO(HalfEdgeMeshDTO dto) {
        return null;
    }

    /**
     * Serializes the Mesh into a DTO.
     * @return the serialized Mesh as a DTO
     */
    public HalfEdgeMeshDTO toDTO() {
        return null;
    }

    @Override
    public String toString() {
        return "NOT IMPLEMENTED";
        /*StringBuilder sb = new StringBuilder("HalfEdgeMeshDTO:\n");
        sb.append("\tvertices:\n");
        for (int i = 0; i < vertices.size(); i++) {
            HalfEdgeVertexDTO vertex = vertices.get(i);
            sb.append("\t\t").append(i).append(": ").append(vertex.toString()).append("\n");
        }
        sb.append("\n");

        sb.append("\tEdges:\n");
        for (int i = 0; i < edges.size(); i++) {
            HalfEdgeDTO edge = edges.get(i);
            sb.append("\t\t").append(i).append(": ").append(edge.toString()).append("\n");
        }

        sb.append("\tPolygons:\n");
        for (int i = 0; i < polygons.size(); i++) {
            Integer polygon = polygons.get(i);
            sb.append("\t\t").append(i).append(": ").append(polygon).append("\n");
        }

        return sb.toString();*/
    }
}
