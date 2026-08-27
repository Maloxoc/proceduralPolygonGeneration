package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.exception;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.hierarchicalNaming.TypeHierarchy;

/**
 * Represents an illegal State within a hierarchy defined by {@link TypeHierarchy} Annotations
 */
public class IllegalHierarchyStateException extends IllegalArgumentException {
    public IllegalHierarchyStateException(String message) {
        super(message);
    }
}
