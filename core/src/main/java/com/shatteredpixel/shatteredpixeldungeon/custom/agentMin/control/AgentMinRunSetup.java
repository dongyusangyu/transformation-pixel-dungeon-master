package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.watabou.utils.DeviceCompat;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSkins;
import java.util.*;

/** Explicit new-run configuration. Parsing and querying never generate a seed or a hero. */
public final class AgentMinRunSetup {
    public final int slot, skin, challenges;
    public final HeroClass heroClass;
    public final String seed;
    public final boolean randomMode;
    public final HeroSelectScene.DailyMode daily;
    private final boolean confirmRandom;

    private AgentMinRunSetup(Map<String, String> args) {
        slot = Integer.parseInt(args.get("slot"));
        heroClass = HeroClass.valueOf(args.get("class"));
        skin = Integer.parseInt(args.getOrDefault("skin", "0"));
        challenges = Integer.parseInt(args.getOrDefault("challenges", "0"));
        seed = DungeonSeed.formatText(args.getOrDefault("seed", ""));
        String mode = args.get("daily");
        if (mode == null) daily = null;
        else if (mode.equals("today")) daily = HeroSelectScene.DailyMode.TODAY;
        else if (mode.equals("replay")) daily = HeroSelectScene.DailyMode.REPLAY;
        else throw new IllegalArgumentException("INVALID_DAILY_MODE");
        if (daily != null && args.containsKey("seed")) throw new IllegalArgumentException("DAILY_CUSTOM_SEED");
        String random = args.getOrDefault("random", "false");
        if (!random.equals("false") && !random.equals("true")) throw new IllegalArgumentException("INVALID_RANDOM_MODE");
        randomMode = random.equals("true");
        String confirm = args.getOrDefault("confirmRandom", "false");
        if (!confirm.equals("false") && !confirm.equals("true")) throw new IllegalArgumentException("INVALID_CONFIRMATION");
        confirmRandom = confirm.equals("true");
        int mask = 0;
        for (int value : Challenges.MASKS) mask |= value;
        if (slot < 1 || slot > SaveManager.MAX_SLOTS || !classes().contains(heroClass)
                || skin < 0 || skin >= heroClass.getSkinNums() || challenges < 0 || (challenges & ~mask) != 0
                || seed.length() > 20 || seed.chars().anyMatch(c -> Character.isISOControl(c))
                || !seed.isEmpty() && DungeonSeed.convertFromText(seed) < 0) throw new IllegalArgumentException("INVALID_RUN_OPTIONS");
    }

    public static AgentMinRunSetup parse(Map<String, String> args) {
        Set<String> allowed = new HashSet<>(Arrays.asList("sceneId", "uiRevision", "slot", "class", "skin", "seed", "challenges", "random", "confirmRandom", "daily"));
        if (!allowed.containsAll(args.keySet()) || !args.keySet().containsAll(Arrays.asList("sceneId", "uiRevision", "slot", "class"))) {
            throw new IllegalArgumentException("INVALID_ARGUMENTS");
        }
        return new AgentMinRunSetup(args);
    }

    public static List<HeroClass> classes() { return HeroSelectScene.selectableClasses(); }

    public static boolean advancedUnlocked() {
        return !SPDSettings.intro() && (DeviceCompat.isDebug() || Badges.isUnlocked(Badges.Badge.VICTORY));
    }

    public String unavailableReason() {
        if (!heroClass.isUnlocked()) return "CLASS_LOCKED";
        if (!WndSkins.isSkinUnlocked(heroClass, skin)) return "SKIN_LOCKED";
        if (!advancedUnlocked() && (!seed.isEmpty() || challenges != 0 || skin != 0 || randomMode || daily != null)) return "OPTIONS_LOCKED";
        if (randomMode && !confirmRandom) return "RANDOM_CONFIRMATION_REQUIRED";
        if (daily != null && HeroSelectScene.dailyMode() == HeroSelectScene.DailyMode.UNAVAILABLE)
            return "DAILY_CLOCK_UNAVAILABLE";
        return null;
    }

