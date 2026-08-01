package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.EdgeChainRepresentation;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.Vector2D;


/**
 * Transforms the longest consecutive line in a HalfEdgeMesh into a chain of absolute angles and their lengths and transforms it into an ID List.
 */
public class AbsoluteAngleRepresentation extends AbstractAngleRepresentation {
    public AbsoluteAngleRepresentation(HalfEdgeMeshDTO mesh) {
        super(mesh);
    }

    @Override
    protected void updateReferenceVector(Vector2D newReferenceVector) {
        // do nothing, lastVector should stay (1, 0)
    }
}
