package com.hawhamburg.wcw569.proceduralpolygongeneration.exception;

/**
 * Represents an exception caused by an attempted change of state that was interrupted.
 */
public class StateChangeAbortedException extends RuntimeException {
    public StateChangeAbortedException(String message, Exception cause) {
        super(message, cause);
    }
}
