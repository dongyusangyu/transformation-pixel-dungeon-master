package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import com.badlogic.gdx.utils.JsonValue;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.PrimordialHero;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.InstructionTool.Drone;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Explicit, non-policy player inputs. World and UI guards belong to the runtime. */
public final class AgentMinPlayerActions {
    private AgentMinPlayerActions() { }

    public static boolean supports(String op) {
        return "act.pickup".equals(op) || "act.interact".equals(op)
                || permitsTransition(op) || "act.search".equals(op) || "act.stop".equals(op);
    }

    /** Returns null when valid, otherwise a stable rejection code. Does not advance the game. */
    public static String validate(String op, Map<String, String> args) {
        if (!supports(op)) return "UNSUPPORTED_OPERATION";
        boolean interact = "act.interact".equals(op);
        if (args == null || args.size() != (interact ? 4 : 3)
                || !nonempty(args, "runId") || !nonempty(args, "runEpoch")
                || !nonempty(args, "worldRevision") || (interact && !args.containsKey("cell"))) {
            return "INVALID_ARGUMENTS";
        }
        Hero hero = Dungeon.hero;
        if (hero == null || Dungeon.level == null || !hero.isAlive() || !hero.ready) return "NOT_READY";
        WarBattleController battle = WarCommander.source(hero);
        if (battle != null) return interact && commandUnit(battle, args.get("cell")) != null
                ? null : "HERO_CONTROLLED";
        return validateTarget(op, args);
    }

    /** Call only on the same safe input boundary as validate, after runtime world/UI guards. */
    public static void execute(String op, Map<String, String> args) {
        String error = validate(op, args);
        if (error != null) throw new IllegalArgumentException(error);
        Hero hero = Dungeon.hero;
        if ("act.interact".equals(op) && WarCommander.protects(hero)) {
            hero.handle(Integer.parseInt(args.get("cell")));
            return;
        }
        if ("act.search".equals(op)) {
            hero.search(true);
        } else if ("act.stop".equals(op)) {
            // Never cancel an executing Actor or consume a turn to manufacture readiness.
            hero.interrupt();
        } else {
            Map<String, String> input = new LinkedHashMap<>(args);
            Level level = Dungeon.level;
            int origin = hero.pos;
            HeroAction action = action(op, input);
            int target = "act.interact".equals(op) ? Integer.parseInt(input.get("cell")) : origin;
            Heap heap = level.heaps.get(target);
            LevelTransition transition = permitsTransition(op) ? level.getTransition(origin) : null;
            hero.selectGuardedAction(action, () -> {
                if (Dungeon.hero != hero || Dungeon.level != level || hero.pos != origin
                        || validateTarget(op, input) != null) return false;
                if (action instanceof HeroAction.OpenChest || action instanceof HeroAction.PickUp || action instanceof HeroAction.Buy) {
                    if (level.heaps.get(target) != heap) return false;
                }
                if (transition != null && level.getTransition(origin) != transition) return false;
                HeroAction current = action(op, input);
                return current.getClass() == action.getClass() && current.dst == action.dst
                        && (!(action instanceof HeroAction.Interact)
                        || ((HeroAction.Interact) current).ch == ((HeroAction.Interact) action).ch);
            });
        }
    }

    public static boolean permitsTransition(String op) {
        return "act.descend".equals(op) || "act.ascend".equals(op);
    }

    public static int stepCell(int dx, int dy) {
        Level level = Dungeon.level;
        int width = level.width(), pos = Dungeon.hero.pos;
        int x = pos % width + dx, y = pos / width + dy;
        return x < 0 || x >= width || y < 0 || y >= level.height() ? -1 : y * width + x;
    }

    public static boolean canStepOnTerrain(int terrain) {
        return (Terrain.flags[terrain] & (Terrain.PASSABLE | Terrain.AVOID)) != 0;
    }

    public static String attackRejection(Mob target) {
        if (target == null || !Dungeon.level.mobs.contains(target) || !AgentMinVisibleObjects.mobVisible(Dungeon.level, target))
            return "TARGET_NOT_VISIBLE";
        if (target.heroShouldInteract()) return "TARGET_NOT_ATTACKABLE";
        if (Dungeon.hero.isCharmedBy(target)) return "CHARMED";
        return Dungeon.hero.canAttack(target) ? null : "TARGET_OUT_OF_REACH";
    }

