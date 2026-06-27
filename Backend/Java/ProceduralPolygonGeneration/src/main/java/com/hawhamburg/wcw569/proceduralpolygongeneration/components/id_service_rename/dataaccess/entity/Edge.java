package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.dataaccess.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Entity
@Getter
@Setter
public class Edge {
    static public double equalThreshold = 0.001;


    @Id
    @Setter(AccessLevel.NONE)
    @GeneratedValue
    private Long id;
    private double directionX;
    private double directionY;
    private double length;

    //@GeneratedValue
    //private long representationID;

    public Edge(double x1, double y1, double x2, double y2) {
        this.directionX = x2 - x1;
        this.directionY = y2 - y1;

        this.length = Math.sqrt(Math.pow(this.directionX, 2) + Math.pow(this.directionY, 2));
        this.directionX /= this.length;
        this.directionY /= this.length;
    }

    public Edge(){
        this(0, 0, 0, 0);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Edge edge)) return false;
        return Math.abs(this.directionX - edge.getDirectionX()) < equalThreshold &&
                Math.abs(this.directionY - edge.getDirectionY()) < equalThreshold &&
                Math.abs(this.length - edge.getLength()) < equalThreshold;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getDirectionX(), getDirectionY(), getLength());
    }

    @Override
    public String toString() {
        return "ID: %s direction: (%s, %s) with length %s".formatted(getId(), this.directionX, this.directionY,  this.length);
    }
}


