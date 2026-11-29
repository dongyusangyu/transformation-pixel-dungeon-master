package com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai;

import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** Bounded public snapshot. Actual Actor IDs and coordinates never enter the wire object. */
public final class WhaleObservationBuilder {
    public static final int RADIUS = 6;
    public static final int SIDE = 2 * RADIUS + 1;
    public static final int MAX_BYTES = 12 * 1024;

    public enum Surface { FLOOR, WALL, REEF, WATER, FOAM }
    public enum FishState { READY, MOVING, FOCUSING }
    public enum TargetRole { BOSS, GATEKEEPER }
    private static final int MAX_CANDIDATES = 12;
    private static final int MAX_FISH = 24; // Prompt budget only; the arena roster is not capped here.
    private static final int MAX_FACTS = 8;

    public static final class Tile {
        public final int x, y;
        public final Surface surface;
        public final boolean occupied, enemyWarning;

        Tile(int x, int y, Surface surface, boolean occupied, boolean enemyWarning) {
            this.x = x;
            this.y = y;
            this.surface = surface;
            this.occupied = occupied;
            this.enemyWarning = enemyWarning;
        }

        public boolean canEnter() {
            return !occupied && !blocksCorner();
        }

        public boolean blocksCorner() {
            return surface == Surface.WALL || surface == Surface.REEF;
        }
    }

    public static final class Target {
        public final int actorId, x, y;
        public final boolean canFocus, canAttack;
        private final TargetRole role;

        Target(int actorId, int x, int y, boolean canFocus, boolean canAttack, TargetRole role) {
            this.actorId = actorId;
            this.x = x;
            this.y = y;
            this.canFocus = canFocus;
            this.canAttack = canAttack;
            this.role = role;
        }
    }

    public static final class Candidate {
        public final WhaleCommand.Tactic tactic;
        public final WhaleCommandRules.Intent intent;
        private final Map<Effect, Object> effects;
        final int subject;

        Candidate(WhaleCommand.Tactic tactic, WhaleCommandRules.Intent intent, Forecast forecast) {
            this.tactic = tactic;
            this.intent = intent;
            this.effects = new LinkedHashMap<>(forecast.values);
            this.subject = forecast.subject;
        }

        private boolean meaningful() {
            return intent.action == WhaleCommand.Action.CAST || intent.action == WhaleCommand.Action.COMMAND
                    || intent.overclock != null
                    || effects.containsKey(Effect.COVER_CHANGE) || Boolean.TRUE.equals(effects.get(Effect.TRIGGERS_FOAM))
                    || effects.containsKey(Effect.ENDS_IN_ENEMY_WARNING) || effects.containsKey(Effect.LEAVES_ENEMY_WARNING);
        }

        private String signature() {
            // Do not include coordinates, handles, exact damage/healing, or continuously changing distances.
            return intent.label() + ":" + tactic + ":" + intent.order + ":" + intent.overclock
                    + ":" + effects.get(Effect.ENTERS_THROTTLE) + ":" + effects.get(Effect.EXITS_THROTTLE)
                    + ":" + effects.get(Effect.COVER_CHANGE)
                    + ":" + effects.get(Effect.REEF_RECOIL_RISK) + ":" + effects.get(Effect.TARGET_IN_WARNING)
                    + ":" + effects.get(Effect.FLIGHT_LANE) + ":" + effects.get(Effect.TRIGGERS_FOAM)
                    + ":" + effects.get(Effect.ENDS_IN_ENEMY_WARNING) + ":" + effects.get(Effect.LEAVES_ENEMY_WARNING)
                    + ":" + (Integer.valueOf(0).equals(effects.get(Effect.KNOWN_ESCAPE_STEPS)));
        }
    }

