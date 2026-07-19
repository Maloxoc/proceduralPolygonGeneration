package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for half edges
 */
@Getter
@Setter
public class HalfEdgeDTO {
    private int startingVertex;
    private int oppositeIndex;
    private int nextIndex;
}
