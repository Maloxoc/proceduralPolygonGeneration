package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.repo.SampleRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.SampleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementation of SampleService
 */
@Slf4j
@Service
class SampleServiceImpl implements SampleService {
    private final SampleRepository sampleRepository;

    @Autowired
    public SampleServiceImpl(SampleRepository repo) {
        this.sampleRepository = repo;
    }

    @Override
    public List<SampleEntity> getSamples() {
        return this.sampleRepository.findAll();
    }

    @Override
    public boolean existsSample(String sampleName) {
        return this.sampleRepository.existsSampleBySampleName(sampleName);
    }

    @Override
    public void addSample(SampleEntity sample) {
        if (existsSample(sample.getSampleName())){
            int count = 0;
            do {
                sample.setSampleName(sample.getSampleName() + count);
            } while (existsSample(sample.getSampleName() +  count++));
        }

        this.sampleRepository.save(sample);
    }
}
