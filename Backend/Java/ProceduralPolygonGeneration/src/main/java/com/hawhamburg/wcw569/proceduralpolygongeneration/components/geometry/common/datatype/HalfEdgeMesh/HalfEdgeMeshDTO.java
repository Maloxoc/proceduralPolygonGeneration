package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh;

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
}
