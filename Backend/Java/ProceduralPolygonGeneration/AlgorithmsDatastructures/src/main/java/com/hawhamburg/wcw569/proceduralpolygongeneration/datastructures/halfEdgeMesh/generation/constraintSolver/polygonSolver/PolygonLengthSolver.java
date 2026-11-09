package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver;

import com.hawhamburg.wcw569.proceduralpolygongeneration.exception.NoFeasibleSolutionException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.conversion.ScaleUtils;
import org.ojalgo.optimisation.Expression;
import org.ojalgo.optimisation.ExpressionsBasedModel;
import org.ojalgo.optimisation.Optimisation;
import org.ojalgo.optimisation.Variable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils.geometry.GeometryHelper.isCCW;
import static com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils.geometry.GeometryHelper.isConvex;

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
     * @throws NoFeasibleSolutionException if no solution can be found
     * @throws IllegalArgumentException if the inputs are invalid
     */
    public static PolygonSolution solve(Vector2D[] directions, double[] desiredLengths, double lowerBound) {
        return solve(directions, desiredLengths, null, lowerBound, null, null);
    }

    /**
     * @see #solve(Vector2D[], double[], double) 
     * @param desiredStart a fixed starting point. If null, is not considered.
     * @param desiredEnd an alternative endpoint different from the start-point (relative coordinates, not absolute)
     */
    public static PolygonSolution solve(Vector2D[] directions, double[] desiredLengths, Vector2D[] outerPolygon, double lowerBound, Vector2D desiredStart, Vector2D desiredEnd){
        int dirAmount = directions.length;
        directions = ScaleUtils.normalize(directions);

        validateSolverInputs(directions, desiredLengths);

        double maxDesiredLength = ScaleUtils.max(desiredLengths);
        double scaleFactor = 1.0 / Math.max(maxDesiredLength, 1.0);

        desiredLengths = ScaleUtils.scale(desiredLengths, scaleFactor);
        Vector2D[] scaledOuterPolygon = ScaleUtils.scale(outerPolygon, scaleFactor);

        ExpressionsBasedModel model = new ExpressionsBasedModel();

        if (desiredStart != null) {
            desiredStart = desiredStart.mul(scaleFactor);
        }

        if (desiredEnd == null) {
            desiredEnd = Vector2D.ZERO;
        }

        desiredEnd = desiredEnd.mul(scaleFactor);

        Variable[] lengths = addLengthVariables(model, dirAmount, lowerBound * scaleFactor);
        Variable[] start = addStartPointVariables(model, desiredStart);

        addClosureConstraints(directions, model, lengths, desiredEnd);
        addLengthError(desiredLengths, model, lengths);
        handleOuterPolygon(directions, scaledOuterPolygon, model, lengths, start);

        return getPolygonSolution(directions, model, scaleFactor);
    }

    /**
     * Extracts the calculated solution from the constructed quadratic solver
     * @param directions the list of directions the polygon consists of
     * @param model the quadratic constraint solver
     * @param scaleFactor the initial scale-factor (used to decrease problem-size)
     * @return the solution to the given problem
     * @throws NoFeasibleSolutionException if no solution can be found
     */
    private static PolygonSolution getPolygonSolution(Vector2D[] directions, ExpressionsBasedModel model, double scaleFactor) throws NoFeasibleSolutionException {
        int dirAmount = directions.length;
        scaleFactor = 1.0 / scaleFactor;
        Optimisation.Result result = model.minimise();

        if (!result.getState().isFeasible()) {
            throw new NoFeasibleSolutionException(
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
     * @param directions the directions
     * @param desiredLengths the desired lengths
     * @throws IllegalArgumentException if the inputs are invalid
     */
    private static void validateSolverInputs(Vector2D[] directions, double[] desiredLengths) {
        int dirAmount = directions.length;
        if (dirAmount < 3) {
            throw new IllegalArgumentException("A polygon needs at least 3 edges");
        }

        if (desiredLengths.length != dirAmount) {
            throw new IllegalArgumentException("directions and desiredLengths must have the same length");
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
     *
     * @param model        the model to use
     * @param desiredStart where the solution should start. May be null
     * @return the 2 (x and y) variables encoding the starting point
     */
    private static Variable[] addStartPointVariables(ExpressionsBasedModel model, Vector2D desiredStart) {
        Variable startX = model.newVariable("startX");
        Variable startY = model.newVariable("startY");
        if (desiredStart != null) {
            startX.level(desiredStart.x());
            startY.level(desiredStart.y());
        }
        return new Variable[]{startX, startY};
    }

    /**
     * Adds the closure constraint to the model, enforcing
     * {@code sum(length[i] * direction[i].x) == desiredEnd.x} and
     * {@code sum(length[i] * direction[i].y) == desiredEnd.y}.
     * For start-point == end-point (default case) desiredEnd = (0, 0)
     * @param directions the directions of the polygon
     * @param model the model to use
     * @param length the length Variables
     * @param desiredEnd the desired end (usually (0, 0))
     */
    private static void addClosureConstraints(Vector2D[] directions, ExpressionsBasedModel model, Variable[] length, Vector2D desiredEnd) {
        int dirAmount = directions.length;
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
     * @param lengths the length variables
     */
    private static void addLengthError(double[] desiredLengths, ExpressionsBasedModel model, Variable[] lengths) {
        int dirAmount = desiredLengths.length;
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

        boolean ccw = isCCW(outerPolygon);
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

    /*
    ===================================================================================================================
          The contents of this file after this message have been created by generative AI due to time constraints
    ===================================================================================================================
     */

    private static final double GEOMETRY_EPS = 1e-12;

    /**
     * Adds constraints forcing the solution (all vertices AND all edges) to lie completely
     * within a specified concave polygon.
     * <p>
     * Approach: all points must lie in the convex hull of the outer polygon (linear constraints).
     * The regions between hull and polygon ("pockets") are decomposed into convex pieces.
     * Every edge of the solution must not enter the interior of any piece. For a convex piece this
     * is a disjunction (separating axis theorem), modeled with big-M binary variables.
     * <p>
     * Note: introduces integer variables, so the model is solved by branch and bound.
     * The binaries are added AFTER the length/start variables, so their indices
     * (used in {@link #getPolygonSolution}) stay unchanged.
     */
    private static void addConcaveContainmentConstraints(ExpressionsBasedModel model, Variable[] lengths, Variable[] start, Vector2D[] directions, Vector2D[] outerPolygon) {
        Vector2D[] polygon = isCCW(outerPolygon) ? outerPolygon : reversed(outerPolygon);

        boolean[] onHull = computeHullMembership(polygon);
        Vector2D[] hull = extractHull(polygon, onHull);

        List<Vector2D[]> forbiddenPieces = new ArrayList<>();
        for (Vector2D[] pocket : extractPockets(polygon, onHull)) {
            forbiddenPieces.addAll(decomposeIntoConvexPieces(pocket));
        }

        // 1) every vertex of the solution lies in the hull (also bounds the big-M values below)
        addConvexContainmentConstraints(model, lengths, start, directions, hull);

        // 2) no edge of the solution may enter a pocket
        for (int seg = 0; seg < directions.length; seg++) {
            for (int q = 0; q < forbiddenPieces.size(); q++) {
                addSegmentAvoidsPiece(model, lengths, start, directions, hull, forbiddenPieces.get(q), seg, q);
            }
        }
    }

    /**
     * Forces segment {@code seg} (from vertex seg to vertex seg+1) to not intersect the interior of
     * the convex, counter-clockwise {@code piece}. Touching the boundary is allowed.
     */
    private static void addSegmentAvoidsPiece(ExpressionsBasedModel model, Variable[] lengths, Variable[] start,
                                              Vector2D[] directions, Vector2D[] hull, Vector2D[] piece, int seg, int q) {
        int m = piece.length;
        List<Variable> selectors = new ArrayList<>();

        // (a) both endpoints lie (weakly) outside the same edge of the piece
        for (int j = 0; j < m; j++) {
            Vector2D a = piece[j];
            Vector2D b = piece[(j + 1) % m];
            double beta = b.x() - a.x();
            double ey = b.y() - a.y();

            // s(p) = cross(e, p - a) = alpha*x + beta*y + gamma; inside a CCW piece: s >= 0
            double alpha = -ey;
            double gamma = ey * a.x() - beta * a.y();
            double bigM = Math.max(0.0, maxOver(hull, alpha, beta) + gamma);

            Variable u = model.newVariable("u_" + seg + "_" + q + "_" + j).binary();
            selectors.add(u);

            for (int vertex = seg; vertex <= seg + 1; vertex++) {
                // s(p) <= M * (1 - u)   <=>   lin(p) + M*u <= M - gamma
                Expression c = model.addExpression("out_" + seg + "_" + q + "_" + j + "_v" + vertex);
                setPointTerms(c, lengths, start, directions, vertex, alpha, beta);
                c.set(u, bigM);
                c.upper(bigM - gamma);
            }
        }

        // (b) the whole piece lies on one side of the segment's line
        Vector2D d = directions[seg];
        double alpha = d.y();
        double beta = -d.x();

        Variable left = model.newVariable("wL_" + seg + "_" + q).binary();
        Variable right = model.newVariable("wR_" + seg + "_" + q).binary();
        selectors.add(left);
        selectors.add(right);

        for (int k = 0; k < m; k++) {
            Vector2D c = piece[k];
            // side(c) = cross(d, c - p_seg) = alpha*px + beta*py + gamma
            double gamma = d.x() * c.y() - d.y() * c.x();

            // left: side >= 0 when wL = 1   <=>   lin - M*wL >= -M - gamma
            double mLeft = Math.max(0.0, -(minOver(hull, alpha, beta) + gamma));
            Expression cl = model.addExpression("left_" + seg + "_" + q + "_" + k);
            setPointTerms(cl, lengths, start, directions, seg, alpha, beta);
            cl.set(left, -mLeft);
            cl.lower(-mLeft - gamma);

            // right: side <= 0 when wR = 1  <=>   lin + M*wR <= M - gamma
            double mRight = Math.max(0.0, maxOver(hull, alpha, beta) + gamma);
            Expression cr = model.addExpression("right_" + seg + "_" + q + "_" + k);
            setPointTerms(cr, lengths, start, directions, seg, alpha, beta);
            cr.set(right, mRight);
            cr.upper(mRight - gamma);
        }

        // at least one separation must hold
        Expression any = model.addExpression("sep_" + seg + "_" + q).lower(1.0);
        for (Variable v : selectors) {
            any.set(v, 1.0);
        }
    }

    /** Adds alpha * p_k.x + beta * p_k.y to the expression, where p_k = start + sum_{i<k} length[i] * dir[i]. */
    private static void setPointTerms(Expression e, Variable[] lengths, Variable[] start, Vector2D[] directions,
                                      int k, double alpha, double beta) {
        e.set(start[0], alpha);
        e.set(start[1], beta);
        for (int i = 0; i < k; i++) {
            e.set(lengths[i], alpha * directions[i].x() + beta * directions[i].y());
        }
    }

    private static double maxOver(Vector2D[] pts, double alpha, double beta) {
        double best = Double.NEGATIVE_INFINITY;
        for (Vector2D p : pts) best = Math.max(best, alpha * p.x() + beta * p.y());
        return best;
    }

    private static double minOver(Vector2D[] pts, double alpha, double beta) {
        double best = Double.POSITIVE_INFINITY;
        for (Vector2D p : pts) best = Math.min(best, alpha * p.x() + beta * p.y());
        return best;
    }

// ---------------------------------------------------------------- geometry helpers

    private static double cross(Vector2D a, Vector2D b, Vector2D c) {
        return (b.x() - a.x()) * (c.y() - a.y()) - (b.y() - a.y()) * (c.x() - a.x());
    }

    private static Vector2D[] reversed(Vector2D[] p) {
        Vector2D[] r = new Vector2D[p.length];
        for (int i = 0; i < p.length; i++) r[i] = p[p.length - 1 - i];
        return r;
    }

    /** Marks which vertices of the (CCW) polygon lie on its convex hull (collinear points included). */
    private static boolean[] computeHullMembership(Vector2D[] poly) {
        int n = poly.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, Comparator.<Integer>comparingDouble(i -> poly[i].x()).thenComparingDouble(i -> poly[i].y()));

        int[] h = new int[2 * n + 2];
        int k = 0;
        for (int t = 0; t < n; t++) {
            while (k >= 2 && cross(poly[h[k - 2]], poly[h[k - 1]], poly[idx[t]]) < -GEOMETRY_EPS) k--;
            h[k++] = idx[t];
        }
        for (int t = n - 2, lowerSize = k + 1; t >= 0; t--) {
            while (k >= lowerSize && cross(poly[h[k - 2]], poly[h[k - 1]], poly[idx[t]]) < -GEOMETRY_EPS) k--;
            h[k++] = idx[t];
        }

        boolean[] on = new boolean[n];
        for (int t = 0; t < k - 1; t++) on[h[t]] = true;
        return on;
    }

    /** Hull vertices in CCW order (same cyclic order as in the simple polygon). */
    private static Vector2D[] extractHull(Vector2D[] poly, boolean[] onHull) {
        List<Vector2D> hull = new ArrayList<>();
        for (int i = 0; i < poly.length; i++) if (onHull[i]) hull.add(poly[i]);
        return hull.toArray(new Vector2D[0]);
    }

    /** Each stretch of the polygon between two hull vertices that are not neighbors forms a pocket (CCW). */
    private static List<Vector2D[]> extractPockets(Vector2D[] poly, boolean[] onHull) {
        int n = poly.length;
        List<Integer> hullIdx = new ArrayList<>();
        for (int i = 0; i < n; i++) if (onHull[i]) hullIdx.add(i);

        List<Vector2D[]> pockets = new ArrayList<>();
        int h = hullIdx.size();
        for (int t = 0; t < h; t++) {
            int a = hullIdx.get(t);
            int b = hullIdx.get((t + 1) % h);
            if ((a + 1) % n == b) continue; // hull edge is a polygon edge: no pocket

            List<Vector2D> chain = new ArrayList<>();
            for (int i = a; ; i = (i + 1) % n) {
                chain.add(poly[i]);
                if (i == b) break;
            }
            Vector2D[] pocket = chain.toArray(new Vector2D[0]);
            pockets.add(isCCW(pocket) ? pocket : reversed(pocket));
        }
        return pockets;
    }

    private static List<Vector2D[]> decomposeIntoConvexPieces(Vector2D[] ccwPolygon) {
        if (isConvex(ccwPolygon)) {
            List<Vector2D[]> pockets = new ArrayList<>();
            pockets.add(ccwPolygon);
            return pockets;
        }
        return triangulate(ccwPolygon);
    }

    /** Ear clipping for a simple CCW polygon. */
    private static List<Vector2D[]> triangulate(Vector2D[] poly) {
        List<Integer> remaining = new ArrayList<>();
        for (int i = 0; i < poly.length; i++) remaining.add(i);
        List<Vector2D[]> triangles = new ArrayList<>();

        while (remaining.size() > 3) {
            boolean clipped = false;
            int size = remaining.size();
            for (int r = 0; r < size && !clipped; r++) {
                int prev = remaining.get((r - 1 + size) % size);
                int cur = remaining.get(r);
                int next = remaining.get((r + 1) % size);
                Vector2D a = poly[prev], b = poly[cur], c = poly[next];
                double area = cross(a, b, c);

                if (Math.abs(area) <= GEOMETRY_EPS) {      // collinear vertex: drop without triangle
                    remaining.remove(r);
                    clipped = true;
                } else if (area > 0) {                      // convex corner: candidate ear
                    boolean ear = true;
                    for (int other : remaining) {
                        if (other == prev || other == cur || other == next) continue;
                        Vector2D p = poly[other];
                        if (cross(a, b, p) >= -GEOMETRY_EPS && cross(b, c, p) >= -GEOMETRY_EPS && cross(c, a, p) >= -GEOMETRY_EPS) {
                            ear = false;
                            break;
                        }
                    }
                    if (ear) {
                        triangles.add(new Vector2D[]{a, b, c});
                        remaining.remove(r);
                        clipped = true;
                    }
                }
            }
            if (!clipped) {
                throw new IllegalArgumentException("Outer polygon is not simple, cannot be triangulated");
            }
        }
        if (remaining.size() == 3) {
            Vector2D[] last = {poly[remaining.get(0)], poly[remaining.get(1)], poly[remaining.get(2)]};
            if (Math.abs(cross(last[0], last[1], last[2])) > GEOMETRY_EPS) triangles.add(last);
        }
        return triangles;
    }
}
