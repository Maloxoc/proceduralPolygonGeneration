package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype.SampleDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.api.SampleFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.SampleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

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
    public boolean storeSample(SampleDTO sample) {
        if (sampleService.existsSample(sample.getSampleName())) return false;
        sampleService.storeSample(sample);
        return true;
    }


}
