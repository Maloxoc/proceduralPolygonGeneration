package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.dictionary;

import java.util.HashMap;
import java.util.Map;

/**
 * Maintains a Bijective relationship between a Value and an ID
 * @param <T> the type of the Value
 */
public class IdDictionary<T> {
    private final IdGenerator generator;

    private final Map<Long, T> idToValue = new HashMap<>();
    private final Map<T, Long> valueToId = new HashMap<>();

    public IdDictionary(IdGenerator generator) {
        this.generator = generator;
    }

    /**
     * gets the ID of a value or generates a new value
     * @param value the value to consider
     * @return the ID of the value
     */
    public long getId(T value) {
        return this.valueToId.computeIfAbsent(value, v -> {
            long id = this.generator.next();
            this.idToValue.put(id, v);
            return id;
        });
    }

    /**
     * retrieves the Value behind an ID
     * @param id the ID to consider
     * @return the Value associated with the ID
     */
    public T getValue(long id) {
        return this.idToValue.get(id);
    }

    /**
     * Checks, if the Dictionary contains an ID
     * @param id the ID to check
     * @return true, if containing the value, false otherwise
     */
    public boolean contains(long id) {
        return this.idToValue.containsKey(id);
    }
}