package com.hawhamburg.wcw569.proceduralpolygongeneration.temporary.halfEdgeMesh.representation.edgeChain;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;
import com.hawhamburg.wcw569.proceduralpolygongeneration.temporary.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.temporary.halfEdgeMesh.HalfEdgeMesh;

/**
 * Transforms the longest consecutive line in a HalfEdgeMesh into a chain of relative angles and their lengths and transforms it into an ID List.
 */
@TypeHierarchy("relative")
@PublicClass
public class RelativeAngleRepresentation extends AbstractAngleRepresentation {
    public RelativeAngleRepresentation(HalfEdgeMesh mesh) {
        super(mesh);
    }

    @Override
    protected void updateReferenceVector(Vector2D newReferenceVector) {
        this.lastVector = newReferenceVector.normalize();
    }
}
