package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.TileEntity;

/**
 * API for tile-related tasks
 */
public interface TileService {
    /**
     * queries the specified TileEntity
     * @param name the name of the entity
     * @param parentName the entities parents name
     * @return the entity if it exists, null otherwise
     */
    TileEntity getTileEntity(String name, String parentName);

    /**
     * checks if the specified TileEntity exists
     * @param name the name of the entity
     * @param parentName the entities parents name
     * @return true if the entity exists, false otherwise
     */
    boolean existsTileEntity(String name, String parentName);

    /**
     * stores a new tileEntity
     * @param tileEntity the entity to store
     */
    void createTileEntity(TileEntity tileEntity);
}
