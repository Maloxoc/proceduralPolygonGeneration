package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.annotations;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.formatting.DefaultFormatter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.formatting.FieldFormatter;

import java.lang.annotation.*;

/**
 * Marks a method whose return value can be logged via {@link com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.DataLogger#log(Object)}
 * The method is invoked in the {@code log()} call, it should be cheap and free of side effects.
 * It must take no parameters and must not return {@code void}.
 * If a subclass overrides an annotated method but does not annotate the override too, the override's implementation will be used regardless with the overwritten log specifications (e.g. name and formatter).
 * If a subclass override an annotated method and annotates the override as well, the overrides log-specifications will be used instead of the overwritten specifications. Only one column will be created.
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogMethod {

    /**
     * Column name. Defaults to the method name.
     */
    String name() default "";

    /**
     * Converts the return value to its textual form. Needs a no-arg constructor.
     */
    Class<? extends FieldFormatter> format() default DefaultFormatter.class;

    /**
     * Sort key for the column position. see {@link LogField#order()}
     */
    int order() default 0;

    /**
     * What to do if the method throws. {@code false} (default): the exception propagates out of
     * {@code log()} and nothing is written for that entry. {@code true}: an empty cell is written.
     */
    boolean ignoreErrors() default false;
}