    /** Conditional, public forecasts, not changes to live combat state. */
    public enum Effect {
        TURNS("turns"), WORLD_TURNS("worldTurns"), COMPUTE_COST("computeCost"),
        DAMAGE_ACTIONS_AFTER("damageActionsAfter"),
        COMPUTE_AFTER_COST("computeAfterCost"), COMPUTE_AFTER_TURNS("computeAfterTurns"),
        ENTERS_THROTTLE("entersThrottle"), EXITS_THROTTLE("exitsThrottle"),
        THROTTLED_AFTER_TURNS("throttledAfterTurns"), OVERCLOCKED_AFTER_TURNS("overclockedAfterTurns"),
        RICE_IF_FINISHED("riceIfFinished"),
        HEAL_IF_FINISHED("healIfFinished"), BLOCKS_FIRST_HIT("blocksFirstHit"),
        SHIELD_TURNS("shieldTurns"), RAW_DAMAGE_MIN("rawDamageMin"), RAW_DAMAGE_MAX("rawDamageMax"),
        SURFACE("surface"), DISTANCE_AFTER("distanceAfter"), COVER_CHANGE("coverChange"),
        TRIGGERS_FOAM("triggersFoamSlow"), KNOWN_ESCAPE_STEPS("knownEscapeSteps"),
        TARGET_IN_WARNING("targetInWarning"), REEF_RECOIL_RISK("reefRecoilRisk"), TRACKS_TARGET("tracksTarget"),
        ENDS_IN_ENEMY_WARNING("endsInEnemyWarning"), LEAVES_ENEMY_WARNING("leavesEnemyWarning"),
        LEAVES_WARNING_AFTER_WINDUP("leavesWarningAfterWindup"), EXPOSED_UNTIL_NEXT_ACTION("exposedUntilNextAction"),
        REQUIRES_FREE_LANDING("requiresFreeLanding"), FLIGHT_LANE("bubbleLane"),
        MIRAGE_TURNS("mirageTurns"), EVASION_MULTIPLIER("evasionMultiplier");

        private final String key;
        Effect(String key) { this.key = key; }
    }

    public static final class Forecast {
        private final Map<Effect, Object> values = new LinkedHashMap<>();
        private int subject = -1;
        public Forecast with(Effect key, int value) { values.put(key, value); return this; }
        public Forecast with(Effect key, double value) { values.put(key, value); return this; }
        public Forecast with(Effect key, boolean value) { values.put(key, value); return this; }
        public Forecast with(Effect key, Enum<?> value) { values.put(key, value.name()); return this; }
        public boolean isTrue(Effect key) { return Boolean.TRUE.equals(values.get(key)); }
        public Forecast against(int targetId) { subject = targetId; return this; }
        public Forecast copy() {
            Forecast copy = new Forecast();
            copy.values.putAll(values);
            return copy.against(subject);
        }
    }

    public static final class Fish {
        public final int actorId, x, y;
        public final WhaleCommand.Order order;
        public final FishState state;
        public final boolean canCommand;

        Fish(int actorId, int x, int y, WhaleCommand.Order order, FishState state, boolean canCommand) {
            this.actorId = actorId; this.x = x; this.y = y;
            this.order = order; this.state = state; this.canCommand = canCommand;
        }
    }

    public static final class Snapshot {
        public final int origin, width, height;
        public final boolean canMove;
        public final String json;
        private final Tile[] tiles;
        private final Map<String, Target> targets;
        private final Map<String, Fish> fish;
        private final Map<String, Candidate> candidates;
        private final Map<WhaleCommand.Skill, List<String>> skillAims;
        private final Map<WhaleCommand.Skill, Map<String, Integer>> aimedTargets;
        private final boolean tacticalChoice, pressureOpportunity;
        private final boolean canEnableOverclock, canDisableOverclock;
        private final long tacticalSignature;

