package com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai;

import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleCommand.Action;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleCommand.Direction;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleCommand.Order;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleCommand.Point;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleCommand.Skill;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleObservationBuilder.Snapshot;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleObservationBuilder.Fish;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleObservationBuilder.Surface;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleObservationBuilder.Target;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleObservationBuilder.Tile;

import java.util.ArrayDeque;
import java.util.Arrays;

/** Converts one advertised command into a single, revalidated native intent. */
public final class WhaleCommandRules {
    private WhaleCommandRules() {}

    public interface Context {
        int origin();
        boolean mayFocus(int actorId);
        boolean mayStep(int cell);
        boolean mayAttack(int actorId);
        boolean mayCast(Skill skill, Direction direction, int cell, int actorId);
        default boolean mayCast(Skill skill, Direction direction, int cell, int actorId, Boolean overclock) {
            return mayCast(skill, direction, cell, actorId);
        }
        default boolean maySetOverclock(boolean enabled) { return false; }
        default boolean mayCommand(int fishId, Order order, int cell, int targetId) { return false; }
    }

    public static final class Intent {
        public final Action action;
        public final int cell, target, focus;
        public final Skill skill;
        public final Direction direction;
        public final int fishId;
        public final Order order;
        /** Optional mode request, committed as part of this primary action. */
        public final Boolean overclock;

        private Intent(Action action, int cell, int target, int focus, Skill skill, Direction direction) {
            this(action, cell, target, focus, skill, direction, -1, null, null);
        }

        private Intent(Action action, int cell, int target, int focus, Skill skill, Direction direction,
                       int fishId, Order order, Boolean overclock) {
            this.action = action;
            this.cell = cell;
            this.target = target;
            this.focus = focus;
            this.skill = skill;
            this.direction = direction;
            this.fishId = fishId;
            this.order = order;
            this.overclock = overclock;
        }

        public static Intent waitTurn(int focus) { return new Intent(Action.WAIT, -1, -1, focus, null, null); }
        public static Intent step(int cell, int focus) { return new Intent(Action.MOVE, cell, -1, focus, null, null); }
        public static Intent attack(int target, int focus) { return new Intent(Action.ATTACK, -1, target, focus, null, null); }
        public static Intent cast(Skill skill, Direction direction, int cell, int target, int focus) {
            return new Intent(Action.CAST, cell, target, focus, skill, direction);
        }
        public static Intent command(int fishId, Order order, int cell, int targetId) {
            return new Intent(Action.COMMAND, cell, targetId, -1, null, null, fishId, order, null);
        }

        public Intent withOverclock(Boolean enabled) {
            return new Intent(action, cell, target, focus, skill, direction, fishId, order, enabled);
        }

        public String label() { return action == Action.CAST ? skill.name() : action.name(); }
    }

    public static Intent validate(Context context, Snapshot snapshot, WhaleCommand command) {
        if (context == null || snapshot == null || snapshot.origin != context.origin()) return null;
        Intent intent = fromObservation(snapshot, command);
        if (intent == null) return null;
        if (command instanceof WhaleCommand.Tactical) {
            int subject = snapshot.candidate(((WhaleCommand.Tactical) command).candidateId()).subject;
            if (subject >= 0 && !context.mayFocus(subject)) return null;
        }
        return revalidate(context, intent) ? intent : null;
    }

    /** Tests the request contract without consulting private or newly changed world state. */
    public static boolean advertised(Snapshot snapshot, WhaleCommand command) {
        return snapshot != null && fromObservation(snapshot, command) != null;
    }

    private static Intent fromObservation(Snapshot snapshot, WhaleCommand command) {
        Intent intent;
        if (command instanceof WhaleCommand.Tactical) {
            WhaleCommand.Tactical tactical = (WhaleCommand.Tactical) command;
            WhaleObservationBuilder.Candidate entry = snapshot.candidate(tactical.candidateId());
            if (entry == null || entry.tactic != tactical.tactic()) return null;
            intent = entry.intent;
            if (intent.action == Action.COMMAND && !publicOrder(snapshot, intent)) return null;
        } else if (command instanceof WhaleCommand.Direct) {
            WhaleCommand.Direct direct = (WhaleCommand.Direct) command;
            intent = asIntent(snapshot, direct);
            if (intent != null && direct.overclock() != null) {
                if (!snapshot.advertisesOverclock(direct.overclock())) return null;
                intent = intent.withOverclock(direct.overclock());
            }
        } else {
            return null;
        }
        return intent;
    }

    public static boolean revalidate(Context context, Intent intent) {
        if (intent == null || intent.focus >= 0 && !context.mayFocus(intent.focus)
                || intent.overclock != null && !context.maySetOverclock(intent.overclock)) return false;
        switch (intent.action) {
            case WAIT: return true;
            case MOVE: return context.mayStep(intent.cell);
            case ATTACK: return context.mayAttack(intent.target);
            case CAST: return context.mayCast(intent.skill, intent.direction, intent.cell, intent.target, intent.overclock);
            case COMMAND:
                return intent.fishId > 0 && (intent.order == Order.FOCUS && intent.target > 0 && intent.cell == -1
                        || intent.order == Order.MOVE_TO && intent.cell >= 0 && intent.target == -1)
                        && context.mayCommand(intent.fishId, intent.order, intent.cell, intent.target);
            default: return false;
        }
    }

