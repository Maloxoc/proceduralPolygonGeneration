package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.helper.Translatable;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.QSet;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicConstructor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethod;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethodGetter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils.Rounder;

import java.io.Serializable;
import java.util.*;

/**
 * Represents Half Edge Mesh.
 */
@PublicClass
public class HalfEdgeMesh implements Serializable, Translatable {

    // Maps are supposed to be Sets too, but sets are missing "get(Object o)" methods.
    private final QSet<HalfEdge> edges;
    private final QSet<HalfEdgeVertex> vertices;
    private final QSet<HalfEdge> polygons;
    private final Rounder rounder;

    @PublicConstructor
    public HalfEdgeMesh() {
        int accuracy = 0;
        this.edges = new QSet<>();
        this.vertices = new QSet<>();
        this.polygons = new QSet<>();
        this.rounder = Rounder.get(accuracy);
    }

    /**
     * Adds an Edge and its opposite to the mesh
     * @param start the vertex the edge starts in
     * @param end the vertex the opposite edge starts in
     * @return the Edge between start and end
     */
    @PublicMethod
    public HalfEdge addEdge(HalfEdgeVertex start, HalfEdgeVertex end) {
        HalfEdge edge = HalfEdge.createEdge(start, end);
        if (this.edges.add(edge)) {
            this.edges.add(edge.getOppositeEdge());
            start.informAboutEdge(edge);
            end.informAboutEdge(edge.getOppositeEdge());
            return edge;
        }

        edge = this.edges.get(edge);
        return edge;
    }

    /**
     * Adds a Vertex at a given position to the mesh.
     * If the Vertex at the position already exists, returns the already existing instance instead
     * @param position the position the Vertex should receive
     * @return the Vertex at the given position
     */
    @PublicMethod
    public HalfEdgeVertex addVertex(Vector2D position) {
        position = this.rounder.round(position);
        HalfEdgeVertex vertex = new HalfEdgeVertex(position);
        return this.vertices.addOrGet(vertex);
    }

    /**
     * Searches for the edge with the longest chain in the mesh
     * @return the start of the longest edge-chain
     */
    public HalfEdge getStartOfLongestChain(){
        Map<HalfEdge, Integer> chainLengths = new HashMap<>();

        HalfEdge longestEdge = null;
        int longestChainLength = 0;

        for (HalfEdge edge : this.getEdges()){
            int currentLength = computeChainLength(edge, chainLengths, new HashSet<>());
            if (currentLength > longestChainLength){
                longestEdge = edge;
                longestChainLength = currentLength;
            }
        }

        return longestEdge;
    }

    /**
     * Calculates the Length of an Edge chain starting with a given edge
     * @param startingEdge the Edge to consider
     * @param chainLengths a map of already known chain lengths
     * @param visited a Set of all visited edges during a run
     * @return the chain length of an edge. A single Edge has a length of 1
     */
    private int computeChainLength(HalfEdge startingEdge, Map<HalfEdge, Integer> chainLengths, Set<HalfEdge> visited){
        // No edge given -> length 0
        if (startingEdge == null){
            return 0;
        }

        // Prevents infinite loops, an already visited edge's length is dependent
        // on the completion of the run but does not make the chain longer
        if (visited.contains(startingEdge)){
            return 0;
        }

        // Edges length is already known
        if (chainLengths.containsKey(startingEdge)){
            return chainLengths.get(startingEdge);
        }

        visited.add(startingEdge);
        int chainLength = computeChainLength(startingEdge.getNext(), chainLengths, visited) + 1;
        chainLengths.put(startingEdge, chainLength);
        return chainLength;
    }

    /**
     * Explicitly searches all Edges for polygons. Current polygons are cleared
     */
    @PublicMethod
    public void explicitPolygonSearch(){
        this.polygons.clear();
        Set<HalfEdge> visited = new HashSet<>();

        for (HalfEdge edge : this.getEdges() ){
            if (visited.add(edge) && edge.isLoop()){
                this.polygons.add(edge);
                visited.addAll(edge.getPolygon());
            }
        }
    }

