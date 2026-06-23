package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.common;

import java.util.HashMap;
import java.util.Map;

/**
 * DTO for outgoing commands
 */
public class OutgoingCommand {
    private final int id;
    private final OutgoingCommandType type;
    private final Map<String, Object> payload;

    public OutgoingCommand(int id, OutgoingCommandType type) {
        this(id,  type, new HashMap<>());
    }

    public OutgoingCommand(int id, OutgoingCommandType type, Map<String, Object> payload) {
        this.id = id;
        this.type = type;
        this.payload = payload;
    }

    @SuppressWarnings("unused")
    public int getId() {
        return id;
    }

    @SuppressWarnings("unused")
    public OutgoingCommandType getType() {
        return type;
    }

    @SuppressWarnings("unused")
    public Map<String, Object> getPayload() {
        return payload;
    }
}
