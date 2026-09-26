package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.conversion.ScaleUtils;
import org.ojalgo.optimisation.Expression;
import org.ojalgo.optimisation.ExpressionsBasedModel;
import org.ojalgo.optimisation.Optimisation;
import org.ojalgo.optimisation.Variable;

/**
 * Exposes functionality for solving a polygon given a collection of edge-directions and optionally different constraints.
 * @implNote uses a quadratic constraint solver internally
 */
public final class PolygonLengthSolver {
    private PolygonLengthSolver() {
        // Has no internal state, utility class
    }

    /**
     * calculates the lengths each edge in a closed edge-loop would need
     * given an ordered list of edge-directions to form a valid polygon.
     * Does not check for self-intersections, if the polygon must be simple,
     * the directions themselves must guarantee this property.
     * @param directions the list of edge-directions
     * @param desiredLengths a list of lengths each edge should have (not a guaranteed property)
     * @param lowerBound the minimum length of an edge
     * @return a solution to the given problem
     * @throws IllegalStateException if no solution can be found
     * @throws IllegalArgumentException if the inputs are invalid
     */
    public static PolygonSolution solve(Vector2D[] directions, double[] desiredLengths, double lowerBound) {
        return solve(directions, desiredLengths, null, lowerBound);
    }

    /**
     * @see #solve(Vector2D[], double[], double)
     * @param outerPolygon a polygon that the solution must be contained in
     */
    public static PolygonSolution solve(Vector2D[] directions, double[] desiredLengths, Vector2D[] outerPolygon, double lowerBound) {
        return solve(directions, desiredLengths, outerPolygon, lowerBound, null);
    }

    /**
     *
     * @see #solve(Vector2D[], double[], Vector2D[], double, Vector2D)
     * @param desiredEnd an alternative endpoint different from the start-point (relative coordinates, not absolute)
     */
    public static PolygonSolution solve(Vector2D[] directions, double[] desiredLengths, Vector2D[] outerPolygon, double lowerBound, Vector2D desiredEnd){
        int dirAmount = directions.length;
        directions = ScaleUtils.normalize(directions);

        validateSolverInputs(dirAmount, desiredLengths);

        double maxDesiredLength = ScaleUtils.max(desiredLengths);
        double scaleFactor = 1.0 / Math.max(maxDesiredLength, 1.0);

        desiredLengths = ScaleUtils.scale(desiredLengths, scaleFactor);
        Vector2D[] scaledOuterPolygon = ScaleUtils.scale(outerPolygon, scaleFactor);

        ExpressionsBasedModel model = new ExpressionsBasedModel();

        if (desiredEnd == null) {
            desiredEnd = Vector2D.ZERO;
        }

        desiredEnd = desiredEnd.mul(scaleFactor);

        Variable[] lengths = addLengthVariables(model, dirAmount, lowerBound);
        Variable[] start = addStartPointVariables(model);

        addClosureConstraints(directions, model, dirAmount, lengths, desiredEnd);
        addLengthError(desiredLengths, model, dirAmount, lengths);
        handleOuterPolygon(directions, scaledOuterPolygon, model, lengths, start);

        return getPolygonSolution(directions, model, dirAmount, scaleFactor);
    }

    /**
     * Extracts the calculated solution from the constructed quadratic solver
     * @param directions the list of directions the polygon consists of
     * @param model the quadratic constraint solver
     * @param dirAmount amount of directions
     * @param scaleFactor the initial scale-factor (used to decrease problem-size)
     * @return the solution to the given problem
     * @throws IllegalStateException if no solution can be found
     */
    private static PolygonSolution getPolygonSolution(Vector2D[] directions, ExpressionsBasedModel model, int dirAmount, double scaleFactor) {
        scaleFactor = 1.0 / scaleFactor;
        Optimisation.Result result = model.minimise();

        if (!result.getState().isFeasible()) {
            throw new IllegalStateException(
                    "No feasible polygon exists for the supplied directions");
        }

        double[] lengths = new double[dirAmount];

        for (int i = 0; i < dirAmount; i++) {
            lengths[i] = result.doubleValue(i);
        }

        lengths = ScaleUtils.scale(lengths, scaleFactor);

        double startX = result.doubleValue(dirAmount) * scaleFactor;
        double startY = result.doubleValue(dirAmount + 1) * scaleFactor;
        Vector2D startPoint = new Vector2D(startX, startY);
        Vector2D[] vertices = buildVertices(directions, startPoint, lengths);

        return new PolygonSolution(
                lengths,
                vertices,
                result.getValue()
        );
    }

