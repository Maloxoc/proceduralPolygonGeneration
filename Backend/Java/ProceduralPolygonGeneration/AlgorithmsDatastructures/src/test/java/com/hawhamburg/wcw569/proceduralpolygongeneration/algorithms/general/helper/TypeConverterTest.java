package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.general.helper;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.Symmetry;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Model;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.TypeConverter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for {@link TypeConverter}
 */
class TypeConverterTest {

    /*
                        TEST ARGUMENTS
     */

    private static Stream<Arguments> nonsenseData() {
        //noinspection SpellCheckingInspection
        return Stream.of(
                Arguments.of("abc", 1),
                Arguments.of("1,2", 3),
                Arguments.of("", true),
                Arguments.of("H", Model.Available.OVERLAPPING),
                Arguments.of(null, 6),
                Arguments.of("Turue", false),
                Arguments.of("1", false)
        );
    }

    private static Stream<Arguments> numberData(){
        return Stream.of(
                Arguments.of("1.2", 0.0, 1.2),
                Arguments.of("1", 0, 1),
                Arguments.of("-10", 0, -10)
        );
    }

    private static Stream<Arguments> booleanData(){
        return Stream.of(
                Arguments.of("true", false, true),
                Arguments.of("True", false, true),
                Arguments.of("TRUE", false, true),
                Arguments.of("false", true, false),
                Arguments.of("False", true, false),
                Arguments.of("FALSE", true, false)
        );
    }

    private static Stream<Arguments> heuristicData(){
        return Arrays.stream(Heuristic.values())
                .map(h -> {
                    Heuristic defaultValue = Heuristic.MRV;
                    if (h.equals(defaultValue)) defaultValue = Heuristic.SCANLINE;
                    return Arguments.of(h.toString(), defaultValue, h);
                });
    }

    private static Stream<Arguments> modelData(){
        return Arrays.stream(Model.Available.values())
                .map(m -> {
                    Model.Available defaultValue = Model.Available.OVERLAPPING;
                    if (m.equals(defaultValue)) defaultValue = Model.Available.SIMPLE;
                    return Arguments.of(m.tagName(), defaultValue, m);
                });
    }

    private static Stream<Arguments> symmetryData(){
        return Arrays.stream(Symmetry.values())
                .map(s -> {
                    Symmetry defaultValue = Symmetry.NONE;
                    if (s.equals(defaultValue)) defaultValue = Symmetry.DIAGONAL;
                    return Arguments.of(s.toString(), defaultValue, s);
                });
    }

    @ParameterizedTest
    @MethodSource("numberData")
    @MethodSource("booleanData")
    @MethodSource("heuristicData")
    @MethodSource("modelData")
    @MethodSource("symmetryData")
    <T> void testStringConversion(String input, T defaultValue, T expectedValue){
        T convertedValue = TypeConverter.convert(input, defaultValue);
        assertEquals(expectedValue, convertedValue);
    }

    @ParameterizedTest
    @MethodSource("nonsenseData")
    <T> void testNonsenseDataReturnsDefaultValue(String input, T defaultValue){
        T convertedValue = TypeConverter.convert(input, defaultValue);
        assertEquals(defaultValue, convertedValue);
    }
}
