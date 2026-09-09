package com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Exposes functions to parse Numbers into the correct format
 */
public class NumberParser {

    /**
     * Converts a Number-String to a specified Number format
     * @param number the number to convert
     * @param convertTo the class of the desired number format
     * @return The converted Number instance
     */
    @SuppressWarnings("unchecked")
    public static <T extends Number> T parse(String number, Class<T> convertTo) {
        return switch (convertTo.getSimpleName()) {
            case "Integer" -> (T) Integer.valueOf(number);
            case "Double" -> (T) Double.valueOf(number);
            case "Float" -> (T) Float.valueOf(number);
            case "Long" -> (T) Long.valueOf(number);
            case "Short" -> (T) Short.valueOf(number);
            case "Byte" -> (T) Byte.valueOf(number);
            case "BigInteger" -> (T) BigInteger.valueOf(Long.parseLong(number));
            case "BigDecimal" -> (T) BigDecimal.valueOf(Double.parseDouble(number));
            default -> throw new IllegalStateException("Unexpected value: " + convertTo.getSimpleName());
        };
    }
}
