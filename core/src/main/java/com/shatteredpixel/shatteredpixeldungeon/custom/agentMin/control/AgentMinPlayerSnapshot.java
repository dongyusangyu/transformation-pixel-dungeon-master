package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

/** Immutable player projections without references to the live dungeon. */
public final class AgentMinPlayerSnapshot {
    public final String state, map, inventory;
    AgentMinPlayerSnapshot(String state, String map, String inventory) {
        this.state = state; this.map = map; this.inventory = inventory;
    }
}
