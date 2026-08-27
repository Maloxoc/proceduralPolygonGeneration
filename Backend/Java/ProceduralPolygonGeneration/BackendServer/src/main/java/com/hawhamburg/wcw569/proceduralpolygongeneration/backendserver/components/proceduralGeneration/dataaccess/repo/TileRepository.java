package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.TileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data-access-layer for Tiles. Is a JPA Repository.
 */
public interface TileRepository extends JpaRepository<TileEntity, Integer> {

    /**
     * searches for a tile by its name and its parents name
     * @param name the name
     * @param parentName its parents name (if part of a tileset)
     * @return the tile if it exists, null otherwise
     */
    TileEntity findByTileNameAndParentName(String name, String parentName);

    /**
     * checks, if a tile exists
     * @param tileName the name to look for
     * @param parentName its parents name
     * @return true if exists, false otherwise
     */
    boolean existsByTileNameAndParentName(String tileName, String parentName);
}
