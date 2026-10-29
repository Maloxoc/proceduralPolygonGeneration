package com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.qsetTests;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.QSet;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/**
 * Tests for {@link QSet}. Uses the Integer type.
 */
class QSetTest extends QSetTestBase{

    @Test
    void testGet(){
        for(Integer i : ALL_VALUES){
            if (referenceSet.contains(i)){
                assertOriginalInstanceIsExtractedCorrectly(i, set::get);
            }
            else {
                assertNull(set.get(i));
            }
        }
    }

    /**
     * Asserts, that the original instance of an Object gets extracted correctly from the set
     * @param i an equal but not same instance
     */
    private void assertOriginalInstanceIsExtractedCorrectly(Integer i, Function<Integer, Integer> method) {
        assertFalse(set.add(i));
        Integer originalReference = method.apply(i);
        Integer instanceInReference = getInstanceFromReference(i);
        assertSame(originalReference, instanceInReference);
        assertNotSame(i, originalReference);
        assertEquals(i, originalReference);
    }

    @Test
    void testGetOrAdd(){
        for(Integer i : ALL_VALUES){
            if (referenceSet.contains(i)){
                assertOriginalInstanceIsExtractedCorrectly(i, set::addOrGet);
            }
            else {
                assertNull(set.get(i));
                Integer newInstanceInSet = set.addOrGet(i);
                assertSame(i, newInstanceInSet);
                assertEquals(i, set.get(i));
            }
        }
    }

    @Test
    void testContainsAll(){
        assertTrue(set.containsAll(referenceSet));
        assertTrue(referenceSet.containsAll(set));

        assumeFalse(referenceSet.isEmpty());
        set.remove(referenceSet.iterator().next());
        assertFalse(set.containsAll(referenceSet));
    }

    @RepeatedTest(5)
    void testAddAll(){
        int size = set.size();
        assertFalse(set.addAll(referenceSet));
        assertEquals(size, set.size());
        assertSetsEqual();

        Set<Integer> randomValues = getRandomValuesInRange();
        assertEquals(referenceSet.addAll(randomValues), set.addAll(randomValues));
        assertSetsEqual();

        assertEquals(referenceSet.addAll(ALL_VALUES), set.addAll(ALL_VALUES));
        assertEquals(MAX_CONTAINED_VALUES, set.size());
        assertSetsEqual();
    }

    @Test
    void testSize() {
        int currentSize = set.size();
        assertEquals(referenceSet.size(), currentSize);

        for(Integer i : ALL_VALUES){
            set.add(i);
            if (!referenceSet.contains(i)) currentSize++;

            assertEquals(currentSize, set.size());
        }

        for (Integer i : ALL_VALUES){
            set.remove(i);
            assertEquals(--currentSize, set.size());
        }
    }

    @Test
    void testIsEmpty() {
        for (Integer i : getRandomValues(99)){
            assertFalse(set.isEmpty());
            set.remove(i);
        }

        for (Integer i : referenceSet){
            assertFalse(set.isEmpty());
            set.remove(i);
        }

        assertTrue(set.isEmpty());
    }

    @RepeatedTest(5)
    void testContains() {
        Set<Integer> randomValues = getRandomValuesInRange();
        for(Integer i : randomValues){
            assertEquals(referenceSet.contains(i), set.contains(i));
        }
    }

    @RepeatedTest(5)
    void testAdd() {
        Set<Integer> randomValues = getRandomValuesInRange();
        for(Integer i : randomValues){
            boolean added = set.add(i);
            assertEquals(referenceSet.add(i), added);
            assertSetsEqual();
            if(!added) {
                assertOriginalInstanceIsExtractedCorrectly(i, set::get);
            }
        }
    }

    @RepeatedTest(5)
    void testRemove() {
        Set<Integer> randomValues = getRandomValuesInRange();
        for(Integer i : randomValues){
            assertEquals(referenceSet.remove(i), set.remove(i));
            assertSetsEqual();
            assertNull(set.get(i));
        }
    }

    @RepeatedTest(5)
    void testRetainAll() {
        Set<Integer> randomValues = getRandomValuesInRange();
        assertEquals(referenceSet.retainAll(randomValues), set.retainAll(randomValues));
        assertSetsEqual();
    }

    @RepeatedTest(5)
    void testRemoveAll() {
        Set<Integer> randomValues = getRandomValuesInRange();
        assertEquals(referenceSet.removeAll(randomValues), set.removeAll(randomValues));
        assertSetsEqual();
    }

    @SuppressWarnings("ConstantValue")
    @Test
    void testClear() {
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        //noinspection SizeReplaceableByIsEmpty,SimplifiableAssertion
        assertTrue(set.size() == 0);
    }

    @Test
    void testRemoveAbsentValue() {
        Integer value = getRandomValues(1).iterator().next();

        assumeFalse(referenceSet.contains(value));
        assertEquals(referenceSet.remove(value), set.remove(value));
        assertSetsEqual();
    }
}
