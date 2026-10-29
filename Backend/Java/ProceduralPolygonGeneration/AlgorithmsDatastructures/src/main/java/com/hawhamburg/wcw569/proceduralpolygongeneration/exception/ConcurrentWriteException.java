package com.hawhamburg.wcw569.proceduralpolygongeneration.exception;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.QSet;

import java.util.ConcurrentModificationException;

/**
 * Represents an illegal/ concurrent access while modifying {@link QSet}
 */
public class ConcurrentWriteException extends ConcurrentModificationException {
    public ConcurrentWriteException(String message) {
        super("concurrent write access detected: " + message);
    }
}
