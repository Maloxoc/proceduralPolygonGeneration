package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.exception.AmbiguousDataException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.CircularTreeMap;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.Tuple;

import java.util.*;

/**
 * Manages {@link DirectionOrientedTile} instances
 */
public class DirectionOrientedTileManager {
    private final double acceptanceThreshold;
    private final Map<DirectionOrientedTile, Integer> directionOrientedTileCounts;
    private final Map<DirectionOrientedTile, List<DirectionOrientedTile>> neighbours;

    private int nodeCount;
    private DirectionOrientedTile nucleus;

    /**
     * Stores which directionOrientedTiles can be compatible with a single direction
     */
    private final NavigableMap<Double, List<DirectionOrientedTile>> referenceJoint;
    private final Map<Double, OpenReferenceEntry> openReferences;
    private boolean built;
    private final Heuristic heuristic;

    public DirectionOrientedTileManager(Heuristic heuristic, double acceptanceThreshold) {
        if (heuristic == null) throw new IllegalArgumentException("heuristic cannot be null");
        this.acceptanceThreshold = acceptanceThreshold;

        this.directionOrientedTileCounts = new HashMap<>();
        this.neighbours = new HashMap<>();
        this.referenceJoint = new CircularTreeMap<>();
        this.openReferences = new HashMap<>();
        this.built = false;

        this.nodeCount = 0;
        this.heuristic = heuristic;
    }

    /**
     * Clears any procedural progress.
     * Does not clear the preset data, use {@link #build(HalfEdgeMesh)} instead.
     */
    public void clear() {
        this.openReferences.clear();
        this.referenceJoint.clear();

        this.nodeCount = 0;
    }

    /**
     * Resets the manager
     */
    private void reset() {
        this.clear();

        this.built = false;
        this.neighbours.clear();
        this.directionOrientedTileCounts.clear();
    }

    /**
     * Returns a random compatible tile
     * @param tile the tile to get a compatible tile for
     * @param outgoingAngle the angle of the outgoing edge
     * @param random the random generator to use during selection
     * @return a tile compatible with the outgoing angle
     */
    private DirectionOrientedTile getCompatibleTile(DirectionOrientedTile tile, double outgoingAngle, Random random){
        double otherRadians = this.getNearestClusterCenter(outgoingAngle + Math.PI);
        OpenReferenceEntry possibleCandidates = this.openReferences.get(otherRadians);
        if (!possibleCandidates.hasCompatibleTile(tile)) return createCompatibleTile(tile, outgoingAngle, random);

        else return getCompatibleTile(tile, possibleCandidates, random);
    }

    /**
     * Creates a tile that is compatible with the original tile and the direction
     * of the selected edge (one of its neighbors that has an edge in the opposing direction)
     * @param tile the tile to select a neighbor from
     * @param outgoingAngle the direction of the selected edge
     * @param random the random generator to use during selection
     * @return the newly created tile
     */
    private DirectionOrientedTile createCompatibleTile(DirectionOrientedTile tile, double outgoingAngle, Random random) {
        List<DirectionOrientedTile> neighbours = this.neighbours.get(tile);
        if (neighbours == null) throw new IllegalArgumentException("neighbours cannot be null during this stage");

        double oppositeDirection = this.getNearestClusterCenter(outgoingAngle + Math.PI);
        List<DirectionOrientedTile> possibleCandidates = neighbours.stream().filter(t -> t.hasOpenStub(oppositeDirection)).toList();
        return this.randomSelection(possibleCandidates, random).getClearInstance();
    }

    /**
     * Returns a random compatible tile
     * @param possibleCandidates the possible candidates
     * @param random the random generator to use during selection
     * @return a randomly selected possible neighbor
     */
    private DirectionOrientedTile getCompatibleTile(DirectionOrientedTile original, OpenReferenceEntry possibleCandidates, Random random){
        List<DirectionOrientedTile> possibleSelections = possibleCandidates.getCompatibleTiles(original);
        return this.randomSelection(possibleSelections, random);
    }

    /**
     * Builds the {@link #referenceJoint} and {@link #directionOrientedTileCounts} from
     * @param mesh the mesh to use as reference
     * @throws AmbiguousDataException if the cluster centers are too close to each other
     */
    public void build(HalfEdgeMesh mesh) throws AmbiguousDataException {
        if (this.built) this.reset();
        this.built = true;
        NavigableSet<Double> angles = precomputeAngles(mesh);

        this.addClusterCenters(angles);

        for (HalfEdgeVertex vertex : mesh.getVertices()) {
            this.addVertex(vertex);
        }

        addNeighbours();
    }

    /**
     * Experimental function that adds all compatible tiles as neighbors
     */
    private void addNeighbours() {
        for (DirectionOrientedTile tile : this.directionOrientedTileCounts.keySet()) {
            List<Double> directions = tile.getOpenDirections();
            List<DirectionOrientedTile> neighbours = this.neighbours.get(tile);
            for (double direction : directions) {
                double opposite = this.getNearestClusterCenter(direction + Math.PI);
                neighbours.addAll(this.referenceJoint.get(opposite));
            }
        }
    }

