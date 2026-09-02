package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.WIPPackage;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.Sample;

import java.util.*;

public class WIP {
    private static final Set<List<Vector2D>> correctPolygons;
    private static final Set<List<Vector2D>> wrongPolygons;
    private static final Vector2D[][] outerPolygons;

    //TODO: PolygonBuilder bauen

    static {
        correctPolygons = new HashSet<>();

        correctPolygons.add(
                List.of(new Vector2D(0, 1), new Vector2D(1, 0), new Vector2D(-1, -1))
        );

        correctPolygons.add(
                List.of(new Vector2D(0, 1), new Vector2D(1, 0), new Vector2D(-1, -1), new Vector2D(1, 0), new Vector2D(-1, -1))
        );

        List<Vector2D> points = new ArrayList<>();
        correctPolygons.add(points);

        int stop = 400;
        for(int i = 1; i <= stop; i++){
            double rotation = Math.PI * 2 * (i - 1) / stop;
            points.add(new Vector2D(1, 0).rotate(rotation));
        }

        wrongPolygons = Set.of(
                List.of(new Vector2D(0, 1), new Vector2D(1, 0)),
                List.of(new Vector2D(0, 1), new Vector2D(1, 0), new Vector2D(-1, 0)),
                List.of(new Vector2D(0, 1), new Vector2D(1, 0), new Vector2D(0, -1))
        );

        outerPolygons = new Vector2D[][]{
                {
                        new Vector2D(101, 100),
                        new Vector2D(100, 101),
                        new Vector2D(99, 100),
                        new Vector2D(100, 99),
                        new Vector2D(100.5, 99.5),
                },
                {
                        new Vector2D(10 + 100, 0 + 100),
                        new Vector2D(0 + 100, 10 + 100),
                        new Vector2D(-10 + 100, 0 + 100),
                        new Vector2D(0 + 100, -10 + 100),
                        new Vector2D(5 + 100, -5 + 100),
                },
                {
                        new Vector2D(10, 0),
                        new Vector2D(0, 10),
                        new Vector2D(-10, 0),
                        new Vector2D(0, -10),
                        new Vector2D(5, -5),
                },
                {
                        new Vector2D(-100, 100),
                        new Vector2D(100, 100),
                        new Vector2D(100, -100),
                        new Vector2D(-100, -100),
                },
                null
        };
    }
    public static void main(String[] args) {
        for(List<Vector2D> directions : correctPolygons){
            System.out.println("Correct Polygon:");
            checkPolygon(directions, false);
        }

        for (List<Vector2D> directions : wrongPolygons){
            System.out.println("Wrong Polygon:");
            checkPolygon(directions);
        }
    }

    public static void checkPolygon(List<Vector2D> polygon){
        checkPolygon(polygon, false);
    }

    public static void checkPolygon(List<Vector2D> polygon, boolean preCompute){
        long start = System.nanoTime();
        double[] lengths = new double[polygon.size()];
        Vector2D[] dirs = new Vector2D[polygon.size()];
        for(int i = 0; i < dirs.length; i++){
            Vector2D dir = polygon.get(i).normalize();
            dirs[i] = dir;
            lengths[i] = 100;//0.1;//i % 3 + 1;//440.626419067382812;
            //TODO: Rotation? Eigentlich nicht, es werden absolute Winkel eingegeben und absolute Polygone erwartet
        }

        //TODO: Je größer die Zahlen, desto schneller?
        //TODO: Bei kleinen Außenpolygonen: Kanten, die 180° Winkel besitzen, bringen Modell manchmal in Unlösbaren Zustand, obwohl Modell mit gleichem Polygon ohne 180° Kante lösbar wäre
        //TODO: Douglas-Peucker-Algorithmus?

        Vector2D[] outerPolygon = outerPolygons[4];

        long normalize = System.nanoTime();
        PolygonSolution preSolution = null;
        if (preCompute) {
            PolygonLengthEvolution preSolver = new PolygonLengthEvolution(dirs, lengths, 1e-6, 1_000, 10_000, outerPolygon, true, LengthError.RELATIVE);
            preSolution = preSolver.solve(100, 1000);//PolygonLengthSolver.solve(dirs, lengths, 1);
        }
        long preSolutionTime = System.nanoTime();

        if (! preCompute) preSolution = new PolygonSolution(lengths, dirs, 0.0);

        PolygonSolution solution = PolygonLengthSolver.solve(dirs, preSolution.lengths(), outerPolygon, 0.001);
        long postSolutionTime = System.nanoTime();
        long calcTime = System.nanoTime();
        // Erst Genetisch closen und dann über ojAlgo

        Vector2D current = new Vector2D(0, 0);
        Vector2D currentPre = new Vector2D(0, 0);
        for (double length : solution.lengths()){
            System.out.println("Length: " + length);
        }


        for (int i = 0; i < dirs.length; i++){
            Vector2D direction = dirs[i];
            current = current.add(direction.mul(solution.lengths()[i]));
            currentPre = currentPre.add(direction.mul(preSolution.lengths()[i]));
            //System.out.println("dir: " + direction);
            //System.out.println(current);
        }

        System.out.println(current);
        System.out.println(currentPre);
        System.out.println(preSolution.objective());
        System.out.println(solution);

        long printTime = System.nanoTime();

        System.out.println("Total time: " + (calcTime - start) / 1_000_000 + " (" + (printTime - start) / 1_000_000 + ") ms\n");
        System.out.println("\tNormalization time: " + (normalize - start) / 1_000_000 + "ms");
        System.out.println("\tPre Solution time: " + (preSolutionTime - normalize) / 1_000_000 + "ms");
        System.out.println("\tPost Solution time: " + (postSolutionTime - preSolutionTime) / 1_000_000 + "ms");
        System.out.println("\tPrint time: " + (printTime - calcTime) / 1_000_000 + "ms");

    }
}
