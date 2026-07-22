package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.EdgeChainRepresentation;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeVertexDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.Vector2D;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Transforms the longest consecutive line in a HalfEdgeMesh into an edge chain and transforms it into an ID List.
 */
public class DirectEdgeRepresentation extends EdgeChainRepresentation{
    private final Map<Long, Vector2D> idToVector;
    private final Map<Vector2D, Long> VectorToId;

    public DirectEdgeRepresentation(HalfEdgeMeshDTO mesh) {
        super(mesh);

        this.idToVector = new HashMap<>();
        this.VectorToId = new HashMap<>();
    }

    @Override
    protected void init(HalfEdgeMeshDTO mesh) {
        List<HalfEdgeDTO> longestChain = this.getLongestChain();

        for (HalfEdgeDTO edge : longestChain){
            Vector2D vector = this.helper.getVector(edge);
            this.VectorToId.computeIfAbsent(vector, v -> {
                idToVector.put(nextId, v);
                return nextId++;
            });

            this.representation.add(this.VectorToId.get(vector));
        }
    }

    @Override
    public HalfEdgeMeshDTO transformToMesh(List<Long> representation) {
        HalfEdgeMeshDTO mesh = new HalfEdgeMeshDTO();

        Vector2D currentPos = this.getStartingPoint();
        List<HalfEdgeVertexDTO> vertices = this.getMesh().getVertices();
        List<HalfEdgeDTO> edges = this.getMesh().getEdges();

        HalfEdgeVertexDTO first = new HalfEdgeVertexDTO();
        first.setX(currentPos.x());
        first.setY(currentPos.y());
        first.setRepresentationalEdgeIndex(edges.size());
        vertices.add(first);

        for (Long id : representation){
            if(!idToVector.containsKey(id)) throw new IllegalArgumentException("Invalid Edge id " + id);
            Vector2D vector = idToVector.get(id);
            currentPos.add(vector);

            HalfEdgeDTO edge = new HalfEdgeDTO();
            HalfEdgeDTO opposite = new HalfEdgeDTO();

            edge.setStartingVertex(vertices.size() - 1);
            opposite.setStartingVertex(vertices.size());

            edge.setOppositeIndex(edges.size() + 1);
            opposite.setOppositeIndex(edges.size());

            edge.setNextIndex(edges.size() + 2);
            opposite.setNextIndex(edges.size() - 2);

            HalfEdgeVertexDTO end = new HalfEdgeVertexDTO();
            end.setX(currentPos.x());
            end.setY(currentPos.y());
            end.setRepresentationalEdgeIndex(edges.size());
            vertices.add(end);

            edges.add(edge);
            edges.add(opposite);
        }

        edges.get(1).setNextIndex(-1);
        edges.get(edges.size() - 2).setOppositeIndex(-1);

        return mesh;
    }
}
