package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO for HalfEdgeMeshes
 */
@Slf4j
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
        for (int i = 0; i < this.vertices.size(); i++) {
            HalfEdgeVertexDTO vertex = this.vertices.get(i);
            sb.append("\t\t").append(i).append(": ").append(vertex.toString()).append("\n");
        }
        sb.append("\n");

        sb.append("\tEdges:\n");
        for (int i = 0; i < this.edges.size(); i++) {
            HalfEdgeDTO edge = this.edges.get(i);
            sb.append("\t\t").append(i).append(": ").append(edge.toString()).append("\n");
        }
        sb.append("\n");

        sb.append("\tPolygons:\n");
        for (int i = 0; i < this.polygons.size(); i++) {
            Integer polygon = this.polygons.get(i);
            sb.append("\t\t").append(i).append(": ").append(polygon).append("\n");
        }

        sb.append("\n");

        return sb.toString();
    }
}
