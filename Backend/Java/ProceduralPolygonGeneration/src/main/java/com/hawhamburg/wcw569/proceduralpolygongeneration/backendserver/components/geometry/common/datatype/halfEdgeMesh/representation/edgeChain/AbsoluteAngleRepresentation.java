package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.edgeChain;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.hierarchicalNaming.TypeHierarchy;


/**
 * Transforms the longest consecutive line in a HalfEdgeMesh into a chain of absolute angles and their lengths and transforms it into an ID List.
 */
@TypeHierarchy("absolute")
public class AbsoluteAngleRepresentation extends AbstractAngleRepresentation {
    public AbsoluteAngleRepresentation(HalfEdgeMesh mesh) {
        super(mesh);
    }

    @Override
    protected void updateReferenceVector(Vector2D newReferenceVector) {
        // do nothing, lastVector should stay unchanged
    }
}
