package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.facade.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.dataaccess.entity.Edge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.dataaccess.entity.EdgeDTO;

import java.util.List;

public interface IdFacade {
    @SuppressWarnings("unused")
    List<EdgeDTO> getAllEdges();
    void registerEdge(EdgeDTO edgeDTO);
}
