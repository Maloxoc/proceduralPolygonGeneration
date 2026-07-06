package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Sample;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SampleRepository extends JpaRepository<Sample, Long> {
    Sample findBySampleName(String name);
    boolean existsSampleBySampleName(String sampleName);

    @Query("SELECT e.deletable FROM Sample e WHERE e.sampleName = :sampleNameVal")
    boolean isDeletableBySampleName(@Param("sampleNameVal") String sampleName);
}
