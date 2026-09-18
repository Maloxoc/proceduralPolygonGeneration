package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.representation.edgeChain;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary.IdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicConstructor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.util.List;

/**
 * Transforms the longest consecutive line in a HalfEdgeMesh into an edge chain and transforms it into an ID List.
 */
@TypeHierarchy("directEdge")
@PublicClass
public class DirectEdgeRepresentation extends EdgeChainRepresentation{
    private final IdDictionary<Vector2D> vectorDictionary;

    @PublicConstructor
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
            this.getRepresentation().add(this.vectorDictionary.getId(vector));
        }
    }
}
