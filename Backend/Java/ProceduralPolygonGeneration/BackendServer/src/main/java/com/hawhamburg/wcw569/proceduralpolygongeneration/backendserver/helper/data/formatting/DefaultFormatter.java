package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.formatting;

/**
 * Default Formatting using toString
 */
public class DefaultFormatter implements FieldFormatter{
    @Override
    public String format(Object value) {
        return value.toString();
    }
}
