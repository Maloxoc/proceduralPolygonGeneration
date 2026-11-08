package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.builder;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.shamosHoey.ShamosHoey;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.Tuple;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Implementation of Merrell's  Graph Drawing Proposal Algorithm (Algorithm 3)
 */
public class GraphDrawer {
    private static final double EPS = 1e-9;
    private static final int PROJECTION_ITERATIONS = 1000;

    private final double minLength, maxLength;
    private final int freeingRounds;            //I
    private final int samplesPerRound;          //J

    public GraphDrawer(double minLength, double maxLength, int freeingRounds, int samplesPerRound){
        this.minLength = minLength;
        this.maxLength = maxLength;
        this.freeingRounds = freeingRounds;
        this.samplesPerRound = samplesPerRound;
    }

    /**
     * Draws the entire graph from scratch.
     * Anchors the nucleus at (0, 0), everything else is free
     * @param g the logical graph to draw
     * @param random a random generator to use during selection
     * @return a possible Drawing of the graph if it is feasible
     */
    public Optional<GraphDrawing> draw(TileGraph g, Random random){
        int n = g.size();
        boolean[] placed = new boolean[n];
        placed[0] = true;
        return draw(g, new Vector2D[n], placed, random);
    }

    /**
     * Algorithm 3, lines 4-9. Vertices with {@code placed[v] == true} keep their position unless they have to be freed.
     * Vertex 0 is the anchor and is never freed.
     * @param g the logical graph to draw
     * @param points the positions of each vertex
     * @param placed determines, if a vertex has already been locked. May be unlocked later again
     * @param random a random generator to use during selection
     * @return a possible drawing of the graph if it is feasible
     */
    private Optional<GraphDrawing> draw(TileGraph g, Vector2D[] points, boolean[] placed, Random random){
        int n = g.size();
        boolean[] free = new boolean[n];
        for (int v = 1; v < n; v++) free[v] = !placed[v];

        for (int i = 0; i < this.freeingRounds; i++){
            Space space = Space.build(g, free, points);             //line 5, null if overconstrained
            if (space != null){
                for (int j = 0; j < this.samplesPerRound; j++){     //line 6
                    double[] solution = this.sample(space, random); //line 7
                    if (solution == null) continue;

                    Vector2D[] positions = points.clone();
                    space.writePositions(solution, positions);
                    if (this.isAcceptable(g, positions)){           //line 8
                        return Optional.of(new GraphDrawing(g.getTiles(), positions, g.getEdges()));
                    }
                }
            }

            if (!this.freeNeighbour(g, free, random)) break;        // line 9
        }

        return Optional.empty();
    }

    /**
     * Frees a random locked neighbor of already free vertices
     * @param g the logical graph to draw
     * @param free an array encoding the free vertices
     * @param random a random generator to use during selection
     * @return true, if a neighbor was freed, false otherwise
     */
    private boolean freeNeighbour(TileGraph g, boolean[] free, Random random){
        List<Integer> candidates = new ArrayList<>();
        for (Tuple<Integer, Integer> e : g.getEdges()){
            if (free[e.getFirst()] && !free[e.getSecond()] && e.getSecond() != 0) candidates.add(e.getSecond());
            if (free[e.getSecond()] && !free[e.getFirst()] && e.getFirst() != 0) candidates.add(e.getFirst());
        }
        if (candidates.isEmpty()) return false;
        free[candidates.get(random.nextInt(candidates.size()))] = true;
        return true;
    }

    /**
     * @param space the space of consistent graph drawings
     * @param random a random generator to use during selection
     * @return Samples from x^ + K * Lambda such that all free lengths are in [min, max]
     */
    private double[] sample(Space space, Random random){
        double[] x = new double[space.vars];
        for (int idx : space.lenVar){
            if (idx >= 0) x[idx] = this.minLength + random.nextDouble() * (this.maxLength - this.minLength);
        }

        for (int it = 0; it < PROJECTION_ITERATIONS; it++){
            x = space.projectAffine(x);
            if (space.clampLengths(x, this.minLength, this.maxLength) < 1e-10) break;
        }

        x = space.projectAffine(x);     // end exactly on the solution space, so all angles hold exactly

        return space.lengthsWithin(x, this.minLength - 1e-6, this.maxLength + 1e-6) ? x : null;
    }

    /**
     * Decides, whether the graph drawing is acceptable or not
     * @param g g the logical graph to draw
     * @param positions the positions of each vertex
     * @return true, if the drawing is acceptable, false otherwise
     */
    private boolean isAcceptable(TileGraph g, Vector2D[] positions){
        return isPlanar(g, positions);
    }

    /**
     * Checks, whether the graph drawing is planar or not
     * @param g the logical graph to draw
     * @param positions the position of each vertex
     * @return true, if the graph drawing is planar, false otherwise
     */
    private boolean isPlanar(TileGraph g, Vector2D[] positions){
        Vector2D[][] lines = new Vector2D[g.getEdges().size()][2];

        int idx = 0;
        for (Tuple<Integer, Integer> e : g.getEdges()){
            Vector2D[] line = lines[idx++];
            line[0] = positions[e.getFirst()];
            line[1] = positions[e.getSecond()];
        }

        return ShamosHoey.apply(lines);
    }

    /**
     * Represents the space from which correct graph drawings can be selected.
     * Generated by generative AI
     */
    private static class Space {
        final int vars;
        final int[] posVar;             // index of the x-coordinate of a free vertex else -1
        final int[] lenVar;             // index of the length of an edge touching a free vertex, else -1
        final double[] particular;
        final List<double[]> basis;     // orthonormal basis of the nullspace

