package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.EdgeChainRepresentation;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.helper.IdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.Vector2D;

import java.util.List;

/**
 * Transforms the longest consecutive line in a HalfEdgeMesh into an edge chain and transforms it into an ID List.
 */
public class DirectEdgeRepresentation extends EdgeChainRepresentation{
    private final IdDictionary<Vector2D> vectorDictionary;

    public DirectEdgeRepresentation(HalfEdgeMesh mesh) {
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
    protected void encode(HalfEdgeMesh mesh) {
        List<HalfEdge> longestChain = this.getLongestChain();

        for (HalfEdge edge : longestChain){
            Vector2D vector = edge.getVector();
            this.representation.add(this.vectorDictionary.getId(vector));
        }
    }
}
