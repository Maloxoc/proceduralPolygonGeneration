package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.edgeChain;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.hierarchicalNaming.TypeHierarchy;

/**
 * Transforms the longest consecutive line in a HalfEdgeMesh into a chain of relative angles and their lengths and transforms it into an ID List.
 */
@TypeHierarchy("relative")
public class RelativeAngleRepresentation extends AbstractAngleRepresentation {
    public RelativeAngleRepresentation(HalfEdgeMesh mesh) {
        super(mesh);
    }

    @Override
    protected void updateReferenceVector(Vector2D newReferenceVector) {
        this.lastVector = newReferenceVector.normalize();
    }
}
