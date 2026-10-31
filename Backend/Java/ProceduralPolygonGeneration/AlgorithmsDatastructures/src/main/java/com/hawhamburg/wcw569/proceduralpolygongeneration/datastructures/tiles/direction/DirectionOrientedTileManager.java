package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.exception.AmbiguousDataException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.CircularTreeMap;

import java.util.*;

/**
 * Manages {@link DirectionOrientedTile} instances
 */
public class DirectionOrientedTileManager {
    private final double acceptanceThreshold;
    private final Map<DirectionOrientedTile, Integer> directionOrientedTileCounts;

    /**
     * Stores which directionOrientedTiles can be compatible with a single direction
     */
    private final NavigableMap<Double, List<DirectionOrientedTile>> referenceJoint;
    private final Map<Double, List<DirectionOrientedTile>> openReferences;
    private boolean built;

    public DirectionOrientedTileManager(double acceptanceThreshold) {
        this.acceptanceThreshold = acceptanceThreshold;

        this.directionOrientedTileCounts = new HashMap<>();
        this.referenceJoint = new CircularTreeMap<>();
        this.openReferences = new HashMap<>();
        this.built = false;
    }

    /**
     * Resets the manager
     */
    private void reset() {
        this.built = false;
        this.referenceJoint.clear();
        this.directionOrientedTileCounts.clear();
        this.openReferences.clear();
    }

    /**
     * Returns a random compatible tile
     * @param outgoingAngle the angle of the outgoing edge
     * @return TODO
     * TODO: Tiles müssen verbunden werden
     */
    public DirectionOrientedTile getCompatibleTile(double outgoingAngle){
        double otherRadians = this.getNearestClusterCenter(outgoingAngle + Math.PI);
        List<DirectionOrientedTile> possibleCandidates = this.openReferences.get(otherRadians);
        if (possibleCandidates.isEmpty()) return createCompatibleTile(outgoingAngle);

        else return getCompatibleTile(possibleCandidates);
    }

    /**
     * Returns a random compatible tile
     * @param outgoingAngle the an
     * @param possibleCandidates
     * @return
     */
    private DirectionOrientedTile getCompatibleTile(List<DirectionOrientedTile> possibleCandidates){
        return null;
    }

    /**
     * Builds the {@link #referenceJoint} and {@link #directionOrientedTileCounts} from
     * @param mesh the mesh to use as reference
     * @throws AmbiguousDataException if the cluster centers are too close to each other
     */
    public void build(HalfEdgeMesh mesh) throws AmbiguousDataException {
        this.reset();
        this.built = true;
        NavigableSet<Double> angles = precomputeAngles(mesh);

        this.addClusterCenters(angles);

        for (HalfEdgeVertex vertex : mesh.getVertices()) {
            this.addVertex(vertex, angles);
        }
    }

    /**
     * Adds the cluster centers to the {@link #referenceJoint}
     * @param clusterCenters The centers of the angle clusters
     */
    private void addClusterCenters(NavigableSet<Double> clusterCenters) {
        for (double clusterCenter : clusterCenters) {
            this.referenceJoint.put(clusterCenter, new ArrayList<>());
            this.openReferences.put(clusterCenter, new ArrayList<>());
        }
    }

    /**
     * adds a single vertex as preset
     * @param vertex the vertex to add
     * @param angles the precomputed cluster-centers
     */
    private void addVertex(HalfEdgeVertex vertex, NavigableSet<Double> angles) {
        List<Double> directions = vertex
                .getOutgoingEdges()
                .stream()
                .map(HalfEdge::getVector)
                .map(Vector2D.RIGHT::angleTo)
                .map(this::getNearestClusterCenter)
                .toList();


        DirectionOrientedTile preset = new DirectionOrientedTile(directions);
        this.directionOrientedTileCounts.putIfAbsent(preset, 0);
        this.directionOrientedTileCounts.put(preset, this.directionOrientedTileCounts.get(preset) + 1);

        for (double direction : directions) {
            this.referenceJoint.get(direction).add(preset);
        }
    }

    /**
     * Calculates the nearest cluster center
     * @param radians the angle to detect the nearest center to
     * @return the nearest cluster center, even if not within reach of {@link #acceptanceThreshold}
     */
    private double getNearestClusterCenter(double radians) throws IllegalArgumentException {
        radians = radians % Math.TAU;
        double floorValue = this.referenceJoint.floorKey(radians);
        double ceilValue = this.referenceJoint.ceilingKey(radians);

        double difToFloor = radians - floorValue;
        double difToCeil = ceilValue - radians;

        while (difToFloor < 0) difToFloor += Math.TAU;
        while (difToCeil < 0)  difToCeil += Math.TAU;

        double nearestCenter;

        if (difToFloor > difToCeil) nearestCenter = ceilValue;
        else nearestCenter = floorValue;

        if (Math.abs(nearestCenter - radians) < this.acceptanceThreshold) throw new IllegalArgumentException("Provided angle does not fall into any angle clusters");
        return nearestCenter;
    }

    /**
     * Precomputes the angles to determine clusters.
     * @param mesh the mesh to build the relevant datastructures from
     * @return a set containing the cluster centers
     * @throws AmbiguousDataException if the cluster centers are too close to each other
     */
    private NavigableSet<Double> precomputeAngles(HalfEdgeMesh mesh) throws AmbiguousDataException {
        NavigableSet<Double> angles = new TreeSet<>();

        for (HalfEdge edge : mesh.getEdges()) {
            angles.add(Vector2D.RIGHT.angleTo(edge.getVector()));
        }

        return this.retainClusterCenters(angles);
    }

    /**
     * Retains only the cluster centers
     * @param angles the precomputed angles
     * @throws AmbiguousDataException if the cluster centers are too close to each other
     */
    private NavigableSet<Double> retainClusterCenters(NavigableSet<Double> angles) throws AmbiguousDataException {
        NavigableSet<Double> centerSet = new TreeSet<>();
        Iterator<Double> iterator = angles.iterator();

        while (iterator.hasNext()) {
            centerSet.add(findClusterCenter(iterator));
        }

        ambiguityCheck(centerSet);
        return centerSet;
    }

    /**
     * Finds a cluster center given a sorted iterator
     * @param iterator the iterator over the sorted data
     * @return the center of the cluster
     */
    private double findClusterCenter(Iterator<Double> iterator) {
        double min = iterator.next();
        double current = min;
        while (iterator.hasNext()) {
            // < === acceptance threshold === > A < === acceptance threshold === >< === acceptance threshold === > B < === acceptance threshold === >
            // therefore, needs twice the acceptance threshold
            if (current - min > this.acceptanceThreshold * 2) continue;
            current = iterator.next();
        }

        return min + (current - min) / 2;
    }

    /**
     * Checks, if ambiguous clusters have been inserted
     * @param centerSet a sorted set containing the cluster center
     * @throws AmbiguousDataException if ambiguous cluster centers have been detected
     */
    private void ambiguityCheck(NavigableSet<Double> centerSet) throws AmbiguousDataException {
        Iterator<Double> iterator = centerSet.iterator();
        double first = iterator.next();
        double current = iterator.next();
        while (iterator.hasNext()) {
            // < === acceptance threshold === > A < === acceptance threshold === >< === acceptance threshold === > B < === acceptance threshold === >
            // therefore, needs twice the acceptance threshold
            if (current - first < 2 * this.acceptanceThreshold) throw new AmbiguousDataException("Ambiguous cluster centers detected with centers at %f and %f".formatted(first, current));
            first = current;
            current = iterator.next();
        }
    }


}
