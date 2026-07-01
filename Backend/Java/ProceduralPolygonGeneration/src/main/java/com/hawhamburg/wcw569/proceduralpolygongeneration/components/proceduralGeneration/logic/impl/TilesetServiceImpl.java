package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype.TilesetDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.NeighbourEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.TileEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Tileset;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.repo.TilesetRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.NeighbourService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.TileService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.TilesetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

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
        return tilesetRepository.findAll();
    }

    @Override
    public Tileset getTileset(String name) {
        return tilesetRepository.getTilesetByName(name);
    }

    @Override
    public void storeTileset(TilesetDTO tileset, List<String> tiles, Map<String, List<String>> neighbours) {
        Tileset tilesetEntity = new Tileset();
        tilesetEntity.setName(tileset.getTilesetName());
        tilesetEntity.setUniqueField(tilesetEntity.isUniqueField());

        Set<NeighbourEntity> neighbourSet = new HashSet<>();

        for (String left : neighbours.keySet()) {
            for (String right : neighbours.get(left)) {
                neighbourService.addNeighbourTo(left, right, tileset.getTilesetName());
            }
            neighbourSet.add(neighbourService.getOrCreateNeighbour(left, tileset.getTilesetName()));
        }

        Set<TileEntity> tileEntities = tiles.stream().map(t -> tileService.getTileEntity(t, tileset.getTilesetName())).collect(Collectors.toSet());

        tilesetEntity.setTiles(tileEntities);
        tilesetEntity.setNeighbors(neighbourSet);
        tilesetRepository.save(tilesetEntity);
    }
}
