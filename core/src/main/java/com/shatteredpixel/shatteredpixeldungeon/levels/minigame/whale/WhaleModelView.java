package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss.YogReal;
import com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss.YogRealFist;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.testboss.TestYogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleCommand;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleCommandRules;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleObservationBuilder;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleObservationBuilder.Forecast;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleObservationBuilder.Snapshot;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleObservationBuilder.Surface;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleObservationBuilder.TargetRole;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleObservationBuilder.Tile;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.noosa.Group;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleObservationBuilder.Effect.*;

/** Projects the live scene into radius-limited public geometry before generating suggestions. */
final class WhaleModelView {
    private WhaleModelView() {}

    static Snapshot capture(DeepSeekWhale boss, Level level, WhaleEncounter encounter, WhaleCommand.Mode mode,
                            long snapshotId, boolean mobile) {
        return capture(boss, level, encounter, mode, snapshotId, mobile, null);
    }

    static String narration(DeepSeekWhale boss, Level level, WhaleEncounter encounter) {
        boolean[] fov = fieldOfView(boss, level);
        List<Char> visible = visibleActors(boss, level, fov);
        WhaleCombat current = boss.combat();
        WhaleObservationBuilder output = observation(boss, level, current, current.slot(), false);
        observeBoard(output, boss, level, encounter, boss.canGiveSchoolOrder(current.slot()), fov, visible, null);
        return output.narrationJson();
    }

    static List<WhaleCommandRules.Intent> localSchoolOrders(DeepSeekWhale boss, Level level, WhaleEncounter encounter) {
        List<WhaleCommandRules.Intent> orders = new ArrayList<>();
        capture(boss, level, encounter, WhaleCommand.Mode.DIRECT, boss.combat().slot(), true, orders);
        return orders;
    }

