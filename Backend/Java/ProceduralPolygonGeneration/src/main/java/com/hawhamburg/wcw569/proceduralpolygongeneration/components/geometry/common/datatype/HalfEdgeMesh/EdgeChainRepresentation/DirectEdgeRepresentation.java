package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.EdgeChainRepresentation;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.helper.IdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.Vector2D;

import java.util.List;

/**
 * Transforms the longest consecutive line in a HalfEdgeMesh into an edge chain and transforms it into an ID List.
 */
public class DirectEdgeRepresentation extends EdgeChainRepresentation{
    private final IdDictionary<Vector2D> vectorDictionary;

    public DirectEdgeRepresentation(HalfEdgeMeshDTO mesh) {
        super(mesh);
        this.vectorDictionary = new IdDictionary<>(this.getGenerator());
        encode(mesh);
    }

    @Override
    protected Vector2D nextDirection(List<Long> representation) {
        long id = representation.removeFirst();

        if(!vectorDictionary.contains(id)) throw new IllegalArgumentException("Invalid Edge id " + id);
        return vectorDictionary.getValue(id);
    }

    @Override
    protected boolean preBuildCheckup(List<Long> representation) {
        return false;
    }

    @Override
    protected void encode(HalfEdgeMeshDTO mesh) {
        List<HalfEdgeDTO> longestChain = this.getLongestChain();

        for (HalfEdgeDTO edge : longestChain){
            Vector2D vector = this.meshHelper.getVector(edge);
            this.representation.add(this.vectorDictionary.getId(vector));
        }
    }
}
