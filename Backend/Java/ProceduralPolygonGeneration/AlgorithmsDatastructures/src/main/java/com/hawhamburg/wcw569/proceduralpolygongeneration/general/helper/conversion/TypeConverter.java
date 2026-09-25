package com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.conversion;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.Symmetry;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Model;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils.NumberParser;

/**
 * Utility class providing methods for conversion of XML elements to types.
 */
@PublicClass
@SuppressWarnings("unchecked")
public final class TypeConverter{
    private TypeConverter(){}   //no instantiation

    public static <T> T convert(String value, T defaultValue){
        if (value == null || value.isEmpty()) return defaultValue;

        if (defaultValue instanceof Number) {
            return (T) convertNumber(value, (Number) defaultValue);
        }

        if (defaultValue instanceof Boolean){
            return (T) Boolean.valueOf(value);
        }

        if (defaultValue instanceof String){
            return (T) value;
        }

        if (defaultValue instanceof Heuristic){
            return (T) convertHeuristic(value, (Heuristic) defaultValue);
        }

        if (defaultValue instanceof Model.Available){
            return (T) convertAvailable(value, (Model.Available) defaultValue);
        }

        if (defaultValue instanceof Symmetry){
            return (T) convertSymmetry(value, (Symmetry) defaultValue);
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
            Number number = NumberParser.parse(value, defaultValue.getClass());
            return (T) number;
        } catch (IllegalArgumentException e){
            return defaultValue;
        }
    }

    /**
     * tries to convert a String into a Heuristic Type
     * @param value the value to convert
     * @param defaultValue the default/ fallback value.
     * @return The value converted to Heuristic, if value is convertible. defaultValue otherwise
     */
    private static Heuristic convertHeuristic(String value, Heuristic defaultValue){
        return switch (value.toLowerCase()){
            case "entropy" -> Heuristic.ENTROPY;
            case "scanline" -> Heuristic.SCANLINE;
            case "mrv" -> Heuristic.MRV;
            default -> defaultValue;
        };
    }

    /**
     * tries to convert a String into a Model.Available Type
     * @param value the value to convert
     * @param defaultValue the default/ fallback value.
     * @return The value converted to Model.Available, if value is convertible. defaultValue otherwise
     */
    private static Model.Available convertAvailable(String value, Model.Available defaultValue){
        return switch (value.toLowerCase()){
            case "overlapping" -> Model.Available.OVERLAPPING;
            case "simpletiled" -> Model.Available.SIMPLE;
            case "simpletiled_id" -> Model.Available.SIMPLEID;
            default -> defaultValue;
        };
    }

    /**
     * tries to convert a String into a Symmetry Type
     * @param value the value to convert
     * @param defaultValue the default/ fallback value.
     * @return The value converted to Symmetry, if value is convertible. defaultValue otherwise
     */
    private static Symmetry convertSymmetry(String value, Symmetry defaultValue){
        return switch (value.toLowerCase()){
            case "l" -> Symmetry.L;
            case "t" -> Symmetry.T;
            case "i" -> Symmetry.I;
            case "f" -> Symmetry.F;
            case "\\" -> Symmetry.DIAGONAL;
            case "x" -> Symmetry.NONE;
            default -> defaultValue;
        };
    }
}
