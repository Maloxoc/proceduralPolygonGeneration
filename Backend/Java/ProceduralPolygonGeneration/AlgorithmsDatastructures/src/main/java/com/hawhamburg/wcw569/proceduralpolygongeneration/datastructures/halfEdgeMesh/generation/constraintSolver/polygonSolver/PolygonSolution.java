package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;

/**
 * A solution of an {@link PolygonLengthSolver} calculation
 * @param lengths the actual lengths of the edges (see {@link PolygonLengthSolver#solve(Vector2D[], double[], Vector2D[], double, Vector2D)}).
 *                Each position holds the length of the edge on the same position in the directions array
 * @param vertices the actual polygon. The first and last Vertex are the same (vertices[0] == vertices[vertices.length - 1])
 * @param objective how far the solution is off from the desired lengths.
 */
public record PolygonSolution(
        double[] lengths,
        Vector2D[] vertices,
        double objective
) {}