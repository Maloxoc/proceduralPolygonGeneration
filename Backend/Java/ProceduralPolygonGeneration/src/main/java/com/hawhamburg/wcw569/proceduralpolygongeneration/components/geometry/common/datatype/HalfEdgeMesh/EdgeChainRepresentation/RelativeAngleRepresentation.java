package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.EdgeChainRepresentation;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.Vector2D;

/**
 * Transforms the longest consecutive line in a HalfEdgeMesh into a chain of relative angles and their lengths and transforms it into an ID List.
 */
public class RelativeAngleRepresentation extends AbstractAngleRepresentation {
    public RelativeAngleRepresentation(HalfEdgeMeshDTO mesh) {
        super(mesh);
    }

    @Override
    protected void updateReferenceVector(Vector2D newReferenceVector) {
        this.lastVector = newReferenceVector.normalize();
    }
}
