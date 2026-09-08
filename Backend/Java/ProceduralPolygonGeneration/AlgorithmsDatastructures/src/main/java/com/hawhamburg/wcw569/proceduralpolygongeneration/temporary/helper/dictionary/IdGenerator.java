package com.hawhamburg.wcw569.proceduralpolygongeneration.temporary.helper.dictionary;

/**
 * Generates unique long numbers
 */
public class IdGenerator {
    private long nextId = 0;

    /**
     * calculates the next ID
     * @return the next ID
     */
    public Long next() {
        return this.nextId++;
    }
}
