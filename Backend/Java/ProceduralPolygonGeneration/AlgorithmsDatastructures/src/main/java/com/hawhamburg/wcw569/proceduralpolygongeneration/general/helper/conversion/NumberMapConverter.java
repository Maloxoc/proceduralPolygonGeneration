package com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.conversion;

import java.util.List;

/**
 * Converts 2D-Maps of different number-formats into specified types
 */
public class NumberMapConverter {

    /**
     * Converts a 2D map of Integer into a 2D map of Long
     * @param ids the 2D-map to convert
     * @return the converted map
     */
    public static List<List<Long>> convertToLong(List<List<Integer>> ids){
        return ids.stream()
                .map(
                        l ->
                                l.stream()
                                        .mapToLong(Integer::longValue)
                                        .boxed()
                                        .toList()
                )
                .toList();
    }
    /**
     * Converts a 2D map of Long into a 2D map of Integer
     * @param ids the 2D-map to convert
     * @return the converted map
     */
    public static List<List<Integer>> convertToInteger(List<List<Long>> ids){
        return ids.stream()
                .map(
                        l ->
                                l.stream()
                                        .mapToInt(Long::intValue)
                                        .boxed()
                                        .toList()
                )
                .toList();
    }
}
