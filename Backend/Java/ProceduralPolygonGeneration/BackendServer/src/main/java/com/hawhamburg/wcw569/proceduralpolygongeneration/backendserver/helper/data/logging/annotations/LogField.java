package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.annotations;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.formatting.DefaultFormatter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.formatting.FieldFormatter;

import java.lang.annotation.*;

/**
 * Marks a field whose value can be logged via {@link com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.DataLogger#log(Object)}
 */
@Documented
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface LogField {

    /**
     * column name. Defaults to the field name
     */
    String name() default "";

    /**
     * Converts the return value to its textual form. Needs a no-arg constructor.
     */
    Class<? extends FieldFormatter> format() default DefaultFormatter.class;

    /**
     * Sort key for the column position. Columns with equal order keep declaration order
     * (superclass columns first, fields before methods within one class)
     */
    int order() default 0;
}
