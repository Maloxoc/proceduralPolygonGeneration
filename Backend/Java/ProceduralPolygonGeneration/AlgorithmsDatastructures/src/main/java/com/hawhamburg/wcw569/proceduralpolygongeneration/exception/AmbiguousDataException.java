package com.hawhamburg.wcw569.proceduralpolygongeneration.exception;

/**
 * Represents an exception caused by data that potentially causes ambiguous results
 */
public class AmbiguousDataException extends RuntimeException {
    public AmbiguousDataException(String message) {
        super(message);
    }
}
