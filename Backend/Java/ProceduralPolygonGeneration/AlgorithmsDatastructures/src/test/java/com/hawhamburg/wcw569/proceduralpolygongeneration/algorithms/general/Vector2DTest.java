package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.general;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D}
 */
class Vector2DTest {
    private static final int LOOP_LIMIT = 100;
    private static final double THRESHOLD = 1.0E-12;

    /**
     * Tests, if all methods that are returning {@link Vector2D} do not change the initial vector
     */
    @Test
    void testValueSemantics(){
        Vector2D vector = new Vector2D(1.0, 2.0);
        Vector2D reference = new Vector2D(0, 0);

        assertNotSame(vector, vector.add(reference));
        assertNotSame(vector, vector.sub(reference));
        assertNotSame(vector, vector.mul(1));
        assertNotSame(vector, vector.normalize());
        assertNotSame(vector, vector.rotate(0));
    }

    /**
     * Tests the {@link Vector2D#add(Vector2D)} function
     */
    @Test
    void testAddition(){
        Vector2D vector = new Vector2D(0, 0);
        assertEquals(new Vector2D(0, 0), vector.add(new Vector2D(0, 0)));

        Vector2D reference = new Vector2D(1, 1);
        for (int i = 0; i < LOOP_LIMIT; i++) {
            assertEquals(new Vector2D(i, i), vector);
            vector = vector.add(reference);
        }
    }

    /**
     * Tests the {@link Vector2D#sub(Vector2D)} function
     */
    @Test
    void testSubtraction(){
        Vector2D vector = new Vector2D(0, 0);
        assertEquals(new Vector2D(0, 0), vector.sub(new Vector2D(0, 0)));

        Vector2D reference = new Vector2D(1, 1);
        for (int i = 0; i < LOOP_LIMIT; i++) {
            assertEquals(new Vector2D(-i, -i), vector);
            vector = vector.sub(reference);
        }
    }

    /**
     * Tests the {@link Vector2D#dot(Vector2D)} function
     */
    @Test
    void testDot(){

        //d(i) = A.x * B.x + A.y + B.y
        //A.x = A.y = B.x = B.y
        //
        //==>
        //d(i) = i * i + i * i = 2 * i²
        for (int i = 0; i < LOOP_LIMIT; i++) {
            Vector2D vector = new Vector2D(i, i);
            assertEquals( 2 * i * i, vector.dot(new Vector2D(i, i)));
        }

        assertEquals(0, new Vector2D(0, 1).dot(new Vector2D(1, 0)));
        assertEquals(0, new Vector2D(1, 1).dot(new Vector2D(-1, 1)));
        assertEquals(11, new Vector2D(10, 1).dot(new Vector2D(1, 1)));
        assertEquals(-9, new Vector2D(10, 1).dot(new Vector2D(-1, 1)));
        assertEquals(0, new Vector2D(10, 1).dot(new Vector2D(-1, 10)));
        assertEquals(0, new Vector2D(10, 1).dot(new Vector2D(-1, 10)));
    }

    /**
     * tests the {@link Vector2D#length()} method
     */
    @Test
    void testLength() {
        assertEquals(0, new Vector2D(0, 0).length());
        assertEquals(1, new Vector2D(1, 0).length());
        assertEquals(1, new Vector2D(0, 1).length());

        assertEquals(1, new Vector2D(-1, 0).length());
        assertEquals(1, new Vector2D(0, -1).length());

        assertEquals(5, new Vector2D(4, 3).length());
        assertEquals(5, new Vector2D(-4, 3).length());
        assertEquals(5, new Vector2D(4, -3).length());
        assertEquals(5, new Vector2D(-4, -3).length());

        assertEquals(Double.MAX_VALUE, new Vector2D(Double.MAX_VALUE, 0).length());
        assertEquals(Double.MAX_VALUE, new Vector2D(-Double.MAX_VALUE, 0).length());
        assertEquals(Double.MIN_VALUE, new Vector2D(-Double.MIN_VALUE, 0).length());
        assertEquals(Double.MIN_VALUE, new Vector2D(Double.MIN_VALUE, 0).length());

        assertEquals(0.000000000000005, new Vector2D(0.000000000000003, 0.000000000000004).length());
    }

