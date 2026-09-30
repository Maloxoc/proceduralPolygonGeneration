package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.direct.edgeChain;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicConstructor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;


/**
 * Transforms the longest consecutive line in a HalfEdgeMesh into a chain of absolute angles and their lengths and transforms it into an ID List.
 */
@TypeHierarchy("absolute")
@PublicClass
public class AbsoluteAngleRepresentation extends AbstractAngleRepresentation {
    @PublicConstructor
    public AbsoluteAngleRepresentation(HalfEdgeMesh mesh) {
        super(mesh, (last, _) -> last);
    }
}
