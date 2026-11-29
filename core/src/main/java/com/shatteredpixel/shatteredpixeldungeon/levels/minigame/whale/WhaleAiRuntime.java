package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleCommand;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleCommandRules;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleDecisionCoordinator;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleDecisionCoordinator.Decision;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleDecisionCoordinator.RequestTiming;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleDecisionCoordinator.Status;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleDecisionCoordinator.Ticket;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleDecisionTrace;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleDecisionTrace.Executed;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleDecisionTrace.Rejection;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleObservationBuilder;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmNetworkSettings;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmTransport;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Bundle;

import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/** Actor-side bridge; the only payload crossing into HTTPS is an immutable public projection. */
public final class WhaleAiRuntime {
    private static final long CLOCK_ORIGIN = System.nanoTime();
    private static final int CHANGED_CHOICE_GAP = 2, REPEATED_CHOICE_GAP = 6;
    private static volatile long unusableProfile = -1;
    private static volatile WhaleAiRuntime gate;

    private static final String TACTICAL = "Select one legal entry from tacticalCandidates. Return only JSON: "
            + "{\"version\":1,\"tactic\":\"PRESSURE\",\"candidateId\":\"c-0\"}. Copy both values from the chosen entry; the example is only syntax. "
            + "An entry with overclock=true or false includes a free mode change before its primary action. "
            + "Do not add an overclock field, dialogue, or explanation.";
    private static final String DIRECT = "You control only the whale. Compare actionForecasts and their effects; "
            + "prefer returning the chosen entry's reply object exactly as the entire JSON response. "
            + "Ignore sibling fields such as operation, effects, tactic and target. No prose, code fences, dialogue or tools.\n"
            + "If no offered reply fits, return one legal action supported by this snapshot. "
            + "Use relative coordinates and current handles. MOVE takes step:{dx,dy} or destination:{x,y}; ATTACK takes target. "
            + "CAST takes skill and an advertised skills.aims option: aim:{direction} or LEAP aim:{cell:{x,y}}. "
            + "RICE/MIRAGE omit aim ('-' in skills.aims); MIRAGE omits focus. Empty aims means unavailable. "
            + "Example of a tracked cast (the direction and focus are placeholders, not current values):\n"
            + "{\"version\":1,\"action\":\"CAST\",\"skill\":\"PUNCH\",\"aim\":{\"direction\":\"NE\"},\"focus\":\"enemy-1-0\"}\n"
            + "PUNCH, PREDICT_PUNCH, SHIELD and LEAP are skills, not actions. For CAST use focus, never target. "
            + "COMMAND uses fish from visibleFish with canCommand=true, and order MOVE_TO with destination:{x,y}, "
            + "or order FOCUS with target. When taking a forecasted MOVE, use its exact relative destination. "
            + "Do not invent legal moves, aims, or targets. "
            + "A legal primary action may include the optional Boolean overclock: true enables it if self.canEnableOverclock, "
            + "false disables it if self.canDisableOverclock, omission keeps the current mode. Never return a mode change alone. "
            + "WAIT has no aim. Return exactly one action.";
    private static final String EFFECT_GUIDANCE = "\nCompare aim and destination with the arena and current resources first. "
            + "Compute is an in-game resource (maximum 100), unrelated to model tokens. MOVE, ATTACK, WAIT and COMMAND cost no compute "
            + "up front; CAST spends its skill's computeCost. Normal mode recovers 1 per 3 world turns. "
            + "Below 5 compute you automatically disable overclock and throttle: no skills, half accuracy/evasion/damage, +2 compute per world turn. "
            + "Throttle ends only at 20 or more. Overclock multiplies normal attack accuracy by "
            + DeepSeekWhale.OVERCLOCK_ACCURACY_MULTIPLIER + ", damage by " + DeepSeekWhale.OVERCLOCK_DAMAGE_MULTIPLIER
            + ", and walking speed by " + DeepSeekWhale.OVERCLOCK_WALK_MULTIPLIER + "; it does not raise evasion, "
            + "and halves ordinary attack delay (0.5 world turns at base speed), but drains 1 compute per world turn "
            + "and suspends recovery. It does not shorten skill windups or allow more than one action in a reply. "
            + "A paid cast retains its starting mode's damage even if it triggers throttle. "
            + "Use computeAfterCost for immediate cost and computeAfterTurns for passive change over approximate worldTurns, absent interruptions. "
            + "entersThrottle and exitsThrottle flag crossings. Prefer switching off when the likely benefit no longer justifies the drain. "
            + "Effects are conditional forecasts: knownEscapeSteps counts only visible one-step exits from a warning. "
            + "A damage warning covering the target with zero visible one-step exits is a strong pressure choice; "
            + "do not assume it must hit. If nearby and no cast offers useful pressure, consider attacking over circling. "
            + "A visible GATEKEEPER is Yog's guarding fist. Prioritize defeating an attackable fist over fighting ordinary adds "
            + "or attacking its protected boss. If canFocus is false, don't aim at it; reposition or deal with another threat. "
            + "A punch with tracksTarget re-aims at release, up to 16 tiles. The hero may brace during its windup. "
            + "The initial aim is not a fixed warning footprint for a tracking punch. "
            + "Healing, landing, and ally firing lanes can fail. "
            + "Compare the current action and its next-turn follow-up, but return only the current action. "
            + "MIRAGE immediately multiplies normal evasion by five for five turns, but is not invulnerability. "
            + "damageActionsRemaining is separate from cooldown: attack, move, command, leap, shield, mirage and starting rice each advance it by one; waiting does not. "
            + "damageActionsAfter is the remaining setup after this action, before unplanned interruptions. Zero does not bypass cooldown or aiming. "
            + "A damaging cast resets the setup. If one remains, choose a productive action that improves the next attack angle, protects a needed recovery, "
            + "or clears a blocker. Compare overclocked melee pressure across two actions against a windup that may send you into a reef. "
            + "When clear of danger, compare worldTurns to reach a useful attack or ally firing lane. "
            + "Prefer a quicker approach that still sets up pressure over a longer windup for similar positioning. "
            + "visibleEnemyWarnings lists published danger cells as relative [x,y] pairs; [0,0] is your cell. "
            + "If [0,0] is marked, leavesEnemyWarning means a MOVE steps out immediately; "
            + "LEAP with leavesWarningAfterWindup only leaves upon release. exposedUntilNextAction means you are still on a marked tile "
            + "after starting the action, even when shielding. Prefer an immediate exit that keeps useful pressure. "
            + "If none is offered, compare a short move toward the edge, a useful defense or an effective one-turn attack "
            + "before committing to an exposed windup. An eventual safe landing is not an immediate escape. "
            + "endsInEnemyWarning describes the destination, not the travel path. The marker alone does not say when it hits or guarantee damage. "
            + "Use a safe reposition before rice if a close threat could interrupt a three-turn meal. Consider toggling overclock off for the meal. "
            + "If self.visibleHostileCount exceeds " + DeepSeekWhale.MEAL_MAX_VISIBLE_HOSTILES
            + ", starting RICE is illegal: the count includes hostiles in native sight outside the compact board. "
            + "If not in immediate danger and compute allows a follow-up, prefer MIRAGE with overclock enabled when available. "
            + "Then use quick ordinary attacks to remove reachable threats one at a time, or reposition if there is no useful attack. "
            + "Rice and shield do not refund compute. "
            + "Prefer a useful position or resource recovery over spending on an easy dodge. "
            + "Use recentCombatFacts (newest first) to adapt to observed outcomes, not to assume future moves. "
            + "ATTACK DAMAGED means a visible ordinary hit removed health or shielding; NO_DAMAGE means contact "
            + "removed neither. Don't infer the cause or hidden target health. If the same tactic isn't working, "
            + "consider a different attack or position instead of repeating it blindly.";
    private static final String[] YELL_ANGLES = {"轻声试探", "话到一半改口", "忍不住得意", "不动声色地打趣", "突然认真", "拿自己开个玩笑", "像和小搭档对暗号", "把眼前局面比成小事"};
    private static final String BATCH_INSTRUCTIONS = "根据用户消息里的战况快照，给大肥鱼备几句台词。"
            + "distance 是距大肥鱼的格数。快照只用来找语气，不要报数值、坐标或断言动作结果。"
            + "只返回紧凑 JSON 对象，键用下述事件名，值用短台词的字符串数组。"
            + "每句中文最多 16 字，不要套同个句式或反复用同个梗。不加代码围栏。"
            + "普通事件：move 是走位，attack 是轻打，hurt 是自己挨打，dodge 是确实躲过一次攻击。";
    private static final String SPECIAL_CUES = "特殊事件可从 windup_punch（霸拳起势）、windup_leap（鲸跃起跳）、"
            + "shield_up（举泡泡盾）、mirage_up（幻觉降临，刚制造虹光残象，未必已经躲过攻击）、rice_start（端白饭）、rice_done（吃完）、"
            + "rice_interrupted（被打断吃饭）、reef_stagger（撞礁失衡）中任选一个写一句。";
    private static final String FIRST_YELLS = "前三个普通事件各写两句，dodge 写一句；还可选 phase_two（开始认真切磋）。" + SPECIAL_CUES;
    private static final String SECOND_YELLS = "优先写 command_move（叫小肥鱼换位）和 command_focus（叫小肥鱼盯住对手），各两句，"
            + "不要指定鱼的编号、方位或声称已经命中。四个普通事件各一句。"
            + SPECIAL_CUES;