        Snapshot(WhaleObservationBuilder b, String json) {
            origin = b.origin;
            width = b.width;
            height = b.height;
            canMove = b.canMove;
            canEnableOverclock = b.canEnableOverclock;
            canDisableOverclock = b.canDisableOverclock;
            this.json = json;
            tiles = b.tiles.clone();
            targets = Collections.unmodifiableMap(new LinkedHashMap<>(b.targets));
            fish = Collections.unmodifiableMap(new LinkedHashMap<>(b.fish));
            candidates = Collections.unmodifiableMap(new LinkedHashMap<>(b.candidates));
            LinkedHashMap<WhaleCommand.Skill, List<String>> skills = new LinkedHashMap<>();
            b.skillAims.forEach((key, value) -> skills.put(key, Collections.unmodifiableList(new ArrayList<>(value))));
            skillAims = Collections.unmodifiableMap(skills);
            aimedTargets = new LinkedHashMap<>();
            b.aimedTargets.forEach((key, value) -> aimedTargets.put(key, new LinkedHashMap<>(value)));
            boolean meaningful = false, pressure = false;
            // Sort and deduplicate families so two equivalent chase routes are not different tactical choices.
            Set<String> choices = new TreeSet<>();
            Set<Integer> meleeTargets = new TreeSet<>();
            for (Candidate card : candidates.values()) {
                // DIRECT shows the cost of waiting even in a quiet arena, but waiting
                // alone should not turn a single legal alternative into a model request.
                if (card.intent.action == WhaleCommand.Action.WAIT) continue;
                meaningful |= card.meaningful();
                if (card.intent.action == WhaleCommand.Action.ATTACK) meleeTargets.add(card.intent.target);
                boolean attackWindow = card.intent.action == WhaleCommand.Action.CAST
                        && Boolean.TRUE.equals(card.effects.get(Effect.TARGET_IN_WARNING))
                        && (Boolean.TRUE.equals(card.effects.get(Effect.TRACKS_TARGET))
                            || Integer.valueOf(0).equals(card.effects.get(Effect.KNOWN_ESCAPE_STEPS)));
                pressure |= attackWindow || Boolean.TRUE.equals(card.effects.get(Effect.LEAVES_ENEMY_WARNING));
                choices.add(card.signature());
            }
            tacticalChoice = (choices.size() >= 2 && meaningful) || meleeTargets.size() >= 2;
            pressureOpportunity = tacticalChoice && pressure;
            int hpBand = b.maxHp <= 0 ? 0 : (int) Math.min(2, 3L * b.hp / b.maxHp);
            // Avoid treating a passive one-point tick as a completely different tactical situation.
            long signature = 31L * (31L * (31L * b.phase + b.compute / 10) + b.rice) + hpBand;
            signature = 31L * signature + (b.throttled ? 1 : b.overclocked ? 2 : 0);
            if (meleeTargets.size() >= 2) signature = 31L * signature + meleeTargets.size();
            for (String choice : choices) signature = 31L * signature + choice.hashCode();
            if (!b.recentFacts.isEmpty()) {
                JsonValue latest = b.recentFacts.get(0);
                signature = 31L * signature + latest.getString("action").hashCode();
                signature = 31L * signature + latest.getString("result").hashCode();
                String detail = latest.getString("detail", "");
                signature = 31L * signature + detail.hashCode();
            }
            tacticalSignature = signature;
        }

        public Tile tile(int x, int y) {
            return inRadius(x, y) ? tiles[index(x, y)] : null;
        }

        public int absoluteCell(int x, int y) {
            int absX = origin % width + x, absY = origin / width + y;
            return absX >= 0 && absX < width && absY >= 0 && absY < height ? absX + absY * width : -1;
        }

        public Target target(String handle) { return targets.get(handle); }
        public Fish fish(String handle) { return fish.get(handle); }
        Fish fishByActor(int id) {
            for (Fish member : fish.values()) if (member.actorId == id) return member;
            return null;
        }
        boolean focusableActor(int id) {
            for (Target target : targets.values()) if (target.actorId == id && target.canFocus) return true;
            return false;
        }
        public Candidate candidate(String handle) { return candidates.get(handle); }
        public boolean hasCandidates() { return !candidates.isEmpty(); }
        public boolean hasTacticalChoice() { return tacticalChoice; }
        public boolean hasPressureOpportunity() { return pressureOpportunity; }
        public long tacticalSignature() { return tacticalSignature; }
        public int targetIdAt(int cell) {
            for (Target target : targets.values()) {
                if (absoluteCell(target.x, target.y) == cell) return target.actorId;
            }
            for (Fish member : fish.values()) {
                if (absoluteCell(member.x, member.y) == cell) return member.actorId;
            }
            return -1;
        }
        public boolean advertises(WhaleCommand.Skill skill, String aim) {
            List<String> aims = skillAims.get(skill);
            return aims != null && aims.contains(aim);
        }

        public boolean advertisesOverclock(boolean enabled) {
            return enabled ? canEnableOverclock : canDisableOverclock;
        }

        int aimedTarget(WhaleCommand.Skill skill, String aim) {
            Map<String, Integer> targetsForSkill = aimedTargets.get(skill);
            return targetsForSkill == null ? -1 : targetsForSkill.getOrDefault(aim, -1);
        }
    }

