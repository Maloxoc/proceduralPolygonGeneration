package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.column;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.formatting.FieldFormatter;

import java.lang.reflect.InvocationTargetException;

/**
 * A single resolved column.
 * Stores data about origin, format and position.
 * Built once per {@link com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.DataLogger} by {@link ColumnResolver}.
 */
public record Column(String name, int order, Accessor accessor, FieldFormatter formatter, boolean ignoreErrors) {

    /**
     * Reads a value (field or method result from a logged object)
     */
    @FunctionalInterface
    interface Accessor {
        Object get(Object target) throws ReflectiveOperationException;
    }

    /**
     * Extracts the String representation of the target value if inserted into this column.
     * {@code null} objects are translated to empty Strings
     * @param target the target to translate
     * @return the String representation of the target in this column
     */
    public String render(Object target){
        Object value;
        try {
            value = accessor().get(target);
        } catch (InvocationTargetException e){
            return this.failed(e.getCause() != null ? e.getCause() : e);
        } catch (ReflectiveOperationException e){
            return this.failed(e);
        }

        return value == null ? "" : this.formatter().format(value);
    }

    /**
     * handles error-cases
     * @param cause the cause of the error
     * @return an empty String
     */
    private String failed(Throwable cause){
        if (this.ignoreErrors) return "";
        throw new IllegalStateException("Could not read log column '%s'".formatted(this.name()), cause);
    }
}