    /**
     * Starts the generation by selecting a random nucleus
     * @param random the random generator to use while selecting the nucleus
     */
    public void startGeneration(Random random) {
        DirectionOrientedTile nucleus = getNucleus(random);
        this.nodeCount++;

        for (Double direction : nucleus.getOpenDirections()){
            this.openReferences.get(direction).add(nucleus, this.neighbours.get(nucleus));
        }

        this.nucleus = nucleus;
    }

    /**
     * Selects a random nucleus
     * @param random the random generator to use
     * @return the randomly selected nucleus
     */
    private DirectionOrientedTile getNucleus(Random random) {
        int availableTiles = this.directionOrientedTileCounts.values().stream().mapToInt(Integer::intValue).sum();
        int selectionThreshold = random.nextInt(1, availableTiles);

        int currentSum = 0;
        for (Map.Entry<DirectionOrientedTile, Integer> entry : directionOrientedTileCounts.entrySet()) {
            currentSum += entry.getValue();
            if (currentSum >= selectionThreshold) return entry.getKey().getClearInstance();
        }

        throw new IllegalStateException("No nucleus found");
    }

    public void observe(DirectionOrientedTile tile, Random random) {
        List<Double> openDirections = tile.getOpenDirections();
        if (openDirections.isEmpty()) return;

        int index = random.nextInt(openDirections.size());
        double direction = openDirections.get(index);
        DirectionOrientedTile other = this.getCompatibleTile(tile, direction, random);

        tile.connect(other, direction);
        other.connect(tile, this.getNearestClusterCenter(direction + Math.PI));

        removeOpenReferences(tile, direction, other);
    }

    /**
     * Removes two tiles from their respective open reference entries
     * @param tile the first tile to remove
     * @param direction the direction from which the first tile will be removed,
     *                  the reverse direction from which the second tile will be removed
     * @param other the second tile to remove
     */
    private void removeOpenReferences(DirectionOrientedTile tile, double direction, DirectionOrientedTile other) {
        double opposite = this.getNearestClusterCenter(direction + Math.PI);
        this.openReferences.get(direction).remove(tile);
        this.openReferences.get(opposite).remove(other);
    }

    /**
     * Adds the cluster centers to the {@link #referenceJoint}
     * @param clusterCenters The centers of the angle clusters
     */
    private void addClusterCenters(NavigableSet<Double> clusterCenters) {
        for (double clusterCenter : clusterCenters) {
            this.referenceJoint.put(clusterCenter, new ArrayList<>());
            this.openReferences.put(clusterCenter, new OpenReferenceEntry());
        }
    }

    /**
     * adds a single vertex as preset
     * @param vertex the vertex to add
     */
    private void addVertex(HalfEdgeVertex vertex) {
        List<Double> directions = this.getDirections(vertex);
        //Set<HalfEdgeVertex> adjacentVertices = vertex.getAdjacentVertices();

        DirectionOrientedTile preset = new DirectionOrientedTile(directions);
        this.directionOrientedTileCounts.putIfAbsent(preset, 0);
        this.neighbours.putIfAbsent(preset, new ArrayList<>());
        this.directionOrientedTileCounts.put(preset, this.directionOrientedTileCounts.get(preset) + 1);

        for (double direction : directions) {
            this.referenceJoint.get(direction).add(preset);
        }
    }