    private final int origin, width, height, hp, phase, compute, rice;
    private final boolean canMove;
    private final long snapshotId;
    private int maxHp, maxCompute;
    private int damageActionsRemaining = -1;
    private int visibleHostileCount = -1;
    private String currentAction;
    private boolean mirageActive;
    private boolean throttled, overclocked, canEnableOverclock, canDisableOverclock;
    private final Tile[] tiles = new Tile[SIDE * SIDE];
    private final LinkedHashMap<String, Target> targets = new LinkedHashMap<>();
    private final LinkedHashMap<String, Fish> fish = new LinkedHashMap<>();
    private final LinkedHashMap<String, Candidate> candidates = new LinkedHashMap<>();
    private int nextCandidate;
    private final LinkedHashMap<WhaleCommand.Skill, List<String>> skillAims = new LinkedHashMap<>();
    private final LinkedHashMap<WhaleCommand.Skill, Map<String, Integer>> aimedTargets = new LinkedHashMap<>();
    private final LinkedHashMap<WhaleCommand.Skill, Integer> cooldowns = new LinkedHashMap<>();
    private final LinkedHashMap<WhaleCommand.Skill, Integer> computeCosts = new LinkedHashMap<>();
    private final List<JsonValue> recentFacts = new ArrayList<>(MAX_FACTS);

    public WhaleObservationBuilder(int origin, int width, int height, long snapshotId,
                                   int hp, int phase, int compute, int rice, boolean canMove) {
        this.origin = origin;
        this.width = width;
        this.height = height;
        this.snapshotId = snapshotId;
        this.hp = hp;
        this.phase = phase;
        this.compute = compute;
        this.rice = rice;
        this.canMove = canMove;
    }

    public void currentCombatState(int maxHp, String action) {
        this.maxHp = maxHp;
        this.currentAction = action;
    }

    public void computeModes(int maxCompute, boolean throttled, boolean overclocked,
                             boolean canEnableOverclock, boolean canDisableOverclock) {
        this.maxCompute = maxCompute;
        this.throttled = throttled;
        this.overclocked = overclocked;
        this.canEnableOverclock = canEnableOverclock;
        this.canDisableOverclock = canDisableOverclock;
    }

    public void damageActionsRemaining(int remaining) {
        damageActionsRemaining = remaining;
    }

    public void visibleHostileCount(int count) {
        visibleHostileCount = count;
    }

    public void mirageActive(boolean active) {
        mirageActive = active;
    }

    public void tile(int x, int y, Surface surface, boolean occupied) {
        if (inRadius(x, y)) tiles[index(x, y)] = new Tile(x, y, surface, occupied, false);
    }

    public void enemyWarning(int x, int y) {
        if (!inRadius(x, y)) return;
        int index = index(x, y);
        Tile tile = tiles[index];
        if (tile != null && !tile.enemyWarning) tiles[index] = new Tile(x, y, tile.surface, tile.occupied, true);
    }

    public void target(int actorId, int x, int y, boolean canFocus, boolean canAttack) {
        target(actorId, x, y, canFocus, canAttack, null);
    }

    public void target(int actorId, int x, int y, boolean canFocus, boolean canAttack, TargetRole role) {
        if (!inRadius(x, y) || tiles[index(x, y)] == null || targets.size() >= 24) return;
        String id = "enemy-" + Long.toString(snapshotId, 36) + "-" + targets.size();
        targets.put(id, new Target(actorId, x, y, canFocus, canAttack, role));
    }

    public void fish(int actorId, int x, int y, WhaleCommand.Order order, FishState state, boolean canCommand) {
        if (actorId <= 0 || state == null || !inRadius(x, y) || tiles[index(x, y)] == null || fish.size() >= MAX_FISH
                || fishHandle(actorId) != null) return;
        String id = "fish-" + Long.toString(snapshotId, 36) + "-" + fish.size();
        fish.put(id, new Fish(actorId, x, y, order, state, canCommand));
    }

    private String fishHandle(int actorId) {
        for (Map.Entry<String, Fish> entry : fish.entrySet()) {
            if (entry.getValue().actorId == actorId) return entry.getKey();
        }
        return null;
    }

    private String targetHandle(int actorId) {
        for (Map.Entry<String, Target> entry : targets.entrySet()) {
            if (entry.getValue().actorId == actorId && entry.getValue().canFocus) return entry.getKey();
        }
        return null;
    }

    private String attackHandle(int actorId) {
        for (Map.Entry<String, Target> entry : targets.entrySet()) {
            if (entry.getValue().actorId == actorId && entry.getValue().canAttack) return entry.getKey();
        }
        return null;
    }

    public void cooldown(WhaleCommand.Skill skill, int remaining) {
        cooldowns.put(skill, remaining);
    }

