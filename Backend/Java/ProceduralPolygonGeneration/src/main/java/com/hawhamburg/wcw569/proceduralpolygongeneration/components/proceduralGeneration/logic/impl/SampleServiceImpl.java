package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype.SampleDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.repo.SampleRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.SampleService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.helpers.TypeConverter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.Model;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
class SampleServiceImpl implements SampleService {
    private final SampleRepository sampleRepository;

    @Autowired
    public SampleServiceImpl(SampleRepository repo) {
        this.sampleRepository = repo;
    }

    @Override
    public List<Sample> getSamples() {
        return sampleRepository.findAll();
    }

    @Override
    public Sample getSample(String sampleName) {
        return sampleRepository.findBySampleName(sampleName);
    }

    @Override
    public boolean existsSample(String sampleName) {
        return sampleRepository.existsSampleBySampleName(sampleName);
    }

    @Override
    public void storeSample(SampleDTO sample) {
        Sample sampleEntity = new Sample();
        sampleEntity.setName(sample.getName());
        sampleEntity.setN(sample.getN());
        sampleEntity.setSize(sample.getSize());
        sampleEntity.setHeight(sample.getHeight());
        sampleEntity.setWidth(sample.getWidth());
        sampleEntity.setSymmetry(sample.getSymmetry());
        sampleEntity.setSeed(sample.getSeed());
        sampleEntity.setSampleLimit(sample.getLimit());
        sampleEntity.setPeriodic(sample.isPeriodic());
        sampleEntity.setPeriodicInput(sample.isPeriodicInput());
        sampleEntity.setGround(sample.isGround());
        sampleEntity.setBlackBackground(sample.isBlackBackground());
        sampleEntity.setModelType(TypeConverter.convert(sample.getModelType(), Model.Available.OVERLAPPING));
        sampleEntity.setHeuristic(TypeConverter.convert(sample.getHeuristic(), Heuristic.ENTROPY));

        if (!existsSample(sample.getSampleName())) sampleEntity.setSampleName(sample.getSampleName());
        else {
            int count = 0;
            do {
                sampleEntity.setSampleName(sample.getSampleName() + count);
            } while (existsSample(sample.getSampleName() +  count++));
        }

        sampleRepository.save(sampleEntity);
    }
}
