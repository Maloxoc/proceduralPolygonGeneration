package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype.ImagePresetDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype.SampleDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Image;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Tileset;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.api.SampleFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.ImageStoreService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.SampleService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.TilesetService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/samples")
class SampleFacadeImpl implements SampleFacade {
    private final SampleService sampleService;
    private final ImageStoreService imageStoreService;
    private final TilesetService tilesetService;

    @Autowired
    public SampleFacadeImpl(SampleService sampleService, ImageStoreService imageStoreService, TilesetService tilesetService) {
        this.sampleService = sampleService;
        this.imageStoreService = imageStoreService;
        this.tilesetService = tilesetService;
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
    @DeleteMapping(path = "delete")
    public boolean deleteSample(@RequestBody String sampleName) {
        return sampleService.deleteSample(sampleName);
    }

    @Override
    @GetMapping(path = "presets")
    public List<ImagePresetDTO> getImagePresets() {
        List<Image> standalone = imageStoreService.getStandaloneImages();
        List<Tileset> tilesets = tilesetService.getTilesets();

        List<ImagePresetDTO> presets = new ArrayList<>();
        for (Tileset tileset : tilesets) {
            ImagePresetDTO presetDTO = new ImagePresetDTO();
            presetDTO.setPresetName(tileset.getName());
            presetDTO.setStandalone(false);
            presets.add(presetDTO);
        }

        for (Image image : standalone) {
            ImagePresetDTO presetDTO = new ImagePresetDTO();
            presetDTO.setPresetName(image.getName());
            presetDTO.setStandalone(true);
            presets.add(presetDTO);
        }

        return presets;
    }


}
