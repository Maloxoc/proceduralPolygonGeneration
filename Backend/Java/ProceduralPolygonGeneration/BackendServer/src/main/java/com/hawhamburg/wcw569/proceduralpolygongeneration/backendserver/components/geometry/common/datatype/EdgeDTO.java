package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.dataaccess.entity.Edge;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for Edge objects
 */
@Getter
@Setter
public class EdgeDTO {

    private double x1;
    private double y1;
    private double x2;
    private double y2;


    // Needed by Spring
    @SuppressWarnings("unused")
    public EdgeDTO() {}

    public EdgeDTO(Edge edge) {
        this.x1 = 0;
        this.y1 = 0;
        this.x2 = edge.getDirectionX() * edge.getLength();
        this.y2 = edge.getDirectionY() * edge.getLength();
    }
}