package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.ImagePreset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Data-access-layer for Images. Is a JPA Repository.
 */
public interface ImagePresetRepository extends JpaRepository<ImagePreset, Long> {
    /**
     * retrieves all names of each known entry
     * @return a list of all known images' names
     */
    @Query("SELECT preset.name FROM ImagePreset preset")
    List<String> findAllAsNames();
}
