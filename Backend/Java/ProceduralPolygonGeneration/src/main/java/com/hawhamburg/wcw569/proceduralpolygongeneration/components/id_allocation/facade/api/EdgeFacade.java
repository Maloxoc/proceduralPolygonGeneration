package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.facade.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.common.datatype.EdgeDTO;

import java.util.List;

/**
 * API for exposed Edge-related Tasks
 */
public interface EdgeFacade {

    /**
     * returns all known edge.
     * @return a list of all known edges as DTOs
     */
    @SuppressWarnings("unused")     //Is being used despite Suppression
    List<EdgeDTO> getAllEdges();

    /**
     * tries to register a new edge, if it does not already exist
     * @param edgeDTO the Edge to register
     * @return true, if the edge was registered successfully
     */
    @SuppressWarnings("unused")     //Is being used despite Suppression
    boolean registerEdge(EdgeDTO edgeDTO);
}
