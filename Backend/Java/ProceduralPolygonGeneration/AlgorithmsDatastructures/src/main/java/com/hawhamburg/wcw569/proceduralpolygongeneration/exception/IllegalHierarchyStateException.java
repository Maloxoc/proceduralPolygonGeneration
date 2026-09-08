package com.hawhamburg.wcw569.proceduralpolygongeneration.exception;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

/**
 * Represents an illegal State within a hierarchy defined by {@link TypeHierarchy} Annotations
 */
public class IllegalHierarchyStateException extends IllegalArgumentException {
    public IllegalHierarchyStateException(String message) {
        super(message);
    }
}
