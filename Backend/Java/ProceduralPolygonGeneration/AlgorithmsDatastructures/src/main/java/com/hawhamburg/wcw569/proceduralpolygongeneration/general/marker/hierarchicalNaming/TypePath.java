package com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming;

import com.hawhamburg.wcw569.proceduralpolygongeneration.exception.IllegalHierarchyStateException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.NotNull;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethodGetter;

import java.util.*;

/**
 * Immutable representation of a type hierarchy.
 * <br>
 * Strict and Lenient hierarchies are cached independently.
 * Consequently, the TypePath returned by
 *      TypePath.of(type)
 * is not the same instance as
 *      TypePath.of(type, true)
 * even if they represent the same hierarchy.
 * You should use reference equality (==) rather than equals()
 * Helper used for {@link TypeHierarchy} Annotations
 */
@PublicClass
public final class TypePath {
    private static final ClassValue<TypePath> STRICT_CACHE =
            new ClassValue<>() {
                @Override
                protected TypePath computeValue(@NotNull Class<?> type) {
                    return createStrict(type, false);
                }
            };

    private static final ClassValue<TypePath> LENIENT_CACHE =
            new ClassValue<>() {
                @Override
                protected TypePath computeValue(@NotNull Class<?> type) {
                    return createLenient(type);
                }
            };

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
     * @throws IllegalHierarchyStateException if the hierarchy is empty or interrupted (only if interruptions are not allowed)
     */
    public static TypePath of(Class<?> type) {
        return TypePath.of(type, false);
    }

    /**
     * Creates a new TypePath instance from a class.
     * @param type the type to gather the hierarchy from
     * @param allowInterruptedHierarchy whether an interruption of the hierarchy is allowed or not
     * @return a TypePath of the class
     * @throws IllegalHierarchyStateException if the hierarchy is empty or interrupted (only if interruptions are not allowed)
     */
    public static TypePath of(Class<?> type, boolean allowInterruptedHierarchy) {
        if (!type.isAnnotationPresent(TypeHierarchy.class)) throw new IllegalHierarchyStateException("Type " + type.getName() + " is not annotated with @" + TypeHierarchy.class.getSimpleName());

        ClassValue<TypePath> cache =
                allowInterruptedHierarchy
                        ? TypePath.LENIENT_CACHE
                        : TypePath.STRICT_CACHE;

        return cache.get(type);
    }

    /**
     * Creates a new TypePath instance for a class strictly (once a
     * hierarchy-chain is interrupted, it may never be continued again).
     * <br>
     * Also creates TypePath instances further higher up in the hierarchy chain (if not present)
     * @param type the class to collect the chain for
     * @param chainInterrupted whether the chain has been interrupted once
     * @return null, if the base class (Object) was reached, otherwise returns a new TypePath instance for the supplied type
     * @throws IllegalHierarchyStateException if an interrupted hierarchy chain is continued
     */
    private static TypePath createStrict(Class<?> type, boolean chainInterrupted) {
        if (type == Object.class)
            return null;

        TypeHierarchy annotation = type.getAnnotation(TypeHierarchy.class);

        if (annotation == null){
            return createStrict(type.getSuperclass(), true);
        } else if (chainInterrupted) {
            throw new IllegalHierarchyStateException("Hierarchy interrupted and resumed at " + type.getName());
        }

        TypePath parent = type.getSuperclass() == Object.class ? null : TypePath.STRICT_CACHE.get(type.getSuperclass());
        return new TypePath(
                parent,
                annotation.value());
    }

    /**
     * Creates a new TypePath instance for a class leniently (once a
     * hierarchy-chain is interrupted, it immediately returns).
     * <br>
     * Also creates TypePath instances further higher up in the hierarchy chain (if not present)
     * @param type the class to collect the chain for
     * @return null, if the base class (Object) was reached, otherwise returns a new TypePath instance for the supplied type
     */
    private static TypePath createLenient(Class<?> type) {
        if (type == Object.class){
            return null;
        }

        TypeHierarchy annotation = type.getAnnotation(TypeHierarchy.class);
        if (annotation == null) return null;

        TypePath parent = type.getSuperclass() == Object.class ? null : TypePath.LENIENT_CACHE.get(type.getSuperclass());
        return new TypePath(parent, annotation.value());
    }

    @Override
    public String toString() {
        if (this.parent == null) return this.name;
        return this.parent + "." + this.name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TypePath typePath)) return false;

        return this.getName()
                .equals(typePath
                        .getName()
                )
                && Objects.equals(this.getParent(), typePath.getParent());
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.getName(), this.getParent());
    }

    /*
        GETTER
     */

    @PublicMethodGetter
    public TypePath getParent() {
        return parent;
    }

    @PublicMethodGetter
    public String getName() {
        return name;
    }
}
