package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.builder;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.DirectionOrientedTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.Tuple;

import java.util.List;

/**
 * A concrete drawing of a graph
 * @param tiles the vertices of the graph
 * @param positions the coordinates of each vertex (with the same index)
 * @param edges an indexed list of edges between each vertex
 */
public record GraphDrawing(List<DirectionOrientedTile> tiles, Vector2D[] positions, List<Tuple<Integer, Integer>> edges){}