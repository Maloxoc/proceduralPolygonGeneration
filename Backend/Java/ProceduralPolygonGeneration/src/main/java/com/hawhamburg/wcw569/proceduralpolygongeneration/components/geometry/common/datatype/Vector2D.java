package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype;

public record Vector2D(double x, double y) {
    public Vector2D add(Vector2D vector) {
        double x, y;
        x = vector.x();
        y = vector.y();

        return new Vector2D(x + x, y + y);
    }

    public Vector2D sub(Vector2D vector) {
        double x, y;
        x = vector.x();
        y = vector.y();
        return new Vector2D(x - this.x, y - this.y);
    }
}