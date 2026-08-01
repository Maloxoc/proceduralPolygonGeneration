package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.EdgeChainRepresentation;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.helper.IdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.helper.NumberIdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.Vector2D;

import java.util.List;

/**
 * Transforms the longest consecutive line in a HalfEdgeMesh into a chain of angles and their lengths and transforms it into an ID List.
 */
public abstract class AbstractAngleRepresentation extends EdgeChainRepresentation{
    private final IdDictionary<Double> angleDictionary;
    private final IdDictionary<Double> lengthDictionary;
    protected Vector2D lastVector;

    public AbstractAngleRepresentation(HalfEdgeMeshDTO mesh) {
        super(mesh);

        this.angleDictionary = new NumberIdDictionary(this.getGenerator());
        this.lengthDictionary = new NumberIdDictionary(this.getGenerator());
        this.lastVector = new Vector2D(1, 0);

        encode(mesh);
    }

    @Override
    protected Vector2D nextDirection(List<Long> representation) {
        Long angleId = representation.removeFirst();
        Long lengthId = representation.removeFirst();

        if (!angleDictionary.contains(angleId)) throw new IllegalArgumentException("invalid id encountered for angles: " + angleId);
        if (!lengthDictionary.contains(lengthId)) throw new IllegalArgumentException("invalid id encountered for lengths: " + lengthId);

        double currentAngle = angleDictionary.getValue(angleId);
        double currentLength = lengthDictionary.getValue(lengthId);

        // The angle from edge to lastVector is stored, but rotation from lastVector to edge is needed
        // angle from lastVector to edge = 360° - angle from edge to lastVector
        Vector2D direction = lastVector.mul(currentLength).rotate(2 * Math.PI - currentAngle);
        updateReferenceVector(direction);
        return direction;
    }

    /**
     * Updates the last stored reference vector to a new Vector
     * @param newReferenceVector the new Vector
     */
    protected abstract void updateReferenceVector(Vector2D newReferenceVector);

    @Override
    protected boolean preBuildCheckup(List<Long> representation) {
        boolean altered = false;
        Long firstId = representation.getFirst();
        Long lastId = representation.getLast();

        if (!this.angleDictionary.contains(firstId)) {
            altered = true;
            representation.removeFirst();
        }

        if (!this.lengthDictionary.contains(lastId)) {
            altered = true;
            representation.removeLast();
        }

        return altered;
    }

    @Override
    protected void encode(HalfEdgeMeshDTO mesh) {
        List<HalfEdgeDTO> longestChain = this.getLongestChain();
        for (int i = 0; i <= longestChain.size() - 1; i++) {
            HalfEdgeDTO edge = longestChain.get(i);
            Vector2D vector = this.meshHelper.getVector(edge);

            double angle = vector.angleTo(this.lastVector);
            double length = vector.length();

            this.representation.add(this.angleDictionary.getId(angle));
            this.representation.add(this.lengthDictionary.getId(length));
            this.updateReferenceVector(vector);
        }

        updateReferenceVector(new Vector2D(1, 0));
    }
}
