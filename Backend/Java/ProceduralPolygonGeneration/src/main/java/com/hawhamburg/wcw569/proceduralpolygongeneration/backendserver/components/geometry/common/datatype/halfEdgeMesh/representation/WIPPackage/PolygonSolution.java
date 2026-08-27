package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.WIPPackage;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;

public record PolygonSolution(
        double[] lengths,
        Vector2D[] vertices,
        double objective
) {}