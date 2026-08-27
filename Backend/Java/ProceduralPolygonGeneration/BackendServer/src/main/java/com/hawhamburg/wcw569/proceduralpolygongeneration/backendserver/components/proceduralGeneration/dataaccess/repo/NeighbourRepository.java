package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.NeighbourEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data-access-layer for NeighbourEntity. Is a JPA Repository.
 */
public interface NeighbourRepository extends JpaRepository<NeighbourEntity, String> {

    /**
     * checks, if an image with name and parentName exists
     * @param name the name of the image
     * @param parentName the parent of the image (if it is part of a tileset)
     * @return true, if exists, false otherwise
     */
    boolean existsByNameAndParentName(String name, String parentName);

    /**
     * returns a Neighbor by its name and its parents name
     * @param name the name
     * @param parentName its parents name
     * @return the entity, if it exists, null otherwise
     */
    NeighbourEntity getNeighbourEntityByNameAndParentName(String name, String parentName);
}
