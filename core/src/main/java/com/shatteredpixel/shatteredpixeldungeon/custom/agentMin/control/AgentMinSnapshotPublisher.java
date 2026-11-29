package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleCombat;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleLiveEncounter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.AlchemyScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndResurrect;
import com.watabou.noosa.Game;
import java.util.Arrays;
import java.util.Objects;

/** Single render-thread writer; HTTP readers only receive the last immutable publication. */
public final class AgentMinSnapshotPublisher {
    private volatile AgentMinPlayerSnapshot published;
    private String run, phase = "", tileJson;
    private long runEpoch, revision, snapshotRevision, levelEpoch, frameGeneration = -1, sampledGeneration = -1;
    private Level level;
    private int[] tiles;
    private int pos, hp, ht, lvl, strength, depth, branch, width, height, gold, energy;
    private int experience, experienceThreshold;
    private int goldenKeys, crystalKeys;
    private String heroClass;
    private boolean newCycle, daily, dailyReplay;
    private float time;
    private final AgentMinVisibleEnemies enemies = new AgentMinVisibleEnemies();
    private String enemyJson = "[]";
    private String buffJson = "[]";
    private final AgentMinInventory inventory = new AgentMinInventory();
    private String inventoryJson;
    private String objectJson = "{\"heaps\":[],\"interactables\":[]}";

    public AgentMinSnapshotPublisher() { emit("booting"); }
    public AgentMinPlayerSnapshot get() { return published; }
    public boolean ready() { return phase.equals("ready"); }
    public String phase() { return phase; }
    public long revision() { return revision; }
    public long epoch() { return runEpoch; }
    public com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob enemy(String handle) {
        return ready() ? enemies.resolve(handle) : null;
    }
    public com.shatteredpixel.shatteredpixeldungeon.items.Item item(String handle) {
        return ready() ? inventory.resolve(handle) : null;
    }

    /** Selection callbacks are legal at a settled modal boundary, not during an Actor update. */
    public com.shatteredpixel.shatteredpixeldungeon.items.Item selectionItem(String handle) {
        return ((ready() || phase.equals("blocked"))
                && GameScene.agentMinPlayerReady()
                || phase.equals("resurrection") && WndResurrect.instance instanceof WndResurrect
                && GameScene.agentMinDefeatedAtBoundary()
                || phase.equals("alchemy") && Game.scene() instanceof AlchemyScene
                && ((AlchemyScene) Game.scene()).agentMinCliReady())
                ? inventory.resolve(handle) : null;
    }

    public void frame(String id, boolean game, boolean transition, boolean inputBoundary, boolean blocked) {
        frame(id, game, transition, inputBoundary, blocked, false);
    }

    public void frame(String id, boolean game, boolean transition, boolean inputBoundary, boolean blocked, boolean alchemy) {
        if (!Objects.equals(run, id)) {
            run = id;
            phase = "";
            if (id != null) runEpoch++;
            forgetLevel();
        }
        if (!game && !alchemy || run == null) {
            forgetLevel();
            changePhase(transition || game ? "transition" : "menu");
            return;
        }
        if (transition || !inputBoundary) {
            // Final death posts its menu to a later render frame. Publish the settled state with that UI.
            if (!transition && (GameScene.agentMinFinalDefeatReady()
                    || WndResurrect.instance != null && GameScene.agentMinDefeatedAtBoundary())) {
                captureDefeat();
            } else changePhase(transition ? "transition" : blocked ? "blocked" : "busy");
            return;
        }
        Hero hero = Dungeon.hero;
        Level current = Dungeon.level;
        if (level != current) {
            forgetLevel();
            level = current;
            levelEpoch++;
        }
        // ready() can post a warning window. Let a render callback cycle pass before accepting input.
        long generation = hero.inputGeneration();
        if (frameGeneration != generation) {
            frameGeneration = generation;
            changePhase("busy");
            return;
        }
        int n = current.length();
        boolean mapChanged = tiles == null;
        if (tiles == null) { tiles = new int[n]; Arrays.fill(tiles, -1); }
        for (int i = 0; i < n; i++) {
            int next = projectTile(tiles[i], current.heroFOV[i], current.visited[i] || current.mapped[i], current.map[i]);
            if (tiles[i] != next) { tiles[i] = next; mapChanged = true; }
        }
        Mob hudBoss = alchemy ? null : BossHealthBar.visibleBoss();
        String observedEnemies = enemies.capture(current.mobs, current.heroFOV,
                hudBoss, BossHealthBar.displayedBuffs(hudBoss));
        String observedBuffs = captureBuffIcons(hero.buffs()).toJson(JsonWriter.OutputType.json);
        String observedInventory = inventory.capture(hero);
        String observedObjects = AgentMinVisibleObjects.capture(current, hero);
        boolean statusChanged = captureHeroStatus(hero, hero.HP);
        boolean changed = mapChanged || !enemyJson.equals(observedEnemies) || !Objects.equals(inventoryJson, observedInventory)
                || !objectJson.equals(observedObjects) || !buffJson.equals(observedBuffs)
                || sampledGeneration != generation || statusChanged;
        if (mapChanged) tileJson = Arrays.toString(tiles);
        if (changed) {
            enemyJson = observedEnemies;
            buffJson = observedBuffs;
            inventoryJson = observedInventory;
            objectJson = observedObjects;
            sampledGeneration = generation;
            width = current.width(); height = current.height(); revision++;
        }
        String next = alchemy ? "alchemy" : blocked ? "blocked" : "ready";
        if (changed || !phase.equals(next)) emit(next);
    }

