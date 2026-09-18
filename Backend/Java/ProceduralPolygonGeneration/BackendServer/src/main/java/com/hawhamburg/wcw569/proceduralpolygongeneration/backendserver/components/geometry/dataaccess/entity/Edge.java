package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.dataaccess.entity;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils.Rounder;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

/**
 * Edge Entity
 */
@Entity
@Getter
@Setter
public class Edge {
    private final static Rounder positionRounder = Rounder.get(0);
    private final static Rounder rotationRounder = Rounder.get(4);


    @Id
    @Setter(AccessLevel.NONE)
    @GeneratedValue
    private Long id;

    private double directionX;
    private double directionY;
    private double length;

    public Edge(double x1, double y1, double x2, double y2) {
        // Edges and their opposites should be the same edge entity
        double dx = x2 - x1;
        double dy = y2 - y1;

        if (dx < 0 || (dx == 0 && dy < 0)) {
            dx = -dx;
            dy = -dy;
        }

        this.length = Math.hypot(dx, dy);

        if (length == 0) {
            throw new IllegalArgumentException("Zero-length edge");
        }

        this.directionX = Edge.rotationRounder.round(dx / this.length);
        this.directionY = Edge.rotationRounder.round(dy / this.length);
        this.length = Edge.positionRounder.round(this.length);
    }

    public Edge(){
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Edge edge)) return false;
        return Double.compare(getDirectionX(), edge.getDirectionX()) == 0
                && Double.compare(getDirectionY(), edge.getDirectionY()) == 0
                && Double.compare(getLength(), edge.getLength()) == 0;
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


