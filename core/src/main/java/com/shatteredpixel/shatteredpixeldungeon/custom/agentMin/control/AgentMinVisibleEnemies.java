package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollExile;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GooSprite;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;

/** Render-thread registry. Only the copied JSON is exposed to transport readers. */
final class AgentMinVisibleEnemies {
    private final Map<Mob, String> handles = new IdentityHashMap<>();
    private final Map<String, Mob> visible = new LinkedHashMap<>();
    private long serial;

    String capture(Iterable<Mob> mobs, boolean[] fov, Mob visibleBossHud, Iterable<Buff> displayedBossBuffs) {
        ArrayList<Mob> present = new ArrayList<>();
        for (Mob mob : mobs) present.add(mob);
        handles.keySet().retainAll(present);
        ArrayList<Mob> observed = new ArrayList<>();
        for (Mob mob : present) {
            if (observable(mob, fov)) {
                if (!handles.containsKey(mob)) handles.put(mob, "mob-" + ++serial);
                observed.add(mob);
            }
        }
        observed.sort(Comparator.comparing(handles::get));
        visible.clear();
        JsonValue array = new JsonValue(JsonValue.ValueType.array);
        for (Mob mob : observed) {
            String handle = handles.get(mob);
            visible.put(handle, mob);
            JsonValue entry = new JsonValue(JsonValue.ValueType.object);
            entry.addChild("handle", new JsonValue(handle));
            entry.addChild("pos", new JsonValue(mob.pos));
            entry.addChild("name", new JsonValue(mob.name()));
            if (mob instanceof GnollExile && ((GnollExile) mob).showsNoAttackIntent()) {
                entry.addChild("attackIntent", new JsonValue("passive"));
            }
            CharSprite sprite = mob.sprite;
            if (mob == visibleBossHud) {
                JsonValue health = new JsonValue(JsonValue.ValueType.object);
                health.addChild("hp", new JsonValue(mob.HP));
                health.addChild("maxHp", new JsonValue(mob.HT));
                entry.addChild("bossHealth", health);
                JsonValue buffs = AgentMinSnapshotPublisher.captureBuffIcons(displayedBossBuffs);
                if (buffs.size > 0) entry.addChild("bossBuffs", buffs);
            } else if (sprite != null) {
                int quarter = sprite.visibleHealthQuarter();
                if (quarter > 0) entry.addChild("healthBarQuarter", new JsonValue(quarter));
            }
            if (sprite instanceof GooSprite && ((GooSprite) sprite).showsChargeWarning()) {
                entry.addChild("telegraph", new JsonValue("charging"));
            }
            array.addChild(entry);
        }
        return array.toJson(JsonWriter.OutputType.json);
    }

    static boolean observable(Mob mob, boolean[] fov) {
        return mob != null && mob.pos >= 0 && mob.pos < fov.length && fov[mob.pos]
                && mob.alignment == Char.Alignment.ENEMY && mob.invisible == 0
                && mob.isAlive() && mob.isVisibleEnemyForHero();
    }

    Mob resolve(String handle) { return visible.get(handle); }
    void forEach(BiConsumer<String, Mob> observer) { visible.forEach(observer); }
    void clear() { handles.clear(); visible.clear(); }
}
