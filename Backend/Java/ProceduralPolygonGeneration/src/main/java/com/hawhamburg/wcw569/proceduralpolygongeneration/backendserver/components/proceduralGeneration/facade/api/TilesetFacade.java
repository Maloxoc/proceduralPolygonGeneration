package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype.TilesetDTO;

import java.util.List;
/**
 * API for exposed tileset-related tasks
 */
public interface TilesetFacade {
    /**
     * queries all known tilesets
     * @return a list of all known tilesets
     */
    @SuppressWarnings("unused")     //used despite suppression
    List<TilesetDTO> getTilesets();
}
