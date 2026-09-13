package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.general.helper.dictionary;


import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary.IdGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary.NumberIdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils.Rounder;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link NumberIdDictionary}
 */
class NumberIdDictionaryTest extends IdDictionaryTest{
    private final NumberIdDictionary ID_DICTIONARY = new NumberIdDictionary(new IdGenerator());
    private final Map<Double, Long> REFERENCES = new HashMap<>();
    private final Map<Long, Double> REVERSED = new HashMap<>();

    private final static int DICTIONARY_PRECISION = 4;

    @Test
    @Order(0)
    @Override
    void testGetId(){
        int expectedId = 0;
        for (int i = 0; i < MAX_ID; i++) {
            double element = RANDOM.nextDouble(-1000, 1000);
            long currentId = ID_DICTIONARY.getId(element);

            for (int j = 0; j < MAX_ID; j++) {
                assertEquals(currentId, ID_DICTIONARY.getId(noise(element)));
            }

            assertEquals(expectedId++, currentId);

            element = Rounder.get(DICTIONARY_PRECISION).round(element);
            REFERENCES.put(element, currentId);
            REVERSED.put(currentId, element);
        }

        for (Double element : REFERENCES.keySet()) {
            assertEquals(REFERENCES.get(element), ID_DICTIONARY.getId(element));
        }
    }

    @Override
    @Order(1)
    @Test
    void testGetValue(){
        for (long id = 0; id < MAX_ID; id++) {
            Double element = ID_DICTIONARY.getValue(id);
            assertEquals(REVERSED.get(id), Rounder.get(DICTIONARY_PRECISION).round(element));
            assertEquals(id, ID_DICTIONARY.getId(element));
        }
    }

    @Override
    @Order(1)
    @Test
    void testContains(){
        for (long i = 0; i < MAX_ID; i++) {
            assertTrue(ID_DICTIONARY.contains(i));
        }

        for (int i = 0; i < MAX_ID; i++) {
            long randomId = RANDOM.nextLong();
            assertEquals(REVERSED.containsKey(randomId), ID_DICTIONARY.contains(randomId));
        }
    }

    /**
     * Calculates a new random value that will be rounded to the same number as a given value
     *
     * @param around the value to generate the new value around
     * @return a new random value near around
     */
    private double noise(double around){
        int factor = Math.powExact(10, DICTIONARY_PRECISION);
        around *= factor;
        around = Math.round(around);
        double maxValue = around + 0.5;
        double minValue = around - 0.5;
        return RANDOM.nextDouble(minValue, maxValue) / factor;
    }
}
