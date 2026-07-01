package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.TileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TileRepository extends JpaRepository<TileEntity, Integer> {
    TileEntity findByTileNameAndParentName(String name, String parentName);
    boolean existsByTileNameAndParentName(String tileName, String parentName);
}
