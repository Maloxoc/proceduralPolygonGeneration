package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.WIPPackage;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;

public record PolygonSolution(
        double[] lengths,
        Vector2D[] vertices,
        double objective
) {}