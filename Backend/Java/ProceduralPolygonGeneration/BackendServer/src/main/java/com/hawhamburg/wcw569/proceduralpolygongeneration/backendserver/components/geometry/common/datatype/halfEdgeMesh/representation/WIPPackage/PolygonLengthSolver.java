package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.WIPPackage;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;
import org.jspecify.annotations.NonNull;
import org.ojalgo.optimisation.Expression;
import org.ojalgo.optimisation.ExpressionsBasedModel;
import org.ojalgo.optimisation.Optimisation;
import org.ojalgo.optimisation.Variable;

public final class PolygonLengthSolver {

    private PolygonLengthSolver() {
    }

    public static PolygonSolution solve(
            Vector2D[] direction,
            double[] desiredLengths,
            double lowerBound
    ){
        return solve(direction, desiredLengths, null, lowerBound);
    }

    public static PolygonSolution solve(
            Vector2D[] direction,
            double[] desiredLengths,
            Vector2D[] outerPolygon,
            double lowerBound
    ){
        return solve(direction, desiredLengths, outerPolygon, lowerBound, null);
    }

    public static PolygonSolution solve(
            Vector2D[] directions,
            double[] desiredLengths,
            Vector2D[] outerPolygon,
            double lowerBound,
            Vector2D desiredEnd
            ) {
        // TODO:
        //      Limitation hinzufügen:
        //      Basiert stark auf FloatingPoint Berechnungen, hohe Zahlen führen zu Rundungsfehlern
        // TODO:
        //      so etwas schreiben, wie "Nach empirischen Experimenten mit ojAlgo ist auffällig, dass die Bibliothek trotz der
        //      Verwendung von BigNumber implementierungen scheinbar nicht mit großen Zahlenbereichen umgehen kann. Hier ist ein
        //      Experiment zu nennen, indem gleichmäßige n-gone erzeugt wurden. Mit leichten Rundungsfehlern konnte ojAlgo bis zu
        //      Kantenlängen von (2^31)-1 umgehen. Höhere Kantenlängen wurden aufgrund der anfangenden Rundungsfehler (Bei
        //      (2^31)-1 ergibt sich eine Differenz von Start zu Endpunkt von (0,000079, -0,000078)) und der Irrelevanz für den Normalfall
        //      nicht weiter betrachtet. Ab einem n von 301 ist der berechenbare Bereich, für den ojAlgo eine Lösung findet jedoch deutlich
        //      eingeschränkt. Ab hier findet die Bibliothek nur noch Kantenlängen bis zu einer vorgegebenen Länge von etwa 441. Woran diese
        //      massive Einschränkung liegt, kann nicht eindeutig bestimmt werden.
        //      Um diese Einschränkung aufzulösen, werden die Werte, welche in ojAlgos <QP->Modell eingehen durch den größten eingehenden Wert
        //      geteilt, um diese in den Bereich [0, 1] zu normalisieren und vor dem Ausgeben des Ergebnisses wieder zurückrechnen. Diese
        //      Änderung reicht, um Polygone mit mehr als 30.000 Kanten auch bis einer vorgegebenen Länge von (2^31) - 1 zu berechnen. Bei 30.100
        //      Kanten kommt es zu einer Abweichung von (0,001283, -0,002314). Eine Grenze wurde bisher nicht entdeckt.
        //      Die Normalisierung hat einen weiteren positiven Nebeneffekt. Während die Berechnung für 300 Kanten ohne Normalisierung im Schnitt
        //      3162.8 ms dauert, kann die Berechnung für dieselbe Anzahl Kanten mit Normalisierung in nur 301 ms abgeschlossen werden. Dies liegt
        //      vermutlich an<...>. Der akkumulierte Rundungsfehler nimmt ebenfalls leicht ab bei einer Abweichung von (0,000048, 0,000013). Bei
        //      30100 Kanten beträgt die Berechnungszeit im Schnitt 2122ms und die Abweichung (0,001283, -0,002314)"
        int n = directions.length;

        validateSolverInputs(n, desiredLengths);

        double maxDesiredLength = DoubleArrayUtils.max(desiredLengths);
        double scaleFactor = Math.max(maxDesiredLength, 1);     // don't scale if lower than 1
        desiredLengths = DoubleArrayUtils.scale(desiredLengths, 1.0 / scaleFactor);

        Vector2D[] scaledOuterPolygon = DoubleArrayUtils.scale(outerPolygon, 1.0 / scaleFactor);

        ExpressionsBasedModel model = new ExpressionsBasedModel();
        //model.options.sparse = false;

        if (desiredEnd == null) {
            desiredEnd = new Vector2D(0, 0);
        }

        desiredEnd = desiredEnd.mul(1.0 / scaleFactor);

        System.out.println(desiredEnd.mul(scaleFactor));
        Variable[] length = addLengthVariable(model, n, lowerBound);
        Variable[] start = addStartPointVariables(model);

        addClosureConstraints(directions, model, n, length, desiredEnd);
        addLengthError(desiredLengths, model, n, length);
        handleOuterPolygon(directions, scaledOuterPolygon, model, length, start);

        return getPolygonSolution(directions, model, n, scaleFactor);
    }

