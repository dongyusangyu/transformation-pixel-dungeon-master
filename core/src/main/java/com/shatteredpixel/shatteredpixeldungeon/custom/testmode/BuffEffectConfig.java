package com.shatteredpixel.shatteredpixeldungeon.custom.testmode;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.watabou.utils.Bundle;

/** Parameters only: never persist actors, targets, preview instances, or scheduler state. */
public final class BuffEffectConfig {
    public String typeName;
    public float[] values;

    public static BuffEffectConfig forType(Class<? extends Buff> type) {
        BuffEffectSupport.Spec spec = BuffEffectSupport.spec(type);
        if (spec == null) return null;
        BuffEffectConfig config = new BuffEffectConfig();
        config.typeName = type.getName();
        config.values = new float[spec.parameters.length];
        for (int i = 0; i < config.values.length; i++) config.values[i] = spec.parameters[i].initial;
        return config;
    }

    public BuffEffectConfig copy() {
        BuffEffectConfig copy = new BuffEffectConfig();
        copy.typeName = typeName;
        copy.values = values == null ? null : values.clone();
        return copy;
    }

    public void storeInBundle(Bundle bundle) {
        bundle.put("buff_tool_version", 1);
        bundle.put("buff_tool_type", typeName);
        bundle.put("buff_tool_values", values == null ? new float[0] : values);
    }

    public static BuffEffectConfig restoreFromBundle(Bundle bundle) {
        if (bundle.getInt("buff_tool_version") != 1) return null;
        BuffEffectConfig config = new BuffEffectConfig();
        config.typeName = bundle.getString("buff_tool_type");
        config.values = bundle.getFloatArray("buff_tool_values");
        return BuffEffectSupport.valid(config) ? config : null;
    }
}
