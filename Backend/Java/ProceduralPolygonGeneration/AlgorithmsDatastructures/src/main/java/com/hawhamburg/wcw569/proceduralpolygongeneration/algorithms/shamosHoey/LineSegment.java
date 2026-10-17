package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.shamosHoey;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;

/**
 * Represents a line segment used by the {@link ShamosHoey}-Algorithm
 */
class LineSegment {
    private final Vector2D a;
    private final Vector2D b;
    private final int id;

    LineSegment(Vector2D a, Vector2D b, int id) {
        this.id = id;

        // sort points lexicographically
        if (a.x() != b.x() && a.y() > b.y()){
            this.a = b;
            this.b = a;
        }
        else{
            this.a = a;
            this.b = b;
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

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@ GETTER @@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    double getLeftMostX(){
        return a.x();
    }

    double getRightMostX(){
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
