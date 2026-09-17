package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Defines functions used for HalfEdgeMesh related tests
 */
class HalfEdgeMeshTestUtilities {
    private static final Random RANDOM = new Random();
    private static final double EPSILON = 1e-9;

    static final Vector2D ZERO = new Vector2D(0, 0);
    static final Vector2D ONE = new Vector2D(1, 1);
    static final Vector2D TEN = new Vector2D(10, 10);
    static final Vector2D NEG_TEN = new Vector2D(-10, -10);

    static final Vector2D RANDOM_A = randomVector(TEN, NEG_TEN);
    static final Vector2D RANDOM_B = randomVector(TEN, NEG_TEN);
    /**
     * Asserts 2 Vectors are equal within a given threshold ({@link HalfEdgeMeshTestUtilities#EPSILON})
     * @param expected the expected vector
     * @param actual the actual vector
     */
    static void assertVectorEquals(Vector2D expected, Vector2D actual) {
        assertEquals(expected.x(), actual.x(), EPSILON);
        assertEquals(expected.y(), actual.y(), EPSILON);
    }

    /**
     * creates a random Vector within the bounding box defined by 2 Vectors
     * @param a a vector defining the bounding box. Does not need to be smaller than b
     * @param b a vector defining the bounding box. Does not need to be smaller than b
     * @return a random vector
     */
    static Vector2D randomVector(Vector2D a, Vector2D b) {
        double minX, minY, maxX, maxY;
        minX = Math.min(a.x(), b.x());
        minY = Math.min(a.y(), b.y());
        maxX = Math.max(a.x(), b.x());
        maxY = Math.max(a.y(), b.y());

        double x, y;

        x = RANDOM.nextDouble(minX, maxX);
        y = RANDOM.nextDouble(minY, maxY);

        return new Vector2D(x, y);
    }
}
