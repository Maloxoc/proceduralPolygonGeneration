package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.direct.edgeChain;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary.IdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicConstructor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.util.ArrayList;
import java.util.Iterator;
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
    }

    @Override
    protected Vector2D nextDirection(Iterator<Long> representationIterator, Generation generation) {
        long id = representationIterator.next();

        if(!this.vectorDictionary.contains(id)) throw new IllegalArgumentException("Invalid Edge id " + id);
        return this.vectorDictionary.getValue(id);
    }

    @Override
    protected List<Long> encode(HalfEdgeMesh mesh, Generation generation) {
        List<Long> out = new ArrayList<>();
        List<HalfEdge> longestChain = this.getLongestChain();

        for (HalfEdge edge : longestChain){
            Vector2D vector = edge.getVector();
            out.add(this.vectorDictionary.getId(vector));
        }

        return out;
    }
}
