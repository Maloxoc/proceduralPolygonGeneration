package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype.SampleDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.api.SampleFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.SampleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/samples")
class SampleFacadeImpl implements SampleFacade {
    private final SampleService sampleService;

    @Autowired
    public SampleFacadeImpl(SampleService sampleService) {
        this.sampleService = sampleService;
    }


    @Override
    @GetMapping
    public List<SampleDTO> getSamples() {
        return sampleService.getSamples().stream().map(SampleDTO::new).toList();
    }

    @Override
    @PostMapping(path = "/add")
    public boolean storeSample(@RequestBody SampleDTO sample) {
        log.info("Storing sample {}", sample.getSampleName());
        if (sampleService.existsSample(sample.getSampleName())) return false;
        Sample sampleEntity = sample.toSampleEntity();
        sampleEntity.setDeletable(true);
        sampleService.addSample(sampleEntity);
        sampleService.storeSample(sampleEntity);
        return true;
    }

    @Override
    @DeleteMapping(path = "delete/{sampleName}")
    public boolean deleteSample(@PathVariable String sampleName) {
        return sampleService.deleteSample(sampleName);
    }


}
