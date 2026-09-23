package com.hawhamburg.wcw569.proceduralpolygongeneration.general;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.NotNull;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethod;

import java.io.Serializable;

/**
 * Class representing a simple Vector2D of doubles
 * @param x the x component
 * @param y the y component
 * @implNote Methods are not used in the backend project, should remain annotated anyway.
 */
@PublicClass
public record Vector2D(double x, double y) implements Serializable {
    public static final Vector2D ZERO = new Vector2D(0, 0);
    public static final Vector2D RIGHT = new Vector2D(1, 0);

    private static final double THRESHOLD = 1.0E-12;

    /**
     * adds another vector to this vector
     * @param vector the vector to add
     * @return a new Vector with both components
     */
    @PublicMethod
    public Vector2D add(Vector2D vector) {
        double x, y;
        x = vector.x();
        y = vector.y();

        return new Vector2D(this.x + x, this.y + y);
    }

    /**
     * subtracts another vector from this vector
     * @param vector the vector to subtract
     * @return a new Vector with subtracted components
     */
    @PublicMethod
    public Vector2D sub(Vector2D vector) {
        double x, y;
        x = vector.x();
        y = vector.y();
        return new Vector2D(this.x - x, this.y - y);
    }

    /**
     * scales the Vector along with scalar
     * @param scalar the new scale
     * @return a new scaled Vector
     */
    @PublicMethod
    public Vector2D mul(double scalar) {
        double x, y;
        x = scalar * this.x;
        y = scalar * this.y;
        return new Vector2D(x, y);
    }

    /**
     * Normalizes the vector (setting its length to 1 in bounds of rounding errors)
     * @return a normalized vector in the same direction as the scaled vector
     */
    @PublicMethod
    public Vector2D normalize() {
        double length = this.length();
        if (length == 0) throw new ArithmeticException("Cannot normalize a zero vector");
        return this.mul(1.0 / length);
    }

    /**
     * rotates the Vector counter-clockwise around (0, 0)
     * @param radians rotation angle
     * @return a rotated Vector
     */
    @PublicMethod
    public Vector2D rotate(double radians) {
        double newX, newY;
        newX = Math.cos(radians) * this.x - Math.sin(radians) * this.y;
        newY = Math.sin(radians) * this.x + Math.cos(radians) * this.y;
        return new Vector2D(newX, newY);
    }

    /**
     * calculates the counter-clockwise angle toward another vector
     * @param vector the vector to calculate the angle toward
     * @return the angle in radians
     */
    @PublicMethod
    public double angleTo(Vector2D vector) {
        if (this.length() == 0 || vector.length() == 0) throw new ArithmeticException("Vectors can not be of length 0");
        double rad = Math.atan2(this.cross(vector), this.dot(vector));
        if (rad < 0) rad += 2 * Math.PI;
        return rad  % (2 * Math.PI);
    }

    /**
     * calculates the dot product
     * @param vector the other vector
     * @return the dot product of this and the other vector
     */
    @PublicMethod
    public double dot(Vector2D vector) {
        return vector.x() * this.x + vector.y() * this.y;
    }

    /**
     * Calculates the 2D cross product/ determinant of this vector and another vector
     * @param vector the other vector
     * @return the determinant
     */
    @PublicMethod
    public double cross(Vector2D vector) {
        return this.x * vector.y() - this.y * vector.x();
    }

    /**
     * Calculates the length of the vector
     * @return the length
     */
    @PublicMethod
    public double length() {
        return Math.hypot(this.x, this.y);
    }

    @Override
    public @NotNull String toString() {
        return "(%f, %f)".formatted(this.x, this.y);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Vector2D(double x1, double y1))) return false;
        return
                Math.abs(this.x - x1) < THRESHOLD &&
                Math.abs(this.y - y1) < THRESHOLD;
    }
}