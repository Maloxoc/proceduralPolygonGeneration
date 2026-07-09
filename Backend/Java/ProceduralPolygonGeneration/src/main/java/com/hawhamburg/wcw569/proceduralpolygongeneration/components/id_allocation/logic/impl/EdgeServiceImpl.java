package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity.Edge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.repo.EdgeRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.logic.api.EdgeService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EdgeServiceImpl implements EdgeService {
    private static final Logger log = LogManager.getLogger(EdgeServiceImpl.class);
    private EdgeRepository edgeRepository;

    @Autowired
    public void setEdgeRepository(EdgeRepository edgeRepository) {
        this.edgeRepository = edgeRepository;
    }

    @Override
    public List<Edge> getAllEdges() {
        log.info("Retrieving all edges");
        return edgeRepository.findAll();
    }

    @Override
    public boolean registerEdge(Edge edge) {
        log.info("Registering edge {}", edge);

        if (edgeRepository.existsSimilarEdge(edge.getDirectionX(), edge.getDirectionY(), edge.getLength(), Edge.equalThreshold)) {
            log.info("Edge {} already exists", edge);
            return false;
        }

        edgeRepository.save(edge);
        return true;
    }
}