    public void computeCost(WhaleCommand.Skill skill, int cost) {
        computeCosts.put(skill, cost);
    }

    public void legalAim(WhaleCommand.Skill skill, String aim) {
        List<String> aims = skillAims.computeIfAbsent(skill, ignored -> new ArrayList<>());
        if (!aims.contains(aim)) aims.add(aim);
    }

    public void legalAim(WhaleCommand.Skill skill, String aim, int targetId) {
        if (targetHandle(targetId) == null) return;
        legalAim(skill, aim);
        aimedTargets.computeIfAbsent(skill, ignored -> new LinkedHashMap<>()).put(aim, targetId);
    }

    public void candidate(WhaleCommand.Tactic tactic, WhaleCommandRules.Intent intent) {
        candidate(tactic, intent, new Forecast());
    }

    public void candidate(WhaleCommand.Tactic tactic, WhaleCommandRules.Intent intent, Forecast forecast) {
        boolean command = intent.action == WhaleCommand.Action.COMMAND;
        if (command) {
            Fish recipient = fish.get(fishHandle(intent.fishId));
            if (recipient == null || !recipient.canCommand || intent.order == null
                    || intent.order == WhaleCommand.Order.FOCUS && targetHandle(intent.target) == null) return;
            String replaceable = null;
            for (Map.Entry<String, Candidate> entry : candidates.entrySet()) {
                WhaleCommandRules.Intent offered = entry.getValue().intent;
                if (offered.action == WhaleCommand.Action.COMMAND) {
                    if (offered.fishId == intent.fishId) return;
                } else replaceable = entry.getKey();
            }
            if (candidates.size() >= MAX_CANDIDATES && replaceable != null) candidates.remove(replaceable);
        }
        if (candidates.size() < MAX_CANDIDATES) {
            String key = command ? "c-" + Long.toString(snapshotId, 36) + "-fish-" + nextCandidate : "c-" + nextCandidate;
            candidates.put(key, new Candidate(tactic, intent, forecast));
            nextCandidate++;
        }
    }

    /** Toggle choices only attach to primary actions that survived the candidate cap. */
    public boolean overclockVariant(WhaleCommandRules.Intent base, boolean enabled, Forecast forecast) {
        if (candidates.size() >= MAX_CANDIDATES || !(enabled ? canEnableOverclock : canDisableOverclock)) return false;
        for (Candidate entry : candidates.values()) {
            if (entry.intent != base) continue;
            candidates.put("c-" + nextCandidate++, new Candidate(entry.tactic, base.withOverclock(enabled), forecast));
            return true;
        }
        return false;
    }

    /** Add facts in newest-first order; never pass GLog, dialogue, or arbitrary save text. */
    public void recentFact(String action, String result, int age, String detail) {
        if (recentFacts.size() >= MAX_FACTS || !factToken(action) || !factToken(result)
                || age < 0 || detail != null && !factToken(detail)) return;
        JsonValue row = object();
        set(row, "action", action);
        set(row, "result", result);
        set(row, "age", age);
        if (detail != null) set(row, "detail", detail);
        recentFacts.add(row);
    }

    private static boolean factToken(String text) {
        return text != null && text.matches("[A-Z_]{1,24}");
    }

    /** Internal geometry projection; the decision payload is serialized only after forecasts are ready. */
    public Snapshot projection() { return new Snapshot(this, null); }

