package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.api;

import org.springframework.web.socket.handler.TextWebSocketHandler;

public abstract class FrontendCommunication extends TextWebSocketHandler {
    public abstract void sendTestConnection(int id);
}
