package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.wip;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.DirectionOrientedTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.DirectionOrientedTileManager;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.builder.GraphDrawer;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.builder.GraphDrawing;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.builder.GraphMeshBuilder;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.builder.TileGraph;

import java.util.Optional;
import java.util.Random;

/**
 * Represents a WFC model closely related to {@link DirectionOrientedTileManager}. The wave is discovered while the algorithm runs
 */
public class GraphModel {
    private final DirectionOrientedTileManager directionOrientedTileManager;
    private final GraphDrawer drawer = new GraphDrawer(50.0, 500.0, 5, 10);
    private GraphDrawing drawing;

    public GraphModel() {
        this.directionOrientedTileManager = new DirectionOrientedTileManager(1, Math.toRadians(1));
    }

    /**
     * initializes the Model with the desired preset
     */
    public void init(HalfEdgeMesh mesh) {
        this.directionOrientedTileManager.build(mesh);
    }

    /**
     * sets te heuristic to a new value
     */
    public void setHeuristic(Heuristic heuristic) {
        this.directionOrientedTileManager.setHeuristic(heuristic);
    }

    public void setI(int i) {
        this.drawer.setFreeableNeighbours(i);
    }

    public void setJ(int j) {
        this.drawer.setSamplesPerRound(j);
    }

    public void setClosurePriority(double closurePriority) {
        this.directionOrientedTileManager.setClosurePriority(closurePriority);
    }

    /**
     * runs the algorithm. If not initialized, throws IllegalStateException
     * @param seed the seed for the random generator
     * @param limit how many iterations are allowed before returning the state of the wave/ returning a success
     * @return true, if the algorithm succeeds, false otherwise
     */
    private boolean run(int seed, int limit){
        if (!this.directionOrientedTileManager.isBuilt()) throw new IllegalStateException("Model is not initialized");

        clear();
        Random random = new Random(seed);
        this.directionOrientedTileManager.startGeneration(random);

        if (limit < 0){
            limit = 100;
        }

        for (int l = 0; l < limit; l++){
            DirectionOrientedTile tile = nextUnobservedTile();
            if (tile != null){
                if(!observe(tile, random)) return false;
                //as the structure of the wave is discovered during the run, no propagation is needed
            }
            else {
                return this.directionOrientedTileManager.getNodeCount() > 0;
            }
        }

        return true;
    }

    /**
     * searches for the next unobserved tile and returns it
     * @return the chosen tile or {@code null} if no nodes are available
     */
    private DirectionOrientedTile nextUnobservedTile(){
        return this.directionOrientedTileManager.nextUnobservedTile();
    }

    /**
     * Observes the node on a specified index
     * @param tile the tile to observe
     * @param random an RNG for collapsing the superposition
     */
    private boolean observe(DirectionOrientedTile tile, Random random){
        return this.directionOrientedTileManager.observe(tile, random);
    }

    /**
     * cleans the Model and returns to its initial state
     */
    private void clear(){
        this.directionOrientedTileManager.clear();
    }

    /**
     * Generates a topology and a planar drawing for it. Retries with a different seed if no drawing exists
     */
    private Optional<GraphDrawing> _generate(int seed, int limit, int attempts){
        for (int attempt = 0; attempt < attempts; attempt++){
            if (!run(seed + attempt, limit)) continue;

            TileGraph graph = TileGraph.of(this.directionOrientedTileManager.getNucleus());
            Optional<GraphDrawing> drawing = this.drawer.draw(graph, new Random(seed + attempt));
            if (drawing.isPresent()) return drawing;
        }

        return Optional.empty();
    }

    /**
     * Tries to generate a concrete graph drawing from the input
     * @param seed the seed to use
     * @param limit how many iterations the algorithm should observe before returning
     * @param attempts how many attempts should be tried to draw the resulting graph
     * @return true, if the graph can be drawn, false otherwise
     */
    public boolean generate(int seed, int limit, int attempts){
        Optional<GraphDrawing> drawing = _generate(seed, limit, attempts);
        drawing.ifPresent(graphDrawing -> this.drawing = graphDrawing);

        return drawing.isPresent();
    }
    /**
     * extracts a possible half edge mesh from the calculated wave
     */
    public HalfEdgeMesh getMesh(){
        if (this.drawing == null) return null;
        return GraphMeshBuilder.build(this.drawing);
    }
}