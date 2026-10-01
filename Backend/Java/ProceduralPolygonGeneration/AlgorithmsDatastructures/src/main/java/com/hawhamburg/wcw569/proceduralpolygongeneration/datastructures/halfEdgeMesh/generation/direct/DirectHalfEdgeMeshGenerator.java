package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.direct;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.nio.file.Path;
import java.util.List;

/**
 * Base class used to transform meshes for use in the simpletiled WFC Model. Transforms a {@link HalfEdgeMesh} into a
 * representation the simpletiled Model can work with.
 */
@TypeHierarchy("direct")
@PublicClass
public abstract class DirectHalfEdgeMeshGenerator extends HalfEdgeMeshGenerator {
    protected DirectHalfEdgeMeshGenerator(HalfEdgeMesh mesh) {
        super(mesh);
    }

    /**
     * Initializes the representation
     *
     * @param mesh the Mesh to initialize a representation for
     * @param generation the generation-specific data
     * @return the direct representation of the given mesh
     */
    protected abstract List<Long> encode(HalfEdgeMesh mesh, Generation generation);

    /**
     * Transforms a representation into a usable MeshDTO
     *
     * @param representation the representation to turn into a mesh
     * @param generation the generation-specific data
     * @return the MeshDTO represented by representation
     */
    protected abstract HalfEdgeMesh decode(List<Long> representation, Generation generation);

    @Override
    protected Generation createGeneration(Sample sample, Path path){
        return new DirectGeneration(sample, path);
    }

    protected class DirectGeneration extends Generation {
        private final List<Long> directRepresentation;

        protected DirectGeneration(Sample sample, Path path) {
            super(sample, path);
            this.directRepresentation = encode(getMesh(), this);
        }

        public List<Long> getDirectRepresentation() {
            return directRepresentation;
        }
    }
}