package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;

import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Scans for concrete instances of {@link HalfEdgeMeshGenerator}
 * and stores their Class-references
 */
public interface MeshGeneratorScanner {
    /**
     * Returns a set of all concrete subclasses of the HalfEdgeMeshGenerator class
     * @return a set of all known concrete subclasses of HalfEdgeMeshGenerator with a certain representation. If the representation is unknown, an empty set is returned
     */
    Set<Class<? extends HalfEdgeMeshGenerator>> getConcreteMeshGenerators();

    /**
     * Returns the class object of a concrete {@link HalfEdgeMeshGenerator} given its descriptor.
     * @param generatorDescriptor the descriptor of the concrete generator
     * @return the generator belonging to the descriptor
     * @throws NoSuchElementException if the provided descriptor is not associated with a descriptor
     */
    Class<? extends HalfEdgeMeshGenerator> getMeshGenerator(String generatorDescriptor) throws NoSuchElementException;
}
