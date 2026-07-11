package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype;

import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.NonNull;

import java.util.Objects;

/**
 * Represents a Vertex with value of type V. Only equal, if the coordinate-id is equal
 * @param <V> the value of the Vertex
 */
//TODO: determine if still useful
@Getter
@SuppressWarnings("unused")
public class CoordinateVertex<V> implements Comparable<CoordinateVertex<V>>{

    @Override
    public int compareTo(@NonNull CoordinateVertex<V> o) {
        int compY = Integer.compare(this.getY(), o.getY());
        if (compY == 0) {
            return Integer.compare(this.getX(), o.getX());
        }
        else return compY;
    }

    @Setter
    private V value;
    private final int x;
    private final int y;

    public CoordinateVertex(int x, int y) {
        this(x, y, null);
    }

    public CoordinateVertex(int x, int y, V value) {
        this.x = x;
        this.y = y;
        this.value = value;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof CoordinateVertex<?> that)) return false;
        return getX() == that.getX() && getY() == that.getY();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getX(), getY());
    }
}
