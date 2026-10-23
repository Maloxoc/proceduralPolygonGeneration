package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.formatting;

/**
 * Defines how to format a field
 */
public interface FieldFormatter {

    /**
     * Formats an Object to its String representation
     * @param value the instance to format
     * @return the String representation of the given value
     */
    String format(Object value);
}