    private static Snapshot capture(DeepSeekWhale boss, Level level, WhaleEncounter encounter, WhaleCommand.Mode mode,
                                    long snapshotId, boolean mobile, List<WhaleCommandRules.Intent> schoolOnly) {
        boolean[] fov = fieldOfView(boss, level);
        int visibleHostiles = boss.visibleHostileCount(fov);
        int origin = boss.pos, width = level.width(), radius = WhaleObservationBuilder.RADIUS;
        List<Char> visible = visibleActors(boss, level, fov);
        // Apply model-only priority. The local school preview still ranks by distance.
        Char gatekeeper = schoolOnly == null ? visibleGatekeeper(boss, visible) : null;
        Char focus = gatekeeper != null && boss.modelTargetEligible(gatekeeper) ? gatekeeper : null;
        if (focus == null) for (Char ch : visible) if (boss.modelTargetEligible(ch)) {
            focus = ch;
            break;
        }
        float decisionTime = Actor.absoluteTime() + (schoolOnly == null ? Math.max(0, boss.cooldown()) : 0);
        WhaleCombat forecast = schoolOnly == null ? boss.combat().forecastNext(decisionTime) : boss.combat();
        WhaleObservationBuilder output = observation(boss, level, forecast, snapshotId, mobile);
        output.damageActionsRemaining(forecast.damageActionsRemaining());
        output.visibleHostileCount(visibleHostiles);
        boolean canCommandSchool = boss.canGiveSchoolOrder(forecast.slot(), forecast.throttled());
        observeBoard(output, boss, level, encounter, canCommandSchool, fov, visible, gatekeeper);
        if (schoolOnly == null) observeEnemyWarnings(output, boss, level);
        Snapshot publicBoard = output.projection();
        List<WhaleCommandRules.Intent> commands = schoolSuggestions(level, publicBoard, visible, focus, canCommandSchool);
        if (schoolOnly != null) {
            schoolOnly.addAll(commands);
            return publicBoard;
        }
        Tile originTile = publicBoard.tile(0, 0);
        CandidateForecasts candidates = new CandidateForecasts(output, forecast, boss, decisionTime,
                originTile != null && originTile.enemyWarning);
        for (WhaleCommandRules.Intent command : commands) {
            candidates.offer(command.order == WhaleCommand.Order.FOCUS ? WhaleCommand.Tactic.PRESSURE : WhaleCommand.Tactic.FLANK,
                    command, 1, new Forecast().against(focus.id())
                            .with(FLIGHT_LANE, command.order == WhaleCommand.Order.FOCUS
                                    ? BubbleLane.CURRENT : BubbleLane.IF_ARRIVES));
        }
        boss.tacticalHistory().appendTo(output, boss.combat().slot());
        WhaleAbilities abilities = new WhaleAbilities(forecast);
        WhaleAbilities.Arena preview = new PublicArena(publicBoard, mobile, boss, visible, boss.canEatRice(visibleHostiles));
        int targetId = focus == null ? -1 : focus.id();
        int targetCell = focus == null ? -1 : focus.pos;
        int homeDistance = focus == null ? -1 : level.distance(origin, targetCell);
        boolean canBudgetPunch = !forecast.throttled() && forecast.compute() >= WhaleCombat.Skill.PUNCH.computeCost;
        for (WhaleCommand.Skill modelSkill : WhaleCommand.Skill.values()) {
            WhaleCombat.Skill skill = WhaleCombat.Skill.valueOf(modelSkill.name());
            if (skill == WhaleCombat.Skill.PREDICT_PUNCH) continue;
            output.computeCost(modelSkill, skill.computeCost);
            output.cooldown(modelSkill, (int) Math.max(0L, forecast.readyAt(skill) - forecast.slot()));
            if (!forecast.canStart(skill)) continue;
            if (skill == WhaleCombat.Skill.LEAP) {
                if (focus == null) continue;
                int best = -1, bestRank = Integer.MIN_VALUE;
                for (int y = -radius; y <= radius; y++) for (int x = -radius; x <= radius; x++) {
                    int cell = publicBoard.absoluteCell(x, y);
                    if (abilities.validate(preview, skill, null, -1, cell, -1) == null) continue;
                    output.legalAim(modelSkill, x + "," + y);
                    int distance = level.distance(cell, targetCell);
                    Cover change = coverChange(publicBoard, origin, cell, targetCell);
                    int rank = -Math.abs(distance - (canBudgetPunch ? 2 : 4)) * 2
                            + (change == Cover.GAIN ? 3 : change == Cover.LOSE ? -2 : 0);
                    if (publicBoard.tile(x, y).enemyWarning) rank -= 24;
                    if (rank > bestRank) {
                        best = cell;
                        bestRank = rank;
                    }
                }
                if (best >= 0) {
                    candidates.offer(WhaleCommand.Tactic.REPOSITION,
                            WhaleCommandRules.Intent.cast(modelSkill, null, best, -1, -1), 2,
                            movementEffect(publicBoard, best, targetCell, false, level).against(targetId)
                                    .with(REQUIRES_FREE_LANDING, true));
                }
            } else if (skill == WhaleCombat.Skill.RICE) {
                if (abilities.validate(preview, skill, null, -1, -1, -1) != null) {
                    output.legalAim(modelSkill, "-");
                    candidates.offer(WhaleCommand.Tactic.RECOVER, WhaleCommandRules.Intent.cast(modelSkill, null, -1, -1, -1),
                            WhaleCombat.MEAL_TURNS, new Forecast().with(RICE_IF_FINISHED, 1)
                                    .with(HEAL_IF_FINISHED, Math.max(0, Math.min(boss.HT - boss.HP, WhaleCombat.mealHealing(boss.HT)))));
                }
            } else if (skill == WhaleCombat.Skill.MIRAGE) {
                if (abilities.validate(preview, skill, null, -1, -1, -1) != null) {
                    output.legalAim(modelSkill, "-");
                    candidates.offer(WhaleCommand.Tactic.DEFEND, WhaleCommandRules.Intent.cast(modelSkill, null, -1, -1, -1),
                            1, new Forecast()
                                    .with(MIRAGE_TURNS, WhaleCombat.MIRAGE_TURNS)
                                    .with(EVASION_MULTIPLIER, WhaleCombat.MIRAGE_EVASION_MULTIPLIER));
                }
            } else if (focus != null) {
                WhaleCombat.Cast best = null;
                int bestRank = Integer.MIN_VALUE;
                for (WhaleGeometry.Direction facing : WhaleGeometry.Direction.values()) {
                    int required = skill == WhaleCombat.Skill.SHIELD ? -1 : targetId;
                    WhaleCombat.Cast cast = abilities.validate(preview, skill, facing, required, -1, -1);
                    if (cast == null) continue;
                    if (skill.dealsDamage()) output.legalAim(modelSkill, facing.name(), targetId);
                    else output.legalAim(modelSkill, facing.name());
                    int rank = facing == WhaleLocalPolicy.fromTo(width, origin, targetCell) ? 1 : 0;
                    if (skill.dealsDamage()) {
                        int[] warning = cast.dangerCells();
                        rank += (contains(warning, targetCell) ? 24 : 0)
                                - (cast.isTrackingPunch() ? 0 : 4 * knownEscapes(publicBoard, targetCell, warning))
                                - (cast.reefStop() ? 8 : 0);
                    }
                    if (rank > bestRank) {
                        best = cast;
                        bestRank = rank;
                    }
                }
                if (best != null) {
                    WhaleCommand.Tactic tactic = skill == WhaleCombat.Skill.SHIELD
                            ? WhaleCommand.Tactic.DEFEND : WhaleCommand.Tactic.PRESSURE;
                    WhaleCommand.Direction direction = WhaleCommand.Direction.valueOf(best.direction().name());
                    candidates.offer(tactic, WhaleCommandRules.Intent.cast(modelSkill, direction, -1,
                                    skill.dealsDamage() ? targetId : -1, -1),
                            skill == WhaleCombat.Skill.SHIELD ? 1 : 2,
                            skillEffect(best, publicBoard, targetCell).against(targetId));
                }
            }
        }
        if (focus != null) {
            // A blocker or fragile add can matter more than the nearest hostile. Offer a second
            // distinct adjacent target without spending the whole candidate budget on melee.
            int attacks = 0;
            if (level.adjacent(origin, focus.pos)) {
                candidates.offer(WhaleCommand.Tactic.PRESSURE, WhaleCommandRules.Intent.attack(focus.id(), -1),
                        1, new Forecast());
                attacks++;
            }
            for (Char candidate : visible) {
                if (attacks == 2 || !level.adjacent(origin, candidate.pos)) break;
                if (candidate == focus || !boss.modelTargetEligible(candidate)) continue;
                candidates.offer(WhaleCommand.Tactic.PRESSURE, WhaleCommandRules.Intent.attack(candidate.id(), -1),
                        1, new Forecast());
                attacks++;
            }
            if (mobile) {
                int[] best = {-1, -1, -1}, ranks = {Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
                for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++) {
                    if (x == 0 && y == 0 || !WhaleCommandRules.canStep(publicBoard, 0, 0, x, y)) continue;
                    int cell = publicBoard.absoluteCell(x, y);
                    int distance = level.distance(cell, targetCell), family = Integer.compare(distance, homeDistance) + 1;
                    Cover change = coverChange(publicBoard, origin, cell, targetCell);
                    Tile destination = publicBoard.tile(x, y);
                    int rank = destination.surface == Surface.FOAM ? -16 : 0;
                    if (destination.enemyWarning) rank -= 24;
                    if (change == Cover.GAIN) rank += canBudgetPunch ? 2 : 5;
                    if (change == Cover.LOSE) rank -= canBudgetPunch ? 1 : 5;
                    rank += Math.abs(distance - homeDistance);
                    if (rank > ranks[family]) {
                        best[family] = cell;
                        ranks[family] = rank;
                    }
                }
                WhaleCommand.Tactic[] tactics = {WhaleCommand.Tactic.REPOSITION, WhaleCommand.Tactic.FLANK, WhaleCommand.Tactic.KITE};
                for (int i = 0; i < best.length; i++) if (best[i] >= 0) {
                    candidates.offer(tactics[i], WhaleCommandRules.Intent.step(best[i], -1), 1,
                            movementEffect(publicBoard, best[i], targetCell, true, level).against(targetId));
                }
            }
        }
        if (mode == WhaleCommand.Mode.DIRECT) {
            candidates.offer(WhaleCommand.Tactic.RECOVER, WhaleCommandRules.Intent.waitTurn(-1), 1, new Forecast());
        }
        candidates.addToggleVariants(visibleHostiles > DeepSeekWhale.MEAL_MAX_VISIBLE_HOSTILES);
        return output.build(mode);
    }

