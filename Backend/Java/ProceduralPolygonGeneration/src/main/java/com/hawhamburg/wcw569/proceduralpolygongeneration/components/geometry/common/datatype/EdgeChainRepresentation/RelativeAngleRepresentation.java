package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.EdgeChainRepresentation;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeVertexDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.Vector2D;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Transforms the longest consecutive line in a HalfEdgeMesh into a chain of relative angles and their lengths and transforms it into an ID List.
 */
public class RelativeAngleRepresentation extends EdgeChainRepresentation{
    private final Map<Long, Double> idToAngle;
    private final Map<Double, Long> angleToId;

    private final Map<Long, Double> idToLength;
    private final Map<Double, Long> lengthToId;

    public RelativeAngleRepresentation(HalfEdgeMeshDTO mesh) {
        super(mesh);

        this.idToAngle = new HashMap<>();
        this.angleToId = new HashMap<>();
        this.idToLength = new HashMap<>();
        this.lengthToId = new HashMap<>();
    }

    @Override
    protected void init(HalfEdgeMeshDTO mesh) {
        List<HalfEdgeDTO> longestChain = this.getLongestChain();

        Vector2D lastVector = new Vector2D(1, 0);
        for (int i = 0; i <= longestChain.size() - 1; i++) {
            HalfEdgeDTO edge = longestChain.get(i);
            Vector2D vector = this.helper.getVector(edge);

            double absAngle = vector.angleTo(lastVector);
            double length = vector.length();

            this.angleToId.computeIfAbsent(absAngle, angle -> {
                idToAngle.put(nextId, angle);
                return nextId++;
            });

            this.lengthToId.computeIfAbsent(length, l -> {
                idToLength.put(nextId, l);
                return nextId++;
            });

            this.representation.add(this.angleToId.get(absAngle));
            this.representation.add(this.lengthToId.get(length));

            lastVector = vector;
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

        Long firstId = representation.getFirst();
        Long lastId = representation.getLast();
        if (!idToAngle.containsKey(firstId)) {
            long firstAngle = idToAngle.keySet().iterator().next();
            representation.addFirst(firstAngle);
        }

        if (!idToLength.containsKey(lastId)) {
            long lastLength = idToLength.keySet().stream().max(Long::compareTo).orElse(-1L);
            representation.addLast(lastLength);
        }

        Vector2D lastDirection = new Vector2D(1, 0);

        for (int i = 0; i < representation.size() - 1; i += 2) {
            Long angleId = representation.get(i);
            Long lengthId = representation.get(i + 1);
            if (!idToAngle.containsKey(angleId)) throw new IllegalArgumentException("invalid id encountered for angles: " + angleId);
            if (!idToLength.containsKey(lengthId)) throw new IllegalArgumentException("invalid id encountered for lengths: " + lengthId);

            double currentAngle = idToAngle.get(angleId);
            double currentLength = idToLength.get(lengthId);

            Vector2D direction = lastDirection.mul(currentLength);
            direction = direction.rotate(currentAngle);
            currentPos.add(direction);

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
            lastDirection = direction.normalize();
        }

        edges.get(1).setNextIndex(-1);
        edges.get(edges.size() - 2).setOppositeIndex(-1);

        return mesh;
    }
}
