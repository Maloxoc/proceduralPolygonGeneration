package com.hawhamburg.wcw569.proceduralpolygongeneration.exception;

/**
 * Thrown, after a generation has failed irreversibly
 */
public class FailedGenerationException extends RuntimeException {
    public FailedGenerationException(String message) {
        super(message);
    }
}
