package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.dataaccess.entity;

import lombok.Getter;
import lombok.Setter;

public class EdgeDTO {
    @Getter
    @Setter
    private double x1;

    @Getter
    @Setter
    private double y1;

    @Getter
    @Setter
    private double x2;

    @Getter
    @Setter
    private double y2;

    public EdgeDTO() {}

    public EdgeDTO(Edge edge) {
        this.x1 = edge.getX1();
        this.y1 = edge.getY1();
        this.x2 = edge.getX2();
        this.y2 = edge.getY2();
    }

    public EdgeDTO(double x1, double y1, double x2, double y2) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }
}