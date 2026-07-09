package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.facade.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.common.datatype.EdgeDTO;

import java.util.List;

public interface EdgeFacade {
    @SuppressWarnings("unused")
    List<EdgeDTO> getAllEdges();

    @SuppressWarnings("unused")
    boolean registerEdge(EdgeDTO edgeDTO);
}
