package com.hawhamburg.wcw569.proceduralpolygongeneration.config;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.api.FrontendCommunication;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.common.SupportedProtocols;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.util.List;

/**
 * Sets up the correct WebSocket configuration
 */
@Configuration
@EnableWebSocket
class WebSocketConfiguration implements WebSocketConfigurer {
    public static String registerEndpoint = "ws/backToFront";
    private static final HandshakeHandler handshakeHandler = new HandshakeHandler();
    private final FrontendCommunication frontendCommunication;

    @Autowired
    WebSocketConfiguration(FrontendCommunication frontendCommunication) {
        this.frontendCommunication = frontendCommunication;
    }

    /**
     * registers all known endpoints for websocket connections
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(frontendCommunication, registerEndpoint)
                .setHandshakeHandler(handshakeHandler)
                .setAllowedOrigins("*");
    }

    /**
     * Negotiates, which protocol to use
     */
    private static class HandshakeHandler extends DefaultHandshakeHandler {

        /**
         * Selects the first matching subprotocol chosen from {@link SupportedProtocols}
         * @param requestedProtocols the requested subprotocols
         * @param webSocketHandler ?
         * @return the selected protocols as String
         */
        @Override
        protected String selectProtocol(List<String> requestedProtocols, @NonNull WebSocketHandler webSocketHandler) {
            for (String protocol : requestedProtocols) {
                if (isSupported(protocol)) return protocol.toLowerCase();
            }
            return super.selectProtocol(requestedProtocols, webSocketHandler);
        }

        /**
         * returns, if a protocol is supported. If the "any" protocol is specified, true is returned
         * @param protocol the protocol to check
         * @return true, if protocols is supported, false otherwise
         */
        private static boolean isSupported(String protocol) {
            protocol = protocol.toLowerCase();

            if (protocol.equals("any")) return true;
            for (SupportedProtocols supportedProtocol : SupportedProtocols.values()) {
                if (supportedProtocol.name().equals(protocol)) return true;
            }

            return false;
        }
    }
}
