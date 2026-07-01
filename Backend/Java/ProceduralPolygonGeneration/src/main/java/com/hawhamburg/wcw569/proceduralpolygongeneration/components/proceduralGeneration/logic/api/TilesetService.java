package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype.TilesetDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Tileset;

import java.util.List;
import java.util.Map;

public interface TilesetService {
    List<Tileset> getTilesets();
    Tileset getTileset(String name);
    void storeTileset(TilesetDTO tileset, List<String> tiles, Map<String, List<String>> neighbours);
}
