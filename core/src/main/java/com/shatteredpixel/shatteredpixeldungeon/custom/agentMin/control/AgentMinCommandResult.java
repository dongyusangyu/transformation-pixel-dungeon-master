package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/** Each transition produces a new result so readers cannot observe partial updates. */
public final class AgentMinCommandResult {
    public final String requestId;
    public final String state;
    public final String error;
    public final boolean effectsStarted;
    public final Map<String, String> data;

    AgentMinCommandResult(String requestId, String state, String error,
                          boolean effectsStarted, Map<String, String> data) {
        this.requestId = requestId;
        this.state = state;
        this.error = error;
        this.effectsStarted = effectsStarted;
        this.data = Collections.unmodifiableMap(new TreeMap<>(data));
    }

    static AgentMinCommandResult status(String id, String state, String error, boolean effects) {
        return new AgentMinCommandResult(id, state, error, effects, Collections.emptyMap());
    }

    public boolean terminal() {
        return !state.equals("accepted") && !state.equals("running") && !state.equals("awaiting_input");
    }
}
