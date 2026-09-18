package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.NeighbourEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.TileEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.Tileset;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.repo.TilesetRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.NeighbourService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.TileService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.TilesetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implementation of TilesetService. Orchestrates TileService and NeighbourService
 */
@Service
class TilesetServiceImpl implements TilesetService {
    private final TilesetRepository tilesetRepository;
    private final NeighbourService neighbourService;
    private final TileService tileService;

    @Autowired
    public TilesetServiceImpl(TilesetRepository tilesetRepository, NeighbourService neighbourService, TileService tileService) {
        this.tilesetRepository = tilesetRepository;
        this.neighbourService = neighbourService;
        this.tileService = tileService;
    }

    @Override
    public List<Tileset> getTilesets() {
        return this.tilesetRepository.findAll();
    }

    @Override
    public Tileset getTileset(String name) {
        return this.tilesetRepository.getTilesetByName(name);
    }

    @Override
    public void storeTileset(Tileset tileset, List<String> tiles, Map<String, Set<String>> neighbours) {
        Set<NeighbourEntity> neighbourSet = new HashSet<>();

        for (String left : neighbours.keySet()) {
            for (String right : neighbours.get(left)) {
                this.neighbourService.addNeighbourTo(left, right, tileset.getName());
            }
            neighbourSet.add(this.neighbourService.getOrCreateNeighbour(left, tileset.getName()));
        }

        Set<TileEntity> tileEntities = tiles.stream().map(t -> this.tileService.getTileEntity(t, tileset.getName())).collect(Collectors.toSet());

        tileset.setTiles(tileEntities);
        tileset.setNeighbors(neighbourSet);
        this.tilesetRepository.save(tileset);
    }
}
