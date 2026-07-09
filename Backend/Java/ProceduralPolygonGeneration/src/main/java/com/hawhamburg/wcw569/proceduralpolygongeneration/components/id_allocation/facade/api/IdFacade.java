package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.facade.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity.EdgeDTO;

import java.util.List;

public interface IdFacade {
    @SuppressWarnings("unused")
    List<EdgeDTO> getAllEdges();

    @SuppressWarnings("unused")
    boolean registerEdge(EdgeDTO edgeDTO);
}
