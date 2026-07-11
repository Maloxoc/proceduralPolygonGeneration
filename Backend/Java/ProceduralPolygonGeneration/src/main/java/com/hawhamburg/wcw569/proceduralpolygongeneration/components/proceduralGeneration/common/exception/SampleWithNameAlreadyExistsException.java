package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.exception;

/**
 * Exception indicating a Sample with a name already exists.
 */
public class SampleWithNameAlreadyExistsException extends RuntimeException {
    public SampleWithNameAlreadyExistsException(String name) {
        super("Sample " + name + " already exists");
    }
}
