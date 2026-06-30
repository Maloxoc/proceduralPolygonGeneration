package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.exception;

public class SampleWithNameAlreadyExistsException extends RuntimeException {
    public SampleWithNameAlreadyExistsException(String name) {
        super("Sample " + name + " already exists");
    }
}
