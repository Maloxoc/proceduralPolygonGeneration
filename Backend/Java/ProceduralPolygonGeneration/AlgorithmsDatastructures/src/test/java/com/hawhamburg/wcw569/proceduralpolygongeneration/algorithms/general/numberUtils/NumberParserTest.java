package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.general.numberUtils;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils.NumberParser;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils.NumberParser}
 */
class NumberParserTest {

    /**
     * Tests positive cases
     */
    @Test
    void testParserPositiveResults(){
        parseByteFormats("1", (byte) 1);
        parseByteFormats("0", (byte) 0);
        parseByteFormats("-128", Byte.MIN_VALUE);
        parseByteFormats("127", Byte.MAX_VALUE);

        parseShortFormats("" + Short.MIN_VALUE,  Short.MIN_VALUE);
        parseShortFormats("" + Short.MAX_VALUE,  Short.MAX_VALUE);

        parseIntegerFormats("" + Integer.MIN_VALUE, Integer.MIN_VALUE);
        parseIntegerFormats("" + Integer.MAX_VALUE, Integer.MAX_VALUE);

        parseLongFormats("" + Long.MIN_VALUE, Long.MIN_VALUE);
        parseLongFormats("" + Long.MAX_VALUE, Long.MAX_VALUE);

        parseBigIntegerFormats("" + BigInteger.ZERO, BigInteger.ZERO);
        parseBigDecimalFormats("" + BigDecimal.ZERO, BigDecimal.ZERO);

        parseFloatFormats("0.1", 0.1f);
        parseFloatFormats("0.0", 0.0f);
        parseFloatFormats("-12345678.123456789", -12345678.123456789f);

        parseDoubleFormats("0.1", 0.1);
        parseDoubleFormats("0.0", 0.0);
        parseDoubleFormats("12345678.123456789", 12345678.123456789f);
    }

    /**
     * Tests negative cases
     */
    @Test
    void testParserNegativeResults(){
        assertThrows(IllegalStateException.class, () -> NumberParser.parse("-1", Number.class));
    }

    /**
     * Tests, if the parser correctly parses Byte values
     * @param input the String to parse
     * @param expected the expected result
     */
    private void parseByteFormats(String input, byte expected){
        assertEquals(expected, NumberParser.parse(input, Byte.class));
        parseShortFormats(input, expected);
    }

    /**
     * Tests, if the parser correctly parses Short values
     * @param input the String to parse
     * @param expected the expected result
     */
    private void parseShortFormats(String input, short expected){
        assertEquals(expected, NumberParser.parse(input, Short.class));
        parseIntegerFormats(input, expected);
    }

    /**
     * Tests, if the parser correctly parses Integer values
     * @param input the String to parse
     * @param expected the expected result
     */
    private void parseIntegerFormats(String input, int expected){
        assertEquals(expected, NumberParser.parse(input, Integer.class));
        parseLongFormats(input, expected);
        parseFloatFormats(input, expected);
    }

    /**
     * Tests, if the parser correctly parses Long values
     * @param input the String to parse
     * @param expected the expected result
     */
    private void parseLongFormats(String input, long expected){
        assertEquals(expected, NumberParser.parse(input, Long.class));
        parseDoubleFormats(input, expected);
        parseBigIntegerFormats(input, new BigInteger(expected+""));
    }

    /**
     * Tests, if the parser correctly parses Float values
     * @param input the String to parse
     * @param expected the expected result
     */
    private void parseFloatFormats(String input, float expected){
        assertEquals(expected, NumberParser.parse(input, Float.class));
        parseDoubleFormats(input, expected);
    }

    /**
     * Tests, if the parser correctly parses Double values
     * @param input the String to parse
     * @param expected the expected result
     */
    private void parseDoubleFormats(String input, double expected){
        double parsed = NumberParser.parse(input, Double.class);
        assertEquals(expected, parsed, 1);
        parseBigDecimalFormats(input, new BigDecimal(parsed));
    }

    /**
     * Tests, if the parser correctly parses BigInteger values
     * @param input the String to parse
     * @param expected the expected result
     */
    private void parseBigIntegerFormats(String input, BigInteger expected){
        assertEquals(expected, NumberParser.parse(input, BigInteger.class));
        parseBigDecimalFormats(input, new BigDecimal(expected));
    }

    /**
     * Tests, if the parser correctly parses BigDecimal values
     * @param input the String to parse
     * @param expected the expected result
     */
    private void parseBigDecimalFormats(String input, BigDecimal expected){
        // account for rounding errors
        BigDecimal parsed = NumberParser.parse(input, BigDecimal.class);
        BigDecimal difference = expected.subtract(parsed);
        assertTrue(difference.abs().compareTo(BigDecimal.valueOf(1)) <= 0);
    }
}