    /**
     * Tests the {@link Vector2D#angleTo(Vector2D)} method
     */
    @Test
    void testAngleTo() {
        Vector2D vector = new Vector2D(1, 0);
        Vector2D vector2 = new Vector2D(100, 0);

        assertThrows(ArithmeticException.class, () -> vector.angleTo(new Vector2D(0, 0)));
        assertThrows(ArithmeticException.class, () -> new Vector2D(0, 0).angleTo(vector));

        double currentAngle = 0;
        for (; currentAngle < Math.PI * 2; currentAngle += Math.PI / LOOP_LIMIT) {
            Vector2D referenceCCW = new Vector2D(1, 0).rotate(currentAngle);
            Vector2D referenceCW = new Vector2D(1, 0).rotate(-currentAngle);

            // regardless of length, angle stays the same
            assertEquals(currentAngle, vector.angleTo(referenceCCW), THRESHOLD);
            assertEquals(currentAngle, vector2.angleTo(referenceCCW), THRESHOLD);
            // even in clockwise direction. Caution: clockwork rotation means angle gets smaller
            assertEquals((2 * Math.PI - currentAngle) % (2 * Math.PI), vector.angleTo(referenceCW), THRESHOLD);
            assertEquals((2 * Math.PI - currentAngle) % (2 * Math.PI), vector2.angleTo(referenceCW), THRESHOLD);


            // reference the calculated angle with a simple dot angle calculation.
            // caution: dot angle is 180° at most
            double correctedAngle = Math.PI - Math.abs(Math.PI - currentAngle);

            assertEquals(correctedAngle, dotAngle(vector, referenceCCW), THRESHOLD);
            assertEquals(correctedAngle, dotAngle(vector2, referenceCCW), THRESHOLD);
            // even in clockwise direction
            assertEquals(correctedAngle, dotAngle(vector, referenceCW), THRESHOLD);
            assertEquals(correctedAngle, dotAngle(vector2, referenceCW), THRESHOLD);
        }

        Vector2D up = new Vector2D(0, 1);
        Vector2D down = new Vector2D(0, -1);
        Vector2D left = new Vector2D(-1, 0);
        assertEquals(dotAngle(down, up), down.angleTo(up), THRESHOLD);
        assertEquals(Math.PI, down.angleTo(up), THRESHOLD);

        assertEquals(Math.PI / 2, left.angleTo(down), THRESHOLD);
        assertEquals(3 * Math.PI / 2, left.angleTo(up), THRESHOLD);
        assertEquals(dotAngle(left, up), dotAngle(left, down), THRESHOLD);
        assertEquals(left.angleTo(down), dotAngle(left, down), THRESHOLD);

        assertEquals(0, left.angleTo(left));
    }


    /**
     * Tests the {@link Vector2D#rotate(double)} method
     */
    @Test
    void testRotate(){
        Vector2D vector = new Vector2D(1, 0);
        Vector2D scaled = new Vector2D(100, 0);
        assertEquals(vector, vector.rotate(Math.PI * 2));
        assertEquals(scaled, scaled.rotate(Math.PI * 2));

        assertEquals(scaled.mul(-1), scaled.rotate(Math.PI));
        assertEquals(new Vector2D(0, 1), vector.rotate(Math.PI / 2));
        assertEquals(new Vector2D(0, -1), vector.rotate(- Math.PI / 2));
        assertEquals(new Vector2D(1, 1).normalize(), vector.rotate(Math.PI / 4));
    }

    /**
     * Tests the {@link Vector2D#normalize()} method
     */
    @Test
    void testNormalize(){
        int half_limit = LOOP_LIMIT / 2;
        for (int y = -half_limit; y < half_limit; y++) {
            for (int x = -half_limit; x < half_limit; x++) {
                if (x == 0 && y == 0) assertThrows(ArithmeticException.class, () -> new Vector2D(0, 0).normalize());
                else normalizedAssertions(x, y);
            }
        }
    }

    /**
     * The actual normalized assertions
     * @param x the x component
     * @param y the y component
     */
    private void normalizedAssertions(double x, double y) {
        Vector2D vector =  new Vector2D(x, y);
        Vector2D normalized = vector.normalize();
        assertEquals(1, normalized.length(), THRESHOLD);

        assertEquals(0, vector.angleTo(normalized), THRESHOLD);
    }

    /**
     * Tests the {@link Vector2D#normalize()} method
     */
    @Test
    void testMultiply(){
        Vector2D vector = new Vector2D(1, 0);
        for (int i = 0; i < LOOP_LIMIT; i++) {
            mulAssertions(vector, i);
        }
    }

    /**
     * The actual normalized assertions
     * @param v the vector to scale
     * @param scale the scale to use
     */
    private void mulAssertions(Vector2D v, double scale) {
        Vector2D scaled = v.mul(scale);
        assertEquals(v.length() * scale, scaled.length(), THRESHOLD);

        if (scaled.length() == 0) return;
        assertEquals(0, v.angleTo(scaled));
    }

    /**
     * Tests the {@link Vector2D#cross(Vector2D)} method
     */
    @Test
    void testCrossProduct(){
        Vector2D vector = new Vector2D(1, 0);

    }

    /**
     * Calculates the angle between 2 vectors using the dot product.
     * Formula:
     *      alpha = acos((A°B)/(||A|| * ||B||))
     * @param v1 the first vector
     * @param v2 the second vector
     * @return the smallest positive angle between v1 and v2
     */
    private static double dotAngle(Vector2D v1, Vector2D v2) {
        double dot = v1.dot(v2);
        double lengths = v1.length() * v2.length();
        double cosValue = dot/lengths;
        return Math.acos(cosValue);
    }
}
