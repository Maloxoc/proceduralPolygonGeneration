package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.EdgeChainRepresentation;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeMeshTransformer;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeVertexDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.Vector2D;
import lombok.Getter;

import java.util.*;

/**
 * Base class used to represent Edge chains for use in the simpletiled WFC Model. Transforms a {@link HalfEdgeMeshDTO} into a
 * representation the simpletiled Model can work with.
 * TODO: Kante über Länge definieren und Winkel sind Nachbarn?
 */
@Getter
public abstract class EdgeChainRepresentation extends HalfEdgeMeshTransformer<Long> {
    private final List<HalfEdgeDTO> longestChain;

    protected EdgeChainRepresentation(HalfEdgeMeshDTO mesh) {
        super(mesh);
        this.longestChain = getChain(getStartOfLongestChain());

        List<HalfEdgeDTO> longestChain = this.getLongestChain();
        HalfEdgeVertexDTO first = this.helper.getStart(longestChain.getFirst());
        this.startingPoint = new Vector2D(first.getX(), first.getY());
    }

    @Override
    protected abstract void init(HalfEdgeMeshDTO mesh);

    @Override
    public abstract HalfEdgeMeshDTO transformToMesh(List<Long> representation);

    /**
     * Searches for the edge with the longest chain in the mesh
     * @return the start of the longest edge-chain
     */
    private HalfEdgeDTO getStartOfLongestChain(){
        Map<HalfEdgeDTO, Integer> chainLengths = new HashMap<>();

        HalfEdgeDTO longestEdge = null;
        int longestChainLength = 0;

        for (HalfEdgeDTO edge : this.mesh.getEdges()){
            int currentLength = getChainLength(edge, chainLengths, new HashSet<>());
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
    private int getChainLength(HalfEdgeDTO startingEdge, Map<HalfEdgeDTO, Integer> chainLengths, Set<HalfEdgeDTO> visited){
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
        int chainLength = getChainLength(this.helper.getNext(startingEdge), chainLengths, visited) + 1;
        chainLengths.put(startingEdge, chainLength);
        return chainLength;
    }

    /**
     * Collects the chain of Edges after a starting edge
     * @param startingEdge the edge to start at
     * @return a list of edges following the starting edge
     */
    private List<HalfEdgeDTO> getChain(HalfEdgeDTO startingEdge){
        List<HalfEdgeDTO> chain = new ArrayList<>();
        Set<HalfEdgeDTO> visited = new HashSet<>();

        HalfEdgeDTO current = startingEdge;

        while (!visited.contains(current)){
            visited.add(current);
            chain.add(current);
            current = helper.getNext(current);
        }

        return chain;
    }
}
