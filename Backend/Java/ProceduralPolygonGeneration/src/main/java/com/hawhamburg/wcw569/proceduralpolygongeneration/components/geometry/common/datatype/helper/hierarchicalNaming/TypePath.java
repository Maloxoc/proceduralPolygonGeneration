package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.helper.hierarchicalNaming;

import org.jspecify.annotations.NonNull;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Helper used by {@link TypeHierarchy} Annotations
 */
public class TypePath {
    private static final Map<Class<?>, TypePath> INTERRUPTIBLE_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, TypePath> CACHE = new ConcurrentHashMap<>();

    private final TypePath parent;
    private final String name;

    private TypePath(TypePath parent, String name) {
        this.parent = parent;
        this.name = name;
    }

    /**
     * Creates a new TypePath instance from a class. Does not allow interruptions in the hierarchy
     * @param type the type to gather the hierarchy from
     * @return a TypePath of the class
     * @throws IllegalArgumentException if the hierarchy is empty or interrupted (only if interruptions are not allowed)
     */
    public static TypePath of(Class<?> type) {
        return TypePath.of(type, false);
    }

    /**
     * Creates a new TypePath instance from a class.
     * @param type the type to gather the hierarchy from
     * @param allowInterruptedHierarchy whether an interruption of the hierarchy is allowed or not
     * @return a TypePath of the class
     * @throws IllegalArgumentException if the hierarchy is empty or interrupted (only if interruptions are not allowed)
     */
    public static TypePath of(Class<?> type, boolean allowInterruptedHierarchy) {
        if (allowInterruptedHierarchy) return _of(type, true, INTERRUPTIBLE_CACHE);
        else return _of(type, false, CACHE);
    }

    private static TypePath _of(Class<?> type, boolean allowInterruptedHierarchy, Map<Class<?>, TypePath> cache) {
        if (cache.containsKey(type)) return cache.get(type);

        Deque<Class<?>> stack = new ArrayDeque<>();

        Class<?> current = type;
        boolean interrupted = false;

        //Stop when current is Object or when the hierarchy is interrupted and an interruption is allowed
        while (!current.equals(Object.class) && !(interrupted && allowInterruptedHierarchy)) {
            if (!current.isAnnotationPresent(TypeHierarchy.class)){
                interrupted = true;
            }
            else {
                if (interrupted) throw new IllegalArgumentException("Interruptions are not allowed");
                stack.push(current);
            }

            current = current.getSuperclass();
        }

        TypePath created = null;
        if (stack.isEmpty()) return null;

        while(!stack.isEmpty()) {
            current = stack.pop();
            TypeHierarchy annotation = current.getAnnotation(TypeHierarchy.class);
            created = new TypePath(created, annotation.value());
            cache.put(current, created);
        }

        return created;
    }

    @Override
    public @NonNull String toString() {
        if (parent == null) return name;
        return parent + "." + name;
    }
}