    private final WhaleDecisionCoordinator coordinator;
    private final WhaleDecisionCoordinator.Clock clock;
    private final Supplier<WhaleCommand.Mode> mode;
    private final LongSupplier revision;
    private final BooleanSupplier available;
    private final boolean graphical;
    private final WhaleDecisionTrace decisionTrace = new WhaleDecisionTrace();
    private final WhaleYells yells = new WhaleYells();
    private final Random narrationRandom = new Random();
    private final WhaleYells.Budget narrationBudget = new WhaleYells.Budget();
    private LlmTransport.Request narrationRequest;
    private long narrationGeneration;
    private int lastNarrationPhase;
    private long lastNarrationSlot;
    private Languages narrationLanguage;
    private long narrationRevision = -1;

    WhaleAiRuntime() {
        this(WhaleAiRuntime::now, WhaleAiRuntime::submit, WhaleAiRuntime::configuredMode,
                LlmNetworkSettings::revision, WhaleAiRuntime::configuredNetworkAvailable, true);
    }

    WhaleAiRuntime(WhaleDecisionCoordinator.Clock clock, WhaleDecisionCoordinator.Transport transport,
                   Supplier<WhaleCommand.Mode> mode, LongSupplier revision, BooleanSupplier available, boolean graphical) {
        this.clock = clock;
        this.mode = mode;
        this.revision = revision;
        this.available = available;
        this.graphical = graphical;
        coordinator = new WhaleDecisionCoordinator(clock, transport, this::signal);
    }

