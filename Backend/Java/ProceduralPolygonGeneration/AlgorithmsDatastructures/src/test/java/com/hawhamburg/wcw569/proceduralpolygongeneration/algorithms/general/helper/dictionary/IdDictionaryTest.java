package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.general.helper.dictionary;


import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary.IdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary.IdGenerator;
import org.junit.jupiter.api.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link IdDictionary}
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class IdDictionaryTest {
    final int MAX_ID = 1000;
    final Random RANDOM = new Random();
    private final IdDictionary<String> ID_DICTIONARY = new IdDictionary<>(new IdGenerator());
    private final Map<String, Long> REFERENCES = new HashMap<>();
    private final Map<Long, String> REVERSED = new HashMap<>();

    @Test
    @Order(-1)
    void testEmpty(){
        assertNull(ID_DICTIONARY.getValue(RANDOM.nextLong()));
        assertFalse(ID_DICTIONARY.contains(RANDOM.nextLong()));
    }

    @Test
    @Order(0)
    void testGetId(){
        int expectedId = 0;
        for (int i = 0; i < MAX_ID; i++) {
            String element = Integer.toHexString(RANDOM.nextInt());
            long currentId = ID_DICTIONARY.getId(element);

            assertEquals(currentId, ID_DICTIONARY.getId(element));

            assertEquals(expectedId++, currentId);
            REFERENCES.put(element, currentId);
            REVERSED.put(currentId, element);
        }

        for (String element : REFERENCES.keySet()) {
            assertEquals(REFERENCES.get(element), ID_DICTIONARY.getId(element));
        }
    }

    @Test
    @Order(1)
    void testGetValue(){
        for (long id = 0; id < MAX_ID; id++) {
            String element = ID_DICTIONARY.getValue(id);
            assertEquals(REVERSED.get(id), element);
            assertEquals(id, ID_DICTIONARY.getId(element));
        }
    }

    @Test
    @Order(1)
    void testContains(){
        for (long i = 0; i < MAX_ID; i++) {
            assertTrue(ID_DICTIONARY.contains(i));
        }

        for (int i = 0; i < MAX_ID; i++) {
            long randomId = RANDOM.nextLong();
            assertEquals(REVERSED.containsKey(randomId), ID_DICTIONARY.contains(randomId));
        }
    }
}
