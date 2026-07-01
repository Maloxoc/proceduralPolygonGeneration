package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.TileEntity;

public interface TileService {
    TileEntity getTileEntity(String name, String parentName);
    boolean existsTileEntity(String name, String parentName);
    void createTileEntity(TileEntity tileEntity);
}
