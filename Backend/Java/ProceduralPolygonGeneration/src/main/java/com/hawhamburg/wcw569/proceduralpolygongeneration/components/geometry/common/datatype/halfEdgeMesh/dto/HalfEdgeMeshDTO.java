package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO for HalfEdgeMeshes
 */
@Getter
@Setter
public class HalfEdgeMeshDTO {
    private List<HalfEdgeVertexDTO> vertices = new ArrayList<>();
    private List<HalfEdgeDTO> edges = new ArrayList<>();
    private List<Integer> polygons = new ArrayList<>();

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("HalfEdgeMeshDTO:\n");
        sb.append("\tvertices:\n");
        for (int i = 0; i < vertices.size(); i++) {
            HalfEdgeVertexDTO vertex = vertices.get(i);
            sb.append("\t\t").append(i).append(": ").append(vertex.toString()).append("\n");
        }
        sb.append("\n");

        sb.append("\tEdges:\n");
        for (int i = 0; i < edges.size(); i++) {
            HalfEdgeDTO edge = edges.get(i);
            sb.append("\t\t").append(i).append(": ").append(edge.toString()).append("\n");
        }
        sb.append("\n");

        sb.append("\tPolygons:\n");
        for (int i = 0; i < polygons.size(); i++) {
            Integer polygon = polygons.get(i);
            sb.append("\t\t").append(i).append(": ").append(polygon).append("\n");
        }

        sb.append("\n");

        return sb.toString();
    }
}