    private void captureDefeat() {
        Hero hero = Dungeon.hero;
        String next = WndResurrect.instance == null ? "dead" : "resurrection";
        boolean changed = captureHeroStatus(hero, 0);
        String observedInventory = WndResurrect.instance instanceof WndResurrect ? inventory.capture(hero) : null;
        changed |= !Objects.equals(inventoryJson, observedInventory);
        inventoryJson = observedInventory;
        // Final death can reveal the map for the game-over screen, not for the CLI player view.
        if (changed || !phase.equals(next)) {
            revision++;
            emit(next);
        }
    }

    private boolean captureHeroStatus(Hero hero, int hitPoints) {
        float now = Actor.absoluteTime();
        String className = hero.heroClass.name();
        int currentStrength = hero.STR();
        int currentExperienceThreshold = hero.maxExp();
        int currentGoldenKeys = Notes.keyCount(new GoldenKey(Dungeon.depth));
        int currentCrystalKeys = Notes.keyCount(new CrystalKey(Dungeon.depth));
        boolean changed = pos != hero.pos || hp != hitPoints || ht != hero.HT || lvl != hero.lvl
                || strength != currentStrength || experience != hero.exp || experienceThreshold != currentExperienceThreshold
                || time != now || depth != Dungeon.depth || branch != Dungeon.branch || newCycle != Dungeon.newCycle
                || daily != Dungeon.daily || dailyReplay != Dungeon.dailyReplay
                || gold != Dungeon.gold || energy != Dungeon.energy || !className.equals(heroClass)
                || goldenKeys != currentGoldenKeys || crystalKeys != currentCrystalKeys;
        pos = hero.pos; hp = hitPoints; ht = hero.HT; lvl = hero.lvl; heroClass = className;
        strength = currentStrength;
        experience = hero.exp; experienceThreshold = currentExperienceThreshold;
        time = now; depth = Dungeon.depth; branch = Dungeon.branch; newCycle = Dungeon.newCycle;
        daily = Dungeon.daily; dailyReplay = Dungeon.dailyReplay;
        gold = Dungeon.gold; energy = Dungeon.energy;
        goldenKeys = currentGoldenKeys; crystalKeys = currentCrystalKeys;
        return changed;
    }

    static JsonValue captureBuffIcons(Iterable<Buff> displayed) {
        JsonValue buffs = new JsonValue(JsonValue.ValueType.array);
        for (Buff buff : displayed) {
            int icon = buff.icon();
            if (icon == BuffIndicator.NONE) continue;
            JsonValue row = new JsonValue(JsonValue.ValueType.object);
            row.addChild("icon", new JsonValue(icon));
            String name = buff.name();
            row.addChild("name", name == null || Messages.NO_TEXT_FOUND.equals(name) || "java.lang.object.name".equals(name)
                    ? new JsonValue(JsonValue.ValueType.nullValue) : new JsonValue(name));
            if (buff instanceof LockedFloor) {
                // The public tooltip is static. Do not call arbitrary live buff descriptions here.
                String description = Messages.get(LockedFloor.class, "desc");
                if (!Messages.NO_TEXT_FOUND.equals(description)) row.addChild("description", new JsonValue(description));
            }
            buffs.addChild(row);
        }
        return buffs;
    }

    static int projectTile(int previous, boolean visible, boolean known, int actual) {
        if (visible) {
            if (actual == Terrain.SECRET_DOOR) return Terrain.WALL;
            if (actual == Terrain.SECRET_TRAP) return Terrain.EMPTY;
            return actual;
        }
        if (!known) return -1;
        if (previous >= 0) return -3 - previous;
        return previous == -1 ? -2 : previous;
    }

