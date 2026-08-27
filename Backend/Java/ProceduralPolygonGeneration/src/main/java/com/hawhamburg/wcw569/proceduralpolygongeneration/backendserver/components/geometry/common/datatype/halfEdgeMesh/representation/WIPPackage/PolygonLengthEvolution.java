package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.WIPPackage;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;
import io.jenetics.DoubleChromosome;
import io.jenetics.DoubleGene;
import io.jenetics.Genotype;
import io.jenetics.engine.Engine;
import io.jenetics.engine.EvolutionResult;

import java.util.Arrays;

public final class PolygonLengthEvolution {

    private final Vector2D[] directions;
    private final double[] desiredLengths;
    private final double epsilon;

    private final double closureWeight;
    private final double containmentWeight;

    private final Vector2D[] outerPolygon;
    private final boolean useTranslation;
    private final LengthError lengthError;

    public PolygonLengthEvolution(
            Vector2D[] directions,
            double[] desiredLengths,
            double epsilon,
            double closureWeight,
            double containmentWeight,
            Vector2D[] outerPolygon,
            boolean useTranslation,
            LengthError lengthError
    ){
        this.directions = directions.clone();
        this.desiredLengths = desiredLengths.clone();
        this.epsilon = epsilon;
        this.closureWeight = closureWeight;
        this.containmentWeight = containmentWeight;
        this.outerPolygon = outerPolygon == null ? null : outerPolygon.clone();
        this.useTranslation = useTranslation;
        this.lengthError = lengthError;
    }

    public PolygonSolution solve(int populationSize, int generations) {
        int n = this.directions.length;

        int geneCount = n + (useTranslation ? 2 : 0);
        double maxLength = calculateMaximumLength();

        Genotype<DoubleGene> genotype = Genotype.of(
                DoubleChromosome.of(
                        this.epsilon,
                        maxLength,
                        geneCount
                )
        );

        Engine<DoubleGene, Double> engine = Engine
                .builder(
                        gt -> fitness(toArray(gt)),
                        genotype
                )
                .minimizing()
                .populationSize(populationSize)
                .build();

        Genotype<DoubleGene> result = engine
                .stream()
                .limit(generations)
                .collect(EvolutionResult.toBestGenotype());

        double[] genes = toArray(result);

        double[] lengths = Arrays.copyOf(
                genes,
                n
        );

        Vector2D translation = this.useTranslation ? new Vector2D(genes[n], genes[n+1]) : new Vector2D(0, 0);

        Vector2D[] vertices = buildVertices(
                lengths,
                translation
        );

        double closureError = calculateClosureError(lengths);
        return new PolygonSolution(
                lengths,
                vertices,
                fitness(genes)
        );
    }

    private double fitness(double[] genes) {

        int n = directions.length;

        double[] lengths = Arrays.copyOf(genes, n);

        double fitness = lengthObjective(lengths);

        /*
         * Closure.
         */
        double closure = calculateClosureError(lengths);

        fitness += closureWeight * closure * closure;

        /*
         * Outer polygon.
         */
        if (outerPolygon != null) {

            Vector2D translation = useTranslation
                    ? new Vector2D(genes[n], genes[n + 1])
                    : new Vector2D(0.0, 0.0);

            Vector2D[] vertices = buildVertices(
                    lengths,
                    translation
            );

            double containmentError =
                    containmentPenalty(vertices);

            fitness += containmentWeight
                    * containmentError;
        }

        return fitness;
    }

    private double lengthObjective(double[] lengths) {

        double error = 0.0;

        for (int i = 0; i < lengths.length; i++) {

            double difference =
                    lengths[i] - desiredLengths[i];

            if (lengthError == LengthError.RELATIVE) {
                difference /= desiredLengths[i];
            }

            error += difference * difference;
        }

        return error;
    }

    private double calculateClosureError(
            double[] lengths
    ) {
        double x = 0.0;
        double y = 0.0;

        for (int i = 0; i < lengths.length; i++) {

            x += lengths[i] * directions[i].x();
            y += lengths[i] * directions[i].y();
        }

        return Math.hypot(x, y);
    }

