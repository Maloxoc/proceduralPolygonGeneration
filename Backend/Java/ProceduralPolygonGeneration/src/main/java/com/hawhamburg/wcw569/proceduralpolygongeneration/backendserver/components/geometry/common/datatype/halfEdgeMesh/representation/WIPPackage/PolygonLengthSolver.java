package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.WIPPackage;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;
import org.ojalgo.optimisation.Expression;
import org.ojalgo.optimisation.ExpressionsBasedModel;
import org.ojalgo.optimisation.Optimisation;
import org.ojalgo.optimisation.Variable;

public final class PolygonLengthSolver {

    private PolygonLengthSolver() {
    }

    public static PolygonSolution solve(
            Vector2D[] directions,
            double[] desiredLengths,
            double epsilon
    ) {
        // Limitation hinzufügen:
            // Basiert stark auf FloatingPoint Berechnungen, hohe Zahlen führen zu Rundungsfehlern
        // So etwas schreiben, wie "Nach empirischen Experimenten mit ojAlgo ist auffällig, dass die Bibliothek trotz der
        // Verwendung von BigNumber implementierungen scheinbar nicht mit großen Zahlenbereichen umgehen kann. Hier ist ein
        // Experiment zu nennen, indem gleichmäßige n-gone erzeugt wurden. Mit leichten Rundungsfehlern konnte ojAlgo bis zu
        // Kantenlängen von (2^31)-1 umgehen. Höhere Kantenlängen wurden aufgrund der anfangenden Rundungsfehler (Bei
        // (2^31)-1 ergibt sich eine Differenz von Start zu Endpunkt von (0,000079, -0,000078)) und der Irrelevanz für den Normalfall
        // nicht weiter betrachtet. Ab einem n von 301 ist der berechenbare Bereich, für den ojAlgo eine Lösung findet jedoch deutlich
        // eingeschränkt. Ab hier findet die Bibliothek nur noch Kantenlängen bis zu einer vorgegebenen Länge von etwa 441. Woran diese
        // massive Einschränkung liegt, kann nicht eindeutig bestimmt werden.
        // Um diese Einschränkung aufzulösen, werden die Werte, welche in ojAlgos <QP->Modell eingehen durch den größten eingehenden Wert
        // geteilt, um diese in den Bereich [0, 1] zu normalisieren und vor dem Ausgeben des Ergebnisses wieder zurückrechnen. Diese
        // Änderung reicht, um Polygone mit mehr als 30.000 Kanten auch bis einer vorgegebenen Länge von (2^31) - 1 zu berechnen. Bei 30.100
        // Kanten kommt es zu einer Abweichung von (0,001283, -0,002314). Eine Grenze wurde bisher nicht entdeckt.
        // Die Normalisierung hat einen weiteren positiven Nebeneffekt. Während die Berechnung für 300 Kanten ohne Normalisierung im Schnitt
        // 3162.8 ms dauert, kann die Berechnung für dieselbe Anzahl Kanten mit Normalisierung in nur 301 ms abgeschlossen werden. Dies liegt
        // vermutlich an<...>. Der akkumulierte Rundungsfehler nimmt ebenfalls leicht ab bei einer Abweichung von (0,000048, 0,000013). Bei
        // 30100 Kanten beträgt die Berechnungszeit im Schnitt 2122ms und die Abweichung (0,001283, -0,002314)"
        int n = directions.length;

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

        double maxDesiredLength = DoubleArrayUtils.max(desiredLengths);
        double[] scaledLengths = DoubleArrayUtils.scale(desiredLengths, 1.0 / maxDesiredLength);

        //TODO: Modellerstellung und Prävention trennen
        ExpressionsBasedModel model = new ExpressionsBasedModel();

        Variable[] length = new Variable[n];

        /*
         * Decision variables:
         *
         *     length[i] = length of edge i
         *
         * The lower bound enforces:
         *
         *     length[i] >= epsilon
         */
        for (int i = 0; i < n; i++) {
            length[i] = model
                    .newVariable("l" + i)
                    .lower(epsilon);
        }

        /*
         * Closure in X:
         *
         *     sum(length[i] * direction[i].x) = 0
         */
        Expression closureX = model
                .addExpression("closureX")
                .level(0.0);

        /*
         * Closure in Y:
         *
         *     sum(length[i] * direction[i].y) = 0
         */
        Expression closureY = model
                .addExpression("closureY")
                .level(0.0);

        for (int i = 0; i < n; i++) {
            closureX.set(length[i], directions[i].x());
            closureY.set(length[i], directions[i].y());
        }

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
            double desired = scaledLengths[i];
            double weight = 1.0 / (desired * desired);

            objective.set(length[i], length[i], weight);
            objective.set(length[i], -2.0 * desired * weight);
        }

