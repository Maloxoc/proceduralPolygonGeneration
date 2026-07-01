package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.NeighbourEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NeighbourRepository extends JpaRepository<NeighbourEntity, String> {
    boolean existsByNameAndParentName(String name, String parentName);
    NeighbourEntity getNeighbourEntityByNameAndParentName(String name, String parentName);
}
