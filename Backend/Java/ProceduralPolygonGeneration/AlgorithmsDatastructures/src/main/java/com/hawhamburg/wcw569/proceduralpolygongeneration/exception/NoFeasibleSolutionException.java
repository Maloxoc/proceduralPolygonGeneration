package com.hawhamburg.wcw569.proceduralpolygongeneration.exception;

/**
 * Represents an exception caused by an unfeasible problem
 */
public class NoFeasibleSolutionException extends RuntimeException {
    public NoFeasibleSolutionException(String message) {
        super(message);
    }
}
