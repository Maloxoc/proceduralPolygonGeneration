package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.EdgeChainRepresentation.helper;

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
        return nextId++;
    }
}
