package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.api;

/**
 * API for Backend -> Frontend-communication.
 */
public interface FrontendAdapter {

    /**
     * sends a "test" message to the frontend with a response ID
     * @param responseID the ID of the request to respond to
     */
    void testConnection(int responseID);
}
