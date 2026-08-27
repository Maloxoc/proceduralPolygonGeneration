package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.hierarchicalNaming;

import java.lang.annotation.*;

/**
 * Annotation used to assemble a Type-Hierarchy separated
 * from Java's class hierarchy, can use custom names
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface TypeHierarchy {
    String value();
}
