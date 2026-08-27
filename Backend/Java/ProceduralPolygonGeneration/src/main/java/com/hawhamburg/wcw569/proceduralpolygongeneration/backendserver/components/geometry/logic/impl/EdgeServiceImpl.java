package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.dataaccess.entity.Edge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.dataaccess.repo.EdgeRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.EdgeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementation of EdgeService
 */
@Service
@Slf4j
public class EdgeServiceImpl implements EdgeService {
    private EdgeRepository edgeRepository;

    @Autowired
    public void setEdgeRepository(EdgeRepository edgeRepository) {
        this.edgeRepository = edgeRepository;
    }

    @Override
    public List<Edge> getAllEdges() {
        log.info("Retrieving all edges");
        return this.edgeRepository.findAll();
    }

    @Override
    public boolean registerEdge(Edge edge) {
        log.info("Registering edge {}", edge);

        if (this.edgeRepository.existsByDirectionXAndDirectionYAndLength(edge.getDirectionX(), edge.getDirectionY(), edge.getLength())) {
            log.info("Edge {} already exists", edge);
            return false;
        }

        this.edgeRepository.save(edge);
        return true;
    }

    @Override
    public void deleteAllEdges() {
        this.edgeRepository.deleteAll();
    }
}