    /**
     * Calculates the angles of outgoing edges from a vertex and rounds them to the nearest cluster center
     * @param vertex the vertex to consider
     * @return a list of rounded directions in radians
     */
    private List<Double> getDirections(HalfEdgeVertex vertex) {
        return vertex
                .getOutgoingEdges()
                .stream()
                .map(HalfEdge::getVector)
                .map(Vector2D.RIGHT::angleTo)
                .map(this::getNearestClusterCenter)
                .toList();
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

    /**
     * Selects the next unobserved tile based on the initially selected heuristic
     * @return the next unobserved tile
     */
    public DirectionOrientedTile nextUnobservedTile() {
        Iterator<Tuple<Double, DirectionOrientedTile>> iterator = switch (this.heuristic){
            case SCANLINE -> new ScanlineIterator();
            case MRV ->  new MRVIterator();
            case ENTROPY -> new EntropyIterator();
        };

        while (iterator.hasNext()){
            Tuple<Double, DirectionOrientedTile> nextEntry = iterator.next();
            double nextDirection = nextEntry.getFirst();
            DirectionOrientedTile nextTile = nextEntry.getSecond();
            if (!nextTile.isSatisfied()) {
                this.openReferences.get(nextDirection).remove(nextTile);
                return nextTile;
            }
        }
        return null;
    }

    /**
     * Selects a random {@link DirectionOrientedTile} from a collection. Is weighted
     * @param tiles the tiles to select from
     * @param random the random generator to use while selecting the element
     * @return a randomly picked weighted tile
     */
    private DirectionOrientedTile randomSelection(Collection<DirectionOrientedTile> tiles, Random random) {
        double sumOfWeights = tiles.stream()
                .mapToDouble(
                        tile -> directionOrientedTileCounts.get(tile) * tile.getWeight()
                )
                .sum();

        double selectionThreshold = random.nextDouble(0, sumOfWeights);

        double currentSum = 0.0;
        for (DirectionOrientedTile tile : tiles) {
            currentSum += tile.getWeight();
            if (currentSum >= selectionThreshold) return tile;
        }

        throw new IllegalStateException("No selection possible");
    }

    /**
     * If mesh-information has been
     * @return true, if a mesh has been processed, false otherwise
     */
    public boolean isBuilt() {
        return built;
    }

    /**
     * returns the amount of tiles currently handled by the manager
     * @return the amount of observed nodes
     */
    public int getNodeCount() {
        return nodeCount;
    }

    public DirectionOrientedTile getNucleus() {
        return nucleus;
    }

    /**
     * An iterator that searches for open entries in counter-clockwise insertion order
     */
    private class ScanlineIterator implements Iterator<Tuple<Double, DirectionOrientedTile>> {
        private double currentDirection = referenceJoint.ceilingKey(0.0);
        private Iterator<DirectionOrientedTile> currentIterator = openReferences.get(this.currentDirection).getListIterator();

        @Override
        public boolean hasNext() {
            if (currentIterator.hasNext()) return true;
            double peekDirection = referenceJoint.higherKey(this.currentDirection);
            Set<Double> visited = new HashSet<>();
            while (peekDirection >= this.currentDirection){
                if (!visited.add(peekDirection)) return false;
                if (openReferences.get(peekDirection).getListIterator().hasNext()) return true;
                peekDirection = referenceJoint.higherKey(peekDirection);
            }

            return false;
        }

        @Override
        public Tuple<Double, DirectionOrientedTile> next() {
            //OpenReferenceEntries may be empty themselves
            Set<Double> visited = new HashSet<>();
            while (!this.currentIterator.hasNext()){
                if (!visited.add(this.currentDirection)) throw new NoSuchElementException();
                this.currentDirection = referenceJoint.higherKey(this.currentDirection);
                this.currentIterator = openReferences.get(this.currentDirection).getListIterator();
            }

            return new Tuple<>(this.currentDirection, this.currentIterator.next());
        }
    }

    /**
     * An iterator that iterates over the open entries in MRV insertion order
     */
    private class MRVIterator implements Iterator<Tuple<Double, DirectionOrientedTile>> {
        private final Iterator<Tuple<Double, DirectionOrientedTile>> iterator;

        private MRVIterator() {
            TreeMap<Integer, Tuple<Double, DirectionOrientedTile>> tree = new TreeMap<>();

            for (Map.Entry<Double, OpenReferenceEntry> entry : openReferences.entrySet()) {
                int index = 0;
                Double direction = entry.getKey();
                OpenReferenceEntry openReferences = entry.getValue();
                Iterator<DirectionOrientedTile> iterator = openReferences.getListIterator();
                while (iterator.hasNext()) {
                    DirectionOrientedTile tile = iterator.next();
                    tree.put(openReferences.getRemainingValues(index), new Tuple<>(direction, tile));
                    index++;
                }
            }

            this.iterator = tree.values().iterator();
        }

        @Override
        public boolean hasNext() {
            return this.iterator.hasNext();
        }

        @Override
        public Tuple<Double, DirectionOrientedTile> next() {
            return this.iterator.next();
        }
    }

    /**
     * An iterator that iterates over the open entries in MRV insertion order
     */
    private class EntropyIterator implements Iterator<Tuple<Double, DirectionOrientedTile>> {
        private final Iterator<Tuple<Double, DirectionOrientedTile>> iterator;

        private EntropyIterator() {
            TreeMap<Double, Tuple<Double, DirectionOrientedTile>> tree = new TreeMap<>();

            for (Map.Entry<Double, OpenReferenceEntry> entry : openReferences.entrySet()) {
                int index = 0;
                Double direction = entry.getKey();
                OpenReferenceEntry openReferences = entry.getValue();
                Iterator<DirectionOrientedTile> iterator = openReferences.getListIterator();
                while (iterator.hasNext()) {
                    DirectionOrientedTile tile = iterator.next();
                    tree.put(openReferences.getEntropy(index), new Tuple<>(direction, tile));
                    index++;
                }
            }

            this.iterator = tree.values().iterator();
        }

        @Override
        public boolean hasNext() {
            return this.iterator.hasNext();
        }

        @Override
        public Tuple<Double, DirectionOrientedTile> next() {
            return this.iterator.next();
        }
    }
}
