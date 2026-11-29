package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/** Immutable envelope. Arguments are strings, never deserialized game objects. */
public final class AgentMinCommand {
    public final String requestId;
    public final String sessionId;
    public final String requestWindowId;
    public final String controlToken;
    public final String operation;
    public final Map<String, String> arguments;

    public AgentMinCommand(String requestId, String sessionId, String requestWindowId,
                           String controlToken, String operation, Map<String, String> arguments) {
        this.requestId = identifier(requestId);
        this.sessionId = identifier(sessionId);
        this.requestWindowId = identifier(requestWindowId);
        this.controlToken = identifier(controlToken);
        this.operation = identifier(operation);
        if (arguments == null || arguments.size() > 64) throw new IllegalArgumentException("INVALID_ARGUMENTS");
        TreeMap<String, String> copy = new TreeMap<>();
        for (Map.Entry<String, String> entry : arguments.entrySet()) {
            String key = identifier(entry.getKey());
            String value = entry.getValue();
            if (value == null || value.length() > 4096) throw new IllegalArgumentException("INVALID_ARGUMENTS");
            copy.put(key, value);
        }
        this.arguments = Collections.unmodifiableMap(copy);
    }

    private static String identifier(String value) {
        if (value == null || !value.matches("[A-Za-z0-9_.:-]{1,128}")) {
            throw new IllegalArgumentException("INVALID_IDENTIFIER");
        }
        return value;
    }

    boolean samePayload(AgentMinCommand other) {
        return Objects.equals(sessionId, other.sessionId)
                && Objects.equals(requestWindowId, other.requestWindowId)
                && Objects.equals(controlToken, other.controlToken)
                && Objects.equals(operation, other.operation) && arguments.equals(other.arguments);
    }
}
