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
     * checks, if the sample exists
     * @param sampleName the name too look for
     * @return true, if exists, false otherwise
     */
    boolean existsSampleBySampleName(String sampleName);
}