    private static final class CandidateForecasts {
        private final WhaleObservationBuilder output;
        private final WhaleCombat resources;
        private final DeepSeekWhale boss;
        private final float decisionTime;
        private final boolean startsInEnemyWarning;
        private final List<Proposal> proposed = new ArrayList<>();

        private CandidateForecasts(WhaleObservationBuilder output, WhaleCombat resources, DeepSeekWhale boss,
                                   float decisionTime, boolean startsInEnemyWarning) {
            this.output = output;
            this.resources = resources;
            this.boss = boss;
            this.decisionTime = decisionTime;
            this.startsInEnemyWarning = startsInEnemyWarning;
        }

        private void offer(WhaleCommand.Tactic tactic, WhaleCommandRules.Intent intent, int turns, Forecast geometry) {
            Proposal proposal = new Proposal(intent, turns, geometry);
            proposed.add(proposal);
            output.candidate(tactic, intent, effects(proposal, null));
        }

        private void addToggleVariants(boolean crowded) {
            boolean next = !resources.overclocked();
            if (!resources.maySetOverclock(next)) return;
            Set<String> offered = new HashSet<>();
            // MOVE has one boost slot. If already in a published threat, let it go to a
            // safe exit rather than the first closing move, even if that move is a flank or retreat.
            List<Proposal> prioritized = new ArrayList<>(proposed);
            if (next) prioritized.sort(Comparator.comparing((Proposal p) -> !p.geometry.isTrue(LEAVES_ENEMY_WARNING))
                    .thenComparing(p -> !crowded || p.intent.skill != WhaleCommand.Skill.MIRAGE));
            // Do not let spells fill all the variants when ordinary actions can conserve compute.
            else prioritized.sort(Comparator.comparing(p -> p.intent.action != WhaleCommand.Action.ATTACK
                    && p.intent.action != WhaleCommand.Action.MOVE));
            for (Proposal proposal : prioritized) {
                WhaleCommandRules.Intent intent = proposal.intent;
                // Enable Mirage and Overclock together when fighting a crowd. A safe
                // escape still gets first pick when the whale is already in a warning.
                if (intent.action == WhaleCommand.Action.WAIT
                        || next && intent.action != WhaleCommand.Action.MOVE
                        && intent.action != WhaleCommand.Action.ATTACK
                        && intent.skill != WhaleCommand.Skill.PUNCH
                        && !(crowded && intent.skill == WhaleCommand.Skill.MIRAGE)) continue;
                if (intent.skill != null && !resources.canStart(WhaleCombat.Skill.valueOf(intent.skill.name()), next)) continue;
                if (!offered.contains(intent.label()) && output.overclockVariant(intent, next, effects(proposal, next))) {
                    offered.add(intent.label());
                    if (offered.size() >= 3) break;
                }
            }
        }

