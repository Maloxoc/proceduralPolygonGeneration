package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype.SampleDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.exception.ImageNotAvailableException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.api.WFCFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.SampleService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.WFCService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.TypeConverter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.model.Model;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * Implementation of WFCFacade. Exposes endpoints for wfc related tasks
 */
@Slf4j
@RestController
@RequestMapping("/wfc")
public class WFCFacadeImpl implements WFCFacade {
    private final WFCService wfcService;
    private final SampleService sampleService;

    @Autowired
    public WFCFacadeImpl(WFCService wfcService, SampleService sampleService) {
        this.wfcService = wfcService;
        this.sampleService = sampleService;
    }

    @Override
    @GetMapping(
            value = "/generate/{sampleName}",
            produces = MediaType.IMAGE_PNG_VALUE
    )
    public @ResponseBody byte[] generateFromSample(@PathVariable String sampleName) throws ImageNotAvailableException{
        return this.wfcService.generationFromSample(this.sampleService.getSample(sampleName));
    }

    @Override
    @PostMapping(
            value = "/generate/fromSample",
            produces = MediaType.IMAGE_PNG_VALUE
    )
    public @ResponseBody byte[] generateFromSample(@RequestBody SampleDTO sampleDTO) {
        Sample sample = new Sample();
        sample.setName(sampleDTO.getName());
        sample.setSampleName(sampleDTO.getSampleName());
        sample.setN(sampleDTO.getN());
        sample.setSeed(sampleDTO.getSeed());
        sample.setSize(sampleDTO.getSize());
        sample.setWidth(sampleDTO.getWidth());
        sample.setHeight(sampleDTO.getHeight());
        sample.setGround(sampleDTO.isGround());
        sample.setPeriodic(sampleDTO.isPeriodic());
        sample.setPeriodicInput(sampleDTO.isPeriodicInput());
        sample.setBlackBackground(sampleDTO.isBlackBackground());
        sample.setSampleLimit(sampleDTO.getLimit());
        sample.setSymmetry(sampleDTO.getSymmetry());
        sample.setModelType(TypeConverter.convert(sampleDTO.getModelType(), Model.Available.OVERLAPPING));
        sample.setHeuristic(TypeConverter.convert(sampleDTO.getHeuristic(), Heuristic.ENTROPY));
        return this.wfcService.generationFromSample(sample);
    }

    /**
     * Handles ImageNotAvailableExceptions.
     * @param e the exception
     * @return false
     */
    @ExceptionHandler(ImageNotAvailableException.class)
    public boolean handleImageNotAvailableException(ImageNotAvailableException e) {
        log.warn(e.getMessage());
        return false;
    }
}