    private static @NonNull PolygonSolution getPolygonSolution(Vector2D[] directions, ExpressionsBasedModel model, int n, double scaleFactor) {
        Optimisation.Result result = model.minimise();

        if (!result.getState().isFeasible()) {
            throw new IllegalStateException(
                    "No feasible polygon exists for the supplied directions");
        }

        double[] lengths = new double[n];

        for (int i = 0; i < n; i++) {
            lengths[i] = result.doubleValue(i);
        }

        lengths = DoubleArrayUtils.scale(lengths, scaleFactor);

        double startX = result.doubleValue(n) * scaleFactor;
        double startY = result.doubleValue(n + 1) * scaleFactor;
        Vector2D startPoint = new Vector2D(startX, startY);
        Vector2D[] vertices = buildVertices(directions, startPoint, lengths);

        return new PolygonSolution(
                lengths,
                vertices,
                result.getValue()
        );
    }

    private static void handleOuterPolygon(Vector2D[] directions, Vector2D[] outerPolygon, ExpressionsBasedModel model, Variable[] length, Variable[] start) {
        if (outerPolygon == null || outerPolygon.length < 3){
            start[0].level(0);
            start[1].level(0);
            return;
        }

        if (isConvex(outerPolygon)) {
            addConvexContainmentConstraints(
                    model,
                    length,
                    start,
                    directions,
                    outerPolygon
            );
        } else {
            addConcaveContainmentConstraints(
                    model,
                    length,
                    start,
                    directions,
                    outerPolygon
            );
        }
    }

    private static void addLengthError(double[] desiredLengths, ExpressionsBasedModel model, int n, Variable[] length) {
        /*
         * Objective:
         *
         *     minimize sum((length[i] - desired[i])^2)
         *
         * Expanding:
         *
         *     length[i]^2
         *     - 2 * desired[i] * length[i]
         *     + desired[i]^2
         *
         * The final constant does not affect the optimum, so we omit it.
         */
        Expression objective = model
                .addExpression("lengthError")
                .weight(1.0);

        for (int i = 0; i < n; i++) {
            double desired = desiredLengths[i];
            double weight = 1.0 / (desired * desired);

            objective.set(length[i], length[i], weight);
            objective.set(length[i], -2.0 * desired * weight);
        }
    }

    private static void addClosureConstraints(Vector2D[] directions, ExpressionsBasedModel model, int n, Variable[] length, Vector2D desiredEnd) {
        double desiredX, desiredY;
        desiredX = desiredEnd.x();
        desiredY = desiredEnd.y();

        System.out.println(desiredX + " " + desiredY);

        /*
         * Closure in X:
         *
         *     sum(length[i] * direction[i].x) = desiredX
         *
         * For start-point = end-point: desiredX = 0
         */
        Expression closureX = model
                .addExpression("closureX")
                .level(desiredX);

        /*
         * Closure in Y:
         *
         *     sum(length[i] * direction[i].y) = desiredY
         *
         * For start-point = end-point: desiredY = 0
         */
        Expression closureY = model
                .addExpression("closureY")
                .level(desiredY);

        for (int i = 0; i < n; i++) {
            closureX.set(length[i], directions[i].x());
            closureY.set(length[i], directions[i].y());
        }
    }

