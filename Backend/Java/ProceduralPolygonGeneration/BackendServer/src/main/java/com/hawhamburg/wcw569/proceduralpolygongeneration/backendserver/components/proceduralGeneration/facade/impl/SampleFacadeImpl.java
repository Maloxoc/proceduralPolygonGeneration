package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype.ImagePresetDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype.SampleDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype.TilesetDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.exception.SampleWithNameAlreadyExistsException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.api.AvailableImageFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.api.SampleFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.SampleService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.api.TilesetFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of SampleFacade. Exposes Endpoints for Sample-related Tasks
 */
@Slf4j
@RestController
@RequestMapping("/samples")
class SampleFacadeImpl implements SampleFacade {
    private final SampleService sampleService;
    private final AvailableImageFacade availableImageFacade;
    private final TilesetFacade tilesetFacade;

    @Autowired
    public SampleFacadeImpl(SampleService sampleService, AvailableImageFacade availableImageFacade, TilesetFacade tilesetFacade) {
        this.sampleService = sampleService;
        this.availableImageFacade = availableImageFacade;
        this.tilesetFacade = tilesetFacade;
    }


    @Override
    @GetMapping
    public List<SampleDTO> getSamples() {
        return this.sampleService.getSamples().stream().map(SampleDTO::new).toList();
    }

    @Override
    @PostMapping(path = "/add")
    public boolean storeSample(@RequestBody SampleDTO sample) throws SampleWithNameAlreadyExistsException {
        log.info("Storing sample {}", sample.getSampleName());
        if (this.sampleService.existsSample(sample.getSampleName())) throw new SampleWithNameAlreadyExistsException(sample.getSampleName());
        SampleEntity sampleEntity = sample.toSampleEntity();
        sampleEntity.setDeletable(true);
        this.sampleService.addSample(sampleEntity);
        this.sampleService.storeSample(sampleEntity);
        return true;
    }

    @Override
    @DeleteMapping(path = "delete")
    public boolean deleteSample(@RequestBody String sampleName) {
        return this.sampleService.deleteSample(sampleName);
    }

    @Override
    @GetMapping(path = "presets")
    public List<ImagePresetDTO> getImagePresets() {
        List<String> standalone = this.availableImageFacade.getStandaloneImageNames();
        List<TilesetDTO> tilesets = this.tilesetFacade.getTilesets();

        List<ImagePresetDTO> presets = new ArrayList<>();
        for (TilesetDTO tileset : tilesets) {
            ImagePresetDTO presetDTO = new ImagePresetDTO();
            presetDTO.setPresetName(tileset.getTilesetName());
            presetDTO.setStandalone(false);
            presets.add(presetDTO);
        }

        for (String imageName : standalone) {
            ImagePresetDTO presetDTO = new ImagePresetDTO();
            presetDTO.setPresetName(imageName);
            presetDTO.setStandalone(true);
            presets.add(presetDTO);
        }

        return presets;
    }

    /**
     * Handles SampleWithNameAlreadyExistsExceptions.
     * @param e the exception
     * @return false
     */
    @ExceptionHandler(SampleWithNameAlreadyExistsException.class)
    public boolean handleSampleWithNameAlreadyExistsException(SampleWithNameAlreadyExistsException e) {
        log.error(e.getMessage());
        return false;
    }
}
