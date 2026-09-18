package com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation used to assemble a Type-Hierarchy separated
 * from Java's class hierarchy, can use custom names
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface TypeHierarchy {
    String value();
}
