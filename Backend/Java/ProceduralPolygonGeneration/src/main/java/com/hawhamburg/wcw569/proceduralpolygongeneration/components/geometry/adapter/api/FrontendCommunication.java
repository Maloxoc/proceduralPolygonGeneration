package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.api;

import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * Default class for Backend -> Frontend Communication
 */
public abstract class FrontendCommunication extends TextWebSocketHandler {
    /**
     * Sends a test message to the Frontend
     * @param id the Message to respond to
     */
    public abstract void sendTestConnection(int id);
}
