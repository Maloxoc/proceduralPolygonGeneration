package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethod;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethodSetter;

import java.util.HashMap;
import java.util.Map;

/**
 * Factory for generation of {@link IdTile} Entities
 */
@PublicClass
public class IdTileManager {
    private final Map<Long, IdTile> idTiles = new HashMap<>();

    /**
     * Creates a new Tile if not present before.
     * @param id the ID of the tile
     * @return the tile with the specified ID
     */
    @PublicMethod
    public IdTile getOrCreateTile(long id){
        this.idTiles.putIfAbsent(id, new IdTile(id));
        return this.idTiles.get(id);
    }

    /**
     * Adds a neighbor to a Tile
     * @param id the ID of the tile to add a neighbor to
     * @param neighbourId the ID of the neighbor
     * @param direction the direction in which the neighbor can be found.
     */
    @PublicMethod
    public void addNeighbourTo(long id, long neighbourId, Direction direction){
        IdTile currentTile = getOrCreateTile(id);
        IdTile neighbour = getOrCreateTile(neighbourId);
        currentTile.addNeighbour(direction, neighbour);
    }

    /**
     * Sets the weight of a specified tile
     * @param id the id of the tile to alter
     * @param weight the new weight
     */
    @PublicMethodSetter
    public void setWeight(long id, double weight){
        getOrCreateTile(id).setWeight(weight);
    }

    /**
     * The directions each {@link IdTile} can have a neighbor in.
     * They should be considered to be <br>
     *                  <code>
     *                          . 0 . <br>
     *                          3 C 1 <br>
     *                          . 2 . <br>
     *                  </code>
     * This lines up with the original implementation of {@link com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Model}
     */
    public enum Direction{
        UP,
        RIGHT,
        DOWN,
        LEFT
    }
}
