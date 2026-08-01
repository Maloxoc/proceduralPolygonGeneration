package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.helper.NavigationHelper;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.helper.IdGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.Vector2D;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
/**
 * Base class used to transform meshes for use in the simpletiled WFC Model. Transforms a {@link HalfEdgeMeshDTO} into a
 * representation the simpletiled Model can work with.
 * @param <T> How the Mesh will be represented in a List
 */
@Getter
public abstract class HalfEdgeMeshTransformer <T> {
    protected final List<T> representation;
    protected final NavigationHelper meshHelper;
    protected final HalfEdgeMeshDTO mesh;
    protected final IdGenerator generator;

    protected Vector2D startingPoint;

    protected HalfEdgeMeshTransformer(HalfEdgeMeshDTO mesh) {
        this.representation = new ArrayList<>();

        this.meshHelper = new NavigationHelper(mesh);
        this.mesh = mesh;
        this.generator = new IdGenerator();

        this.startingPoint = new Vector2D(0, 0);
    }

    /**
     * Initializes the representation
     *
     * @param mesh the Mesh to initialize a representation for
     */
    protected abstract void encode(HalfEdgeMeshDTO mesh);

    /**
     * Transforms a representation into a usable MeshDTO
     *
     * @param representation the representation to turn into a mesh
     * @return the MeshDTO represented by representation
     */
    public abstract HalfEdgeMeshDTO decode(List<T> representation);
}