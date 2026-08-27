package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.edgeChain;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.dictionary.IdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.hierarchicalNaming.TypeHierarchy;

import java.util.List;

/**
 * Transforms the longest consecutive line in a HalfEdgeMesh into an edge chain and transforms it into an ID List.
 */
@TypeHierarchy("directEdge")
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

        if(!this.vectorDictionary.contains(id)) throw new IllegalArgumentException("Invalid Edge id " + id);
        return this.vectorDictionary.getValue(id);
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
