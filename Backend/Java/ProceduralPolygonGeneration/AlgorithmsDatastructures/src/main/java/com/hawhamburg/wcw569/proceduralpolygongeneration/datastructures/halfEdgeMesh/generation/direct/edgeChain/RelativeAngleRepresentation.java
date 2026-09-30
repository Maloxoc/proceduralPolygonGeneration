package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.direct.edgeChain;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicConstructor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

/**
 * Transforms the longest consecutive line in a HalfEdgeMesh into a chain of relative angles and their lengths and transforms it into an ID List.
 */
@TypeHierarchy("relative")
@PublicClass
public class RelativeAngleRepresentation extends AbstractAngleRepresentation {
    @PublicConstructor
    public RelativeAngleRepresentation(HalfEdgeMesh mesh) {
        super(mesh);
    }

    @Override
    protected void updateReferenceVector(Vector2D newReferenceVector) {
        this.lastVector = newReferenceVector.normalize();
    }
}
