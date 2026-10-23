package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.formatting.DefaultFormatter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.formatting.FieldFormatter;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * collection of arbitrary data. To mark data to be logged, use the {@link LogField} annotation on any field you want to be logged
 */
@Slf4j
public abstract class Loggable {

    /**
     * Gathers all names from fields marked with {@link LogField}
     * @return a sequential list of attribute-names to log
     */
    List<String> getDataHeaders(){
        Class<?> clazz = this.getClass();
        List<String> headers = new ArrayList<>();
        while (Loggable.class.isAssignableFrom(clazz)){
            headers.addAll(0, this.getDataHeaders(clazz));
            clazz = clazz.getSuperclass();
        }

        return headers;
    }

    /**
     * gathers all attributes and their String representation stored in this instance marked with {@link LogField}
     * @return a map mapping the name to the string representation of the attribute
     */
    Map<String, String> getData() {
        Class<?> clazz = this.getClass();
        Map<String, String> data = new HashMap<>();
        while (Loggable.class.isAssignableFrom(clazz)){
            data.putAll(getData(clazz));
            clazz = clazz.getSuperclass();
        }

        return data;
    }

    /**
     * Gathers all names from fields marked with {@link LogField} in a given class
     * @param clazz the class to gather the names from
     * @return a sequential list of attribute names within the given class
     */
    private List<String> getDataHeaders(Class<?> clazz){
        List<String> headers = new ArrayList<>();
        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(LogField.class)) {
                LogField annotation = field.getAnnotation(LogField.class);

                String headerName = annotation.value();
                if (headerName.isEmpty()) headerName = field.getName();

                headers.add(headerName);
            }
        }

        return headers;
    }

    /**
     * Gathers all attributes marked with {@link LogField} in a given class
     * @param clazz the class to gather the attributes from
     * @return a map mapping the name to the string representation of the attribute
     */
    private Map<String, String> getData(Class<?> clazz) {
        Map<String, String> data = new HashMap<>();

        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(LogField.class)) {
                field.setAccessible(true);
                LogField annotation = field.getAnnotation(LogField.class);

                String headerName = annotation.value();
                if (headerName.isEmpty()) headerName = field.getName();

                FieldFormatter formatter;
                try {
                    formatter = annotation.format().getDeclaredConstructor().newInstance();
                } catch (InstantiationException | NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
                    log.error("Error while instantiating formatter", e);
                    formatter = new DefaultFormatter();
                }

                Object wrapper = new Object();
                String representation = "";
                try {
                    representation = formatter.format(field.get(wrapper));
                } catch (IllegalAccessException e) {
                    log.error("Error while accessing field", e);
                }

                data.put(headerName, representation);
            }
        }

        return data;
    }

}
