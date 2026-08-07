package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMeshTransformer;

import java.lang.reflect.Type;
import java.util.Set;

/**
 * Scans for concrete instances of {@link com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMeshTransformer}
 * and stores their Class-references
 */
public interface MeshTransformerScanner {
    /**
     * Returns a set of all concrete subclasses of the HalfEdgeMeshTransformer class with a given representation
     * @param representationType how the Mesh is represented in the transformer
     * @return a set of all known concrete subclasses of HalfEdgeMeshTransformer with a certain representation. If the representation is unknown, an empty set is returned
     */
    Set<Class<? extends HalfEdgeMeshTransformer<?>>> getConcreteMeshTransformersForType(Type representationType);

    /**
     * Returns a set of all concrete subclasses of the HalfEdgeMeshTransformer class with a given representation that can be cast to a target Type
     * @param representationType how the Mesh is represented in the transformer
     * @param targetType the type the Transformers should be cast to.
     * @param <R> the type of the representation.
     * @param <T> the type of the expected output.
     * @return a set of all known concrete subclasses of HalfEdgeMeshTransformer with a certain representation that can be cast to the target type. If the representation is unknown or no Entries can be cast to the target type, an empty set is returned
     */
    <T extends HalfEdgeMeshTransformer<R>, R> Set<Class<T>> getConcreteMeshTransformersForTypeAs(Type representationType, Class<T> targetType);
}
