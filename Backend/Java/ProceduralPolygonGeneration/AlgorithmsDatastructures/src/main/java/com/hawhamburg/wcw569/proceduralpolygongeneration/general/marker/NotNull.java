package com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom NotNull annotation to reduce dependencies on further libraries
 */
@Retention(RetentionPolicy.SOURCE)
@Target({ElementType.TYPE_USE, ElementType.PARAMETER})
public @interface NotNull {
}
