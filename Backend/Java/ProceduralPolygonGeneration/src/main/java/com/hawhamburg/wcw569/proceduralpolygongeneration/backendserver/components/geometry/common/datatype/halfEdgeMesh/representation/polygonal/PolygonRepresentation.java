package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.polygonal;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMeshTransformer;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.hierarchicalNaming.TypeHierarchy;

import java.util.List;

/**
 * Base class used to represent Polygons for use in the simpletiled WFC Model. Transforms a {@link HalfEdgeMesh} into a
 * representation the simpletiled Model can work with.
 * <p>
 * Single Polygons can be considered a row in a 2D Array
 */
@TypeHierarchy("polygon")
public abstract class PolygonRepresentation extends HalfEdgeMeshTransformer<List<Long>> {
    protected PolygonRepresentation(HalfEdgeMesh mesh) {
        super(mesh);
    }

    @Override
    protected abstract void encode(HalfEdgeMesh mesh);

    @Override
    public abstract HalfEdgeMesh decode(List<List<Long>> representation);
}