    /** Only at a settled render boundary. Do not use long-range pathfinding as a visibility probe. */
    static JsonValue captureHints(AgentMinVisibleEnemies enemies, int[] tiles) {
        Hero hero = Dungeon.hero;
        JsonValue actions = new JsonValue(JsonValue.ValueType.array);
        WarBattleController battle = WarCommander.source(hero);
        if (battle != null) {
            hint(actions, "act.wait", Collections.emptyMap());
            for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
                if (mob instanceof PrimordialHero && AgentMinVisibleObjects.mobVisible(Dungeon.level, mob)
                        && battle.controls((PrimordialHero) mob)) {
                    hint(actions, "act.interact", Collections.singletonMap("cell", Integer.toString(mob.pos)));
                }
            }
            return actions;
        }
        for (String op : new String[]{"act.wait", "act.rest", "act.search", "act.stop", "act.pickup", "act.ascend", "act.descend"}) {
            if (validateTarget(op, Collections.emptyMap()) == null) hint(actions, op, Collections.emptyMap());
        }
        Level level = Dungeon.level;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                int cell = stepCell(dx, dy);
                if (cell < 0 || tiles[cell] < 0) continue;
                if (cell != hero.pos && !hero.rooted && canStepOnTerrain(tiles[cell])) {
                    Map<String, String> step = new LinkedHashMap<>();
                    step.put("dx", Integer.toString(dx));
                    step.put("dy", Integer.toString(dy));
                    hint(actions, "act.move", step);
                }
                Map<String, String> interact = Collections.singletonMap("cell", Integer.toString(cell));
                if (validateTarget("act.interact", interact) == null) hint(actions, "act.interact", interact);
            }
        }
        for (Mob mob : level.mobs.toArray(new Mob[0])) {
            if (!(mob instanceof Drone) || !AgentMinVisibleObjects.mobVisible(level, mob)
                    || level.adjacent(hero.pos, mob.pos)) continue;
            Map<String, String> interact = Collections.singletonMap("cell", Integer.toString(mob.pos));
            if (validateTarget("act.interact", interact) == null) hint(actions, "act.interact", interact);
        }
        enemies.forEach((handle, mob) -> {
            if (level.adjacent(hero.pos, mob.pos) && attackRejection(mob) == null) {
                hint(actions, "act.attack", Collections.singletonMap("target", handle));
            }
        });
        return actions;
    }

    private static void hint(JsonValue actions, String op, Map<String, String> fields) {
        JsonValue action = new JsonValue(JsonValue.ValueType.object);
        JsonValue args = new JsonValue(JsonValue.ValueType.object);
        fields.forEach((key, value) -> args.addChild(key, new JsonValue(value)));
        action.addChild("operation", new JsonValue(op));
        action.addChild("arguments", args);
        actions.addChild(action);
    }

    private static boolean nonempty(Map<String, String> args, String key) {
        return args.get(key) != null && !args.get(key).isEmpty();
    }

    private static String validateTarget(String op, Map<String, String> args) {
        Hero hero = Dungeon.hero;
        Level level = Dungeon.level;
        if ("act.interact".equals(op)) {
            int cell;
            try { cell = Integer.parseInt(args.get("cell")); }
            catch (NumberFormatException error) { return "INVALID_CELL"; }
            if (cell < 0 || cell >= level.length()) return "INVALID_CELL";
            // Do not inspect terrain, heaps or actors until the cell is currently visible.
            if (!AgentMinVisibleObjects.cellVisible(level, cell)) return "TARGET_NOT_VISIBLE";
            Heap heap = visibleHeapAt(level, cell);
            if (heap != null && heap.type == Heap.Type.FOR_SALE) {
                if (hero.pos != cell) return "NOT_ON_OFFER";
                return heap.size() == 1 && heap.peek().value() > 0 ? null : "TARGET_NOT_INTERACTABLE";
            }
            Mob mob = visibleMobAt(level, cell);
            boolean opensContainer = heap != null && heap.type != Heap.Type.HEAP;
            // A visible allied drone can take remote orders directly; never enqueue movement to another target.
            if (!level.adjacent(hero.pos, cell) && !(cell == hero.pos && mob == null && opensContainer)
                    && !(mob instanceof Drone && mob.alignment == Char.Alignment.ALLY)) {
                return "TARGET_NOT_ADJACENT";
            }
            if (mob != null) {
                return mob.heroShouldInteract() && mob.canInteract(hero)
                        ? null : "TARGET_NOT_INTERACTABLE";
            }
            if (opensContainer) return null;
            int terrain = level.map[cell];
            return terrain == Terrain.DOOR || terrain == Terrain.ALCHEMY || lockedDoor(terrain) ? null : "TARGET_NOT_INTERACTABLE";
        }
        if ("act.pickup".equals(op)) {
            Heap heap = visibleHeapAt(level, hero.pos);
            return heap != null && heap.type == Heap.Type.HEAP && !heap.isEmpty() ? null : "NOTHING_TO_PICK_UP";
        }
        if (permitsTransition(op)) {
            LevelTransition transition = level.transitions == null ? null : level.getTransition(hero.pos);
            if (transition == null || transition.type == null) return "NOT_ON_STAIRS";
            boolean down = transition.type == LevelTransition.Type.REGULAR_EXIT
                    || transition.type == LevelTransition.Type.BRANCH_EXIT;
            if (down != "act.descend".equals(op)) return "WRONG_STAIRS";
            if (level.locked) return "LEVEL_LOCKED";
            if (hero.rooted) return "ROOTED";
            if ((level.plants != null && level.plants.containsKey(hero.pos))
                    || !Dungeon.levelTransitionAllowed(Dungeon.depth, Dungeon.branch, transition.type)) {
                return "TRANSITION_NOT_ALLOWED";
            }
        }
        return null;
    }

    private static HeroAction action(String op, Map<String, String> args) {
        if ("act.pickup".equals(op)) return new HeroAction.PickUp(Dungeon.hero.pos);
        if (permitsTransition(op)) return new HeroAction.LvlTransition(Dungeon.hero.pos);
        int cell = Integer.parseInt(args.get("cell"));
        Level level = Dungeon.level;
        Heap heap = visibleHeapAt(level, cell);
        if (heap != null && heap.type == Heap.Type.FOR_SALE) return new HeroAction.Buy(cell);
        Mob mob = visibleMobAt(level, cell);
        if (mob != null) return new HeroAction.Interact(mob);
        if (heap != null && heap.type != Heap.Type.HEAP && heap.type != Heap.Type.FOR_SALE) {
            return new HeroAction.OpenChest(cell);
        }
        if (lockedDoor(level.map[cell])) return new HeroAction.Unlock(cell);
        if (level.map[cell] == Terrain.ALCHEMY) return new HeroAction.Alchemy(cell);
        // An ordinary door opens through a real step, including all normal movement effects.
        return new HeroAction.Move(cell);
    }

    private static boolean lockedDoor(int terrain) {
        return terrain == Terrain.LOCKED_DOOR || terrain == Terrain.HERO_LKD_DR
                || terrain == Terrain.CRYSTAL_DOOR || terrain == Terrain.LOCKED_EXIT;
    }

    private static Heap visibleHeapAt(Level level, int cell) {
        Heap heap = level.heaps == null ? null : level.heaps.get(cell);
        return AgentMinVisibleObjects.heapVisible(level, heap) ? heap : null;
    }

    private static Mob visibleMobAt(Level level, int cell) {
        for (Mob mob : level.mobs)
            if (mob != null && mob.pos == cell && AgentMinVisibleObjects.mobVisible(level, mob)) return mob;
        return null;
    }

    private static PrimordialHero commandUnit(WarBattleController battle, String cell) {
        final int position;
        try { position = Integer.parseInt(cell); }
        catch (NumberFormatException invalid) { return null; }
        Mob unit = visibleMobAt(Dungeon.level, position);
        return unit instanceof PrimordialHero && battle.controls((PrimordialHero) unit)
                ? (PrimordialHero) unit : null;
    }
}