        private Forecast effects(Proposal proposal, Boolean overclock) {
            WhaleCommandRules.Intent intent = proposal.intent;
            WhaleCombat.Skill skill = intent.skill == null ? null : WhaleCombat.Skill.valueOf(intent.skill.name());
            int cost = skill == null ? 0 : skill.computeCost;
            boolean boosted = overclock == null ? resources.overclocked() : overclock;
            double elapsed = proposal.turns;
            if (intent.action == WhaleCommand.Action.MOVE) {
                double speed = boss.speed();
                if (boss.combat().overclocked()) speed /= DeepSeekWhale.OVERCLOCK_WALK_MULTIPLIER;
                if (boosted) speed *= DeepSeekWhale.OVERCLOCK_WALK_MULTIPLIER;
                if (speed > 0 && Double.isFinite(speed)) elapsed = Actor.TICK / speed;
                WhaleFoamDebt debt = boss.buff(WhaleFoamDebt.class);
                if (!boss.flying && debt != null && debt.pendingAt(decisionTime)) elapsed += .5f * Actor.TICK;
            } else if (intent.action == WhaleCommand.Action.ATTACK) {
                elapsed = boss.attackDelay(boosted);
            }
            WhaleCombat.ComputeForecast compute = resources.forecastCompute(cost, overclock, elapsed);
            Forecast result = proposal.geometry.copy().with(TURNS, proposal.turns)
                    .with(WORLD_TURNS, Math.round(elapsed * 1000.0) / 1000.0)
                    .with(COMPUTE_COST, cost).with(COMPUTE_AFTER_COST, compute.afterCost)
                    .with(DAMAGE_ACTIONS_AFTER, resources.forecastDamageActionsAfter(skill,
                            intent.action != WhaleCommand.Action.WAIT))
                    .with(COMPUTE_AFTER_TURNS, compute.afterTurns)
                    .with(THROTTLED_AFTER_TURNS, compute.throttledAfterTurns)
                    .with(OVERCLOCKED_AFTER_TURNS, compute.overclockedAfterTurns);
            if (startsInEnemyWarning && !proposal.geometry.isTrue(LEAVES_ENEMY_WARNING)) {
                result.with(EXPOSED_UNTIL_NEXT_ACTION, true);
            }
            if (!resources.throttled() && (compute.throttledAfterCost || compute.throttledAfterTurns)) {
                result.with(ENTERS_THROTTLE, true);
            }
            if ((resources.throttled() || compute.throttledAfterCost) && !compute.throttledAfterTurns) {
                result.with(EXITS_THROTTLE, true);
            }
            if (intent.action == WhaleCommand.Action.ATTACK || skill != null && skill.dealsDamage()) {
                int min = skill == null ? WhaleCombat.JAB_MIN : skill.minDamage;
                int max = skill == null ? WhaleCombat.JAB_MAX : skill.maxDamage;
                result.with(RAW_DAMAGE_MIN, DeepSeekWhale.scaledDamage(min, boosted, resources.throttled()))
                        .with(RAW_DAMAGE_MAX, DeepSeekWhale.scaledDamage(max, boosted, resources.throttled()));
            }
            return result;
        }
    }

