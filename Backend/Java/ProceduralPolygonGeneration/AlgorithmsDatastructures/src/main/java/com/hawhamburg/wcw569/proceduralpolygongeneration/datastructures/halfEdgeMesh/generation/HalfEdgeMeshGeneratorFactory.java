package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

/**
 * Factory for instances of {@link HalfEdgeMeshGenerator}
 * TODO: is this necessary?
 */
public class HalfEdgeMeshGeneratorFactory {

    /**
     * Creates a new instance of {@link HalfEdgeMeshGenerator}
     * @param template the class to create an instance of
     * @param mesh the mesh to use as parameter
     * @return the created instance
     * @param <T> the type of the template. Must be a subclass of {@link HalfEdgeMeshGenerator}
     */
    public static <T extends HalfEdgeMeshGenerator> HalfEdgeMeshGenerator create(Class<T> template, HalfEdgeMesh mesh) {
        try {
            Constructor<T> constructor = template.getConstructor(HalfEdgeMesh.class);
            T instance = constructor.newInstance(mesh);

            //instance.initialize();
            return instance;
        } catch (NoSuchMethodException | InvocationTargetException | InstantiationException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}