    private Vector2D[] buildVertices(
            double[] lengths,
            Vector2D translation
    ) {
        Vector2D[] vertices =
                new Vector2D[lengths.length];

        double x = translation.x();
        double y = translation.y();

        for (int i = 0; i < lengths.length; i++) {

            vertices[i] = new Vector2D(x, y);

            x += lengths[i] * directions[i].x();
            y += lengths[i] * directions[i].y();
        }

        return vertices;
    }

    private double containmentPenalty(
            Vector2D[] vertices
    ) {
        /*
         * This implementation uses the actual polygon,
         * so it works for convex AND concave outer polygons.
         *
         * The penalty is zero when every vertex is inside.
         *
         * For now, we use distance to the nearest boundary
         * as the violation measure.
         */
        double penalty = 0.0;

        for (Vector2D vertex : vertices) {

            if (!pointInPolygon(vertex, outerPolygon)) {

                double distance =
                        distanceToPolygon(vertex, outerPolygon);

                penalty += distance * distance;
            }
        }

        return penalty;
    }

    private static boolean pointInPolygon(
            Vector2D p,
            Vector2D[] polygon
    ) {
        boolean inside = false;

        for (int i = 0, j = polygon.length - 1;
             i < polygon.length;
             j = i++) {

            Vector2D a = polygon[i];
            Vector2D b = polygon[j];

            boolean intersects =
                    ((a.y() > p.y()) != (b.y() > p.y()))
                            &&
                            (p.x() <
                                    (b.x() - a.x())
                                            * (p.y() - a.y())
                                            / (b.y() - a.y())
                                            + a.x());

            if (intersects) {
                inside = !inside;
            }
        }

        return inside;
    }

    private static double distanceToPolygon(
            Vector2D p,
            Vector2D[] polygon
    ) {
        double min = Double.POSITIVE_INFINITY;

        for (int i = 0; i < polygon.length; i++) {

            Vector2D a = polygon[i];
            Vector2D b =
                    polygon[(i + 1) % polygon.length];

            min = Math.min(
                    min,
                    distanceToSegment(p, a, b)
            );
        }

        return min;
    }

    private static double distanceToSegment(
            Vector2D p,
            Vector2D a,
            Vector2D b
    ) {
        double dx = b.x() - a.x();
        double dy = b.y() - a.y();

        double lengthSquared =
                dx * dx + dy * dy;

        if (lengthSquared == 0.0) {
            return Math.hypot(
                    p.x() - a.x(),
                    p.y() - a.y()
            );
        }

        double t =
                ((p.x() - a.x()) * dx
                        + (p.y() - a.y()) * dy)
                        / lengthSquared;

        t = Math.clamp(t, 0.0, 1.0);

        double x = a.x() + t * dx;
        double y = a.y() + t * dy;

        return Math.hypot(
                p.x() - x,
                p.y() - y
        );
    }

    private double[] toArray(
            Genotype<DoubleGene> genotype
    ) {
        return genotype
                .chromosome()
                .stream()
                .mapToDouble(DoubleGene::doubleValue)
                .toArray();
    }

    private double calculateMaximumLength() {

        /*
         * This is just a search bound for the GA.
         *
         * Ideally choose something appropriate for your
         * application rather than relying on this heuristic.
         */
        double max = 0.0;

        for (double d : desiredLengths) {
            max = Math.max(max, d);
        }

        return Math.max(
                max * 4.0,
                epsilon * 100.0
        );
    }

    /*
    So etwas schreiben wie "Da der [genetische Algorithmus/ Bee Hive Optimization/ Whatever ich da benutze] lediglich zur Vorberechnung
    plausibler Längen und zusätzlicher Randomisierung (gemeint ist: Ohne würden die Ergebnisse des Optimierers immer sehr nah aneinander
    liegen, aber mit "Precomputed lengths" kommt hier eine zusätzliche zufällige Komponente hinzu, die Variation begünstigt) verwendet
    wird, was für die Generierung nicht notwendig ist, werden die Eingabeparameter nicht optimiert. Dies könnte in einer weitergehenden
    Arbeit untersucht werden. Aufgrund der aufwändigen Berechnung durch die Anzahl der Generationen und Genotypen (Dieser Satz muss
    definitiv umgeschrieben werden), wird das Precomputing im Normalfall nicht verwendet; als Längenvorgabe für den quadratischen Solver
    dienen die Längen der tatsächlich vorgegebenen Kanten."
     */
}
