package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity.Edge;

import java.util.List;

public interface IdService {
    List<Edge> getAllEdges();
    boolean registerEdge(Edge edge);
}
