package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype;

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
    private int sampleLimit;
    private int i;
    private int j;
    private double closurePriority;

    private int seed;
    private double sizeChange;

    private HalfEdgeMeshDTO mesh;
}