    private static final class Proposal {
        private final WhaleCommandRules.Intent intent;
        private final int turns;
        private final Forecast geometry;

        private Proposal(WhaleCommandRules.Intent intent, int turns, Forecast geometry) {
            this.intent = intent;
            this.turns = turns;
            this.geometry = geometry;
        }
    }

    private static Forecast skillEffect(WhaleCombat.Cast cast, Snapshot board, int targetCell) {
        WhaleCombat.Skill skill = cast.skill();
        Forecast effect = new Forecast();
        if (skill == WhaleCombat.Skill.SHIELD) {
            return effect.with(BLOCKS_FIRST_HIT, true).with(SHIELD_TURNS, WhaleCombat.SHIELD_TURNS);
        }
        int[] warning = cast.dangerCells();
        effect.with(TARGET_IN_WARNING, contains(warning, targetCell));
        if (cast.isTrackingPunch()) effect.with(TRACKS_TARGET, true);
        else effect.with(KNOWN_ESCAPE_STEPS, knownEscapes(board, targetCell, warning));
        if (skill.isPunch()) effect.with(REEF_RECOIL_RISK, cast.reefStop());
        return effect;
    }

    private static boolean contains(int[] cells, int cell) {
        for (int value : cells) if (value == cell) return true;
        return false;
    }