    private static final class Pending {
        final Ticket ticket;
        final WhaleObservationBuilder.Snapshot view;
        final RequestTiming timing;
        final AtomicBoolean reported = new AtomicBoolean();
        Pending(Ticket ticket, WhaleObservationBuilder.Snapshot view, RequestTiming timing) {
            this.ticket = ticket;
            this.view = view;
            this.timing = timing;
        }
    }

    private long lastDecision;
    private long choiceSession, choiceRevision = -1, lastChoiceSlot, lastChoiceSignature;
    // Publication, consumption and scene teardown are serialized on this runtime.
    private Pending pending;
    private Decision selected;
    private volatile boolean needsPoll;
    private volatile long cancelledAt = Long.MAX_VALUE;
    private volatile long sceneGeneration;
    private volatile long gateRevision, wallDeadline;
    private WndOptions waitingUi;

    private static long now() {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - CLOCK_ORIGIN);
    }

    static String decisionInstructions(WhaleCommand.Mode mode) {
        return (mode == WhaleCommand.Mode.DIRECT ? DIRECT : TACTICAL) + EFFECT_GUIDANCE;
    }

    private static WhaleDecisionCoordinator.Cancellable submit(Ticket ticket, String json, long deadline,
                                                                WhaleDecisionCoordinator.Completion completion) {
        if (ticket.profileVersion != LlmNetworkSettings.revision() || ticket.profileVersion == unusableProfile) return null;
        String instructions = decisionInstructions(ticket.mode);
        boolean direct = ticket.mode == WhaleCommand.Mode.DIRECT;
        Consumer<LlmTransport.Reply> callback = reply -> {
            if (ticket.profileVersion != LlmNetworkSettings.revision()) {
                if (direct) completion.done(WhaleDecisionCoordinator.Outcome.cancelled());
                return;
            }
            switch (reply.kind()) {
                case OK:
                    completion.done(WhaleDecisionCoordinator.Outcome.success(reply.visibleText(), reply.httpStatus()));
                    break;
                case RATE_LIMIT:
                    completion.done(WhaleDecisionCoordinator.Outcome.rateLimited(reply.retryAfterMillis(), reply.httpStatus()));
                    break;
                case AUTH:
                case CONFIGURATION:
                    unusableProfile = ticket.profileVersion;
                    completion.done(WhaleDecisionCoordinator.Outcome.error(reply.diagnosticCode(), reply.httpStatus()));
                    break;
                case CANCELLED:
                    if (direct) completion.done(WhaleDecisionCoordinator.Outcome.cancelled());
                    break;
                case TIMEOUT:
                    completion.done(direct ? WhaleDecisionCoordinator.Outcome.timeout() : WhaleDecisionCoordinator.Outcome.error());
                    break;
                case INVALID_RESPONSE:
                    completion.done(WhaleDecisionCoordinator.Outcome.malformed(reply.diagnosticCode(), reply.httpStatus()));
                    break;
                default:
                    completion.done(WhaleDecisionCoordinator.Outcome.error(reply.diagnosticCode(), reply.httpStatus()));
            }
        };
        LlmTransport.Request request = direct
                ? LlmNetworkSettings.submitDirectCurrent(ticket.profileVersion, instructions, json,
                        CLOCK_ORIGIN + TimeUnit.MILLISECONDS.toNanos(deadline), callback)
                : LlmNetworkSettings.submitCurrent(ticket.profileVersion, instructions, json, deadline - now(), callback);
        return request == null ? null : request::cancel;
    }

    private static WhaleCommand.Mode configuredMode() {
        return Dungeon.level instanceof WhaleArenaLevel
                ? WhaleCommand.Mode.valueOf(((WhaleArenaLevel) Dungeon.level).mode().name()) : WhaleCommand.Mode.LOCAL;
    }

    private static boolean configuredDialogue() {
        return Dungeon.level instanceof WhaleArenaLevel && ((WhaleArenaLevel) Dungeon.level).aiYell();
    }

    static String yellLanguageRule(Languages language) {
        Languages locale = language == null ? Languages.CHI_SMPL : language;
        return "\n台词只是角色表演；它不能改变动作、规则或预警。无论角色卡使用什么语言，台词必须使用游戏当前语言："
                + locale.nativeName() + " (" + locale.code() + ")。用一句简短口语（中文约 4 至 28 字，其他语言也要简短），"
                + "不含标记、换行或动作说明；不要说尚未发生的结果。\n角色卡：\n";
    }

    private static boolean configuredNetworkAvailable() {
        return LlmNetworkSettings.revision() != unusableProfile
                && LlmNetworkSettings.available();
    }

    private Pending create(DeepSeekWhale boss, WhaleCommand.Mode mode, long slot) {
        long profileRevision = revision.getAsLong();
        if (choiceSession != boss.sessionId()) {
            choiceSession = boss.sessionId();
            lastDecision = lastChoiceSlot = 0;
        }
        if (choiceRevision != profileRevision) {
            choiceRevision = profileRevision;
            lastChoiceSlot = 0;
        }
        if (slot <= lastDecision) return null;
        if (lastChoiceSlot != 0 && slot - lastChoiceSlot < CHANGED_CHOICE_GAP) return null;
        if (!available.getAsBoolean()) return null;
        WhaleObservationBuilder.Snapshot view;
        try {
            view = boss.modelSnapshot(mode, slot);
        } catch (IllegalArgumentException | IllegalStateException unusableSnapshot) {
            lastDecision = slot;
            return null;
        }
        if (!view.hasTacticalChoice()) return null;
        long signature = view.tacticalSignature();
        // Identical tactical views may be retried later, but not every turn even when the model times out.
        if (lastChoiceSlot != 0 && signature == lastChoiceSignature
                && slot - lastChoiceSlot < REPEATED_CHOICE_GAP) return null;
        lastDecision = slot;
        Ticket ticket = new Ticket(boss.sessionId(), boss.id(), slot, slot, profileRevision, mode);
        Decision decision = coordinator.begin(ticket, view.json, boss.combat().phaseTwo(), view.hasPressureOpportunity());
        Status status = decision.status();
        Pending attempt = new Pending(ticket, view, decision.timing());
        if (status != Status.PENDING && status != Status.MODEL) {
            coordinator.take(ticket);
            reportDirectDecision(attempt, decision, clock.millis());
            return null;
        }
        lastChoiceSlot = slot;
        lastChoiceSignature = signature;
        return attempt;
    }

    void prefetch(DeepSeekWhale boss) {
        long scene = sceneGeneration;
        WhaleCommand.Mode current = mode.get();
        if (boss.combat().windup() != null && boss.combat().windup().cast().isTrackingPunch()) {
            boss.prefetchPunchAim();
            return;
        }
        boolean canPlan = current != WhaleCommand.Mode.LOCAL && boss.modelCanPlan();
        if (graphical && configuredDialogue() && LlmNetworkSettings.narrationAvailable()) {
            prefetchDialogue(boss);
        }
        if (!canPlan) return;
        if (current != WhaleCommand.Mode.TACTICAL) return;
        long upcoming = boss.combat().slot() + 1;
        synchronized (this) {
            if (scene != sceneGeneration || (pending != null && pending.ticket.decisionId == upcoming)) return;
            retire(false);
        }
        Pending attempt = create(boss, WhaleCommand.Mode.TACTICAL, upcoming);
        synchronized (this) {
            publishAttempt(attempt, scene);
        }
    }

    /** Dialogue never parks the actor; at most two background batches per phase. */
    private synchronized void prefetchDialogue(DeepSeekWhale boss) {
        if (!boss.activeEncounter() || boss.combat().schoolPhase() == WhaleCombat.SchoolPhase.PENDING) return;
        int phase = boss.combat().phaseTwo() ? 2 : 1;
        long slot = boss.combat().slot();
        if (phase == lastNarrationPhase && slot - lastNarrationSlot < 4) return;
        if (!narrationBudget.canRequest(phase) || narrationRequest != null) return;
        long profileRevision = revision.getAsLong();
        long generation = ++narrationGeneration;
        Languages language = Messages.lang();
        refreshNarration(language, profileRevision);
        String delivery = " 这次可以偏向" + YELL_ANGLES[narrationRandom.nextInt(YELL_ANGLES.length)] + "。";
        String context = boss.narrationContext();
        long startedAt = clock.millis();
        LlmTransport.Request request = LlmNetworkSettings.submitBattleNarrationCurrent(profileRevision,
                BATCH_INSTRUCTIONS + (phase == 1 ? FIRST_YELLS : SECOND_YELLS) + delivery
                        + yellLanguageRule(language) + WhaleBattleSettings.card(), context, reply -> {
            long elapsed = Math.max(0L, clock.millis() - startedAt);
            synchronized (WhaleAiRuntime.this) {
                if (generation != narrationGeneration) return;
                narrationRequest = null;
                if (revision.getAsLong() != profileRevision || language != Messages.lang()) {
                    narrationBudget.lostLines();
                    return;
                }
                switch (reply.kind()) {
                    case OK:
                        yells.offer(reply.visibleText(), profileRevision, elapsed);
                        if (!yells.hasBanter()) narrationBudget.lostLines();
                        break;
                    case AUTH:
                    case CONFIGURATION:
                    case RATE_LIMIT:
                        narrationBudget.stop();
                        break;
                    default:
                        narrationBudget.lostLines();
                        break;
                }
            }
        });
        if (request != null) {
            narrationRequest = request;
            narrationBudget.attempted(phase);
            lastNarrationPhase = phase;
            lastNarrationSlot = slot;
        }
    }

    private void refreshNarration(Languages language, long profileRevision) {
        if (language != narrationLanguage || profileRevision != narrationRevision) {
            yells.clearPending();
            narrationLanguage = language;
            narrationRevision = profileRevision;
            narrationBudget.lostLines();
        }
    }

    synchronized String yellFor(String key, String proposed, String fallback) {
        return yellFor(key, proposed, fallback, WhaleYells.UNKNOWN_ELAPSED_MILLIS);
    }

    synchronized String yellFor(String key, String proposed, String fallback, long proposedElapsedMillis) {
        if (!configuredDialogue()) return fallback;
        long version = revision.getAsLong();
        refreshNarration(Messages.lang(), version);
        String line = yells.take(key, proposed, fallback, version, proposedElapsedMillis);
        if (fallback.equals(line) && WhaleYells.isSchoolCue(key)) narrationBudget.lostLines();
        return line;
    }

    void noteSpoken(long slot) {
        yells.noteSpoken(slot);
    }

    synchronized String incidentalYell(WhaleYells.Banter cue, long slot) {
        if (!configuredDialogue() || !yells.shouldBanter(cue, slot, narrationRandom::nextInt)) return null;
        long version = revision.getAsLong();
        refreshNarration(Messages.lang(), version);
        String line = yells.take(cue.key, null, null, version);
        if (line == null) {
            narrationBudget.lostLines();
            line = Messages.get(DeepSeekWhale.class, cue.key + (narrationRandom.nextBoolean() ? "_yell" : "_alt_yell"));
        }
        yells.noteSpoken(slot);
        return line;
    }

    boolean currentYell(long profileVersion) {
        return configuredDialogue() && profileVersion == revision.getAsLong();
    }

    /** Runs before Actor assigns either world time or a scheduled action callback. */
    public static boolean beforeScheduledTurn(Actor actor) {
        if (!(actor instanceof DeepSeekWhale)) return false;
        DeepSeekWhale boss = (DeepSeekWhale) actor;
        return boss.ai().beforeTurn(boss);
    }

    private boolean beforeTurn(DeepSeekWhale boss) {
        long scene = sceneGeneration;
        if (mode.get() != WhaleCommand.Mode.DIRECT) {
            synchronized (this) { if (gate == this) retire(false); }
            return false;
        }
        if (!boss.modelCanPlan()) {
            synchronized (this) { retire(false); }
            return false;
        }
        long slot = boss.combat().slot() + 1;
        synchronized (this) {
            if (scene != sceneGeneration) return false;
            if (pending != null && (pending.ticket.decisionId != slot || pending.ticket.profileVersion != revision.getAsLong()
                    || cancelledAt != Long.MAX_VALUE)) retire(false);
            if (pending != null) return pollDirect();
            needsPoll = false;
            cancelledAt = Long.MAX_VALUE;
        }
        Pending attempt = create(boss, WhaleCommand.Mode.DIRECT, slot);
        synchronized (this) {
            return publishAttempt(attempt, scene) && pollDirect();
        }
    }

    private boolean publishAttempt(Pending attempt, long scene) {
        if (attempt == null) return false;
        if (scene != sceneGeneration) {
            retireAttempt(attempt, null, false);
            return false;
        }
        pending = attempt;
        return true;
    }

    private boolean pollDirect() {
        if (selected != null) return false;
        // Clear the wake flag before polling so a concurrent callback cannot be lost.
        needsPoll = false;
        Decision next = coordinator.take(pending.ticket);
        if (next.status() == Status.PENDING) {
            if (gate != this) {
                gateRevision = pending.ticket.profileVersion;
                wallDeadline = pending.timing.deadlineMillis();
                gate = this;
                showWaiting();
            }
            return true;
        }
        selected = next;
        closeGate();
        return false;
    }

    boolean take(DeepSeekWhale boss) {
        Pending attempt;
        Decision decision;
        synchronized (this) {
            attempt = pending;
            if (attempt == null) return false;
            if (attempt.ticket.decisionId != boss.combat().slot() || attempt.ticket.profileVersion != revision.getAsLong()
                    || attempt.ticket.mode != mode.get() || cancelledAt != Long.MAX_VALUE) {
                retire(false);
                return false;
            }
            decision = selected == null ? coordinator.take(attempt.ticket) : selected;
            pending = null;
            selected = null;
        }
        if (decision.status() == Status.PENDING) coordinator.cancel(attempt.ticket); // TACTICAL never waits.
        if (decision.status() != Status.MODEL) {
            trace(attempt, null, false, decision.rejection(), Executed.NONE, 0, 0f);
            reportDirectDecision(attempt, decision, clock.millis());
            return false;
        }
        int compute = boss.combat().compute();
        float time = boss.cooldown();
        long elapsedMillis = attempt.timing == null || !attempt.timing.dispatched()
                ? WhaleYells.UNKNOWN_ELAPSED_MILLIS : attempt.timing.elapsedMillis(clock.millis());
        // Generated dialogue belongs to the background narration channel, not an action response.
        WhaleCommand command = decision.command().withoutYell();
        if (boss.acceptModel(attempt.view, command, attempt.ticket.profileVersion, elapsedMillis)) {
            coordinator.accepted(attempt.ticket);
            WhaleCommand.Action action = command instanceof WhaleCommand.Direct ? ((WhaleCommand.Direct) command).action()
                    : attempt.view.candidate(((WhaleCommand.Tactical) command).candidateId()).intent.action;
            trace(attempt, command, true, Rejection.NONE, Executed.valueOf(action.name()),
                    boss.combat().compute() - compute, boss.cooldown() - time);
            reportDirect(attempt, "direct_adopted", clock.millis());
            return true;
        }
        // A published action may fail a private engine check (e.g. the defender's reaction window).
        // Use the normal local fallback, but don't blame the provider or expose the veto to it.
        boolean advertised = WhaleCommandRules.advertised(attempt.view, command);
        if (advertised) coordinator.discard(attempt.ticket);
        else coordinator.reject(attempt.ticket);
        trace(attempt, command, false, advertised ? Rejection.STALE : Rejection.ILLEGAL, Executed.NONE, 0, 0f);
        reportDirect(attempt, advertised ? "direct_fallback" : "direct_invalid", clock.millis(),
                advertised ? "STALE" : "UNADVERTISED", 0);
        return false;
    }

    private static String outcomeKey(Rejection rejection) {
        switch (rejection) {
            case TIMEOUT: return "direct_timeout";
            case CANCELLED: return "direct_cancelled";
            case MALFORMED: case ILLEGAL: return "direct_invalid";
            default: return "direct_fallback";
        }
    }

    private void reportDirect(Pending attempt, String key, long at) {
        reportDirect(attempt, key, at, null, 0);
    }

    private void reportDirectDecision(Pending attempt, Decision decision, long at) {
        Rejection reason = decision.rejection();
        boolean showDetail = reason == Rejection.MALFORMED || reason == Rejection.TRANSPORT;
        reportDirect(attempt, outcomeKey(reason), at,
                showDetail ? decision.diagnosticCode() : null, decision.httpStatus());
    }

    private void reportDirect(Pending attempt, String key, long at, String code, int httpStatus) {
        if (attempt.ticket.mode != WhaleCommand.Mode.DIRECT || attempt.timing == null || !attempt.timing.dispatched()
                || !attempt.reported.compareAndSet(false, true)) return;
        GLog.i(Messages.get(WhaleAiRuntime.class, key, attempt.timing.elapsedMillis(at)));
        if (code != null) {
            String description = Messages.get(WhaleAiRuntime.class, diagnosticKey(code));
            GLog.i(httpStatus == 0
                    ? Messages.get(WhaleAiRuntime.class, "direct_diagnostic", description, code)
                    : Messages.get(WhaleAiRuntime.class, "direct_diagnostic_http", description, code, httpStatus));
        }
    }

    private static String diagnosticKey(String code) {
        if (code.startsWith("COMMAND_PARSE_")) return "direct_reason_command";
        switch (code) {
            case "LENGTH": return "direct_reason_length";
            case "EMPTY_CONTENT": return "direct_reason_empty";
            case "STALE": return "direct_reason_stale";
            case "UNADVERTISED": return "direct_reason_illegal";
            case "AUTH": return "direct_reason_auth";
            case "CONFIGURATION": return "direct_reason_configuration";
            case "RATE_LIMIT": return "direct_reason_rate_limit";
            case "UNAVAILABLE": case "TRANSPORT": return "direct_reason_network";
            default: return "direct_reason_response";
        }
    }

    private void trace(Pending attempt, WhaleCommand command, boolean accepted, Rejection rejection,
                       Executed executed, int computeDelta, float time) {
        long hash = 0xcbf29ce484222325L;
        for (int i = 0; i < attempt.view.json.length(); i++) hash = (hash ^ attempt.view.json.charAt(i)) * 0x100000001b3L;
        decisionTrace.add(attempt.ticket.decisionId, attempt.ticket.mode, hash,
                command == null ? null : command.withoutYell(),
                accepted, rejection, executed, computeDelta, time);
    }

    WhaleDecisionTrace decisionTrace() { return decisionTrace; }

    synchronized void afterSlot(long slot) {
        if (pending != null && pending.ticket.decisionId <= slot) retire(true);
    }

    private void retire(boolean bypassedByNativeAction) {
        Pending attempt = pending;
        Decision result = selected;
        pending = null;
        selected = null;
        if (attempt != null) retireAttempt(attempt, result, bypassedByNativeAction);
        closeGate();
    }

    private void retireAttempt(Pending attempt, Decision result, boolean bypassedByNativeAction) {
        coordinator.cancel(attempt.ticket);
        if (result != null && result.status() == Status.MODEL) coordinator.discard(attempt.ticket);
        long at = Math.min(cancelledAt, clock.millis());
        if (result != null && result.status() == Status.LOCAL) reportDirectDecision(attempt, result, at);
        else reportDirect(attempt, bypassedByNativeAction ? "direct_fallback" : "direct_cancelled", at);
    }

    private void signal() { needsPoll = true; }

    /** A parked turn does not poll on every frame; the completion or deadline re-enables scheduler notification. */
    public static boolean keepActorParked() {
        WhaleAiRuntime runtime = gate;
        return runtime != null && !runtime.needsPoll && runtime.cancelledAt == Long.MAX_VALUE
                && runtime.gateRevision == runtime.revision.getAsLong() && runtime.clock.millis() < runtime.wallDeadline;
    }

    public static boolean worldInputBlocked() { return gate != null; }

    public static void cancelWaiting() {
        WhaleAiRuntime runtime = gate;
        if (runtime != null) {
            synchronized (runtime) {
                if (gate != runtime) return;
                if (runtime.cancelledAt == Long.MAX_VALUE) runtime.cancelledAt = runtime.clock.millis();
                runtime.signal();
            }
        }
    }

    public static void detachScene() {
        if (!(Dungeon.level instanceof WhaleArenaLevel)) return;
        DeepSeekWhale boss = ((WhaleArenaLevel) Dungeon.level).boss();
        if (boss != null) boss.ai().detach();
    }

    synchronized void detach() {
        sceneGeneration++;
        if (cancelledAt == Long.MAX_VALUE) cancelledAt = clock.millis();
        retire(false);
        clearNarration();
        narrationBudget.lostLines();
        signal();
    }

    synchronized void clearNarration() {
        narrationGeneration++;
        if (narrationRequest != null) narrationRequest.cancel();
        narrationRequest = null;
        yells.clearPending();
    }

    private void showWaiting() {
        if (!graphical) return;
        GameScene.runInputOnRenderThread(() -> {
            if (gate != this || waitingUi != null) return;
            waitingUi = new WndOptions(Messages.get(WhaleAiRuntime.class, "waiting"),
                    Messages.get(WhaleAiRuntime.class, "wait_desc", WhaleDecisionCoordinator.DIRECT_TIMEOUT_MILLIS / 1000L),
                    Messages.get(WhaleAiRuntime.class, "cancel")) {
                @Override protected void onSelect(int index) { cancelWaiting(); }
                @Override public void onBackPressed() { cancelWaiting(); super.onBackPressed(); }
            };
            GameScene.showWhaleWaiting(waitingUi);
        });
    }

    private void closeGate() {
        if (gate != this) return;
        gate = null;
        if (!graphical) return;
        GameScene.runInputOnRenderThread(() -> {
            if (waitingUi != null) {
                waitingUi.hide();
                waitingUi = null;
            }
        });
    }

    void store(Bundle bundle) {
        coordinator.storeInBundle(bundle);
        synchronized (this) { narrationBudget.store(bundle); }
    }
    void restore(Bundle bundle) {
        coordinator.restoreFromBundle(bundle);
        lastDecision = lastChoiceSlot = 0;
        synchronized (this) { narrationBudget.restore(bundle); }
    }
}
