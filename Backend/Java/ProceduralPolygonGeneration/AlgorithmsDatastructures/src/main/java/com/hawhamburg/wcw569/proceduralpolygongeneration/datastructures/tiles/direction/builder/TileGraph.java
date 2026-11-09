package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.builder;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.DirectionOrientedTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.Tuple;

import java.util.*;

/**
 * Snapshot of the connected topology. Vertex 0 is the nucleus
 */
public class TileGraph {
    private final List<DirectionOrientedTile> tiles;

    /**
     * contains edges in the form of {@code {from, to}}. {@code from} has the lower index
     */
    private final List<Tuple<Integer, Integer>> edges;
    private double[] ux, uy;

    private TileGraph(){
        this.tiles = new ArrayList<>();
        this.edges = new ArrayList<>();
    }

    public static TileGraph of(DirectionOrientedTile nucleus){
        TileGraph g = new TileGraph();
        Map<DirectionOrientedTile, Integer> index = new IdentityHashMap<>();
        Deque<DirectionOrientedTile> queue = new ArrayDeque<>();

        index.put(nucleus, 0);
        g.tiles.add(nucleus);
        queue.add(nucleus);

        //BFS
        while (!queue.isEmpty()){
            DirectionOrientedTile tile = queue.poll();
            for (DirectionOrientedTile neighbour : tile.getConnections().values()){
                int id = g.tiles.size();
                if (index.putIfAbsent(neighbour, id) == null){
                    g.tiles.add(neighbour);
                    queue.add(neighbour);
                }
            }
        }

        List<Vector2D> directions = new ArrayList<>();
        for (int a = 0; a < g.tiles.size(); a++){
            for (Map.Entry<Double, DirectionOrientedTile> e : g.tiles.get(a).getConnections().entrySet()){
                int b = index.get(e.getValue());
                if (a < b){
                    g.edges.add(new Tuple<>(a, b));
                    directions.add(new Vector2D(Math.cos(e.getKey()), Math.sin(e.getKey())));
                }
            }
        }

        g.ux = directions.stream().mapToDouble(Vector2D::x).toArray();
        g.uy = directions.stream().mapToDouble(Vector2D::y).toArray();
        return g;
    }

    /**
     * @return the amount of vertices in the graph
     */
    public int size(){
        return tiles.size();
    }

    /**
     * @return the amount of vertices in the graph
     */
    int edgeCount(){
        return edges.size();
    }

    /**
     * @return the edge tuple on index e
     */
    Tuple<Integer, Integer> edge(int e){
        return edges.get(e);
    }

    /**
     * @return the tiles
     */
    public List<DirectionOrientedTile> getTiles() {
        return tiles;
    }

    /**
     * @return the edges
     */
    public List<Tuple<Integer, Integer>> getEdges() {
        return edges;
    }

    /**
     * @param index the index of the direction to query
     * @return the direction as a Vector
     */
    Vector2D getDirection(int index){
        return new Vector2D(this.ux[index], this.uy[index]);
    }
}
