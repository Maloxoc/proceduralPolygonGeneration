package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.dataaccess.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Edge {


    @Id
    @Setter(AccessLevel.NONE)
    @GeneratedValue
    private Long id;
    private double x1;
    private double y1;
    private double x2;
    private double y2;

    //@GeneratedValue
    //private long representationID;

    public Edge(double x1, double y1, double x2, double y2) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    public Edge(){
        this(0, 0, 0, 0);
    }

    @Override
    public String toString() {
        return "ID: %s (%s,%s)-(%s,%s)".formatted(getId(), x1, y1, x2, y2);
    }
}


