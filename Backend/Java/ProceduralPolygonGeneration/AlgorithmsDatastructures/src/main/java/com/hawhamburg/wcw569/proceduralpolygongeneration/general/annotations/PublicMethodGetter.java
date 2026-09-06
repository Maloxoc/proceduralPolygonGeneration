package com.hawhamburg.wcw569.proceduralpolygongeneration.general.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Used to mark getters as reachable from the outside.
 * Used for IDE configuration only.
 * Separate from {@link PublicMethod} and {@link PublicMethodSetter}
 * for better separation (e.g. while searching).
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.SOURCE)
public @interface PublicMethodGetter {
}
