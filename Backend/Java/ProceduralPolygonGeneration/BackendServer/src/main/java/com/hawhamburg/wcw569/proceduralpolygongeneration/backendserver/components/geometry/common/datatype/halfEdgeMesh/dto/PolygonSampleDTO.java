package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for Polygon samples
 */
@Getter
@Setter
public class PolygonSampleDTO {
    private String sampleName;
    private String Heuristic;

    private int seed;
    private double sizeChange;

    private HalfEdgeMeshDTO mesh;
}
