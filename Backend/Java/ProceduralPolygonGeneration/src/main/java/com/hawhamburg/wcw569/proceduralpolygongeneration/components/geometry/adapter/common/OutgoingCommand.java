package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.common;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * DTO for outgoing commands
 */
@Getter
public class OutgoingCommand {
    /**
     * The Message ID to respond to
     */
    private final int id;

    /**
     * The type of the Command/ Which command will be invoked on the Frontend
     */
    private final OutgoingCommandType type;

    /**
     * A JSON Payload
     */
    private final Map<String, Object> payload;

    public OutgoingCommand(int id, OutgoingCommandType type) {
        this(id,  type, new HashMap<>());
    }

    public OutgoingCommand(int id, OutgoingCommandType type, Map<String, Object> payload) {
        this.id = id;
        this.type = type;
        this.payload = payload;
    }
}
