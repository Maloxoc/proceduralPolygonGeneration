package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.NeighbourEntity;

/**
 * API for Neighbor-related tasks
 */
public interface NeighbourService {
    /**
     * Queries or creates a Neighbor-Entity
     * @param name the name of the entity
     * @param parentName the name of its parent
     * @return the queried or created entity
     */
    NeighbourEntity getOrCreateNeighbour(String name, String parentName);

    /**
     * Inserts a neighbor with to the specified neighbor
     * @param name the new neighbors name
     * @param neighbour the neighbor-entity getting a new neighbor
     * @param parentName both neighbors parents name
     */
    void addNeighbourTo(String name, String neighbour, String parentName);
}
