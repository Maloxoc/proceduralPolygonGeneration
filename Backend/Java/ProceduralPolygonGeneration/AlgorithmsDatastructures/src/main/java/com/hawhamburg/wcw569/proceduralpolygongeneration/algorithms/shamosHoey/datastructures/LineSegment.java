package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.shamosHoey.datastructures;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.shamosHoey.ShamosHoey;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;

/**
 * Represents a line segment used by the {@link ShamosHoey}-Algorithm
 */
public class LineSegment {
    private final Vector2D a;
    private final Vector2D b;
    private final int id;

    public LineSegment(Vector2D a, Vector2D b, int id) {
        this.id = id;

        if (a.x() < b.x() || (a.x() == b.x() && a.y() < b.y())) {
            this.a = a;
            this.b = b;
        }
        else{
            this.a = b;
            this.b = a;
        }
    }

    /**
     * Calculates the y-coordinate of the line at a given x coordinate
     * @param x the x coordinate to calculate the line's y for
     * @return the y coordinate of the line at x
     */
    double getYAt(double x){
        if (a.x() == b.x()) return a.y();   //vertical segment, could be any y on the segment
        double t = (x - a.x()) / (b.x() - a.x());
        return a.y() + t * (b.y() - a.y());
    }

    /**
     * Checks, if this lineSegment shares a common endpoint with another lineSegment, therefore making them neighbors
     * @param line2 the other lineSegment
     * @return true, if they share at least one common point
     */
    public boolean isNeighbourOf(LineSegment line2) {
        return this.a.equals(line2.a) || this.a.equals(line2.b) || this.b.equals(line2.a) || this.b.equals(line2.b);
    }

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@ GETTER @@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    public double getLeftMostX(){
        return a.x();
    }

    public double getRightMostX(){
        return b.x();
    }

    public Vector2D getA() {
        return a;
    }

    public Vector2D getB() {
        return b;
    }

    public int getId() {
        return id;
    }
}
