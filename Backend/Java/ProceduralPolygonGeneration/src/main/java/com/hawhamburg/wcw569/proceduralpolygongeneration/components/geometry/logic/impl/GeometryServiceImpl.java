package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.api.FrontendAdapter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.EdgeChainRepresentation.DirectEdgeRepresentation;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.EdgeChainRepresentation.EdgeChainRepresentation;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.api.GeometryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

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

        //PolygonRepresentation representation = new TestRepresentation(halfEdgeMeshDTO);
        EdgeChainRepresentation representation = new DirectEdgeRepresentation(HalfEdgeMesh.fromDTO(halfEdgeMeshDTO));
        return representation.decode(representation.getRepresentation()).toDTO();
    }
}
