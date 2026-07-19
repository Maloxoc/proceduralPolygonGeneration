package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for HalfEdgeVertices
 */
@Getter
@Setter
public class HalfEdgeVertexDTO {
    private double x;
    private double y;

    private int representationalEdgeIndex;
}
