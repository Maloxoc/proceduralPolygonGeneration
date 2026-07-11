package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.facade.api;

/**
 * API for exposed Geometry Tasks
 */
public interface GeometryFacade {
    /**
     * invokes a WebSocket Message to test the connection
     * TODO remove
     * @param responseID the Message to respond to
     */
    @SuppressWarnings("unused")
    void testConnection(int responseID);
}
