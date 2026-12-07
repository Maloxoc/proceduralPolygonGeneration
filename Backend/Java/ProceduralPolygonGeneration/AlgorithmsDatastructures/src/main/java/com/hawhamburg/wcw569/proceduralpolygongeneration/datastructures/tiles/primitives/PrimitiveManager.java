package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.primitives;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.primitives.backtracking.OperationInformation;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.primitives.backtracking.Rejections;
import com.hawhamburg.wcw569.proceduralpolygongeneration.exception.AmbiguousDataException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.CircularTreeMap;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.Tuple;

import java.util.*;

/**
 * Manages {@link Primitive} instances
 */
public class PrimitiveManager {
    private final double acceptanceThreshold;
    private double closurePriority;
    private final Map<Primitive, Integer> directionOrientedTileCounts;
    private final Map<Primitive, List<Primitive>> neighbours;

    private int nodeCount;
    private Primitive nucleus;

    /**
     * Stores which directionOrientedTiles can be compatible with a single direction
     */
    private final NavigableMap<Double, List<Primitive>> referenceJoint;
    private final Map<Double, OpenReferenceEntry> openReferences;
    private boolean built;
    private Heuristic heuristic;

    private final Deque<OperationInformation> stack;

    public PrimitiveManager(double closurePriority, double acceptanceThreshold) {
        this(closurePriority, acceptanceThreshold, Heuristic.SCANLINE);
    }

    private PrimitiveManager(double closurePriority, double acceptanceThreshold, Heuristic heuristic) {
        if (heuristic == null) throw new IllegalArgumentException("heuristic cannot be null");
        this.acceptanceThreshold = acceptanceThreshold;
        this.closurePriority = closurePriority;

        this.directionOrientedTileCounts = new HashMap<>();
        this.neighbours = new HashMap<>();
        this.referenceJoint = new CircularTreeMap<>();
        this.openReferences = new HashMap<>();
        this.built = false;

        this.nodeCount = 0;
        this.heuristic = heuristic;

        this.stack = new ArrayDeque<>();
    }

    /**
     * Clears any procedural progress.
     * Does not clear the preset data, use {@link #build(HalfEdgeMesh)} instead.
     */
    public void clear() {
        for (OpenReferenceEntry openReferenceEntry : openReferences.values()) {
            openReferenceEntry.clear();
        }
        this.stack.clear();
        this.nucleus = null;

        this.nodeCount = 0;
    }