    public Snapshot build(WhaleCommand.Mode mode) {
        JsonValue root = object();
        root.addChild("self", publicSelf(true));
        root.addChild("arena", publicArena());

        JsonValue warningCells = array();
        for (Tile tile : tiles) if (tile != null && tile.enemyWarning) {
            JsonValue pair = array();
            pair.addChild(new JsonValue(tile.x));
            pair.addChild(new JsonValue(tile.y));
            warningCells.addChild(pair);
        }
        if (warningCells.size > 0) root.addChild("visibleEnemyWarnings", warningCells);

        if (mode == WhaleCommand.Mode.DIRECT) {
            JsonValue publicTiles = array();
            for (Tile tile : tiles) if (tile != null) {
                // Compact tuple: [relative x, relative y, public terrain, visible occupation].
                JsonValue row = array();
                row.addChild(new JsonValue(tile.x));
                row.addChild(new JsonValue(tile.y));
                row.addChild(new JsonValue(tile.surface.name()));
                row.addChild(new JsonValue(tile.occupied));
                publicTiles.addChild(row);
            }
            root.addChild("visibleCells", publicTiles);
        }
        appendVisibleActors(root, true);
        JsonValue publicSkills = object();
        for (WhaleCommand.Skill skill : WhaleCommand.Skill.values()) {
            JsonValue row = object(), aims = array();
            List<String> options = skillAims.get(skill);
            if (options != null) for (String aim : options) aims.addChild(new JsonValue(aim));
            set(row, "cd", cooldowns.getOrDefault(skill, 0));
            if (computeCosts.containsKey(skill)) set(row, "computeCost", computeCosts.get(skill));
            row.addChild("aims", aims);
            publicSkills.addChild(skill.name(), row);
        }
        root.addChild("skills", publicSkills);
        JsonValue actionForecasts = null;
        if (mode == WhaleCommand.Mode.TACTICAL || mode == WhaleCommand.Mode.DIRECT && !candidates.isEmpty()) {
            JsonValue publicCandidates = array();
            Snapshot publicBoard = mode == WhaleCommand.Mode.DIRECT ? projection() : null;
            candidates.forEach((key, candidate) -> {
                JsonValue row = object();
                if (publicBoard == null) {
                    set(row, "candidateId", key);
                } else {
                    JsonValue reply = directReply(publicBoard, candidate.intent);
                    if (reply == null) return;
                    row.addChild("reply", reply);
                }
                set(row, "tactic", candidate.tactic.name());
                set(row, "operation", candidate.intent.label());
                WhaleCommandRules.Intent intent = candidate.intent;
                if (intent.overclock != null) set(row, "overclock", intent.overclock);
                if (intent.cell >= 0) {
                    JsonValue point = object();
                    set(point, "x", intent.cell % width - origin % width);
                    set(point, "y", intent.cell / width - origin / width);
                    row.addChild("destination", point);
                }
                if (intent.direction != null) set(row, "aim", intent.direction.name());
                String target = targetHandle(intent.target);
                if (target != null) set(row, "target", target);
                if (target == null && candidate.subject >= 0) {
                    String reference = targetHandle(candidate.subject);
                    if (reference != null) set(row, "relativeTo", reference);
                }
                if (intent.action == WhaleCommand.Action.COMMAND) {
                    set(row, "fish", fishHandle(intent.fishId));
                    set(row, "order", intent.order.name());
                }
                JsonValue effects = object();
                candidate.effects.forEach((effect, value) -> {
                    if (value instanceof Boolean) set(effects, effect.key, (Boolean) value);
                    else if (value instanceof Integer) set(effects, effect.key, (Integer) value);
                    else if (value instanceof Double) effects.addChild(effect.key, new JsonValue((Double) value));
                    else set(effects, effect.key, (String) value);
                });
                row.addChild("effects", effects);
                publicCandidates.addChild(row);
            });
            root.addChild(mode == WhaleCommand.Mode.TACTICAL ? "tacticalCandidates" : "actionForecasts", publicCandidates);
            if (publicBoard != null) actionForecasts = publicCandidates;
        }
        JsonValue publicFacts = array();
        for (JsonValue fact : recentFacts) {
            JsonValue item = object();
            set(item, "action", fact.getString("action"));
            set(item, "result", fact.getString("result"));
            set(item, "age", fact.getInt("age"));
            if (fact.has("detail")) set(item, "detail", fact.getString("detail"));
            publicFacts.addChild(item);
        }
        root.addChild("recentCombatFacts", publicFacts);
        return new Snapshot(this, boundedDecisionJson(root, actionForecasts));
    }

