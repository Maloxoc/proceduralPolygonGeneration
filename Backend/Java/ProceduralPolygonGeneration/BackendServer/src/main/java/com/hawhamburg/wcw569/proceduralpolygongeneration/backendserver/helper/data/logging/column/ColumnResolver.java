package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.column;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.formatting.FieldFormatter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.annotations.LogField;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.annotations.LogMethod;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.NotNull;

import java.lang.reflect.*;
import java.util.*;

/**
 * Scans a class hierarchy for {@link LogField} / {@link LogMethod} and turns the result into a validated,
 * ordered list of {@link Column}s. Runs once per {@link com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.DataLogger}.
 * Broken setups fail on creation with {@link IllegalArgumentException}s.
 */
public final class ColumnResolver {

    private ColumnResolver() {
        //Utility class
    }

    public static List<Column> resolve(@NotNull Class<?> type) {

        // root -> leaf, superclass columns come first
        Deque<Class<?>> hierarchy = new ArrayDeque<>(1);
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            hierarchy.push(c);
        }

        Map<Class<? extends FieldFormatter>, FieldFormatter> formatters = new HashMap<>();
        Map<String, Column> columns = new LinkedHashMap<>();

        for (Class<?> c : hierarchy) {
            columns.putAll(gatherLoggableFields(c, formatters));
            columns.putAll(gatherLoggableMethods(c, formatters));
        }

        return gatherColumnsOrThrow(type, columns);
    }

    /**
     * Gathers all fields in a single class (not its parents) that are marked with {@link LogField} and
     * assigns them a {@link Column}.
     * @param type the class to scan
     * @param formatters the previously gathered {@link FieldFormatter}s
     * @return the collected columns in the class
     */
    private static Map<String, Column> gatherLoggableFields(Class<?> type, Map<Class<? extends FieldFormatter>, FieldFormatter> formatters) {
        Map<String, Column> result = new LinkedHashMap<>();
        for (Field field : type.getDeclaredFields()) {
            LogField logField = field.getAnnotation(LogField.class);
            if (logField == null) continue;

            makeAccessible(field);
            result.put("field:" + type.getName() + "#" + field.getName(), new Column(
                    nameOrDefault(logField.name(), field.getName()),
                    logField.order(),
                    field::get,
                    formatter(formatters, logField.format()),
                    false
                ));
        }
        return result;
    }

    /**
     * Gathers all methods in a single class (not its parents) that are marked with {@link LogMethod} and
     * assigns them a {@link Column}.
     * @param type the class to scan
     * @param formatters the previously gathered {@link FieldFormatter}s
     * @return the collected columns in the class
     */
    private static Map<String, Column> gatherLoggableMethods(Class<?> type, Map<Class<? extends FieldFormatter>, FieldFormatter> formatters) {
        Map<String, Column> result = new LinkedHashMap<>();

        for (Method method : type.getDeclaredMethods()) {
            LogMethod logMethod = method.getAnnotation(LogMethod.class);
            if (logMethod == null || method.isSynthetic() || method.isBridge()) continue;
            validate(method);

            makeAccessible(method);
            result.put("method:" + method.getName(), new Column(
                    nameOrDefault(logMethod.name(), method.getName()),
                    logMethod.order(),
                    method::invoke,
                    formatter(formatters, logMethod.format()),
                    logMethod.ignoreErrors()
            ));
        }

        return result;
    }

    /**
     * Gathers all columns in the correct order. If a duplicate entry has been detected
     * or no entries exist, throws an {@link IllegalArgumentException}
     * @param type the class to be scanned
     * @param columns the previously gathered columns
     * @return the ordered List of columns
     * @throws IllegalArgumentException if a duplicate entry has been detected or no columns were created
     */
    private static List<Column> gatherColumnsOrThrow(Class<?> type, Map<String, Column> columns) throws IllegalArgumentException {
        if (columns.isEmpty()) throw new IllegalArgumentException(type.getName() + " has no @LogField or @LogMethod members, nothing to log");

        List<Column> result = new ArrayList<>(columns.values());
        result.sort(Comparator.comparingInt(Column::order));

        Set<String> seen = new HashSet<>();
        for (Column column : result) {
            if (!seen.add(column.name())) {
                throw new IllegalArgumentException("Duplicate column name: '%s' in %s".formatted(column.name(), type.getName()));
            }
        }

        return result;
    }

    /**
     * Checks, if the method takes no arguments and returns something other than {@code void}
     * @param method the method to validate
     */
    private static void validate(Method method) {
        if (method.getParameterCount() != 0) throw new IllegalArgumentException("@LogMethod '%s' must not take parameters".formatted(method.getName()));
        if (method.getReturnType() == void.class) throw new IllegalArgumentException("@LogMethod '%s' must not return void".formatted(method.getName()));
    }

    /**
     * validates the name and uses a fallback if the name is invalid
     * @param name the name to try
     * @param fallback the fallback, if the name is not valid
     * @return the validated name or its fallback
     */
    private static String nameOrDefault(String name, String fallback) {
        return name.isEmpty() ? fallback : name;
    }

    private static FieldFormatter formatter(Map<Class<? extends FieldFormatter>, FieldFormatter> cache, Class<? extends FieldFormatter> type) {
        return cache.computeIfAbsent(type, t -> {
            try {
                Constructor<? extends FieldFormatter> constructor = t.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor.newInstance();
            } catch (ReflectiveOperationException e) {
                throw new IllegalArgumentException("Formatter %s needs an accessible no-arg constructor", e);
            }
        });
    }

    /**
     * makes the member accessible
     * @param member the field to make accessible
     */
    private static void makeAccessible(AccessibleObject member) {
        try {
            member.setAccessible(true);
        } catch (InaccessibleObjectException e){
            throw new IllegalArgumentException("%s is not accessible".formatted(member), e);
        }
    }
}