    /**
     * Resets the manager
     */
    private void reset() {
        this.clear();

        this.built = false;
        this.neighbours.clear();
        this.referenceJoint.clear();
        this.directionOrientedTileCounts.clear();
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
     * Adds all compatible tiles as neighbors
     */
    private void addNeighbours() {
        for (Primitive tile : this.directionOrientedTileCounts.keySet()) {
            List<Double> directions = tile.getOpenDirections();
            List<Primitive> neighbours = this.neighbours.get(tile);
            Set<Primitive> neighbourSet = new HashSet<>();
            for (double direction : directions) {
                double opposite = this.getNearestClusterCenter(direction + Math.PI);
                neighbourSet.addAll(this.referenceJoint.get(opposite));
            }

            neighbours.addAll(neighbourSet);
        }
    }

    /**
     * Starts the generation by selecting a random nucleus
     * @param random the random generator to use while selecting the nucleus
     */
    public void startGeneration(Random random) {
        Primitive nucleus = getNucleus(random);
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
    private Primitive getNucleus(Random random) {
        int availableTiles = this.directionOrientedTileCounts.values().stream().mapToInt(Integer::intValue).sum();
        int selectionThreshold = random.nextInt(0, availableTiles);

        int currentSum = 0;
        for (Map.Entry<Primitive, Integer> entry : directionOrientedTileCounts.entrySet()) {
            currentSum += entry.getValue();
            if (currentSum >= selectionThreshold) return entry.getKey().getClearInstance();
        }

        throw new IllegalStateException("No nucleus found");
    }

    /**
     * Connects a tile to a random open direction. On a dead end, backtracks.
     * @param tile the tile to connect
     * @param random a random generator to use during selection
     * @return true, if a connection was made or all Stubs are already connected, false if the search space is exhausted
     */
    public boolean observe(Primitive tile, Random random) {
        List<Double> openDirections = tile.getOpenDirections();
        if (openDirections.isEmpty()) return true;

        Primitive current = tile;
        double direction = openDirections.get(random.nextInt(openDirections.size()));
        Rejections rejections = Rejections.none();

        while (true){
            Candidate candidate = this.selectCandidate(current, direction, rejections, random);
            if (candidate != null) {
                this.apply(current, direction, candidate, rejections);
                return true;
            }

            if (this.stack.isEmpty()) return false;

            // dead end, undo the last operation and forbid its choice for that decision
            OperationInformation last = this.stack.poll();
            this.undo(last);
            current = last.tile();
            direction = last.direction();
            rejections = last.rejections().with(last.other(), last.otherCreated());
        }
    }

    /**
     * Selects a suitable tile to connect a vertex from. Prefers already existing nodes, but can create new nodes if necessary
     * @param tile the tile to find a suitable connection to
     * @param direction the direction of the edge to be created
     * @param rejections the previously banned tiles
     * @param random the random generator to use during selection
     * @return a Candidate for a new connection out of tile
     */
    private Candidate selectCandidate(Primitive tile, double direction, Rejections rejections, Random random) {
        double opposite = this.getNearestClusterCenter(direction + Math.PI);

        if (random.nextDouble() < this.closurePriority) {
            List<Primitive> existing = this.openReferences.get(opposite)
                    .getCompatibleTiles(tile)
                    .stream()
                    .filter(t -> !rejections.instances().contains(t))
                    .toList();

            if (!existing.isEmpty()) return new Candidate(this.randomSelection(existing, random), false);
        }

        List<Primitive> neighbours = this.neighbours.get(tile);
        if (neighbours == null) throw new IllegalArgumentException("neighbours cannot be null during this stage");

        List<Primitive> prototypes = neighbours
                .stream()
                .distinct()
                .filter(t -> t.hasOpenStub(opposite))
                .filter(t -> !rejections.prototypes().contains(t))
                .toList();

        if (prototypes.isEmpty()) return null; // dead end

        return new Candidate(this.randomSelection(prototypes, random), true);
    }

    /**
     * Applies changes to the logical angle graph by connecting two tiles
     * @param tile the first tile
     * @param direction the direction of the connection out of the first tile
     * @param candidate the tile (or its prototype) to connect to
     * @param rejections the previously banned tiles (needed for backtracking)
     */
    private void apply(Primitive tile, double direction, Candidate candidate, Rejections rejections) {
        double opposite = this.getNearestClusterCenter(direction + Math.PI);
        Primitive other = candidate.created() ? candidate.tile().getClearInstance() : candidate.tile();

        int tileIndex = this.openReferences.get(direction).remove(tile);
        int otherIndex = candidate.created() ? -1 : this.openReferences.get(opposite).remove(other);

        tile.connect(other, direction);
        other.connect(tile, opposite);

        if (candidate.created()){
            this.nodeCount++;
            List<Primitive> otherNeighbours = this.neighbours.get(other);
            for (double d : other.getOpenDirections()) {
                this.openReferences.get(d).add(other, otherNeighbours);
            }
        }

        this.stack.push(new OperationInformation(tile, direction, tileIndex, other, opposite, otherIndex, candidate.created(), rejections));
    }

    /**
     * reverts an operation during backtracking
     * @param op the operation to undo
     */
    private void undo(OperationInformation op) {
        Primitive other = op.other();

        if (op.otherCreated()) {
            for (double d : other.getOpenDirections()) this.openReferences.get(d).remove(other);
            this.nodeCount--;
            other.disconnect(op.oppositeDirection());
        } else {
            other.disconnect(op.oppositeDirection());
            this.openReferences.get(op.oppositeDirection()).add(op.otherIndex(), other, this.neighbours.get(other));
        }

        op.tile().disconnect(op.direction());
        this.openReferences.get(op.direction()).add(op.tileIndex(), op.tile(), this.neighbours.get(op.tile()));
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

        Primitive preset = new Primitive(directions);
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

        if ((difToFloor > this.acceptanceThreshold) && (difToCeil > this.acceptanceThreshold)) throw new IllegalArgumentException("Provided angle does not fall into any angle clusters");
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

        if (angles.isEmpty()) return centerSet;

        while (iterator.hasNext()) {
            centerSet.add(findClusterCenter(iterator, angles));
        }

        stitchClusters(angles, centerSet);

        ambiguityCheck(centerSet);
        return centerSet;
    }

    /**
     * Finds a cluster center given a sorted iterator
     * @param iterator the iterator over the sorted data
     * @return the center of the cluster
     */
    private double findClusterCenter(Iterator<Double> iterator, NavigableSet<Double> angles) {
        double min = iterator.next();
        double last = min;
        while (iterator.hasNext()) {
            // < === acceptance threshold === > A < === acceptance threshold === >< === acceptance threshold === > B < === acceptance threshold === >
            // therefore, needs twice the acceptance threshold
            Double current = angles.higher(last);
            if (current == null) break;
            if (current - min > this.acceptanceThreshold * 2) break;
            last = iterator.next();
        }

        return min + (last - min) / 2;
    }

    /**
     * If necessary, combines clusters close to 0 and TAU
     * @param angles the possible angles
     * @param centerSet the linear cluster centers
     * @throws AmbiguousDataException if the clusters are too close to each other
     */
    private void stitchClusters(NavigableSet<Double> angles, NavigableSet<Double> centerSet) throws AmbiguousDataException {
        double first = angles.first();
        double last = angles.last();
        if (centerSet.size() > 1 && first + (2 * Math.PI - last) <= 2 * acceptanceThreshold){
            double firstCenter = centerSet.first();
            double lastCenter = centerSet.last();

            double firstClusterEnd = first + (firstCenter - first) * 2;
            double lastClusterStart = last - (last - lastCenter) * 2;

            double difference = Math.TAU - lastClusterStart + firstClusterEnd;
            if (difference > 2 * this.acceptanceThreshold) throw new AmbiguousDataException("Ambiguous cluster centers detected with centers at %f and %f".formatted(firstCenter, lastCenter));

            centerSet.remove(firstCenter);
            centerSet.remove(lastCenter);
            centerSet.add((lastClusterStart + difference / 2) % Math.TAU);
        }
    }

    /**
     * Checks, if ambiguous clusters have been inserted
     * @param centerSet a sorted set containing the cluster center
     * @throws AmbiguousDataException if ambiguous cluster centers have been detected
     */
    private void ambiguityCheck(NavigableSet<Double> centerSet) throws AmbiguousDataException {
        if (centerSet.size() < 2) return;

        Iterator<Double> iterator = centerSet.iterator();
        double first = iterator.next();
        while (iterator.hasNext()) {
            double current = iterator.next();
            // < === acceptance threshold === > A < === acceptance threshold === >< === acceptance threshold === > B < === acceptance threshold === >
            // therefore, needs twice the acceptance threshold
            if (current - first < 2 * this.acceptanceThreshold) throw new AmbiguousDataException("Ambiguous cluster centers detected with centers at %f and %f".formatted(first, current));
            first = current;
        }

        double circularDistance = Math.TAU - centerSet.last() + centerSet.first();
        if (circularDistance < 2 * this.acceptanceThreshold) throw new AmbiguousDataException("Ambiguous cluster centers detected with centers at %f and %f".formatted(centerSet.first(), centerSet.last()));
    }

    /**
     * Selects the next unobserved tile based on the initially selected heuristic
     * @return the next unobserved tile
     */
    public Primitive nextUnobservedTile() {
        Iterator<Tuple<Double, Primitive>> iterator = switch (this.heuristic){
            case SCANLINE -> new ScanlineIterator();
            case MRV ->  new MRVIterator();
            case ENTROPY -> new EntropyIterator();
        };

        while (iterator.hasNext()){
            Tuple<Double, Primitive> nextEntry = iterator.next();
            Primitive nextTile = nextEntry.getSecond();
            if (!nextTile.isSatisfied()) {
                return nextTile;
            }
        }
        return null;
    }

    /**
     * Selects a random {@link Primitive} from a collection. Is weighted
     * @param tiles the tiles to select from
     * @param random the random generator to use while selecting the element
     * @return a randomly picked weighted tile
     */
    private Primitive randomSelection(Collection<Primitive> tiles, Random random) {
        double sumOfWeights = tiles.stream().mapToDouble(this::weightOf).sum();
        double selectionThreshold = random.nextDouble(0, sumOfWeights);

        double currentSum = 0.0;
        for (Primitive tile : tiles) {
            currentSum += this.weightOf(tile);
            if (currentSum >= selectionThreshold) return tile;
        }

        throw new IllegalStateException("No selection possible");
    }

    /**
     * calculates the absolute weight of a {@link Primitive}-prototype
     * @param tile the prototype to calculate the weight of
     * @return the weight of the tile multiplied by its occurrences
     */
    private double weightOf(Primitive tile) {
        return this.directionOrientedTileCounts.get(tile) * tile.getWeight();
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

    /**
     * @return the initial tile on which the graph grew on
     */
    public Primitive getNucleus() {
        return nucleus;
    }

    public void setHeuristic(Heuristic heuristic) {
        this.heuristic = heuristic;
    }

    public void setClosurePriority(double closurePriority) {
        this.closurePriority = closurePriority;
    }

    /**
     * An iterator that searches for open entries in counter-clockwise insertion order
     */
    private class ScanlineIterator implements Iterator<Tuple<Double, Primitive>> {
        private double currentDirection = referenceJoint.ceilingKey(0.0);
        private Iterator<Primitive> currentIterator = openReferences.get(this.currentDirection).getListIterator();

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
        public Tuple<Double, Primitive> next() {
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
    private class MRVIterator implements Iterator<Tuple<Double, Primitive>> {
        private final Iterator<Tuple<Double, Primitive>> iterator;

        private MRVIterator() {
            TreeMap<Integer, List<Tuple<Double, Primitive>>> tree = new TreeMap<>();

            for (Map.Entry<Double, OpenReferenceEntry> entry : openReferences.entrySet()) {
                int index = 0;
                Double direction = entry.getKey();
                OpenReferenceEntry openReferences = entry.getValue();
                Iterator<Primitive> iterator = openReferences.getListIterator();
                while (iterator.hasNext()) {
                    Primitive tile = iterator.next();
                    List<Tuple<Double, Primitive>> list = tree.computeIfAbsent(openReferences.getRemainingValues(index), _ -> new ArrayList<>());
                    list.add(new Tuple<>(direction, tile));
                    index++;
                }
            }

            this.iterator = tree.values()
                    .stream()
                    .flatMap(List::stream)
                    .iterator();
        }

        @Override
        public boolean hasNext() {
            return this.iterator.hasNext();
        }

        @Override
        public Tuple<Double, Primitive> next() {
            return this.iterator.next();
        }
    }

    /**
     * An iterator that iterates over the open entries in MRV insertion order
     */
    private class EntropyIterator implements Iterator<Tuple<Double, Primitive>> {
        private final Iterator<Tuple<Double, Primitive>> iterator;

        private EntropyIterator() {
            TreeMap<Double, List<Tuple<Double, Primitive>>> tree = new TreeMap<>();

            for (Map.Entry<Double, OpenReferenceEntry> entry : openReferences.entrySet()) {
                int index = 0;
                Double direction = entry.getKey();
                OpenReferenceEntry openReferences = entry.getValue();
                Iterator<Primitive> iterator = openReferences.getListIterator();
                while (iterator.hasNext()) {
                    Primitive tile = iterator.next();
                    List<Tuple<Double, Primitive>> list = tree.computeIfAbsent(openReferences.getEntropy(index), _ -> new ArrayList<>());
                    list.add(new Tuple<>(direction, tile));
                    index++;
                }
            }

            this.iterator = tree.values()
                    .stream()
                    .flatMap(List::stream)
                    .iterator();
        }

        @Override
        public boolean hasNext() {
            return this.iterator.hasNext();
        }

        @Override
        public Tuple<Double, Primitive> next() {
            return this.iterator.next();
        }
    }

    /**
     * represents tiles that may be selected
     * @param tile a concrete instance that may be selected
     * @param created was the tile newly created?
     */
    private record Candidate(Primitive tile, boolean created){}
}
