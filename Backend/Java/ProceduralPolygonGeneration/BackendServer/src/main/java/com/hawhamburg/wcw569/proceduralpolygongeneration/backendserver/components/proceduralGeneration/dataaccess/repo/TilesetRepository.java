package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.Tileset;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data-access-layer for Tilesets. Is a JPA Repository.
 */
public interface TilesetRepository extends JpaRepository<Tileset, Long> {
    /**
     * searches for a tileset by its name
     * @param name the name
     * @return the tileset if it exists, null otherwise
     */
    Tileset getTilesetByName(String name);
}
