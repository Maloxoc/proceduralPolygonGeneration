package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper;


import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.HalfEdgeDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.HalfEdgeVertexDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Defines functions for easier access of HalfEdgeMeshes.
 */
@Slf4j
public class HalfEdgeMeshDTOConverter {
    private final HalfEdgeMeshDTO halfEdgeMeshDTO;
    private HalfEdgeMeshDTOConverter(HalfEdgeMeshDTO halfEdgeMeshDTO) {
        this.halfEdgeMeshDTO = halfEdgeMeshDTO;
    }

    /**
     * Retrieves the HalfEdge marked as next for a given HalfEdge
     * @param halfEdgeDTO the edge to consider
     * @return the edges next edge or null, if none are present
     */
    private HalfEdgeDTO getNext(HalfEdgeDTO halfEdgeDTO) {
        int nextIndex = halfEdgeDTO.getNextIndex();
        if (nextIndex == -1) {
            return null;
        }

        return this.halfEdgeMeshDTO.getEdges().get(nextIndex);
    }

    /**
     * Retrieves the HalfEdge marked as opposite for a given HalfEdge
     * @param halfEdgeDTO the edge to consider
     * @return the edges opposite edge or null, if none are present
     */
    private HalfEdgeDTO getOpposite(HalfEdgeDTO halfEdgeDTO) {
        if (halfEdgeDTO == null) return null;

        int oppositeIndex = halfEdgeDTO.getOppositeIndex();
        if (oppositeIndex == -1) {
            return null;
        }
        return this.halfEdgeMeshDTO.getEdges().get(oppositeIndex);
    }

    /**
     * Retrieves the Starting Vertex of a given edge
     * @param halfEdgeDTO the edge to consider
     * @return the starting vertex or null, if not found
     */
    private HalfEdgeVertexDTO getStart(HalfEdgeDTO halfEdgeDTO) {
        if (halfEdgeDTO == null) return null;
        int startingVertex = halfEdgeDTO.getStartingVertex();
        if (startingVertex == -1) {
            return null;
        }
        return this.halfEdgeMeshDTO.getVertices().get(startingVertex);
    }

    /**
     * Retrieves the Vertex a given edge ends in
     * @param halfEdgeDTO the edge to consider
     * @return the ending vertex or null, if not found
     */
    private HalfEdgeVertexDTO getEnd(HalfEdgeDTO halfEdgeDTO) {
        HalfEdgeDTO oppositeHalfEdgeDTO = getOpposite(halfEdgeDTO);
        return getStart(oppositeHalfEdgeDTO);
    }

    /**
     * Returns the positional Vector of a Vertex
     * @param vertex the Vertex to consider
     * @return the Vector from (0, 0) to the Vertex
     */
    private Vector2D getVector(HalfEdgeVertexDTO vertex) {
        return new Vector2D(vertex.getX(), vertex.getY());
    }



    /**
     * Parses an {@link HalfEdgeMeshDTO} instance into a HalfEdgeMesh. Checks for inconsistencies and logs them.
     * @param dto the instance to parse
     * @return a HalfEdgeMesh
     */
    public static HalfEdgeMesh meshFromDTO(HalfEdgeMeshDTO dto) {
        log.info("Loading mesh from DTO");
        HalfEdgeMeshDTOConverter helper = new HalfEdgeMeshDTOConverter(dto);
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
     * @param mesh the mesh to serialize
     * @return the serialized Mesh as a DTO
     */
    public static HalfEdgeMeshDTO dtoFromMesh(HalfEdgeMesh mesh) {
        Map<HalfEdge, Integer> edgeToIndex = new HashMap<>();
        Map<HalfEdgeVertex, Integer> vertexToIndex = new HashMap<>();

        HalfEdgeMeshDTO dto = new HalfEdgeMeshDTO();
        List<HalfEdgeDTO> edges = dto.getEdges();
        List<HalfEdgeVertexDTO> vertices = dto.getVertices();
        List<Integer> polygons = dto.getPolygons();

        // Add all Vertices first so the edges can set their start indices
        for (HalfEdgeVertex vertex : mesh.getVertices()){
            vertexToIndex.put(vertex, vertices.size());
            HalfEdgeVertexDTO vertexDTO = new HalfEdgeVertexDTO();

            Vector2D pos = vertex.getPosition();
            vertexDTO.setX(pos.x());
            vertexDTO.setY(pos.y());

            vertices.add(vertexDTO);
        }

        // Add all Edges before setting their opposite and next pointes (so the index is known)
        for (HalfEdge edge : mesh.getEdges()){
            edgeToIndex.put(edge, edges.size());
            HalfEdgeDTO edgeDTO = new HalfEdgeDTO();
            edgeDTO.setStartingVertex(vertexToIndex.get(edge.getStartVertex()));
            edges.add(edgeDTO);
        }

        // Set the edge pointers
        for (HalfEdge edge : mesh.getEdges()){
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
        for (HalfEdgeVertex vertex : mesh.getVertices()){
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
        for (HalfEdge polygon : mesh.getPolygons()){
            polygons.add(edgeToIndex.get(polygon));
        }

        return dto;
    }
}
