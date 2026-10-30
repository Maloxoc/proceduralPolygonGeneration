package com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.NavigableMap;
import java.util.Random;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link CircularTreeMap}
 */
class CircularTreeMapTest {
    private static final Random RANDOM = new Random();
    private static final double TAU = Math.PI * 2;

    private static double getRandomValue(){
        return RANDOM.nextDouble(0, TAU);
    }

    @Test
    void givenEmptyMap_whenModifiedFunctions_thenEmpty() {
        CircularTreeMap<Double, Double> map = new CircularTreeMap<>();

        assertSame(null, map.lowerKey(Math.PI));
        assertSame(null, map.floorKey(Math.PI));
        assertSame(null, map.higherKey(Math.PI));
        assertSame(null, map.ceilingKey(Math.PI));

        assertNull(map.lowerEntry(Math.PI));
        assertNull(map.floorEntry(Math.PI));
        assertNull(map.higherEntry(Math.PI));
        assertNull(map.ceilingEntry(Math.PI));
    }

    @RepeatedTest(10)
    void givenElementInMap_whenQuerying_thenReturnsCorrectValue() {
        NavigableMap<Double, Integer> map = new CircularTreeMap<>();
        double value1 = getRandomValue();
        double value2 = getRandomValue();
        double value3 = getRandomValue();

        map.put(value1, 0);
        map.put(value2, 1);
        map.put(value3, 2);

        assertEquals(0, map.get(value1));
        assertEquals(1, map.get(value2));
        assertEquals(2, map.get(value3));
    }

    @RepeatedTest(10)
    void givenOneElementInMap_whenModifiedFunctions_thenSame() {
        Double value = getRandomValue();
        NavigableMap<Double, Double> map = new CircularTreeMap<>();
        map.put(value, 0.0);
        assertSame(value, map.lowerKey(value));
        assertSame(value, map.floorKey(value));
        assertSame(value, map.higherKey(value));
        assertSame(value, map.ceilingKey(value));

        // unpacked value simulates equal but different instances
        double unpacked = value;
        assertEquals(unpacked, map.lowerKey(unpacked));
        assertEquals(unpacked, map.floorKey(unpacked));
        assertEquals(unpacked, map.higherKey(unpacked));
        assertEquals(unpacked, map.ceilingKey(unpacked));

        assertEquals(0.0, map.ceilingEntry(unpacked).getValue());
        assertEquals(0.0, map.higherEntry(unpacked).getValue());
        assertEquals(0.0, map.lowerEntry(unpacked).getValue());
        assertEquals(0.0, map.floorEntry(unpacked).getValue());
    }

    @RepeatedTest(10)
    void givenTwoElementsInMap_whenHigherAndLower_thenEachOther() {
        Double value1 = getRandomValue();
        Double value2 = getRandomValue();

        NavigableMap<Double, Integer> map = new CircularTreeMap<>();
        map.put(value1, 1);
        map.put(value2, 2);

        assertSame(value1, map.lowerKey(value2));
        assertSame(value1, map.higherKey(value2));
        assertSame(value2, map.lowerKey(value1));
        assertSame(value2, map.higherKey(value1));

        // unpacked value simulates equal but different instances
        double unpacked1 = value1;
        double unpacked2 = value2;
        assertEquals(unpacked1, map.lowerKey(unpacked2));
        assertEquals(unpacked1, map.higherKey(unpacked2));
        assertEquals(unpacked2, map.lowerKey(unpacked1));
        assertEquals(unpacked2, map.higherKey(unpacked1));

        assertEquals(1, map.lowerEntry(unpacked2).getValue());
        assertEquals(1, map.higherEntry(unpacked2).getValue());
        assertEquals(2, map.lowerEntry(unpacked1).getValue());
        assertEquals(2, map.higherEntry(unpacked1).getValue());
    }

    @RepeatedTest(10)
    void givenTwoElementsInMap_whenCeilAndFloor_thenSame() {
        Double value1 = getRandomValue();
        Double value2 = getRandomValue();
        NavigableMap<Double, Integer> map = new CircularTreeMap<>();

        map.put(value1, 1);
        map.put(value2, 2);

        assertSame(value2, map.floorKey(value2));
        assertSame(value2, map.ceilingKey(value2));
        assertSame(value1, map.floorKey(value1));
        assertSame(value1, map.ceilingKey(value1));

        // unpacked value simulates equal but different instances
        double unpacked1 = value1;
        double unpacked2 = value2;
        assertEquals(unpacked2, map.floorKey(unpacked2));
        assertEquals(unpacked2, map.ceilingKey(unpacked2));
        assertEquals(unpacked1, map.floorKey(unpacked1));
        assertEquals(unpacked1, map.ceilingKey(unpacked1));

        assertEquals(2, map.floorEntry(unpacked2).getValue());
        assertEquals(2, map.ceilingEntry(unpacked2).getValue());
        assertEquals(1, map.floorEntry(unpacked1).getValue());
        assertEquals(1, map.ceilingEntry(unpacked1).getValue());
    }

    @Test
    void givenNullIsValue_whenModifiedFunctions_thenNotEmpty(){
        NavigableMap<Double, Double> map = new CircularTreeMap<>();

        double zero = 0;
        map.put(0.0, null);
        assertEquals(zero, map.lowerKey(zero));
        assertEquals(zero, map.higherKey(zero));
        assertEquals(zero, map.ceilingKey(zero));
        assertEquals(zero, map.higherKey(zero));

        assertNull(map.get(zero));
    }

    @Test
    void givenEmptyMap_whenInsertingNull_thenThrowException() {
        @SuppressWarnings("MismatchedQueryAndUpdateOfCollection")
        NavigableMap<Double, Double> map = new CircularTreeMap<>();
        assertThrows(NullPointerException.class, () -> map.put(null, 0.0));
    }

    @Test
    void givenEmptyMap_whenModifiedFunctions_thenReturnsNullAtFirst(){
        NavigableMap<Double, Double> referenceMap = new TreeMap<>();
        NavigableMap<Double, Double> map = new CircularTreeMap<>();

        assertNull(map.floorKey(null));
        assertNull(referenceMap.floorKey(null));
        assertNull(map.lowerKey(null));
        assertNull(referenceMap.lowerKey(null));
        assertNull(map.higherKey(null));
        assertNull(referenceMap.higherKey(null));
        assertNull(map.ceilingKey(null));
        assertNull(referenceMap.ceilingKey(null));

        map.put(0.0, null);
        referenceMap.put(0.0, null);

        assertThrows(NullPointerException.class, () -> map.floorKey(null));
        assertThrows(NullPointerException.class, () -> referenceMap.floorKey(null));
        assertThrows(NullPointerException.class, () -> map.lowerKey(null));
        assertThrows(NullPointerException.class, () -> referenceMap.lowerKey(null));
        assertThrows(NullPointerException.class, () -> map.higherKey(null));
        assertThrows(NullPointerException.class, () -> referenceMap.higherKey(null));
        assertThrows(NullPointerException.class, () -> map.ceilingKey(null));
        assertThrows(NullPointerException.class, () -> referenceMap.ceilingKey(null));
    }
}
