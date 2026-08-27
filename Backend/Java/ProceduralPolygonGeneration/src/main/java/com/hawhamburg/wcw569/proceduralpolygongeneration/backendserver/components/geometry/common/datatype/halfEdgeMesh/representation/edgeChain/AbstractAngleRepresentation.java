package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.edgeChain;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.dictionary.IdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.dictionary.NumberIdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.hierarchicalNaming.TypeHierarchy;

import java.util.List;

/**
 * Transforms the longest consecutive line in a HalfEdgeMesh into a chain of angles and their lengths and transforms it into an ID List.
 */
@TypeHierarchy("angle")
public abstract class AbstractAngleRepresentation extends EdgeChainRepresentation{
    private final IdDictionary<Double> angleDictionary;
    private final IdDictionary<Double> lengthDictionary;
    protected Vector2D lastVector;

    public AbstractAngleRepresentation(HalfEdgeMesh mesh) {
        super(mesh);

        this.angleDictionary = new NumberIdDictionary(this.getGenerator());
        this.lengthDictionary = new NumberIdDictionary(this.getGenerator());
        this.lastVector = new Vector2D(1, 0);       //Start with a vector in x direction (could be any vector)

        encode(mesh);
    }

    @Override
    protected Vector2D nextDirection(List<Long> representation) {
        Long angleId = representation.removeFirst();
        Long lengthId = representation.removeFirst();

        if (!this.angleDictionary.contains(angleId)) throw new IllegalArgumentException("invalid id encountered for angles: " + angleId);
        if (!this.lengthDictionary.contains(lengthId)) throw new IllegalArgumentException("invalid id encountered for lengths: " + lengthId);

        double currentAngle = this.angleDictionary.getValue(angleId);
        double currentLength = this.lengthDictionary.getValue(lengthId);

        // The angle from edge to lastVector is stored, but rotation from lastVector to edge is needed
        // angle from lastVector to edge = 360° - angle from edge to lastVector
        Vector2D direction = this.lastVector.mul(currentLength).rotate(2 * Math.PI - currentAngle);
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
    protected void encode(HalfEdgeMesh mesh) {
        List<HalfEdge> longestChain = this.getLongestChain();
        for (int i = 0; i <= longestChain.size() - 1; i++) {
            HalfEdge edge = longestChain.get(i);
            Vector2D vector = edge.getVector();

            double angle = vector.angleTo(this.lastVector);
            double length = vector.length();

            this.representation.add(this.angleDictionary.getId(angle));
            this.representation.add(this.lengthDictionary.getId(length));
            this.updateReferenceVector(vector);
        }

        updateReferenceVector(new Vector2D(1, 0));
    }
}