    private JsonValue directReply(Snapshot board, WhaleCommandRules.Intent intent) {
        JsonValue reply = object();
        set(reply, "version", 1);
        set(reply, "action", intent.action.name());
        if (intent.overclock != null) set(reply, "overclock", intent.overclock);
        if (intent.focus >= 0) {
            String focus = targetHandle(intent.focus);
            if (focus == null) return null;
            set(reply, "focus", focus);
        }
        switch (intent.action) {
            case MOVE: {
                Tile step = publicTile(board, intent.cell);
                if (step == null || Math.abs(step.x) > 1 || Math.abs(step.y) > 1) return null;
                reply.addChild("step", point("dx", "dy", step));
                break;
            }
            case ATTACK: {
                String target = attackHandle(intent.target);
                if (target == null) return null;
                set(reply, "target", target);
                break;
            }
            case CAST: {
                if (intent.skill == null) return null;
                String aimKey = "-";
                set(reply, "skill", intent.skill.name());
                if (intent.skill == WhaleCommand.Skill.LEAP) {
                    Tile cell = publicTile(board, intent.cell);
                    if (cell == null || intent.direction != null) return null;
                    JsonValue aim = object();
                    aim.addChild("cell", point("x", "y", cell));
                    reply.addChild("aim", aim);
                    aimKey = cell.x + "," + cell.y;
                } else if (intent.cell != -1) {
                    return null;
                } else if (intent.direction != null) {
                    JsonValue aim = object();
                    aimKey = intent.direction.name();
                    set(aim, "direction", aimKey);
                    reply.addChild("aim", aim);
                }
                // A cast's target is carried by the public aim, separate from optional refocus.
                if (board.aimedTarget(intent.skill, aimKey) != intent.target) return null;
                break;
            }
            case COMMAND: {
                String fish = fishHandle(intent.fishId);
                if (fish == null || intent.order == null) return null;
                set(reply, "fish", fish);
                set(reply, "order", intent.order.name());
                if (intent.order == WhaleCommand.Order.FOCUS) {
                    String target = targetHandle(intent.target);
                    if (target == null || intent.cell != -1) return null;
                    set(reply, "target", target);
                } else {
                    Tile destination = publicTile(board, intent.cell);
                    if (destination == null || intent.target != -1) return null;
                    reply.addChild("destination", point("x", "y", destination));
                }
                break;
            }
            case WAIT:
                break;
        }
        try {
            WhaleCommand command = WhaleCommand.Codec.decode(WhaleCommand.Mode.DIRECT,
                    reply.toJson(JsonWriter.OutputType.json));
            return WhaleCommandRules.advertised(board, command) ? reply : null;
        } catch (WhaleCommand.Invalid ignored) {
            // A forecast without a faithful reply should not become an advertised choice.
            return null;
        }
    }

    private Tile publicTile(Snapshot board, int cell) {
        if (cell < 0 || cell >= (long) width * height || cell == origin) return null;
        return board.tile(cell % width - origin % width, cell / width - origin / width);
    }

    private static JsonValue point(String xKey, String yKey, Tile tile) {
        JsonValue point = object();
        set(point, xKey, tile.x);
        set(point, yKey, tile.y);
        return point;
    }

    private JsonValue publicArena() {
        JsonValue arena = object();
        Tile self = tiles[index(0, 0)], nearestWater = null, nearestReef = null, nearestFoam = null;
        if (self != null) set(arena, "standingOn", self.surface.name());
        int water = 0, reef = 0, foam = 0;
        for (Tile tile : tiles) if (tile != null) {
            if (tile.surface == Surface.WATER && tile.canEnter()) {
                water++;
                nearestWater = closer(nearestWater, tile);
            } else if (tile.surface == Surface.REEF) {
                reef++;
                nearestReef = closer(nearestReef, tile);
            } else if (tile.surface == Surface.FOAM) {
                foam++;
                nearestFoam = closer(nearestFoam, tile);
            }
        }
        set(arena, "visibleFreeWater", water);
        set(arena, "visibleReefs", reef);
        set(arena, "visibleFoam", foam);
        putLandmark(arena, "nearestFreeWater", nearestWater);
        putLandmark(arena, "nearestReef", nearestReef);
        putLandmark(arena, "nearestFoam", nearestFoam);
        return arena;
    }

    private static Tile closer(Tile a, Tile b) {
        return a == null || Math.max(Math.abs(b.x), Math.abs(b.y)) < Math.max(Math.abs(a.x), Math.abs(a.y)) ? b : a;
    }

    private static void putLandmark(JsonValue arena, String key, Tile tile) {
        if (tile == null) return;
        JsonValue point = object();
        set(point, "x", tile.x);
        set(point, "y", tile.y);
        arena.addChild(key, point);
    }

    /** Voice needs the public combat state, not command handles or the arena layout. */
    public String narrationJson() {
        JsonValue root = object();
        root.addChild("self", publicSelf(false));
        appendVisibleActors(root, false);
        return boundedJson(root);
    }

