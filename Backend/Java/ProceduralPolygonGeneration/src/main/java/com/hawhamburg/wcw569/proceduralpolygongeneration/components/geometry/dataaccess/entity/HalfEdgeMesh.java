package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.dataaccess.entity;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents Half Edge Mesh
 */
@Getter
@Setter
public class HalfEdgeMesh {

    private final List<HalfEdge> edges;
    private final List<HalfEdgeVertex> vertices;
    private final List<HalfEdge> polygons;

    public HalfEdgeMesh() {
        this.edges = new ArrayList<>();
        this.vertices = new ArrayList<>();
        this.polygons = new ArrayList<>();
    }
}