    private void forgetLevel() {
        if (level != null || tileJson != null) phase = "";
        level = null; tiles = null; tileJson = null; frameGeneration = sampledGeneration = -1;
        enemies.clear(); enemyJson = "[]";
        buffJson = "[]";
        inventory.clear(); inventoryJson = null;
        objectJson = "{\"heaps\":[],\"interactables\":[]}";
    }
    private void changePhase(String value) { if (!phase.equals(value)) emit(value); }
    private void emit(String value) {
        phase = value;
        JsonValue json = new JsonValue(JsonValue.ValueType.object);
        json.addChild("view", new JsonValue("player"));
        json.addChild("phase", new JsonValue(phase));
        json.addChild("stale", new JsonValue(tileJson != null && !ready()));
        json.addChild("runId", new JsonValue(run == null ? "" : run));
        json.addChild("runEpoch", new JsonValue(runEpoch));
        json.addChild("worldRevision", new JsonValue(revision));
        json.addChild("snapshotRevision", new JsonValue(++snapshotRevision));
        if (tileJson != null) {
            json.addChild("levelId", new JsonValue("level-" + levelEpoch));
            json.addChild("width", new JsonValue(width));
            json.addChild("height", new JsonValue(height));
        }
        if (tileJson != null || phase.equals("dead") || phase.equals("resurrection")) {
            json.addChild("depth", new JsonValue(depth)); json.addChild("branch", new JsonValue(branch));
            json.addChild("newCycle", new JsonValue(newCycle)); json.addChild("pos", new JsonValue(pos));
            json.addChild("daily", new JsonValue(daily)); json.addChild("dailyReplay", new JsonValue(dailyReplay));
            json.addChild("hp", new JsonValue(hp)); json.addChild("ht", new JsonValue(ht));
            json.addChild("heroLevel", new JsonValue(lvl)); json.addChild("heroClass", new JsonValue(heroClass));
            json.addChild("heroExperience", new JsonValue(experience));
            json.addChild("heroExperienceThreshold", new JsonValue(experienceThreshold));
            json.addChild("strength", new JsonValue(strength));
            json.addChild("time", new JsonValue((double)time));
            json.addChild("gold", new JsonValue(gold)); json.addChild("energy", new JsonValue(energy));
        }
        WhaleCombat.Windup whaleWarning = null;
        if (ready() && tiles != null) {
            JsonValue keys = new JsonValue(JsonValue.ValueType.object);
            keys.addChild("golden", new JsonValue(goldenKeys));
            keys.addChild("crystal", new JsonValue(crystalKeys));
            json.addChild("floorKeys", keys);
            JsonValue actions = AgentMinPlayerActions.captureHints(enemies, tiles);
            if (actions != null) json.addChild("legalMapActions", actions);
            whaleWarning = WhaleLiveEncounter.currentPlayerWarning();
            JsonValue observed = whaleWarning == null ? null : visibleWhaleWarning(whaleWarning);
            if (observed != null) json.addChild("whaleWarning", observed);
            else whaleWarning = null;
        }
        String state = json.toJson(JsonWriter.OutputType.json);
        if (tileJson != null) state = state.substring(0, state.length()-1)
                + ",\"buffs\":" + buffJson + ",\"enemies\":" + enemyJson + ",\"objects\":" + objectJson + "}";
        published = new AgentMinPlayerSnapshot(state,
                tileJson == null ? state : state.substring(0,state.length()-1) + ",\"tiles\":" + tileJson + "}",
                inventoryJson == null ? state : state.substring(0,state.length()-1) + ",\"inventory\":" + inventoryJson + "}");
        if (whaleWarning != null) WhaleLiveEncounter.visiblePlayerWarningPublished(whaleWarning);
    }

    private static JsonValue visibleWhaleWarning(WhaleCombat.Windup warning) {
        boolean[] fov = Dungeon.level.heroFOV;
        if (fov == null) return null;
        WhaleCombat.Cast cast = warning.cast();
        JsonValue result = new JsonValue(JsonValue.ValueType.object);
        JsonValue cells = new JsonValue(JsonValue.ValueType.array);
        result.addChild("skill", new JsonValue(cast.skill().name()));
        result.addChild("cells", cells);
        if (cast.isTrackingPunch()) {
            // Like the GUI, disclose the warning even if its original mark is
            // obscured. Never send the hidden cell, target actor, or preview lane.
            int mark = cast.trackingCell();
            if (AgentMinVisibleObjects.cellVisible(Dungeon.level, mark)) cells.addChild(new JsonValue(mark));
            result.addChild("tracking", new JsonValue(true));
            result.addChild("defense", new JsonValue("WAIT"));
            return result;
        }
        for (int cell : cast.dangerCells()) {
            if (cell >= 0 && cell < fov.length && fov[cell]) cells.addChild(new JsonValue(cell));
        }
        int landing = cast.landing(), prediction = cast.predictedCell();
        if (landing >= 0 && landing < fov.length && fov[landing]) result.addChild("landing", new JsonValue(landing));
        else if (cells.size == 0) return null;
        if (prediction >= 0 && prediction < fov.length && fov[prediction]) {
            result.addChild("prediction", new JsonValue(prediction));
        }
        return result;
    }
}
