package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.dto.HalfEdgeDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.dto.HalfEdgeVertexDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.helper.NavigationHelper;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.QSet;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.Rounder;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.*;

/**
 * Represents Half Edge Mesh.
 */
@Slf4j
@Getter
@Setter
public class HalfEdgeMesh implements Serializable {

    // Maps are supposed to be Sets too, but sets are missing "get(Object o)" methods.
    private final QSet<HalfEdge> edges;
    private final QSet<HalfEdgeVertex> vertices;
    private final QSet<HalfEdge> polygons;
    private final Rounder rounder;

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
    public HalfEdge addEdge(HalfEdgeVertex start, HalfEdgeVertex end) {
        HalfEdge edge = HalfEdge.createEdge(start, end);
        if (this.edges.add(edge)) {
            this.edges.add(edge.getOppositeEdge());
            start.setRepresentative(edge);
            end.setRepresentative(edge.getOppositeEdge());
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
     * Parses an {@link HalfEdgeMeshDTO} instance into a HalfEdgeMesh. Checks for inconsistencies and logs them.
     * @param dto the instance to parse
     * @return a HalfEdgeMesh
     */
    public static HalfEdgeMesh fromDTO(HalfEdgeMeshDTO dto) {
        log.info("Loading mesh from DTO");
        NavigationHelper helper = new NavigationHelper(dto);
        HalfEdgeMesh mesh = new HalfEdgeMesh();
        Map<HalfEdgeDTO, HalfEdge> edgeDtoToInstance = new HashMap<>();

        // Initialize all Edges. Also Adds Vertices required for
        for (HalfEdgeDTO edgeDTO : dto.getEdges()){
            HalfEdgeDTO opposite = helper.getOpposite(edgeDTO);
            HalfEdgeVertexDTO start = helper.getStart(edgeDTO);
            HalfEdgeVertexDTO end = helper.getEnd(edgeDTO);
            HalfEdgeVertexDTO start_op = helper.getStart(opposite);
            HalfEdgeVertexDTO end_op = helper.getEnd(opposite);

            if (opposite == null || !start.equals(end_op) || !end.equals(start_op)){
                log.warn("Invalid mesh configuration, skipping edges: {}, {}", edgeDTO, opposite);
                continue;
            }

            Vector2D v_start, v_end;
            v_start = helper.getVector(start);
            v_end = helper.getVector(end);
            edgeDtoToInstance.put(edgeDTO, mesh.addEdge(mesh.addVertex(v_start), mesh.addVertex(v_end)));
        }

        for (HalfEdgeDTO edgeDTO : dto.getEdges()){
            HalfEdgeDTO next = helper.getNext(edgeDTO);
            if (next == null){
                continue;
            }

            HalfEdge edge = edgeDtoToInstance.get(edgeDTO);
            HalfEdge nxt = edgeDtoToInstance.get(next);

            if (edge == null || nxt == null){
                log.warn("Can not find correct edges, skipping next-pointer for {}", edgeDTO);
                continue;
            }
            edge.setNext(nxt);
        }

        if (dto.getEdges().size() != mesh.getEdges().size()){
            log.warn("Not all edges were added. Unexpected behaviour is to be expected.");
        }

        if (dto.getVertices().size() != mesh.getVertices().size()){
            log.warn("Not all Vertices were added to the mesh. Trying to compensate");
            for (HalfEdgeVertexDTO vertexDTO : dto.getVertices()){
                mesh.addVertex(helper.getVector(vertexDTO));
            }
        }

        boolean compensate = false;
        for (Integer i : dto.getPolygons()){
            HalfEdgeDTO polygonDTO = dto.getEdges().get(i);
            HalfEdge polygon = edgeDtoToInstance.get(polygonDTO);

            if (polygonDTO == null || polygon == null){
                log.warn("Could not read polygon, trying to compensate");
                compensate = true;
                continue;
            }

            if (!polygon.isLoop()){
                log.warn("Polygon is not loop, skipping edge {}", polygon);
                continue;
            }
            mesh.getPolygons().add(polygon);
        }

        if (compensate){
            mesh.explicitPolygonSearch();
        }

        return mesh;
    }

    /**
     * Serializes the Mesh into a DTO.
     * @return the serialized Mesh as a DTO
     */
    public HalfEdgeMeshDTO toDTO() {
        Map<HalfEdge, Integer> edgeToIndex = new HashMap<>();
        Map<HalfEdgeVertex, Integer> vertexToIndex = new HashMap<>();

        HalfEdgeMeshDTO dto = new HalfEdgeMeshDTO();
        List<HalfEdgeDTO> edges = dto.getEdges();
        List<HalfEdgeVertexDTO> vertices = dto.getVertices();
        List<Integer> polygons = dto.getPolygons();

        // Add all Vertices first so the edges can set their start indices
        for (HalfEdgeVertex vertex : this.vertices){
            vertexToIndex.put(vertex, vertices.size());
            HalfEdgeVertexDTO vertexDTO = new HalfEdgeVertexDTO();

            Vector2D pos = vertex.getPosition();
            vertexDTO.setX(pos.x());
            vertexDTO.setY(pos.y());

            vertices.add(vertexDTO);
        }

        // Add all Edges before setting their opposite and next pointes (so the index is known)
        for (HalfEdge edge : this.edges){
            edgeToIndex.put(edge, edges.size());
            HalfEdgeDTO edgeDTO = new HalfEdgeDTO();
            edgeDTO.setStartingVertex(vertexToIndex.get(edge.getStartVertex()));
            edges.add(edgeDTO);
        }

        // Set the edge pointers
        for (HalfEdge edge : this.edges){
            HalfEdge opposite = edge.getOppositeEdge();
            HalfEdge next = edge.getNext();

            HalfEdgeDTO edgeDTO = edges.get(edgeToIndex.get(edge));
            edgeDTO.setOppositeIndex(edgeToIndex.get(opposite));
            if (next == null){
                continue;
            }

            edgeDTO.setNextIndex(edgeToIndex.get(next));
        }

        //set the representatives
        for (HalfEdgeVertex vertex : this.vertices){
            HalfEdgeVertexDTO vertexDTO = vertices.get(vertexToIndex.get(vertex));

            Integer index = edgeToIndex.get(vertex.getRepresentative());
            if (index == null){
                log.warn("No representative index found for vertex {}", vertex);
                vertexDTO.setRepresentationalEdgeIndex(-1);
                continue;
            }
            vertexDTO.setRepresentationalEdgeIndex(index);
        }

        //set the polygons
        for (HalfEdge polygon : this.polygons){
            polygons.add(edgeToIndex.get(polygon));
        }

        return dto;
    }

    /**
     * Explicitly searches all Edges for polygons. Current polygons are cleared
     */
    private void explicitPolygonSearch(){
        log.info("explicitly searching for polygons");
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
    public void translate(Vector2D vector){
        for (HalfEdgeVertex vertex : this.vertices){
            vertex.setPosition(vertex.getPosition().add(vector));
        }
    }

    /**
     * Calculates the center point of the entire mesh.
     * @return the Vector from (0, 0) to the Center of the mesh
     */
    public Vector2D getCenter(){
        double xMin = this.getVertices().stream()
                .map(HalfEdgeVertex::getPosition)
                .map(Vector2D::x)
                .min(Double::compareTo)
                .orElse(0.0);

        double xMax = this.getVertices().stream()
                .map(HalfEdgeVertex::getPosition)
                .map(Vector2D::x)
                .max(Double::compareTo)
                .orElse(0.0);

        double yMin = this.getVertices().stream()
                .map(HalfEdgeVertex::getPosition)
                .map(Vector2D::y)
                .min(Double::compareTo)
                .orElse(0.0);

        double yMax = this.getVertices().stream()
                .map(HalfEdgeVertex::getPosition)
                .map(Vector2D::y)
                .max(Double::compareTo)
                .orElse(0.0);

        return new Vector2D(xMax - xMin, yMax - yMin).mul(0.5);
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
}