    /**
     * Builds the polygon from the directions, a starting point and the lengths of the edges
     * @param directions the edge-directions
     * @param start the starting point
     * @param lengths the lengths of each edge
     * @return a vector containing each point of the polygon in order
     */
    private static Vector2D[] buildVertices(Vector2D[] directions, Vector2D start, double[] lengths) {
        Vector2D[] vertices = new Vector2D[directions.length + 1];

        double x = start.x();
        double y = start.y();

        for (int i = 0; i < lengths.length; i++) {
            vertices[i] = new Vector2D(x, y);

            x += directions[i].x() * lengths[i];
            y += directions[i].y() * lengths[i];
        }

        vertices[directions.length] = new Vector2D(x, y);
        return vertices;
    }

    /**
     * Validates the solver inputs
     * @param dirAmount the amount of directions
     * @param desiredLengths the desired lengths
     * @throws IllegalArgumentException if the inputs are invalid
     */
    private static void validateSolverInputs(int dirAmount, double[] desiredLengths) {
        if (dirAmount < 3) {
            throw new IllegalArgumentException("A polygon needs at least 3 edges");
        }

        if (desiredLengths.length != dirAmount) {
            throw   new IllegalArgumentException("directions and desiredLengths must have the same length");
        }

        for (double d : desiredLengths){
            if (!(d > 0.0) || Double.isInfinite(d)){
                throw new IllegalArgumentException("Desired lengths must be finite and > 0");
            }
        }
    }

    /**
     * Adds the lowerBound length constraint to the model, enforcing
     * {@code length[i] >= lowerBound}
     *
     * @param model the model to use
     * @param dirAmount the amount of directions
     * @param lowerBound the lowest possible length
     * @return the added variables
     */
    private static Variable[] addLengthVariables(ExpressionsBasedModel model, int dirAmount, double lowerBound) {
        Variable[] lengths = new Variable[dirAmount];
        for (int i = 0; i < dirAmount; i++) {
            lengths[i] = model.newVariable("l" + i).lower(lowerBound);
        }

        return lengths;
    }

    /**
     * Adds the starting point to the model
     * @param model the model to use
     * @return the 2 (x and y) variables encoding the starting point
     */
    private static Variable[] addStartPointVariables(ExpressionsBasedModel model) {
        Variable startX = model.newVariable("startX");
        Variable startY = model.newVariable("startY");
        return new Variable[]{startX, startY};
    }

    /**
     * Adds the closure constraint to the model, enforcing
     * {@code sum(length[i] * direction[i].x) == desiredEnd.x} and
     * {@code sum(length[i] * direction[i].y) == desiredEnd.y}.
     * For start-point == end-point (default case) desiredEnd = (0, 0)
     * @param directions the directions of the polygon
     * @param model the model to use
     * @param dirAmount the amount of directions
     * @param length the length Variables
     * @param desiredEnd the desired end (usually (0, 0))
     */
    private static void addClosureConstraints(Vector2D[] directions, ExpressionsBasedModel model, int dirAmount, Variable[] length, Vector2D desiredEnd) {
        double desiredX, desiredY;
        desiredX = desiredEnd.x();
        desiredY = desiredEnd.y();

        Expression closureX = model.addExpression("closureX").level(desiredX);
        Expression closureY = model.addExpression("closureY").level(desiredY);

        for (int i = 0; i < dirAmount; i++) {
            closureX.set(length[i], directions[i].x());
            closureY.set(length[i], directions[i].y());
        }
    }

    /**
     * Adds the length constraints/ errors to the model so that
     * the model can optimize (minimize) for
     * {@code sum((length[i] - desired[i])²)} = {@code sum(length[i]² - 2 * desired[i] * length[i] + desired[i]²)}.
     * Since {@code sum(desired[i]²)} is constant and does not affect the optimum, it is omitted.
     * @param desiredLengths the desired lengths
     * @param model the model to use
     * @param dirAmount the amount of directions
     * @param lengths the length variables
     */
    private static void addLengthError(double[] desiredLengths, ExpressionsBasedModel model, int dirAmount, Variable[] lengths) {
        Expression objective = model.addExpression("lengthError").weight(1.0);

        for (int i = 0; i < dirAmount; i++) {
            double desired = desiredLengths[i];
            double weight = 1.0 / (desired * desired);

            objective.set(lengths[i], lengths[i], weight);      // length[i]²
            objective.set(lengths[i], -2.0 * desired * weight); // - 2 * desired[i] * length[i]
        }
    }

