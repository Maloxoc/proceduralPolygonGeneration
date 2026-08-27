package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype.TilesetDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.facade.api.TilesetFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.TilesetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * Implementation of TilesetFacade. Exposes endpoints for Tileset-related tasks
 */
@RestController
@RequestMapping("/tilesets")
class TilesetFacadeImpl implements TilesetFacade {
    private final TilesetService tilesetService;

    @Autowired
    public TilesetFacadeImpl(TilesetService tilesetService) {
        this.tilesetService = tilesetService;
    }

    @Override
    @GetMapping
    public List<TilesetDTO> getTilesets() {
        return this.tilesetService.getTilesets().stream().map(s -> new TilesetDTO(s.getName(), s.isUniqueField())).toList();
    }
}