        Optimisation.Result result = model.minimise();

        if (!result.getState().isFeasible()) {
            throw new IllegalStateException(
                    "No feasible polygon exists for the supplied directions");
        }

        double[] lengths = new double[n];

        for (int i = 0; i < n; i++) {
            lengths[i] = result.doubleValue(i);
        }

        lengths = DoubleArrayUtils.scale(lengths, maxDesiredLength);
        Vector2D[] vertices = buildVertices(directions, lengths);

        return new PolygonSolution(
                lengths,
                vertices,
                result.getValue()
        );
    }

    public static PolygonSolution solve2(
            Vector2D[] directions,
            double[] desiredLengths,
            Vector2D[] outerPolygon,
            double epsilon
    ) {
        int n = directions.length;

        ExpressionsBasedModel model = new ExpressionsBasedModel();

        Variable[] length = new Variable[n];

        for (int i = 0; i < n; i++) {
            length[i] = model
                    .newVariable("l" + i)
                    .lower(epsilon);
        }

        /*
         * Closure.
         */
        Expression closureX = model
                .addExpression("closureX")
                .level(0.0);

        Expression closureY = model
                .addExpression("closureY")
                .level(0.0);

        for (int i = 0; i < n; i++) {
            closureX.set(length[i], directions[i].x());
            closureY.set(length[i], directions[i].y());
        }

        /*
         * Length objective.
         */
        Expression objective = model
                .addExpression("lengthError")
                .weight(1.0);

        for (int i = 0; i < n; i++) {
            double d = desiredLengths[i];

            objective.set(length[i], length[i], 1.0);
            objective.set(length[i], -2.0 * d);
        }

        /*
         * Only add this when the outer polygon is convex.
         */
        /*if (isConvex(outerPolygon)) {
            addConvexContainmentConstraints(
                    model,
                    length,
                    directions,
                    outerPolygon
            );
        }*/

        Optimisation.Result result = model.minimise();

        if (!result.getState().isFeasible()) {
            return null; // or your own SolveResult
        }

        double[] lengths = new double[n];

        for (int i = 0; i < n; i++) {
            lengths[i] = result.doubleValue(i);
        }

        Vector2D[] vertices = buildVertices(directions, lengths);

        return new PolygonSolution(
                lengths,
                vertices,
                result.getValue()
        );
    }

    private static Vector2D[] buildVertices(
            Vector2D[] directions,
            double[] lengths
    ) {
        Vector2D[] vertices = new Vector2D[directions.length];

        double x = 0.0;
        double y = 0.0;

        for (int i = 0; i < directions.length; i++) {
            vertices[i] = new Vector2D(x, y);

            x += directions[i].x() * lengths[i];
            y += directions[i].y() * lengths[i];
        }

        return vertices;
    }

    private static boolean isClosed(
            Vector2D[] directions,
            double[] lengths,
            double tolerance
    ) {
        double x = 0.0;
        double y = 0.0;

        for (int i = 0; i < directions.length; i++) {
            x += directions[i].x() * lengths[i];
            y += directions[i].y() * lengths[i];
        }

        return Math.hypot(x, y) <= tolerance;
    }

    private static void addConvexContainmentConstraints(
            ExpressionsBasedModel model,
            Variable[] lengths,
            Vector2D[] directions,
            Vector2D[] outer
    ) {
        int n = directions.length;
        int m = outer.length;

        for (int edge = 0; edge < m; edge++) {

            Vector2D a = outer[edge];
            Vector2D b = outer[(edge + 1) % m];

            double dx = b.x() - a.x();
            double dy = b.y() - a.y();

            /*
             * For every generated vertex:
             *
             *     cross(B-A, P-A) >= 0
             *
             * P is the sum of all previous generated edge vectors.
             *
             *     P.x = sum(length[i] * direction[i].x)
             *     P.y = sum(length[i] * direction[i].y)
             *
             * Therefore:
             *
             * dx * P.y - dy * P.x >=
             *     dx * A.y - dy * A.x
             */
            for (int vertex = 0; vertex < n; vertex++) {

                Expression constraint = model
                        .addExpression("inside_" + edge + "_" + vertex)
                        .lower(dx * a.y() - dy * a.x());

                /*
                 * P_vertex is the position before edge 'vertex'.
                 *
                 * It contains edges 0 .. vertex-1.
                 */
                for (int i = 0; i < vertex; i++) {

                    double coefficient =
                            dx * directions[i].y()
                                    - dy * directions[i].x();

                    constraint.set(lengths[i], coefficient);
                }
            }
        }
    }
}