    /**
     * Handles the correct polygon constraints or no constraints at all, if no outer polygon is given
     * @param directions the directions of the polygon
     * @param outerPolygon the polygon that should completely include the solution
     * @param model the model to use
     * @param lengths the length variables
     * @param start the starting point variables
     */
    private static void handleOuterPolygon(Vector2D[] directions, Vector2D[] outerPolygon, ExpressionsBasedModel model, Variable[] lengths, Variable[] start) {
        if (outerPolygon == null || outerPolygon.length < 3){
            start[0].level(0);
            start[1].level(0);
            return;
        }

        if (isConvex(outerPolygon)) {
            addConvexContainmentConstraints(
                    model,
                    lengths,
                    start,
                    directions,
                    outerPolygon
            );
        } else {
            addConcaveContainmentConstraints(
                    model,
                    lengths,
                    start,
                    directions,
                    outerPolygon
            );
        }
    }

    /**
     * Adds a constraint to the model forcing the solution to be
     * completely contained within a specified convex polygon
     * @param model the model to use
     * @param lengths the length variables
     * @param start the starting point variables
     * @param directions the directions of the polygon
     * @param outerPolygon the containing polygon
     */
    private static void addConvexContainmentConstraints(ExpressionsBasedModel model, Variable[] lengths, Variable[] start, Vector2D[] directions, Vector2D[] outerPolygon) {
        int dirAmount = directions.length;
        int m = outerPolygon.length;

        boolean ccw = signedArea(outerPolygon) > 0.0;   // is ccw, if the signed Area is positive
        for (int edge = 0; edge < m; edge++) {
            Vector2D a = outerPolygon[edge];
            Vector2D b = outerPolygon[(edge + 1) % m];

            double dx = b.x() - a.x();
            double dy = b.y() - a.y();

            for (int vertex = 0; vertex <= dirAmount; vertex++){
                Expression constraint = model.addExpression("inside_" + edge + "_" + vertex);

                // Add constraint to starting point
                constraint.set(start[0], -dy);
                constraint.set(start[1], dx);

                for (int i = 0; i < vertex; i++) {
                    double coefficient = dx * directions[i].y() - dy * directions[i].x();

                    constraint.set(lengths[i], coefficient);
                }

                double rightHandSide = dx * a.y() - dy * a.x();

                if (ccw){
                    constraint.lower(rightHandSide);
                } else {
                    constraint.upper(rightHandSide);
                }
            }
        }
    }

    /**
     * NOT IMPLEMENTED YET.
     * Adds a constraint to the model forcing the solution to be
     * completely contained within a specified concave polygon
     * @param model the model to use
     * @param lengths the length variables
     * @param start the starting point variables
     * @param directions the directions of the polygon
     * @param outerPolygon the containing polygon
     * @throws IllegalStateException everytime
     */
    @SuppressWarnings("unused")
    private static void addConcaveContainmentConstraints(ExpressionsBasedModel model, Variable[] lengths, Variable[] start, Vector2D[] directions, Vector2D[] outerPolygon) {
        throw new IllegalStateException("Is not implemented yet");
    }

    /**
     * Checks, if a polygon is convex
     * @param outerPolygon the polygon as an ordered array of vertices
     * @return true if the polygon is convex, false otherwise
     */
    private static boolean isConvex(Vector2D[] outerPolygon) {
        int n = outerPolygon.length;

        if (n < 3) return false;

        double sign = 0.0;
        double epsilon = 1e-12;

        for (int i = 0; i < n; i++) {
            Vector2D a = outerPolygon[i];
            Vector2D b = outerPolygon[(i + 1) % n];
            Vector2D c = outerPolygon[(i + 2) % n];

            double abx = b.x() - a.x();
            double aby = b.y() - a.y();

            double bcx = c.x() - b.x();
            double bcy = c.y() - b.y();

            double cross = abx * bcy - aby * bcx;

            if (Math.abs(cross) <= epsilon) {
                continue;
            }

            if (sign == 0.0) {
                sign = Math.signum(cross);
            } else if (Math.signum(cross) != sign){
                return false;
            }
        }

        return sign != 0.0;
    }

    /**
     * Calculates the signed area of a polygon
     * @param outerPolygon the polygon as an ordered array of vertices
     * @return the signed area of the specified polygon
     */
    private static double signedArea(Vector2D[] outerPolygon) {
        double area = 0.0;

        for (int i = 0; i < outerPolygon.length; i++) {
            Vector2D a = outerPolygon[i];
            Vector2D b = outerPolygon[(i + 1) % outerPolygon.length];

            area += a.x() * b.y() - b.x() * a.y();
        }

        return area * 0.5;
    }
}
