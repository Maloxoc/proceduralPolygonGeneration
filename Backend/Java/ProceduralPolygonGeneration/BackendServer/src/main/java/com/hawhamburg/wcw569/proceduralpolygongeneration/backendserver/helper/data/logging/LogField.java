package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.formatting.DefaultFormatter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.formatting.FieldFormatter;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Used to mark fields that should be logged. Only works properly inside the {@link Loggable} class
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface LogField {

    /**
     * The key under which the datum will be logged
     */
    String name() default "";

    Class<? extends FieldFormatter> format() default DefaultFormatter.class;
}
