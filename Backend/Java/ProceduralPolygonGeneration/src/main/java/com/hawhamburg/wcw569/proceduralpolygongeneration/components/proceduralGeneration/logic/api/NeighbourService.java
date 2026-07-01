package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.NeighbourEntity;

public interface NeighbourService {
    NeighbourEntity getOrCreateNeighbour(String name, String parentName);
    void addNeighbourTo(String name, String neighbour, String parentName);
}