    static int knownEscapes(Snapshot board, int cell, int[] warning) {
        int x = relativeX(board, cell), y = relativeY(board, cell), count = 0;
        for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
            if (dx == 0 && dy == 0) continue;
            Tile destination = board.tile(x + dx, y + dy);
            // A hero's directed adjacent step checks the destination, not the whale's two
            // orthogonal shoulder cells. Count possible known exits conservatively for any target.
            if (destination != null && destination.canEnter()
                    && !contains(warning, board.absoluteCell(x + dx, y + dy))) count++;
        }
        return count;
    }

    private static Forecast movementEffect(Snapshot board, int to, int target, boolean immediate, Level level) {
        Tile landing = board.tile(relativeX(board, to), relativeY(board, to));
        Surface next = landing.surface;
        Forecast effect = new Forecast().with(SURFACE, next)
                .with(DISTANCE_AFTER, level.distance(to, target));
        Cover cover = coverChange(board, board.origin, to, target);
        if (cover != Cover.SAME) effect.with(COVER_CHANGE, cover);
        if (next == Surface.FOAM && immediate) effect.with(TRIGGERS_FOAM, true);
        if (landing.enemyWarning) effect.with(ENDS_IN_ENEMY_WARNING, true);
        else if (board.tile(0, 0) != null && board.tile(0, 0).enemyWarning) {
            effect.with(immediate ? LEAVES_ENEMY_WARNING : LEAVES_WARNING_AFTER_WINDUP, true);
        }
        return effect;
    }

    private enum BubbleLane { CURRENT, IF_ARRIVES }
    private enum Cover { SAME, GAIN, LOSE }
    private enum Lane { CLEAR, TERRAIN_BLOCKED, OCCUPIED, UNKNOWN }
    private static Cover coverChange(Snapshot board, int from, int to, int target) {
        Lane before = line(board, from, target, false), after = line(board, to, target, true);
        if (before == Lane.CLEAR && after == Lane.TERRAIN_BLOCKED) return Cover.GAIN;
        if (before == Lane.TERRAIN_BLOCKED && after == Lane.CLEAR) return Cover.LOSE;
        return Cover.SAME;
    }

    private static int relativeX(Snapshot board, int cell) { return cell % board.width - board.origin % board.width; }
    private static int relativeY(Snapshot board, int cell) { return cell / board.width - board.origin / board.width; }

    private static WhaleObservationBuilder observation(DeepSeekWhale boss, Level level, WhaleCombat resources,
                                                        long snapshotId, boolean mobile) {
        WhaleObservationBuilder output = new WhaleObservationBuilder(boss.pos, level.width(), level.height(), snapshotId,
                boss.HP, resources.phaseTwo() ? 2 : 1, resources.compute(), resources.rice(), mobile);
        output.computeModes(WhaleCombat.MAX_COMPUTE, resources.throttled(), resources.overclocked(),
                resources.maySetOverclock(true), resources.maySetOverclock(false));
        output.currentCombatState(boss.HT, currentAction(boss.combat()));
        output.mirageActive(boss.mirageActive());
        return output;
    }

    private static String currentAction(WhaleCombat combat) {
        WhaleCombat.Windup windup = combat.windup();
        if (windup != null) return windup.cast().skill().name();
        if (combat.recoiling()) return "RECOIL";
        if (combat.dining()) return "RICE";
        if (combat.shieldDirection() != null) return "SHIELD";
        if (combat.schoolPhase() == WhaleCombat.SchoolPhase.PENDING) return "SUMMON_SCHOOL";
        return "NONE";
    }

    private static boolean[] fieldOfView(DeepSeekWhale boss, Level level) {
        boolean[] fov = new boolean[level.length()];
        level.updateFieldOfView(boss, fov);
        return fov;
    }

    private static List<Char> visibleActors(DeepSeekWhale boss, Level level, boolean[] fov) {
        List<Char> visible = new ArrayList<>();
        for (Char ch : Actor.chars()) {
            if (ch != boss && ch.isAlive() && ch.invisible <= 0 && ch.pos >= 0 && ch.pos < fov.length
                    && fov[ch.pos] && level.distance(boss.pos, ch.pos) <= WhaleObservationBuilder.RADIUS) visible.add(ch);
        }
        visible.sort((a, b) -> {
            int byDistance = Integer.compare(level.distance(boss.pos, a.pos), level.distance(boss.pos, b.pos));
            return byDistance == 0 ? Integer.compare(a.pos, b.pos) : byDistance;
        });
        return visible;
    }

    private static Char visibleGatekeeper(DeepSeekWhale boss, List<Char> visible) {
        // Recognize only an already visible pair. Don't search the actor registry for
        // guardians that are invisible, behind cover, or outside the observation radius.
        for (Char guard : visible) {
            if (!(guard instanceof YogFist) && !(guard instanceof YogRealFist)
                    || !Actor.isHostile(boss, guard)) continue;
            for (Char body : visible) {
                if (body.alignment != guard.alignment) continue;
                boolean sameEncounter = guard instanceof YogRealFist ? body instanceof YogReal
                        : body instanceof YogDzewa || body instanceof TestYogDzewa;
                if (sameEncounter) return guard;
            }
        }
        return null;
    }

    private static void observeBoard(WhaleObservationBuilder output, DeepSeekWhale boss, Level level,
                                     WhaleEncounter encounter, boolean canCommandSchool, boolean[] fov, List<Char> visible,
                                     Char gatekeeper) {
        int origin = boss.pos, width = level.width(), height = level.height();
        int ox = origin % width, oy = origin / width, radius = WhaleObservationBuilder.RADIUS;
        for (int y = -radius; y <= radius; y++) for (int x = -radius; x <= radius; x++) {
            if (ox + x < 0 || ox + x >= width || oy + y < 0 || oy + y >= height) continue;
            int cell = origin + x + y * width;
            if (!fov[cell]) continue;
            Char occupant = Actor.findChar(cell);
            boolean occupied = occupant != null && occupant.isAlive() && occupant.invisible <= 0;
            output.tile(x, y, terrain(level, encounter, cell), occupied);
        }
        for (Char ch : visible) {
            if (ch instanceof LittleWhale && level instanceof WhaleArenaLevel
                    && ((WhaleArenaLevel) level).isSchoolMember(ch)) {
                LittleWhale fish = (LittleWhale) ch;
                WhaleSchoolOrder order = fish.currentOrder();
                WhaleCommand.Order modeOrder = order == null ? null : WhaleCommand.Order.valueOf(order.kind().name());
                WhaleObservationBuilder.FishState state = order == null ? WhaleObservationBuilder.FishState.READY
                        : order.kind() == WhaleSchoolOrder.Kind.MOVE_TO ? WhaleObservationBuilder.FishState.MOVING
                        : WhaleObservationBuilder.FishState.FOCUSING;
                output.fish(fish.id(), ch.pos % width - ox, ch.pos / width - oy, modeOrder, state,
                        canCommandSchool);
                continue;
            }
            boolean hostile = boss.modelTargetEligible(ch);
            TargetRole role = ch == gatekeeper ? TargetRole.GATEKEEPER
                    : ch.properties().contains(Char.Property.BOSS) && Actor.isHostile(boss, ch) ? TargetRole.BOSS : null;
            // Local ordinary melee is the standard adjacent attack.
            output.target(ch.id(), ch.pos % width - ox, ch.pos / width - oy, hostile,
                    hostile && level.adjacent(origin, ch.pos), role);
        }
    }

    private static void observeEnemyWarnings(WhaleObservationBuilder output, DeepSeekWhale boss, Level level) {
        int width = level.width(), ox = boss.pos % width, oy = boss.pos / width;
        for (TargetedCell warning : TargetedCell.all()) {
            if (!warning.alive || !warning.visible || warning.parent == null
                    || warning.pos < 0 || warning.pos >= level.length()) continue;
            boolean drawn = true;
            for (Group group = warning.parent; group != null; group = group.parent) {
                if (!group.visible || !group.alive) { drawn = false; break; }
            }
            if (!drawn) continue;
            Actor owner = warning.warningOwner();
            if (owner instanceof Char && ((Char) owner).isAlive() && Actor.isHostile(boss, (Char) owner)) {
                // The builder accepts only already-observed tiles. No targets, lengths or timers are inferred.
                output.enemyWarning(warning.pos % width - ox, warning.pos / width - oy);
            }
        }
    }

    /** Candidate selection knows only the geometry this same snapshot plans to show the model. */
    private static List<WhaleCommandRules.Intent> schoolSuggestions(Level level, Snapshot board,
                                                            List<Char> visible, Char target, boolean canCommandSchool) {
        List<WhaleCommandRules.Intent> proposals = new ArrayList<>();
        if (target == null || !(level instanceof WhaleArenaLevel) || !canCommandSchool) return proposals;
        WhaleArenaLevel arena = (WhaleArenaLevel) level;
        for (LittleWhale fish : arena.schoolMembers()) {
            if (!visible.contains(fish)) continue;
            int distance = level.distance(fish.pos, target.pos);
            if (distance >= 2 && distance <= 5 && visibleLane(board, fish.pos, target.pos)) {
                WhaleSchoolOrder next = WhaleSchoolOrder.focus(target.id());
                if (!next.sameInstruction(fish.currentOrder())) {
                    proposals.add(WhaleCommandRules.Intent.command(fish.id(), WhaleCommand.Order.FOCUS, -1, target.id()));
                }
                continue;
            }
            int destination = bestFishPosition(board, fish.pos, target.pos);
            if (destination >= 0 && !WhaleSchoolOrder.moveTo(destination).sameInstruction(fish.currentOrder())) {
                proposals.add(WhaleCommandRules.Intent.command(fish.id(), WhaleCommand.Order.MOVE_TO, destination, -1));
            }
        }
        return proposals;
    }

    private static int bestFishPosition(Snapshot board, int from, int target) {
        int width = board.width, best = -1, bestRank = Integer.MIN_VALUE;
        int[] steps = new int[board.width * board.height];
        Arrays.fill(steps, -1);
        steps[from] = 0;
        ArrayDeque<Integer> cells = new ArrayDeque<>();
        cells.add(from);
        while (!cells.isEmpty()) {
            int source = cells.remove();
            if (steps[source] >= 3) continue;
            int x = source % width - board.origin % width, y = source / width - board.origin / width;
            for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
                if (!WhaleCommandRules.canStep(board, x, y, x + dx, y + dy)) continue;
                WhaleObservationBuilder.Tile tile = board.tile(x + dx, y + dy);
                if (tile.surface == Surface.FOAM) continue;
                int to = board.absoluteCell(x + dx, y + dy);
                if (steps[to] >= 0) continue;
                steps[to] = steps[source] + 1;
                cells.add(to);
                int distance = Math.max(Math.abs(to % width - target % width), Math.abs(to / width - target / width));
                if (distance < 2 || distance > 5 || !visibleLane(board, to, target)) continue;
                int rank = 16 - 2 * steps[to] - Math.abs(distance - 3);
                if (rank > bestRank) {
                    bestRank = rank;
                    best = to;
                }
            }
        }
        return best;
    }

    private static boolean visibleLane(Snapshot board, int from, int to) {
        return line(board, from, to, false) == Lane.CLEAR;
    }

    private static Lane line(Snapshot board, int from, int to, boolean vacatedOrigin) {
        int width = board.width;
        int x = from % width, y = from / width, tx = to % width, ty = to / width;
        int dx = Math.abs(tx - x), dy = -Math.abs(ty - y);
        int sx = Integer.compare(tx, x), sy = Integer.compare(ty, y), error = dx + dy;
        while (x != tx || y != ty) {
            int e2 = error * 2;
            if (e2 >= dy) { error += dy; x += sx; }
            if (e2 <= dx) { error += dx; y += sy; }
            WhaleObservationBuilder.Tile tile = board.tile(x - board.origin % width, y - board.origin / width);
            if (tile == null) return Lane.UNKNOWN;
            if (tile.blocksCorner()) return Lane.TERRAIN_BLOCKED;
            if (tile.occupied && (x != tx || y != ty) && (!vacatedOrigin || x + y * width != board.origin)) {
                return Lane.OCCUPIED;
            }
        }
        return Lane.CLEAR;
    }

    private static Surface terrain(Level level, WhaleEncounter encounter, int cell) {
        int tile = level.map[cell];
        if (tile == Terrain.SECRET_DOOR) return Surface.WALL;
        if (tile == Terrain.SECRET_TRAP) return Surface.FLOOR;
        if (encounter.isReef(cell)) return Surface.REEF;
        if (level.solid[cell] || level.pit[cell]) return Surface.WALL;
        if (encounter.isShallowWater(cell)) return Surface.WATER;
        if (level.traps.get(cell) instanceof WhaleFoamTrap && level.traps.get(cell).active
                && level.traps.get(cell).visible) return Surface.FOAM;
        return Surface.FLOOR;
    }

    private static final class PublicArena implements WhaleAbilities.Arena {
        final Snapshot board;
        final boolean mobile;
        final DeepSeekWhale boss;
        final List<Char> targets;
        final boolean canEatRice;
        PublicArena(Snapshot board, boolean mobile, DeepSeekWhale boss, List<Char> targets, boolean canEatRice) {
            this.board = board;
            this.mobile = mobile;
            this.boss = boss;
            this.targets = targets;
            this.canEatRice = canEatRice;
        }
        private WhaleObservationBuilder.Tile tile(int cell) {
            return cell < 0 ? null : board.tile(cell % board.width - board.origin % board.width,
                    cell / board.width - board.origin / board.width);
        }
        @Override public int width() { return board.width; }
        @Override public int height() { return board.height; }
        @Override public int origin() { return board.origin; }
        @Override public boolean active() { return true; }
        @Override public boolean canEatRice() { return canEatRice; }
        @Override public boolean mirageActive() { return boss.mirageActive(); }
        @Override public boolean exactMovementAllowed() { return mobile; }
        @Override public boolean shallowWater(int cell) { return tile(cell) != null && tile(cell).surface == Surface.WATER; }
        @Override public boolean visibleCell(int cell) { return tile(cell) != null; }
        @Override public boolean solid(int cell) { return tile(cell) == null || tile(cell).blocksCorner(); }
        @Override public boolean reef(int cell) { return tile(cell) != null && tile(cell).surface == Surface.REEF; }
        @Override public int occupantId(int cell) { return board.targetIdAt(cell); }
        @Override public boolean safeLanding(int cell) {
            WhaleObservationBuilder.Tile to = tile(cell);
            return to != null && to.surface != Surface.FOAM && to.canEnter();
        }
        @Override public int visibleTargetCell(int actor) {
            for (Char ch : targets) if (ch.id() == actor) return ch.pos;
            return -1;
        }
        @Override public boolean canHurt(int actor) {
            for (Char ch : targets) if (ch.id() == actor) return boss.modelTargetEligible(ch);
            return false;
        }
        @Override public boolean canRespondTo(int[] cells) { return true; }
        @Override public void moveBoss(int cell, boolean charge) { throw new UnsupportedOperationException(); }
        @Override public boolean strike(int actor, WhaleCombat.Skill skill) { throw new UnsupportedOperationException(); }
        @Override public boolean canPush(int actor, int cell) { throw new UnsupportedOperationException(); }
        @Override public void push(int actor, int cell) { throw new UnsupportedOperationException(); }
    }
}