    private JsonValue publicSelf(boolean decision) {
        JsonValue self = object();
        if (decision) {
            set(self, "x", 0);
            set(self, "y", 0);
        }
        set(self, "hp", hp);
        if (maxHp > 0) set(self, "maxHp", maxHp);
        set(self, "phase", phase);
        set(self, "compute", compute);
        if (maxCompute > 0) set(self, "maxCompute", maxCompute);
        set(self, "throttled", throttled);
        set(self, "overclocked", overclocked);
        set(self, "rice", rice);
        if (currentAction != null) set(self, "currentAction", currentAction);
        if (mirageActive) set(self, "mirageActive", true);
        if (decision) {
            set(self, "canEnableOverclock", canEnableOverclock);
            set(self, "canDisableOverclock", canDisableOverclock);
            if (damageActionsRemaining >= 0) set(self, "damageActionsRemaining", damageActionsRemaining);
            if (visibleHostileCount >= 0) set(self, "visibleHostileCount", visibleHostileCount);
            set(self, "canMove", canMove);
            boolean attackable = false;
            for (Target target : targets.values()) attackable |= target.canAttack;
            set(self, "canAttack", attackable);
            set(self, "canCast", !skillAims.isEmpty());
            set(self, "canWait", true);
        }
        return self;
    }

    private void appendVisibleActors(JsonValue root, boolean decision) {
        JsonValue publicTargets = array();
        targets.forEach((key, target) -> {
            JsonValue row = actorLocation(decision, key, target.x, target.y);
            set(row, "canFocus", target.canFocus);
            set(row, "attackable", target.canAttack);
            if (decision && target.role != null) set(row, "role", target.role.name());
            publicTargets.addChild(row);
        });
        root.addChild("visibleTargets", publicTargets);
        if (!fish.isEmpty()) {
            JsonValue publicFish = array();
            fish.forEach((key, member) -> {
                JsonValue row = actorLocation(decision, key, member.x, member.y);
                set(row, "order", member.order == null ? "NONE" : member.order.name());
                set(row, "state", member.state.name());
                if (decision) set(row, "canCommand", member.canCommand);
                publicFish.addChild(row);
            });
            root.addChild("visibleFish", publicFish);
        }
    }

    private static JsonValue actorLocation(boolean decision, String handle, int x, int y) {
        JsonValue row = object();
        if (decision) {
            set(row, "id", handle);
            set(row, "x", x);
            set(row, "y", y);
        }
        set(row, "distance", Math.max(Math.abs(x), Math.abs(y)));
        return row;
    }

    private static String boundedJson(JsonValue root) {
        String text = root.toJson(JsonWriter.OutputType.json);
        if (jsonBytes(text) > MAX_BYTES) throw new IllegalStateException("observation bounds");
        return text;
    }

    private static String boundedDecisionJson(JsonValue root, JsonValue forecasts) {
        if (forecasts == null) return boundedJson(root);
        String text = root.toJson(JsonWriter.OutputType.json);
        if (jsonBytes(text) <= MAX_BYTES) return text;

        // Keep the executable reply and effects together. In a crowded view, first drop
        // description fields already represented in that reply.
        for (JsonValue forecast : forecasts) {
            JsonValue reply = forecast.get("reply");
            if (reply.has("step") || reply.has("destination") || "LEAP".equals(reply.getString("skill", ""))) {
                forecast.remove("destination");
            }
            for (String field : new String[]{"aim", "target", "fish", "order", "overclock"}) {
                if (reply.has(field)) forecast.remove(field);
            }
        }
        text = root.toJson(JsonWriter.OutputType.json);
        while (jsonBytes(text) > MAX_BYTES && forecasts.size > 0) {
            forecasts.remove(forecasts.size - 1);
            text = root.toJson(JsonWriter.OutputType.json);
        }
        if (jsonBytes(text) > MAX_BYTES) throw new IllegalStateException("observation bounds");
        return text;
    }

    private static int jsonBytes(String text) { return text.getBytes(StandardCharsets.UTF_8).length; }

    static boolean inRadius(int x, int y) { return x >= -RADIUS && x <= RADIUS && y >= -RADIUS && y <= RADIUS; }
    static int index(int x, int y) { return (y + RADIUS) * SIDE + (x + RADIUS); }
    private static JsonValue array() { return new JsonValue(JsonValue.ValueType.array); }
    private static JsonValue object() { return new JsonValue(JsonValue.ValueType.object); }
    private static void set(JsonValue value, String key, String item) { value.addChild(key, new JsonValue(item)); }
    private static void set(JsonValue value, String key, int item) { value.addChild(key, new JsonValue(item)); }
    private static void set(JsonValue value, String key, boolean item) { value.addChild(key, new JsonValue(item)); }
}
