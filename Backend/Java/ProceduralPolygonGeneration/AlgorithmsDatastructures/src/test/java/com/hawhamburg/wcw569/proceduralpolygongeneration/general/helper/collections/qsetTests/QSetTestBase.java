package com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.qsetTests;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.QSet;
import org.junit.jupiter.api.BeforeEach;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link QSet}. Uses the Integer type.
 */
abstract class QSetTestBase {
    private final Random RANDOM = new Random();

    //Starts at 1000 to leave Java's Integer Cache.
    //This forces the creation of Equal, but not same instances
    private static final int MIN_VALUE = 1000;
    private static final int MAX_VALUE = 1100;
    static final int MAX_CONTAINED_VALUES = MAX_VALUE - MIN_VALUE + 1;

    static final Set<Integer> ALL_VALUES = IntStream.range(MIN_VALUE, MAX_VALUE + 1).boxed().collect(Collectors.toSet());

    final QSet<Integer> set = new QSet<>();
    final Set<Integer> referenceSet = new HashSet<>();

    private final List<Consumer<Integer>> singleWriters = List.of(
            set::add,
            set::remove,
            set::addOrGet,
            (_) -> set.clear()
    );

    private final List<Consumer<Collection<Integer>>> multiWriters = List.of(
            set::addAll,
            set::removeAll,
            set::retainAll
    );

    /**
     * Gets all writer lambdas as Arguments ready to be called
     */
    List<Runnable> getWriteLambdas(){
        List<Runnable> list = new ArrayList<>();
        for (Consumer<Integer> singleWriter : singleWriters){
            int randomValue = RANDOM.nextInt(MIN_VALUE, MAX_VALUE + 1);
            list.add(() -> singleWriter.accept(randomValue));
        }

        for (Consumer<Collection<Integer>> multiWriter : multiWriters){
            list.add(() -> multiWriter.accept(ALL_VALUES));
        }

        return list;
    }

    @BeforeEach
    void setUp(){
        set.clear();
        referenceSet.clear();
        Set<Integer> randomValue = getRandomValuesInRange();
        referenceSet.addAll(randomValue);
        set.addAll(randomValue);
    }

    /**
     * Generates a random set of values between {@link MIN_VALUE} and {@link MAX_VALUE}
     * @return the generated Set
     */
    Set<Integer> getRandomValuesInRange(){
        return IntStream.range(MIN_VALUE, MAX_VALUE + 1).filter(_ -> RANDOM.nextBoolean()).boxed().collect(Collectors.toSet());
    }


    /**
     * Generates a random set of values between {@link Integer#MIN_VALUE} and {@link Integer#MAX_VALUE}
     * @param amount the amount of elements the set should contain
     * @return the generated Set
     */
    Set<Integer> getRandomValues(int amount){
        return IntStream.range(0, amount + 1).map(_ -> RANDOM.nextInt()).boxed().collect(Collectors.toSet());
    }

    /**
     * Searches for the instance of an object stored in {@link #referenceSet}
     * @param i an equal (but not necessarily same) object
     * @return the instance of i stored in the reference set
     */
    Integer getInstanceFromReference(int i){
        for (Integer instance : referenceSet) {
            if (instance.equals(i)) return instance;
        }
        return null;
    }

    /**
     * Asserts all set states are equal between {@link #set} and {@link #referenceSet}
     */
    void assertSetsEqual() {
        assertEquals(referenceSet.size(), set.size());
        assertEquals(referenceSet.isEmpty(), set.isEmpty());
        assertEquals(referenceSet, set);
        assertTrue(set.containsAll(referenceSet));
        assertTrue(referenceSet.containsAll(set));
    }

}
