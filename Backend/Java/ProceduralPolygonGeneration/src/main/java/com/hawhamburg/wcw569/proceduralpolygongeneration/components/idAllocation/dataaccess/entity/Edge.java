package com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.dataaccess.entity;

import jakarta.persistence.*;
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
    public static final double equalThreshold = 0.001;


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

        length = Math.hypot(dx, dy);

        if (length == 0) {
            throw new IllegalArgumentException("Zero-length edge");
        }

        directionX = round(dx / length, equalThreshold);
        directionY = round(dy / length, equalThreshold);
        length = round(length, 1);
    }

    public Edge(){
    }

    /**
     * Rounds a value towards a threshold
     * @param x the value to round
     * @param threshold the threshold to round towards
     * @return a rounded value with the precision of equalThreshold
     */
    private static double round(double x, double threshold) {
        return Math.round(x / threshold) * threshold;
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


