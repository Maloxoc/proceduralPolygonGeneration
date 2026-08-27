package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.TileEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.repo.TileRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.TileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Implementation of TileService
 */
@Service
class TileServiceImpl implements TileService {
    private final TileRepository tileRepository;

    @Autowired
    public TileServiceImpl(TileRepository tileRepository) {
        this.tileRepository = tileRepository;
    }

    @Override
    public TileEntity getTileEntity(String name, String parentName) {
        return this.tileRepository.findByTileNameAndParentName(name, parentName);
    }

    @Override
    public boolean existsTileEntity(String name, String parentName) {
        return this.tileRepository.existsByTileNameAndParentName(name, parentName);
    }

    @Override
    public void createTileEntity(TileEntity tileEntity) {
        if (!existsTileEntity(tileEntity.getTileName(), tileEntity.getParentName())) {
            this.tileRepository.save(tileEntity);
        }
    }
}