        private Space(int vars, int[] posVar, int[] lenVar, double[] particular, List<double[]> basis){
            this.vars = vars;
            this.posVar = posVar;
            this.lenVar = lenVar;
            this.particular = particular;
            this.basis = basis;
        }

        /**
         * Builds the Nullspace
         * @param g the logical graph to draw
         * @param free if the vertices are free
         * @param points the position of each vertex
         * @return a nullspace or null, if the graph is too restricted
         */
        static Space build(TileGraph g, boolean[] free, Vector2D[] points){
            int n = g.size();
            int m = g.getEdges().size();
            int vars = 0;
            int[] posVar = new int[n];
            int[] lenVar = new int[m];
            for (int v = 0; v < n; v++){
                posVar[v] = free[v] ? vars : -1;
                if (free[v]) vars += 2;
            }
            for (int e = 0; e < m; e++){
                Tuple<Integer, Integer> ends = g.getEdges().get(e);
                lenVar[e] = (free[ends.getFirst()] || free[ends.getSecond()]) ? vars++ : -1;
            }

            //p_b - p_a - s*u = 0, fixed positions are moved to the right hand side
            List<double[]> rows = new ArrayList<>();
            for (int e = 0; e < m; e++){
                if (lenVar[e] < 0) continue;

                int a = g.getEdges().get(e).getFirst();
                int b = g.getEdges().get(e).getSecond();

                Vector2D u_dir = g.getDirection(e);
                Vector2D pa_dir =points[a];
                Vector2D pb_dir =points[b];

                double[] u = new double[]{u_dir.x(), u_dir.y()};
                double[] pa = new double[]{pa_dir.x(), pa_dir.y()};
                double[] pb = new double[]{pb_dir.x(), pb_dir.y()};

                for (int axis = 0; axis < 2; axis++){
                    double[] row = new double[vars + 1];
                    if (free[b]) row[posVar[b] + axis] = 1; else row[vars] -= pb[axis];
                    if (free[a]) row[posVar[a] + axis] = -1; else row[vars] += pa[axis];
                    row[lenVar[e]] = -u[axis];
                    rows.add(row);
                }
            }

            double[][] mat = rows.toArray(new double[0][]);
            int rank = 0;
            int[] pivotCols = new int[vars];
            for (int col = 0; col < vars && rank < mat.length; col++){
                int best = rank;
                for (int r = rank + 1; r < mat.length; r++){
                    if (Math.abs(mat[r][col]) > Math.abs(mat[best][col])) best = r;
                }
                if (Math.abs(mat[best][col]) < EPS) continue;

                double[] tmp = mat[best];
                mat[best] = mat[rank];
                mat[rank] = tmp;
                double pivot = mat[rank][col];

                for (int c = col; c <= vars; c++) mat[rank][c] /= pivot;
                for (int r = 0; r < mat.length; r++){
                    if (r == rank) continue;
                    double f = mat[r][col];
                    if (f == 0) continue;
                    for (int c = col; c <= vars; c++) mat[r][c] -= f * mat[rank][c];
                }
                pivotCols[rank++] = col;
            }
            for (int r = rank; r < mat.length; r++){
                if (Math.abs(mat[r][vars]) > 1e-7) return null;     //overconstrained --> free more vertices
            }

            double[] particular = new double[vars];
            boolean[] isPivot = new boolean[vars];
            for (int r = 0; r < rank; r++){
                particular[pivotCols[r]] = mat[r][vars];
                isPivot[pivotCols[r]] = true;
            }

            List<double[]> basis = new ArrayList<>();
            for (int f = 0; f < vars; f++){
                if (isPivot[f]) continue;
                double[] v = new double[vars];
                v[f] = 1;
                for (int r = 0; r < rank; r++) v[pivotCols[r]] = -mat[r][f];

                for (double[] b : basis){
                    double dot = dot(v, b);
                    for (int i = 0; i < vars; i++) v[i] -= dot * b[i];
                }
                double norm = Math.sqrt(dot(v, v));
                if (norm < EPS) continue;
                for (int i = 0; i < vars; i++) v[i] /= norm;
                basis.add(v);
            }

            return new Space(vars, posVar, lenVar, particular, basis);
        }

        double[] projectAffine(double[] x) {
            double[] d = new double[this.vars];
            for (int i = 0; i < vars; i++) d[i] = x[i] - this.particular[i];
            double[] result = this.particular.clone();
            for (double[] k : basis) {
                double c = dot(k, d);
                for (int i = 0; i < this.vars; i++) result[i] += c * k[i];
            }
            return result;
        }

        /**
         * Clamps all length variables into [min, max]
         * @return the largest change made
         */
        double clampLengths(double[] x, double min, double max){
            double moved = 0;
            for (int idx : this.lenVar){
                if (idx < 0) continue;
                double clamped = Math.clamp(x[idx], min, max);
                moved = Math.max(moved, Math.abs(clamped - x[idx]));
                x[idx] = clamped;
            }

            return moved;
        }

        boolean lengthsWithin(double[] x, double min, double max){
            for (int idx : lenVar){
                if (idx >= 0 && (x[idx] < min || x[idx] > max)) return false;
            }
            return true;
        }

        void writePositions(double[] solution, Vector2D[] positions){
            for (int v = 0; v < posVar.length; v++){
                if (posVar[v] < 0) continue;
                positions[v] = new Vector2D(solution[posVar[v]], solution[posVar[v] + 1]);
            }
        }

        private static double dot(double[] v1, double[] v2) {
            double s = 0;
            for (int i = 0; i < v1.length; i++) s += v1[i] * v2[i];
            return s;
        }
    }
}
