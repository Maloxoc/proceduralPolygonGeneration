package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.dictionary.IdGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.hierarchicalNaming.TypeHierarchy;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
/**
 * Base class used to transform meshes for use in the simpletiled WFC Model. Transforms a {@link HalfEdgeMesh} into a
 * representation the simpletiled Model can work with.
 * @param <T> How the Mesh will be represented in a List
 */
@Getter
@TypeHierarchy("transformer")
public abstract class HalfEdgeMeshTransformer <T> {
    protected final List<T> representation;
    protected final HalfEdgeMesh mesh;
    protected final IdGenerator generator;

    protected Vector2D startingPoint;

    protected HalfEdgeMeshTransformer(HalfEdgeMesh mesh) {
        this.representation = new ArrayList<>();
        this.mesh = mesh;
        this.generator = new IdGenerator();

        this.startingPoint = new Vector2D(0, 0);
    }

    /**
     * Initializes the representation
     *
     * @param mesh the Mesh to initialize a representation for
     */
    protected abstract void encode(HalfEdgeMesh mesh);

    /**
     * Transforms a representation into a usable MeshDTO
     *
     * @param representation the representation to turn into a mesh
     * @return the MeshDTO represented by representation
     */
    public abstract HalfEdgeMesh decode(List<T> representation);
}