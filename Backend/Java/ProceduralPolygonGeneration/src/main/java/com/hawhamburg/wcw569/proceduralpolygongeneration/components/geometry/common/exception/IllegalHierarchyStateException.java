package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.exception;

/**
 * Represents an illegal State within a hierarchy defined by {@link com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.helper.hierarchicalNaming.TypeHierarchy} Annotations
 */
public class IllegalHierarchyStateException extends IllegalArgumentException {
    public IllegalHierarchyStateException(String message) {
        super(message);
    }
}
