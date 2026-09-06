package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Data-access-layer for Samples. Is a JPA Repository.
 */
public interface SampleRepository extends JpaRepository<SampleEntity, Long> {
    /**
     * searches for a sample by its name
     * @param name the name to look for
     * @return the sample, if it exists, null otherwise
     */
    SampleEntity findBySampleName(String name);

    /**
     * checks, if the sample exists
     * @param sampleName the name too look for
     * @return true, if exists, false otherwise
     */
    boolean existsSampleBySampleName(String sampleName);

    /**
     * Checks if the Sample is deletable
     * @param sampleName the name to look for
     * @return true, if the deletable field is set to true, false otherwise
     */
    @Query("SELECT e.deletable FROM SampleEntity e WHERE e.sampleName = :sampleNameVal")
    boolean isDeletableBySampleName(@Param("sampleNameVal") String sampleName);
}
