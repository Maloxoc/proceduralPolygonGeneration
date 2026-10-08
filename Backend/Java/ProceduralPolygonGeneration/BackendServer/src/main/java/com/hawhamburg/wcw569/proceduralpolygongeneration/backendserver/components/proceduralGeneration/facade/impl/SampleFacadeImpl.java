package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype.SelectableDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype.SampleDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype.TilesetDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.exception.SampleWithNameAlreadyExistsException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.repo.ImagePresetRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.api.SampleFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.api.TilesetFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.SampleService;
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
    private final TilesetFacade tilesetFacade;
    private final ImagePresetRepository imagePresetRepository;

    @Autowired
    public SampleFacadeImpl(SampleService sampleService, TilesetFacade tilesetFacade, ImagePresetRepository imagePresetRepository) {
        this.sampleService = sampleService;
        this.tilesetFacade = tilesetFacade;
        this.imagePresetRepository = imagePresetRepository;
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
    public List<SelectableDTO> getImagePresets() {
        List<String> standalonePresets = this.imagePresetRepository.findAllAsNames();
        List<TilesetDTO> tilesets = this.tilesetFacade.getTilesets();

        List<SelectableDTO> presets = new ArrayList<>();
        for (TilesetDTO tileset : tilesets) {
            SelectableDTO presetDTO = new SelectableDTO();
            presetDTO.setSelectableName(tileset.getTilesetName());
            presetDTO.setTileset(true);
            presets.add(presetDTO);
        }

        for (String imageName : standalonePresets) {
            SelectableDTO presetDTO = new SelectableDTO();
            presetDTO.setSelectableName(imageName);
            presetDTO.setTileset(false);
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
