package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Tileset;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TilesetRepository extends JpaRepository<Tileset, Long> {
    Tileset getTilesetByName(String name);
}
