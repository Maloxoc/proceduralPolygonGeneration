package com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Used to mark classes as reachable from the outside.
 * Used for IDE configuration only.
 */
@Target({ElementType.CONSTRUCTOR})
@Retention(RetentionPolicy.SOURCE)
public @interface PublicConstructor {
}