    /**
     * Moves the mesh by adding a Vector to all its Vertices' positions
     * @param vector the Vector the mesh is moving
     */
    public boolean translate(Vector2D vector){
        vector = this.rounder.round(vector);
        if (vector.equals(Vector2D.ZERO)) return false;

        boolean translated = false;
        for (HalfEdgeVertex vertex : this.getVertices()){
            translated |= vertex.translate(vector);
        }

        this.rehashSets();
        return translated;
    }

    /**
     * Rehashes all sets
     */
    private void rehashSets() {
        this.polygons.rehash();
        this.edges.rehash();
        this.vertices.rehash();
    }

    /**
     * Calculates the center point of the entire mesh.
     * @return the Vector from (0, 0) to the Center of the mesh
     */
    public Vector2D getVector(){
        double xMin = this.getVertices().stream()
                .map(HalfEdgeVertex::getVector)
                .map(Vector2D::x)
                .min(Double::compareTo)
                .orElse(0.0);

        double xMax = this.getVertices().stream()
                .map(HalfEdgeVertex::getVector)
                .map(Vector2D::x)
                .max(Double::compareTo)
                .orElse(0.0);

        double yMin = this.getVertices().stream()
                .map(HalfEdgeVertex::getVector)
                .map(Vector2D::y)
                .min(Double::compareTo)
                .orElse(0.0);

        double yMax = this.getVertices().stream()
                .map(HalfEdgeVertex::getVector)
                .map(Vector2D::y)
                .max(Double::compareTo)
                .orElse(0.0);

        return new Vector2D(xMax + xMin, yMax + yMin).mul(0.5);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("HalfEdgeMesh:\n");
        sb.append("\tvertices:\n");
        for (HalfEdgeVertex vertex : this.vertices) {
            sb.append("\t\t").append(vertex.toString()).append("\n");
        }
        sb.append("\n");

        sb.append("\tEdges:\n");
        for (HalfEdge edge : this.edges) {
            sb.append("\t\t").append(edge.toString()).append("\n");
        }

        sb.append("\tPolygons:\n");
        for (HalfEdge polygon : this.polygons) {
            sb.append("\t\t").append("Represented by: ").append(polygon).append("\n");
        }

        return sb.toString();
    }

    /**
     * WARNING: 2 meshes that were translated to be equal may evaluate to false.
     * This is a known bug that should be fixed by now (see HalfEdgeMeshTest#).
     * Since this method is primarily used for testing, this bug can be easily avoided,
     * but should be kept in mind.
     * The current implementation is therefore acceptable albeit not correct.
     * @param o the reference object with which to compare.
     * @return true if equals, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HalfEdgeMesh that)) return false;

        if (!(this.vertices.containsAll(that.vertices) && that.vertices.containsAll(this.vertices))) return false;

        if (!(this.edges.containsAll(that.edges) && that.edges.containsAll(this.edges))) return false;

        for (HalfEdge edge : this.edges) {
            HalfEdge counterpart = that.edges.get(edge);
            if (!Objects.equals(edge.getNext(), counterpart.getNext())) return false;
        }

        return true;
    }

    /**
     * No changes, meshes should not be used in a Hashed context.
     * @return this instances object identifier
     */
    @Override
    public int hashCode() {
        return super.hashCode();
    }

    /**
     * Creates a copy of this HalfEdgeMesh instance
     * @return a new copy of this instance
     */
    public HalfEdgeMesh copy(){
        HalfEdgeMesh mesh = new HalfEdgeMesh();
        for (HalfEdgeVertex vertex : this.getVertices()){
            mesh.addVertex(vertex.getVector());
        }

        for (HalfEdge edge : this.getEdges()){
            HalfEdgeVertex start, end;
            start = mesh.getVertices().get(edge.getStartVertex());
            end = mesh.getVertices().get(edge.getEndVertex());
            mesh.addEdge(start, end);
        }

        for (HalfEdge polygon : this.getPolygons()){
            mesh.getPolygons().add(mesh.getEdges().get(polygon));
        }

        return mesh;
    }

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@ GETTER @@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    @PublicMethodGetter
    public QSet<HalfEdge> getEdges() {
        return edges;
    }

    @PublicMethodGetter
    public QSet<HalfEdgeVertex> getVertices() {
        return vertices;
    }

    @PublicMethodGetter
    public QSet<HalfEdge> getPolygons() {
        return polygons;
    }
}
