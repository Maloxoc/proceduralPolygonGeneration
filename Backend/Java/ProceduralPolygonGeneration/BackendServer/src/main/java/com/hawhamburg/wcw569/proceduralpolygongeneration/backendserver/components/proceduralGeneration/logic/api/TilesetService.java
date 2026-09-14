package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.Tileset;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * API for tileset-related tasks
 */
public interface TilesetService {

    /**
     * queries all tilesets
     * @return a list of all tilesets
     */
    List<Tileset> getTilesets();

    /**
     * queries a tileset with a specified name
     * @param name the tileset to query
     * @return the tileset if it exists, null otherwise
     */
    Tileset getTileset(String name);

    /**
     * Stores a new tileset to the DB
     * @param tileset the Tileset to store
     * @param tiles its tiles
     * @param neighbours the tilesets neighbor-definition
     */
    void storeTileset(Tileset tileset, List<String> tiles, Map<String, Set<String>> neighbours);
}
