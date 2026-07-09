package com.hawhamburg.wcw569.proceduralpolygongeneration.components.idservice.logic;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity.Edge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.repo.EdgeRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.logic.api.EdgeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


@SpringBootTest
public class EdgeServiceImplTests {
    private final EdgeService edgeService;
    private final EdgeRepository edgeRepository;

    @Autowired
    EdgeServiceImplTests(EdgeService edgeService, EdgeRepository edgeRepository) {
        this.edgeService = edgeService;
        this.edgeRepository = edgeRepository;
    }

    @BeforeEach
    void init() {
        edgeRepository.deleteAll();
    }

    @Test
    void whenNewEdgeWithinThresholdThenDoNothing() {
        double threshold = Edge.equalThreshold;
        int testsWithEqualEdges = 1000;

        double dirX = 50;
        double dirY = 50;

        int edgesAdded = 0;
        // Try adding a few edges within the lower and upper bounds of threshold
        for (int i = 0; i <= testsWithEqualEdges; i++) {
            double offset = (testsWithEqualEdges - (testsWithEqualEdges / 2.0)) * threshold / testsWithEqualEdges;
            Edge edge = new Edge(0, 0, dirX + offset, dirY + offset);
            if (edgeService.registerEdge(edge)) edgesAdded++;
        }

        assertEquals(1, edgesAdded);

        Edge edge = new Edge(0, 0, -dirX, -dirY);
        assertTrue(edgeService.registerEdge(edge));

        assertEquals(2, edgeService.getAllEdges().size());
    }
}