    public String dailyModeError() {
        return daily != null && daily != HeroSelectScene.dailyMode() ? "DAILY_MODE_CHANGED" : null;
    }

    public void start(HeroSelectScene scene) {
        String unavailable = unavailableReason();
        if (unavailable == null) unavailable = dailyModeError();
        if (unavailable != null) throw new IllegalStateException(unavailable);
        GamesInProgress.curSlot = slot;
        scene.selectHeroForNewRun(heroClass);
        GamesInProgress.skin = skin;
        SPDSettings.Skin(heroClass, skin);
        SPDSettings.Skin(skin);
        SPDSettings.customSeed(seed);
        SPDSettings.challenges(challenges);
        SPDSettings.randomMode(randomMode);
        if (daily == null) scene.startNewGame();
        else scene.startDailyGame(daily == HeroSelectScene.DailyMode.REPLAY);
    }

    public static String options(String dailyBlock) {
        JsonValue root = object(), classes = array(), challenges = array();
        boolean advanced = advancedUnlocked();
        root.addChild("available", new JsonValue(true));
        root.addChild("advancedUnlocked", new JsonValue(advanced));
        root.addChild("dailySupported", new JsonValue(true));
        JsonValue daily = object();
        HeroSelectScene.DailyMode mode = HeroSelectScene.dailyMode();
        String reason = !advanced ? "OPTIONS_LOCKED" : mode == HeroSelectScene.DailyMode.UNAVAILABLE
                ? "DAILY_CLOCK_UNAVAILABLE" : dailyBlock;
        daily.addChild("available", new JsonValue(reason == null));
        add(daily, "mode", reason == null ? mode.name().toLowerCase(Locale.ROOT) : "");
        add(daily, "reason", reason == null ? "" : reason);
        root.addChild("daily", daily);
        root.addChild("randomConfirmationRequired", new JsonValue(true));
        add(root, "randomModeDescription", Messages.get(HeroSelectScene.class, "random_mode_desc"));
        for (HeroClass cl : classes()) {
            JsonValue entry = object(), skins = array();
            add(entry, "id", cl.name()); add(entry, "name", cl.title());
            entry.addChild("unlocked", new JsonValue(cl.isUnlocked()));
            add(entry, "reason", cl.isUnlocked() ? "" : cl.unlockMsg());
            for (int skin = 0; skin < cl.getSkinNums(); skin++) {
                skins.addChild(skinOption(cl, skin));
            }
            entry.addChild("skins", skins); classes.addChild(entry);
        }
        for (int i = 0; i < Challenges.MASKS.length; i++) {
            JsonValue c = object();
            add(c, "id", Challenges.NAME_IDS[i]);
            add(c, "name", Messages.get(Challenges.class, Challenges.NAME_IDS[i]));
            c.addChild("mask", new JsonValue(Challenges.MASKS[i]));
            challenges.addChild(c);
        }
        root.addChild("classes", classes); root.addChild("challenges", challenges);
        return root.toJson(JsonWriter.OutputType.json);
    }

    static JsonValue skinOption(HeroClass cl, int skin) {
        JsonValue s = object();
        s.addChild("id", new JsonValue(skin));
        add(s, "name", WndSkins.skinName(cl, skin));
        boolean unlocked = WndSkins.isSkinUnlocked(cl, skin);
        s.addChild("unlocked", new JsonValue(unlocked));
        if (!unlocked) {
            add(s, "reason", WndSkins.skinLockedReason(cl, skin));
            add(s, "reasonText", WndSkins.skinUnlockMessage(cl, skin));
        }
        return s;
    }

    private static JsonValue object() { return new JsonValue(JsonValue.ValueType.object); }
    private static JsonValue array() { return new JsonValue(JsonValue.ValueType.array); }
    private static void add(JsonValue parent, String name, String value) { parent.addChild(name, new JsonValue(value)); }
}
