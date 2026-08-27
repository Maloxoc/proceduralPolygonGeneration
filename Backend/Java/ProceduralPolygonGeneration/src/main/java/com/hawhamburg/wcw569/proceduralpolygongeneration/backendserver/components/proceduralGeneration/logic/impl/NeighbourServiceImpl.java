package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.NeighbourEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.repo.NeighbourRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.NeighbourService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Implementation of NeighbourService
 */
@Service
class NeighbourServiceImpl implements NeighbourService {
    private final NeighbourRepository neighbourRepository;

    @Autowired
    public NeighbourServiceImpl(NeighbourRepository neighbourRepository) {
        this.neighbourRepository = neighbourRepository;
    }

    @Override
    public NeighbourEntity getOrCreateNeighbour(String name, String tilesetName) {
        if (this.neighbourRepository.existsByNameAndParentName(name, tilesetName)){
            return this.neighbourRepository.getNeighbourEntityByNameAndParentName(name, tilesetName);
        } else{
            NeighbourEntity neighbourEntity = new NeighbourEntity();
            neighbourEntity.setName(name);
            neighbourEntity.setParentName(tilesetName);
            this.neighbourRepository.save(neighbourEntity);
            return neighbourEntity;
        }
    }

    @Override
    public void addNeighbourTo(String name, String neighbour, String tilesetName) {
        NeighbourEntity currentNeighbour = getOrCreateNeighbour(name, tilesetName);
        NeighbourEntity neighbourEntity = getOrCreateNeighbour(neighbour, tilesetName);
        currentNeighbour.getNeighbours().add(neighbourEntity);
        this.neighbourRepository.save(currentNeighbour);
    }
}
