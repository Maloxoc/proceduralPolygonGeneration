package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary.IdGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethod;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class used to transform meshes for use in the simpletiled WFC Model. Transforms a {@link HalfEdgeMesh} into a
 * representation the simpletiled Model can work with.
 * @param <T> How the Mesh will be represented in a List
 */
@TypeHierarchy("transformer")
@PublicClass
public abstract class HalfEdgeMeshTransformer <T> {
    private final List<T> representation;
    private final HalfEdgeMesh mesh;
    private final IdGenerator generator;

    private Vector2D startingPoint;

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
    @PublicMethod
    public abstract HalfEdgeMesh decode(List<T> representation);

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@ GETTER + SETTER @@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    public List<T> getRepresentation() {
        return this.representation;
    }

    public HalfEdgeMesh getMesh() {
        return this.mesh;
    }

    protected IdGenerator getGenerator() {
        return this.generator;
    }

    protected Vector2D getStartingPoint() {
        return this.startingPoint;
    }

    protected void setStartingPoint(Vector2D startingPoint) {
        this.startingPoint = startingPoint;
    }
}