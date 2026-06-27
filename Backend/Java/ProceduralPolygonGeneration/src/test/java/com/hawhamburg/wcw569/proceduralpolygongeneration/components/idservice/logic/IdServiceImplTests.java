package com.hawhamburg.wcw569.proceduralpolygongeneration.components.idservice.logic;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.dataaccess.entity.Edge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.dataaccess.repo.EdgeRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.logic.api.IdService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


@SpringBootTest
public class IdServiceImplTests {
    private final IdService idService;
    private final EdgeRepository edgeRepository;

    @Autowired
    IdServiceImplTests(IdService idService, EdgeRepository edgeRepository) {
        this.idService = idService;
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
            if (idService.registerEdge(edge)) edgesAdded++;
        }

        assertEquals(1, edgesAdded);

        Edge edge = new Edge(0, 0, -dirX, -dirY);
        assertTrue(idService.registerEdge(edge));

        assertEquals(2, idService.getAllEdges().size());
    }
}
