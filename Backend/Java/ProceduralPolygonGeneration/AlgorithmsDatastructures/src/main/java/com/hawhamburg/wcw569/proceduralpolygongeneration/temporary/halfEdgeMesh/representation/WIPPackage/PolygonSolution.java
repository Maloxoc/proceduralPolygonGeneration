package com.hawhamburg.wcw569.proceduralpolygongeneration.temporary.halfEdgeMesh.representation.WIPPackage;

import com.hawhamburg.wcw569.proceduralpolygongeneration.temporary.Vector2D;

public record PolygonSolution(
        double[] lengths,
        Vector2D[] vertices,
        double objective
) {}