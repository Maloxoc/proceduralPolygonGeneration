package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.PolygonRepresentations;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeMeshDTOHelper;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class used to represent Polygons for use in the simpletiled WFC Model. Transforms a {@link HalfEdgeMeshDTO} into a
 * representation the simpletiled Model can work with.
 * <p>
 * Single Polygons can be considered a row in a 2D Array
 * TODO: Kante über Länge definieren und Winkel sind Nachbarn?
 */
@Getter
public abstract class PolygonRepresentation {
    protected final List<List<Long>> representation;
    protected HalfEdgeMeshDTOHelper helper;
    protected final HalfEdgeMeshDTO halfEdgeMeshDTO;
    protected long nextId;

    protected PolygonRepresentation(HalfEdgeMeshDTO mesh) {
        this.representation = new ArrayList<>();

        this.helper = new HalfEdgeMeshDTOHelper(mesh);
        this.halfEdgeMeshDTO = mesh;
        this.nextId = 0;
    }

    /**
     * Initializes the representation
     * @param mesh the Mesh to initialize a representation for
     */
    protected abstract void init(HalfEdgeMeshDTO mesh);

    /**
     * Transforms a representation into a usable MeshDTO
     * @param representation the representation to turn into a mesh
     * @return the MeshDTO represented by representation
     */
    public abstract HalfEdgeMeshDTO transformToMesh(List<List<Long>> representation);
}