    private static Intent asIntent(Snapshot snapshot, WhaleCommand.Direct command) {
        int focus = -1;
        if (command.focus() != null) {
            Target target = snapshot.target(command.focus());
            if (target == null || !target.canFocus) return null;
            focus = target.actorId;
        }
        switch (command.action()) {
            case WAIT: return Intent.waitTurn(focus);
            case ATTACK:
                Target attacked = snapshot.target(command.target());
                return attacked != null && attacked.canAttack && (focus < 0 || focus == attacked.actorId)
                        ? Intent.attack(attacked.actorId, focus) : null;
            case MOVE:
                if (!snapshot.canMove) return null;
                if (command.step() != null) {
                    int x = command.step().x(), y = command.step().y();
                    return canStep(snapshot, 0, 0, x, y) ? Intent.step(snapshot.absoluteCell(x, y), focus) : null;
                } else {
                    Point p = command.destination();
                    int first = firstStep(snapshot, p.x(), p.y());
                    return first < 0 ? null : Intent.step(first, focus);
                }
            case CAST:
                Point cell = command.cell();
                String aim = command.direction() != null ? command.direction().name()
                        : cell != null ? cell.x() + "," + cell.y() : "-";
                if (!snapshot.advertises(command.skill(), aim)) return null;
                int aimedTarget = snapshot.aimedTarget(command.skill(), aim);
                if (aimedTarget >= 0 && focus >= 0 && focus != aimedTarget) return null;
                return Intent.cast(command.skill(), command.direction(),
                        cell == null ? -1 : snapshot.absoluteCell(cell.x(), cell.y()), aimedTarget, focus);
            case COMMAND:
                Fish fish = snapshot.fish(command.fish());
                if (fish == null || !fish.canCommand) return null;
                if (command.order() == Order.FOCUS) {
                    Target aimed = snapshot.target(command.target());
                    return aimed == null || !aimed.canFocus ? null : Intent.command(fish.actorId, Order.FOCUS, -1, aimed.actorId);
                }
                Point goal = command.destination();
                if (firstStep(snapshot, fish.x, fish.y, goal.x(), goal.y()) < 0) return null;
                return Intent.command(fish.actorId, Order.MOVE_TO, snapshot.absoluteCell(goal.x(), goal.y()), -1);
            default: return null;
        }
    }

    private static boolean publicOrder(Snapshot snapshot, Intent intent) {
        Fish fish = snapshot.fishByActor(intent.fishId);
        if (fish == null || !fish.canCommand) return false;
        if (intent.order == Order.FOCUS) return snapshot.focusableActor(intent.target);
        if (intent.order != Order.MOVE_TO || intent.cell < 0 || intent.cell >= snapshot.width * snapshot.height) return false;
        int x = intent.cell % snapshot.width - snapshot.origin % snapshot.width;
        int y = intent.cell / snapshot.width - snapshot.origin / snapshot.width;
        return firstStep(snapshot, fish.x, fish.y, x, y) >= 0;
    }

    /** One path step from public cells only, in a fixed tie order for replay. */
    public static int firstStep(Snapshot snapshot, int x, int y) {
        return firstStep(snapshot, 0, 0, x, y, false);
    }

    /** Receiver-relative path search using Boss-relative public coordinates; result is an internal absolute tile. */
    public static int firstStep(Snapshot snapshot, int fromX, int fromY, int goalX, int goalY) {
        return firstStep(snapshot, fromX, fromY, goalX, goalY, true);
    }

    private static int firstStep(Snapshot snapshot, int fromX, int fromY, int x, int y, boolean fish) {
        Tile destination = snapshot.tile(x, y);
        if (snapshot.tile(fromX, fromY) == null || destination == null || !destination.canEnter()
                || x == fromX && y == fromY || fish && destination.surface == Surface.FOAM) return -1;
        int side = WhaleObservationBuilder.SIDE, radius = WhaleObservationBuilder.RADIUS;
        int[] first = new int[side * side];
        Arrays.fill(first, -2);
        int[] distance = new int[first.length];
        int origin = WhaleObservationBuilder.index(fromX, fromY);
        first[origin] = -1;
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(origin);
        while (!queue.isEmpty()) {
            int node = queue.removeFirst();
            if (fish && distance[node] == 3) continue;
            int hereX = node % side - radius, hereY = node / side - radius;
            for (int[] d : NEIGHBORS) {
                int nx = hereX + d[0], ny = hereY + d[1];
                if (!canStep(snapshot, hereX, hereY, nx, ny)) continue;
                if (fish && snapshot.tile(nx, ny).surface == Surface.FOAM) continue;
                int next = WhaleObservationBuilder.index(nx, ny);
                if (first[next] != -2) continue;
                first[next] = node == origin ? snapshot.absoluteCell(nx, ny) : first[node];
                distance[next] = distance[node] + 1;
                if (nx == x && ny == y) return first[next];
                queue.addLast(next);
            }
        }
        return -1;
    }

    private static final int[][] NEIGHBORS = {{0,-1},{1,0},{0,1},{-1,0},{1,-1},{1,1},{-1,1},{-1,-1}};
    public static boolean canStep(Snapshot snapshot, int x, int y, int nx, int ny) {
        Tile to = snapshot.tile(nx, ny);
        if (to == null || !to.canEnter()) return false;
        if (nx == x || ny == y) return true;
        return !blocksCorner(snapshot.tile(x, ny)) && !blocksCorner(snapshot.tile(nx, y));
    }

    private static boolean blocksCorner(Tile tile) { return tile == null || tile.blocksCorner(); }
}
