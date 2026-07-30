package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.dataaccess.entity;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.Vector2D;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a persistent Half Edge Vertex
 */
@Getter
@Setter
public class HalfEdgeVertex {
    private final Vector2D position;
    private HalfEdgeVertex representative;

    public HalfEdgeVertex(Vector2D position) {
        this.position = position;
    }
}
