package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.PolygonRepresentations;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeMeshTransformer;

import java.util.List;

/**
 * Base class used to represent Polygons for use in the simpletiled WFC Model. Transforms a {@link HalfEdgeMeshDTO} into a
 * representation the simpletiled Model can work with.
 * <p>
 * Single Polygons can be considered a row in a 2D Array
 */
public abstract class PolygonRepresentation extends HalfEdgeMeshTransformer<List<Long>> {
    protected PolygonRepresentation(HalfEdgeMeshDTO mesh) {
        super(mesh);
    }

    @Override
    protected abstract void encode(HalfEdgeMeshDTO mesh);

    @Override
    public abstract HalfEdgeMeshDTO decode(List<List<Long>> representation);
}
