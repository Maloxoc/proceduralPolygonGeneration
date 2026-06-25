package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.dataaccess.entity.Edge;

import java.util.List;

public interface IdService {
    List<Edge> getAllEdges();
    void registerEdge(Edge edge);
}
