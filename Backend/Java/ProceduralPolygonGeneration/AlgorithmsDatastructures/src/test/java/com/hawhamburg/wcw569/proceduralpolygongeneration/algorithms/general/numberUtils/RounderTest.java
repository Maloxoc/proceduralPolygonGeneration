package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.general.numberUtils;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils.Rounder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link Rounder}
 */
class RounderTest {
    private static final int LOOP_COUNT = 100;
    private static final int THREAD_COUNT = LOOP_COUNT;
    private static final int MIN_PRECISION = -10;
    private static final int MAX_PRECISION = 10;

    private static Stream<Double> doubles (){
        return DoubleStream.of(
                0,
                1,
                1.1,
                1.0E-5,
                1.0E-10,
                1.0E-100,
                Float.MIN_VALUE,
                Float.MAX_VALUE,
                Double.MIN_VALUE,
                Double.MAX_VALUE
        ).boxed();
    }

    private static Stream<Arguments> doubleValues(){
        return doubles().map(Arguments::of);
    }

    private static Stream<Arguments> vectorValues(){
        return doubles().map(d -> Arguments.of(new Vector2D(d, d)));
    }

    @Test
    void rounderCreationIsThreadSafe(){
        Rounder[] rounders = IntStream.range(0, THREAD_COUNT)
                .parallel()
                .mapToObj(i -> Rounder.get(i % 2))
                .toArray(Rounder[]::new);

        Rounder referenceEven = rounders[0];
        Rounder referenceOdd = rounders[1];
        for (int i = 2; i < THREAD_COUNT; i++) {
            Rounder rounder = rounders[i];
            if (i % 2 == 0){
                assertSame(referenceEven, rounder);
                assertNotEquals(referenceOdd, rounder);
            }
            else {
                assertSame(referenceOdd, rounder);
                assertNotEquals(referenceEven, rounder);
            }
        }
    }

    @Test
    void rounderCreationCreatesDifferentInstancesForDifferentInputs(){
        assertNotEquals(Rounder.get(0), Rounder.get(1));
    }

    @ParameterizedTest
    @MethodSource("doubleValues")
    void rounderRoundsDoublesCorrectly(double valToRound){
        for (int precision = MAX_PRECISION; precision >= MIN_PRECISION; precision--) {
            runRoundingTest(valToRound, precision);
        }
    }

    @ParameterizedTest
    @MethodSource("vectorValues")
    void rounderRoundsVectorsCorrectly(Vector2D vectorToRound){
        for (int precision = MAX_PRECISION; precision >= MIN_PRECISION; precision--) {
            runRoundingTest(vectorToRound, precision);
        }
    }

    /**
     * Calculates a value rounded to a precision.
     * This method should be used to determine the highest possible precision
     * @param valToRound the value to find the ground truth for
     * @param precision the precision to use
     * @return the rounded ground truth.
     */
    private static double calculateTruth(double valToRound, int precision) {
        double roundingBase = Math.pow(10, precision);
        return Math.round(valToRound * roundingBase) / roundingBase;
    }

    /**
     * Calculates a value rounded to a precision.
     * This method should be used to determine the highest possible precision
     * @param vectorToRound the vector to find the ground truth for
     * @param precision the precision to use
     * @return the rounded ground truth.
     */
    private static Vector2D calculateTruth(Vector2D vectorToRound, int precision) {
        double x, y;
        x = vectorToRound.x();
        y = vectorToRound.y();
        return new Vector2D(calculateTruth(x, precision), calculateTruth(y, precision));
    }

    /**
     * rounds a value to a specific value
     * @param valToRound the value to round
     * @param precision the precision of the rounder
     */
    static void runRoundingTest(double valToRound, int precision){
        Rounder rounder = Rounder.get(precision);
        double actual = rounder.round(valToRound);
        assertEquals(calculateTruth(valToRound, precision), actual);
    }

    /**
     * rounds a value to a specific value
     * @param vectorToRound the vector to round
     * @param precision the precision of the rounder
     */
    static void runRoundingTest(Vector2D vectorToRound, int precision){
        Rounder rounder = Rounder.get(precision);
        Vector2D actual = rounder.round(vectorToRound);
        assertEquals(calculateTruth(vectorToRound, precision), actual);
    }
}