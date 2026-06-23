package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.api.FrontendCommunication;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.common.OutgoingCommand;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.common.OutgoingCommandType;
import jakarta.annotation.PreDestroy;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Service
public class FrontendCommunicationImpl extends FrontendCommunication {
    private static final Logger log = LoggerFactory.getLogger(FrontendCommunicationImpl.class);
    private WebSocketSession session;
    private final ObjectMapper serializer = new ObjectMapper();


    @Override
    public void sendTestConnection(int id) {
        log.info("TESTING CONNECTION WITH ID {}", id);
        if (session == null){
            log.error("NO SESSION HAS CONNECTED YET");
        }
        else {
            try {
                OutgoingCommand command;
                if (id % 2 == 1){
                    command = new OutgoingCommand(id, OutgoingCommandType.TEST);
                }
                else{
                    command = new OutgoingCommand(id, OutgoingCommandType.DISPLAY);
                }

                session.sendMessage(createBinaryMessage(command));
            } catch (IOException e) {
                log.error("ERROR SENDING MESSAGE", e);
            }
        }
    }

    /**
     * creates a Binary representation of a Warning using MessagePack
     * @param out the command to pack
     */
    private BinaryMessage createBinaryMessage(OutgoingCommand out) {
        byte[] bytes = serializer.writeValueAsBytes(out);
        return new BinaryMessage(bytes);
    }

    /**
     * Handles what to do, when a connection was established
     * @param session the established connection
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        log.info("Establishing WebSocket Connection to {}", session.getId());
        if (this.session != null && this.session.isOpen()) {
            log.warn("Overwriting WebSocket Connection!");
            try {
                this.session.close();
            } catch (IOException e) {
                throw new RuntimeException("FAILED TO CLOSE WEBSOCKET CONNECTION %s, REASON:\n".formatted(this.session.getId()) + e);
            }
        }

        this.session = session;
    }

    /**
     * Handles what to do, when a connection was closed
     * @param session the closed connection
     * @param status the last status of the connection
     */
    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session, @NonNull CloseStatus status) {
        log.info("Closed WebSocket Connection to {}, status: {}", session.getId(),  status);
        this.session = null;
    }

    /**
     * closes all active Websocket connections gracefully before the system shuts down
     * @throws IOException if an error occurs during closure
     */
    @PreDestroy
    private void shutdown() throws IOException {
        if (session != null && session.isOpen()) {
            log.info("Shutting down WebSocket Connection");
            TextMessage shutdownMessage = new TextMessage("server shutting down");
            session.sendMessage(shutdownMessage);
            session.close(CloseStatus.NORMAL);
        }
    }
}
