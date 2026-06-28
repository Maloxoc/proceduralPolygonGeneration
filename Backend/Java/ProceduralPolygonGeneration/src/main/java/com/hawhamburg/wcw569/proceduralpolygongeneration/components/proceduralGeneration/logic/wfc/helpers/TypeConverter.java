package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.helpers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.util.NumberUtils;

/**
 * Utility class providing methods for conversion of XML elements to types
 */
@Slf4j
@SuppressWarnings("unchecked")
public final class TypeConverter{
    private TypeConverter(){}   //no instantiation

    public static <T> T convert(String value, T defaultValue){
        if (value == null) return defaultValue;

        if (defaultValue instanceof Number) {
            return (T) convertNumber(value, (Number) defaultValue);
        }

        if (defaultValue instanceof Boolean){
            return (T) Boolean.valueOf(value);
        }

        if (defaultValue instanceof String){
            return (T) value;
        }

        // no convertible Type found
        else {
            return defaultValue;
        }
    }

    /**
     * tries to convert a number into the specified Type
     * @param value the value to convert
     * @param defaultValue the default/ fallback value. Specifies which Type to convert to
     * @return The value converted to type T, if value is convertible. defaultValue otherwise
     * @param <T> the Type to convert to
     */
    @SuppressWarnings("unchecked")
    private static <T extends Number> T convertNumber(String value, T defaultValue){
        try{
            Number number = NumberUtils.parseNumber(value, defaultValue.getClass());
            return (T) number;
        } catch (IllegalArgumentException e){
            log.error(e.getMessage(), e);
            return defaultValue;
        }
    }
}