    private static void validateSolverInputs(
            int n,
            double[] desiredLengths
    ) {
        if (n < 3) {
            throw new IllegalArgumentException("A polygon needs at least 3 edges");
        }

        if (desiredLengths.length != n) {
            throw new IllegalArgumentException(
                    "directions and desiredLengths must have the same length");
        }

        for (double d : desiredLengths) {
            if (!(d > 0.0) || !Double.isFinite(d)) {
                throw new IllegalArgumentException(
                        "Desired lengths must be finite and > 0");
            }
        }
    }

    private static Variable[] addLengthVariable(ExpressionsBasedModel model, int n, double lowerBound) {
        Variable[] length = new Variable[n];

        /*
         * Decision variables:
         *
         *     length[i] = length of edge i
         *
         * The lower bound enforces:
         *
         *     length[i] >= lowerBound
         */
        for (int i = 0; i < n; i++) {
            length[i] = model
                    .newVariable("l" + i)
                    .lower(lowerBound);
        }

        return length;
    }

    private static Variable[] addStartPointVariables(ExpressionsBasedModel model) {
        Variable startX = model.newVariable("startX");
        Variable startY = model.newVariable("startY");
        return new Variable[]{startX, startY};
    }

    private static void addConvexContainmentConstraints(
            ExpressionsBasedModel model,
            Variable[] lengths,
            Variable[] start,
            Vector2D[] directions,
            Vector2D[] outer
    ) {
        int n = directions.length;
        int m = outer.length;

        boolean ccw = signedArea(outer) > 0.0;

        for (int edge = 0; edge < m; edge++) {

            Vector2D a = outer[edge];
            Vector2D b = outer[(edge + 1) % m];

            double dx = b.x() - a.x();
            double dy = b.y() - a.y();

            /*
             * cross(B-A, P-A)
             *
             * = dx * (Py - Ay)
             *   - dy * (Px - Ax)
             *
             * = dx * Py - dy * Px
             *   - dx * Ay + dy * Ax
             *
             * For CCW polygons:
             *
             *     cross >= 0
             *
             * For CW polygons:
             *
             *     cross <= 0
             */

            for (int vertex = 0; vertex <= n; vertex++) {

                Expression constraint = model.addExpression(
                        "inside_" + edge + "_" + vertex
                );

                // Add Constraints to starting point
                constraint.set(start[0], -dy);
                constraint.set(start[1], dx);


                /*
                 * Position of the vertex:
                 *
                 *     P = sum(i < vertex) length[i] * direction[i]
                 */

                for (int i = 0; i < vertex; i++) {

                    double coefficient =
                            dx * directions[i].y()
                                    - dy * directions[i].x();

                    constraint.set(lengths[i], coefficient);
                }

                double rhs =
                        dx * a.y()
                                - dy * a.x();

                if (ccw) {
                    constraint.lower(rhs);
                } else {
                    constraint.upper(rhs);
                }
            }
        }
    }

    @SuppressWarnings("unused")
    private static void addConcaveContainmentConstraints(
            ExpressionsBasedModel model,
            Variable[] lengths,
            Variable[] start,
            Vector2D[] directions,
            Vector2D[] outer
    ) {
        throw new IllegalStateException("Is not implemented yet");
    }

    private static Vector2D[] buildVertices(
            Vector2D[] directions,
            Vector2D start,
            double[] lengths
    ) {
        Vector2D[] vertices = new Vector2D[directions.length + 1];

        double x = start.x();
        double y = start.y();

        for (int i = 0; i < directions.length; i++) {
            vertices[i] = new Vector2D(x, y);

            x += directions[i].x() * lengths[i];
            y += directions[i].y() * lengths[i];
        }

        vertices[directions.length] = new Vector2D(x, y);

        return vertices;
    }

    private static boolean isConvex(Vector2D[] polygon) {
        int n = polygon.length;

        if (n < 3) {
            return false;
        }

        double sign = 0.0;
        double epsilon = 1e-12;

        for (int i = 0; i < n; i++) {
            Vector2D a = polygon[i];
            Vector2D b = polygon[(i + 1) % n];
            Vector2D c = polygon[(i + 2) % n];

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
            } else if (Math.signum(cross) != sign) {
                return false;
            }
        }

        return sign != 0.0;
    }

    private static double signedArea(Vector2D[] polygon) {
        double area = 0.0;

        for (int i = 0; i < polygon.length; i++) {
            Vector2D a = polygon[i];
            Vector2D b = polygon[(i + 1) % polygon.length];

            area += a.x() * b.y() - b.x() * a.y();
        }

        return area * 0.5;
    }
}