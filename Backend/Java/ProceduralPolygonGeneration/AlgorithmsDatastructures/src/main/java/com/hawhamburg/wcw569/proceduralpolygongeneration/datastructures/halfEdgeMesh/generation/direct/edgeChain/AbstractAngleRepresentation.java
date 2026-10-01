package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.direct.edgeChain;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary.IdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary.NumberIdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.BinaryOperator;

/**
 * Transforms the longest consecutive line in a HalfEdgeMesh into a chain of angles and their lengths and transforms it into an ID List.
 */
@TypeHierarchy("angle")
public abstract class AbstractAngleRepresentation extends EdgeChainRepresentation{
    private final IdDictionary<Double> angleDictionary;
    private final IdDictionary<Double> lengthDictionary;
    private final BinaryOperator<Vector2D> updateOperation;

    AbstractAngleRepresentation(HalfEdgeMesh mesh, BinaryOperator<Vector2D> updateOperation) {
        super(mesh);

        this.angleDictionary = new NumberIdDictionary(this.getGenerator());
        this.lengthDictionary = new NumberIdDictionary(this.getGenerator());
        this.updateOperation = updateOperation;
    }

    @Override
    protected Vector2D nextDirection(Iterator<Long> representationIterator, Generation generation) {
        AngleGeneration angleGeneration = (AngleGeneration) generation;
        Long angleId = representationIterator.next();
        Long lengthId = representationIterator.next();

        if (!this.angleDictionary.contains(angleId)) throw new IllegalArgumentException("invalid id encountered for angles: " + angleId);
        if (!this.lengthDictionary.contains(lengthId)) throw new IllegalArgumentException("invalid id encountered for lengths: " + lengthId);

        double currentAngle = this.angleDictionary.getValue(angleId);
        double currentLength = this.lengthDictionary.getValue(lengthId);

        // The angle from edge to lastVector is stored, but rotation from lastVector to edge is needed
        // angle from lastVector to edge = 360° - angle from edge to lastVector
        Vector2D direction = angleGeneration.getLastVector().mul(currentLength).rotate(2 * Math.PI - currentAngle);
        updateReferenceVector(direction, angleGeneration);
        return direction;
    }

    /**
     * Updates the last stored reference vector to a new Vector
     *
     * @param newReferenceVector the new Vector
     * @param angleGeneration the generation-specific data
     */
    private void updateReferenceVector(Vector2D newReferenceVector, AngleGeneration angleGeneration){
        angleGeneration.setLastVector(this.updateOperation.apply(angleGeneration.getLastVector(), newReferenceVector));
    }

    @Override
    protected List<Long> sanitize(List<Long> representation) {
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


        if (altered){
            System.out.println("Sanitation adjusted input");
        }

        return representation;
    }

    @Override
    protected List<Long> encode(HalfEdgeMesh mesh, Generation generation) {
        AngleGeneration angleGeneration = (AngleGeneration) generation;
        List<HalfEdge> longestChain = this.getLongestChain();
        List<Long> representation = new ArrayList<>();
        for (int i = 0; i <= longestChain.size() - 1; i++) {
            HalfEdge edge = longestChain.get(i);
            Vector2D vector = edge.getVector();

            double angle = vector.angleTo(angleGeneration.getLastVector());
            double length = vector.length();

            representation.add(this.angleDictionary.getId(angle));
            representation.add(this.lengthDictionary.getId(length));
            this.updateReferenceVector(vector, angleGeneration);
        }

        updateReferenceVector(Vector2D.RIGHT, angleGeneration);
        return representation;
    }

    @Override
    protected Generation createGeneration(Sample sample, Path path) {
        return new AngleGeneration(sample, path);
    }

    protected class AngleGeneration extends DirectGeneration {
        private Vector2D lastVector;

        AngleGeneration(Sample sample, Path path) {
            this.lastVector = Vector2D.RIGHT;       //Start with a vector in x direction (could be any vector)
            super(sample, path);
        }

        Vector2D getLastVector() {
            return lastVector;
        }

        void setLastVector(Vector2D lastVector) {
            this.lastVector = lastVector;
        }
    }
}
