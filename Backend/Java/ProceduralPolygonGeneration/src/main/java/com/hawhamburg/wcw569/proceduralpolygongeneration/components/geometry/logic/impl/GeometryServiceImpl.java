package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.api.FrontendAdapter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeVertexDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.api.GeometryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

/**
 * Implementation for GeometryService
 */
@Service
@Slf4j
public class GeometryServiceImpl implements GeometryService {
    private final FrontendAdapter frontendAdapter;

    public GeometryServiceImpl(FrontendAdapter frontendAdapter) {
        this.frontendAdapter = frontendAdapter;
    }

    @Override
    public void testConnection(int responseID) {
        log.info("INCOMING CONNECTION SUCCESSFULLY RECEIVED WITH RESPONSE ID: {}", responseID);
        frontendAdapter.testConnection(responseID);
    }

    @Override
    public HalfEdgeMeshDTO transformHalfEdgeMesh(HalfEdgeMeshDTO halfEdgeMeshDTO) {
        log.info("Transforming Half Edge Mesh");
        HalfEdgeMeshDTO out = new HalfEdgeMeshDTO();
        out.getEdges().addAll(halfEdgeMeshDTO.getEdges());
        out.getPolygons().addAll(halfEdgeMeshDTO.getPolygons());

        out.getVertices().addAll(
                halfEdgeMeshDTO.getVertices().stream().
                        map((vertex) -> {
                            HalfEdgeVertexDTO v = new HalfEdgeVertexDTO();
                            v.setX(vertex.getY());
                            v.setY(vertex.getX());
                            v.setRepresentationalEdgeIndex(vertex.getRepresentationalEdgeIndex());
                            return v;
                        }
                        ).toList());

        return out;
    }
}
