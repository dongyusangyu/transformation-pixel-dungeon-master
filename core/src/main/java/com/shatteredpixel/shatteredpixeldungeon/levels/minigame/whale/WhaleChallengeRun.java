package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SaveManager;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MonkEnergy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Dongyusangyu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.WhaleTelegraph;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.WhaleBubbleBento;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.SurfaceTownLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmNetworkSettings;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmTransport;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;

import static com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeSession.Outcome;
import static com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeSession.Stage;

/** Owns the save boundaries and identity checks for one native arena visit. */
public final class WhaleChallengeRun {
    private static final String KEY = "whale_challenge";
    private static final String BENTO_CLAIMED = "whale_first_bento_claimed";
    private enum Arrival { RETURNED, BENTO_RECEIVED, BENTO_LEFT }

    private static volatile WhaleChallengeSession session;
    private static volatile Entry request;
    private static volatile boolean heroDown, bossDown, resultQueued;
    private static volatile boolean bentoClaimed;
    private static volatile Arrival arrival;
    private static volatile OpeningArrival openingArrival;

    private static final class OpeningArrival {
        final WhaleChallengeSession encounter;
        final WhaleOpeningNarration.Result result;
        OpeningArrival(WhaleChallengeSession encounter, WhaleOpeningNarration.Result result) {
            this.encounter = encounter;
            this.result = result;
        }
    }

    private static final class Entry {
        final Admission admission;
        final Hero hero;
        final Dongyusangyu npc;
        final SurfaceTownLevel town;
        final WhaleChallengeSession.Mode mode;
        final boolean aiYell;
        final WhaleOpeningNarration.Result opening;
        Entry(Admission admission, WhaleChallengeSession.Mode mode, boolean aiYell, WhaleOpeningNarration.Result opening) {
            this.admission = admission;
            hero = admission.hero;
            npc = admission.npc;
            town = admission.town;
            this.mode = mode;
            this.aiYell = aiYell;
            this.opening = opening;
        }
        boolean valid() {
            return admission.sourceStillValid();
        }
    }

    /** A read-only offer to enter from this exact source, consumed only by explicit confirmation. */
    public static final class Admission {
        private final Hero hero;
        private final Dongyusangyu npc;
        private final SurfaceTownLevel town;
        private final int npcCell;
        private final boolean requireInteraction;
        private final WhaleChallengeSession previous = session;
        private boolean used;

        private Admission(Hero hero, Dongyusangyu npc, SurfaceTownLevel town, boolean requireInteraction) {
            this.hero = hero;
            this.npc = npc;
            this.town = town;
            this.npcCell = npc.pos;
            this.requireInteraction = requireInteraction;
        }

        private boolean sourceStillValid() {
            return Dungeon.hero == hero && Dungeon.level == town && Dungeon.depth == 0 && Dungeon.branch == 0
                    && hero.isAlive() && npc.isAlive() && npc.pos == npcCell
                    && town.mobs.contains(npc) && (!requireInteraction || npc.canInteract(hero));
        }

        public boolean current() {
            synchronized (WhaleChallengeRun.class) {
                return !used && request == null && session == previous
                        && (session == null || session.stage() == Stage.COMPLETED) && sourceStillValid();
            }
        }

        /** Save local preferences only after the same source and one-shot offer have been rechecked. */
        public boolean confirm(WhaleChallengeSession.Mode mode, boolean aiYell, Runnable savePreferences,
                               WhaleOpeningNarration.Result opening) {
            synchronized (WhaleChallengeRun.class) {
                if (mode == null || !current()) return false;
                savePreferences.run();
                used = true;
                request = new Entry(this, mode, aiYell, opening);
                openTransition(WhaleArenaLevel.DEPTH, WhaleArenaLevel.BRANCH);
                return true;
            }
        }
    }

    public static synchronized void reset() {
        session = null;
        request = null;
        arrival = null;
        openingArrival = null;
        bentoClaimed = false;
        heroDown = bossDown = resultQueued = false;
    }

    public static void storeInBundle(Bundle game) {
        WhaleChallengeSession current = session;
        if (current != null) game.put(KEY, current);
        if (bentoClaimed) game.put(BENTO_CLAIMED, true);
    }

    public static void restoreFromBundle(Bundle game) {
        reset();
        bentoClaimed = game.getBoolean(BENTO_CLAIMED);
        if (game.contains(KEY)) {
            Object saved = game.get(KEY);
            if (!(saved instanceof WhaleChallengeSession)) throw new IllegalStateException("Missing whale session receipt");
            session = (WhaleChallengeSession) saved;
        }
    }

    public static synchronized Admission offerFromNpc(Dongyusangyu npc) {
        return offer(Dungeon.hero, npc, true);
    }

    /** The debug scroll does not require proximity to the NPC, but records the original return point. */
    public static synchronized Admission offerFromDebugScroll() {
        if (Dungeon.depth != 0 || Dungeon.branch != 0 || !(Dungeon.level instanceof SurfaceTownLevel)) return null;
        Dongyusangyu original = null;
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob instanceof Dongyusangyu && mob.isAlive() && (original == null || mob.id() < original.id()))
                original = (Dongyusangyu) mob;
        }
        return offer(Dungeon.hero, original, false);
    }

    private static Admission offer(Hero hero, Dongyusangyu npc, boolean requireInteraction) {
        if (npc == null || hero == null || !(Dungeon.level instanceof SurfaceTownLevel)) return null;
        Admission admission = new Admission(hero, npc, (SurfaceTownLevel) Dungeon.level, requireInteraction);
        return admission.current() ? admission : null;
    }

    private static void openTransition(int depth, int branch) {
        InterlevelScene.returnDepth = depth;
        InterlevelScene.returnBranch = branch;
        InterlevelScene.mode = InterlevelScene.Mode.WHALE;
        Game.switchScene(InterlevelScene.class);
    }

    /** Called only by the interlevel worker, after the preceding gameplay scene has stopped. */
    public static void transition() throws IOException {
        try {
            Entry pending = request;
            request = null;
            if (pending != null) {
                prepare(pending);
            } else {
                WhaleChallengeSession current = session;
                if (current == null || current.stage() != Stage.RETURN_PENDING)
                    throw new IOException("No whale transition pending");
                finishReturn(current, loadTown(), liveArena(current));
            }
        } catch (IllegalArgumentException | IllegalStateException invalid) {
            throw new IOException("Cannot transition whale challenge", invalid);
        }
    }

    private static void prepare(Entry pending) throws IOException {
        if (!pending.valid()) throw new IOException("Whale challenge source changed");
        WhaleChallengeSession previous = session;
        int serial = previous == null ? 1 : Math.addExact(previous.serial(), 1);
        long id = serial; // Identity is scoped to the currently loaded save; network tickets add their own lifetime.
        WhaleArenaLevel arena = new WhaleArenaLevel(WhaleArenaGenerator.arenaSeed(Dungeon.seed, serial),
                WhaleArenaGenerator.VERSION, id, pending.aiYell);
        arena.create();
        WhaleOwnedAssetLedger ledger = new WhaleOwnedAssetLedger(id);
        ledger.capture(pending.hero, pending.town);
        WhaleChallengeSession current = new WhaleChallengeSession(id, serial, arena, pending.hero.id(),
                pending.hero.pos, pending.npc.id(), pending.hero.HP, pending.mode, ledger);
        session = current;
        try {
            commit(pending.town, arena);
        } catch (IOException failure) {
            session = previous;
            ledger.clearMarks(pending.hero);
            throw failure;
        }
        activate(current, pending.town, arena);
        if (pending.opening != null) openingArrival = new OpeningArrival(current, pending.opening);
    }

    private static void activate(WhaleChallengeSession current, Level town, WhaleArenaLevel arena) throws IOException {
        verify(current, arena);
        DeepSeekWhale boss = arena.bindSession(current, true);
        if (boss == null) throw new IOException("Missing whale boss");
        current.ledger().transferIn(town, arena, entryCells(arena));
        Dungeon.installWhaleLevel(arena, arena.heroCell(), WhaleArenaLevel.DEPTH, WhaleArenaLevel.BRANCH);
        if (!current.activate(boss.id())) throw new IOException("Invalid whale activation");
        arena.seal();
        commit(town, arena);
    }

    /** Handles only sessions requiring special recovery. The ordinary continue path owns all others. */
    public static boolean restoreLevel() throws IOException {
        WhaleChallengeSession current = session;
        if (current == null || current.stage() == Stage.COMPLETED) {
            if (WhaleArenaLevel.isAddress(Dungeon.depth, Dungeon.branch))
                throw new IOException("Arena saved without an active whale session");
            return false;
        }
        try {
            WhaleArenaLevel arena = loadArena(current);
            switch (current.stage()) {
                case PREPARED:
                    if (Dungeon.depth != 0 || Dungeon.branch != 0) throw new IOException("Invalid prepared whale address");
                    activate(current, loadTown(), arena);
                    return true;
                case ACTIVE:
                    if (!WhaleArenaLevel.isAddress(Dungeon.depth, Dungeon.branch)
                            || arena.bindSession(current, false) == null)
                        throw new IOException("Whale active snapshot has no unique boss");
                    current.ledger().reapplySuspendedAllies(arena);
                    Dungeon.installWhaleLevel(arena, Dungeon.hero.pos, WhaleArenaLevel.DEPTH, WhaleArenaLevel.BRANCH);
                    arena.seal();
                    return true;
                case RETURN_PENDING:
                    finishReturn(current, loadTown(), arena);
                    return true;
                default: throw new IOException("Invalid saved whale challenge stage");
            }
        } catch (IllegalArgumentException | IllegalStateException invalid) {
            throw new IOException("Invalid saved whale challenge", invalid);
        }
    }

    private static Level loadTown() throws IOException {
        Level town = Dungeon.loadWhaleLevel(0, 0);
        if (!(town instanceof SurfaceTownLevel)) throw new IOException("Missing original Surface Town");
        return town;
    }

    private static WhaleArenaLevel loadArena(WhaleChallengeSession current) throws IOException {
        Level loaded = Dungeon.loadWhaleLevel(WhaleArenaLevel.DEPTH, WhaleArenaLevel.BRANCH);
        if (!(loaded instanceof WhaleArenaLevel)) throw new IOException("Missing saved whale arena");
        WhaleArenaLevel arena = (WhaleArenaLevel) loaded;
        verify(current, arena);
        return arena;
    }

    private static WhaleArenaLevel liveArena(WhaleChallengeSession current) throws IOException {
        if (!(Dungeon.level instanceof WhaleArenaLevel)) throw new IOException("Missing live whale arena");
        WhaleArenaLevel arena = (WhaleArenaLevel) Dungeon.level;
        verify(current, arena);
        return arena;
    }

    private static void verify(WhaleChallengeSession current, WhaleArenaLevel arena) throws IOException {
        if (Dungeon.hero == null || Dungeon.hero.id() != current.heroId() || !current.matches(arena))
            throw new IOException("Whale receipt does not match its game or floor");
    }

    private static void commit(Level town, WhaleArenaLevel arena) throws IOException {
        SaveManager.SaveCommit saved = Dungeon.saveWhaleState(town, arena);
        if (saved == null || saved.slot != GamesInProgress.curSlot || !SaveManager.isCurrentCommit(saved))
            throw new IOException("Whale challenge transaction was superseded");
    }

    private static WhaleChallengeSession liveSession() {
        WhaleChallengeSession current = session;
        Level level = Dungeon.level;
        if (current == null || !(level instanceof WhaleArenaLevel)
                || !WhaleArenaLevel.isAddress(Dungeon.depth, Dungeon.branch)
                || ((WhaleArenaLevel) level).sessionId() != current.id()) return null;
        return current;
    }

    public static boolean holdsArena() {
        return pendingOutcome() != null;
    }

    /** Settled arena outcome; this does not mark the player ready or resume combat. */
    public static Outcome pendingOutcome() {
        WhaleChallengeSession current = liveSession();
        return current != null && current.stage() == Stage.RETURN_PENDING ? current.outcome() : null;
    }

    public static boolean protectsHero(Hero hero) {
        WhaleChallengeSession current = liveSession();
        return current != null && hero != null && hero == Dungeon.hero && hero.id() == current.heroId()
                && (current.active() || current.stage() == Stage.RETURN_PENDING);
    }

    public static boolean onHeroDefeated(Hero hero) {
        if (!protectsHero(hero)) return false;
        heroDown = true;
        return true; // Keep HP at zero until the scheduler resolves both deaths in this action.
    }

    public static boolean ownsAlly(Mob mob) {
        WhaleChallengeSession current = liveSession();
        return current != null && mob != null && current.ledger().containsAlly(mob.id());
    }

    public static boolean registerSummon(Mob mob) {
        WhaleChallengeSession current = liveSession();
        return current != null && current.active() && current.ledger().registerAlly(mob);
    }

    public static boolean allySuspended(Mob mob) {
        WhaleChallengeSession current = liveSession();
        return current != null && mob != null && current.ledger().isDown(mob.id());
    }

    public static boolean protectDefeatedAlly(Mob mob) {
        WhaleChallengeSession current = liveSession();
        return current != null && current.active() && current.ledger().suspendInitialAllyOnDefeat(mob);
    }

    public static boolean onBossDefeated(DeepSeekWhale boss) {
        WhaleChallengeSession current = liveSession();
        if (current == null || boss != ((WhaleArenaLevel) Dungeon.level).boss() || boss.id() != current.bossId())
            return false;
        if (current.active()) bossDown = true;
        return true;
    }

    static void awardMonkEnergy(Mob enemy) {
        Hero hero = Dungeon.hero;
        if (enemy != null && hero != null && hero.isAlive() && hero.subClass.is(HeroSubClass.MONK)) {
            // The boss and its one school are finite; the timeout still blocks energy from ordinary mobs.
            Buff.affect(hero, MonkEnergy.class).gainEnergy(enemy, true);
        }
    }

    /** True means no further actor may be scheduled. This method is also used after sprite callbacks. */
    public static boolean resolveActorBoundary() {
        WhaleChallengeSession current = liveSession();
        if (current == null) return false;
        if (resultQueued || current.stage() == Stage.RETURN_PENDING) return true;
        if (current.active() && (heroDown || bossDown)) {
            requestFinish(current.id(), heroDown || Dungeon.hero.HP <= 0 ? Outcome.DEFEAT : Outcome.VICTORY);
            return true;
        }
        return false;
    }

    private static synchronized void requestFinish(long id, Outcome outcome) {
        WhaleChallengeSession current = liveSession();
        if (current == null || !current.active() || current.id() != id || resultQueued) return;
        if (current.beginReturn(outcome) != outcome) return;
        resultQueued = true;
        if (outcome == Outcome.VICTORY) awardMonkEnergy(((WhaleArenaLevel) Dungeon.level).boss());
        // There are no further battle actions. A restorable pending snapshot keeps the hero alive.
        Dungeon.hero.HP = Math.max(1, Math.min(Dungeon.hero.HT, current.entryHP()));
        WhaleAiRuntime.detachScene();
        Game.runOnRenderThread(() -> {
            if (liveSession() != current || !(Game.scene() instanceof GameScene)) return;
            GameScene scene = (GameScene) Game.scene();
            if (scene.waitForActorThread(2000, false)) {
                try {
                    WhaleArenaLevel arena = liveArena(current);
                    WhaleSchool.clear(arena);
                    commit(loadTown(), arena);
                } catch (IOException failure) { GLog.w(message("retry_save")); }
            }
            WhaleArenaLevel arena = (WhaleArenaLevel) Dungeon.level;
            DeepSeekWhale boss = arena.boss();
            if (boss != null) {
                WhaleTelegraph.syncStance(boss);
                if (outcome == Outcome.VICTORY) WhaleTelegraph.bow(boss);
            }
            String recap = message(outcome.name().toLowerCase(java.util.Locale.ROOT));
            WhaleCombat stats = boss == null ? null : boss.combat();
            if (stats != null) {
                recap += "\n\n" + Messages.get("windows.wndwhalechallenge.recap", stats.reefImpacts(),
                        stats.deniedLandings(), stats.correctPredictions(), stats.predictions());
            }
            ResultWindow result = new ResultWindow(current, recap);
            GameScene.show(result);
            if (arena.aiYell()) result.requestNarration(outcome, stats);
        });
    }

    /** This is the sole arena control allowed after the actor scheduler has stopped. */
    public static final class ResultWindow extends WndOptions {
        public static final String RETURN_CONTROL = "whale.result.return";
        private final WhaleChallengeSession encounter;
        private final WhaleResultNarration narration = new WhaleResultNarration(
                (revision, instructions, recap, done) -> LlmNetworkSettings.submitNarrationCurrent(
                        revision, instructions, recap, reply -> {
                            if (reply.kind() == LlmTransport.Kind.OK) done.accept(reply.visibleText());
                        }),
                job -> Game.runOnRenderThread(job::run), LlmNetworkSettings::revision, Messages::lang);

        private ResultWindow(WhaleChallengeSession encounter, String recap) {
            super(message("result_title"), recap, message("back"));
            this.encounter = encounter;
            optionControlId(0, RETURN_CONTROL);
        }

        public boolean currentResult() {
            return liveSession() == encounter && holdsArena() && !Game.switchingScene();
        }

        private void requestNarration(Outcome outcome, WhaleCombat stats) {
            narration.start(LlmNetworkSettings.narrationAvailable(), outcome, stats, WhaleBattleSettings.card(),
                    () -> parent != null && exists && currentResult(), this::showNarration);
        }

        private void showNarration(String line) {
            Button back = agentMinCliOptionButtons()[0];
            RenderedTextBlock quote = PixelScene.renderTextBlock(6);
            quote.text(line, width - 2 * MARGIN);
            quote.hardlight(0x9EDFFF);
            quote.setPos(MARGIN, back.top());
            float buttonTop = quote.bottom() + 2 * MARGIN;
            int newHeight = (int) Math.ceil(buttonTop + back.height());
            if (quote.width() > width - 2 * MARGIN || newHeight + chrome.marginVer() > PixelScene.uiCamera.height) {
                quote.destroy();
                return;
            }
            add(quote);
            back.setPos(back.left(), buttonTop);
            resize(width, newHeight);
        }

        @Override public void destroy() {
            narration.close();
            super.destroy();
        }

        private void returnToTown() { if (currentResult()) openTransition(0, 0); }
        @Override protected void onSelect(int index) { returnToTown(); }
        @Override public void onBackPressed() { super.onBackPressed(); returnToTown(); }
    }

    private static void finishReturn(WhaleChallengeSession current, Level town, WhaleArenaLevel arena) throws IOException {
        verify(current, arena);
        if (current.stage() != Stage.RETURN_PENDING || current.outcome() == null)
            throw new IOException("Whale result is not locked");
        if (Dungeon.level == arena) {
            // First persist arena + result, so even a failed final save never restarts combat.
            Dungeon.hero.HP = Math.max(1, Math.min(Dungeon.hero.HT, current.entryHP()));
            commit(town, arena);
        }
        int returnCell = chooseReturnCell(town, current.sourceNpcId());
        if (returnCell < 0) throw new IOException("No safe cell beside the original Dongyusangyu");
        if (!current.ledger().restoreAssets(Dungeon.hero, arena, town, returnCell))
            throw new IOException("No safe place to restore whale challenge assets");
        // A recovered return can still have pins on saved fish. Recover owned pins before discarding those actors.
        WhaleSchool.clear(arena);
        Buff.detach(Dungeon.hero, WhaleFoamDebt.class);
        DeepSeekWhale boss = arena.boss();
        if (boss != null) arena.mobs.remove(boss);
        else arena.mobs.removeIf(mob -> mob instanceof DeepSeekWhale && mob.id() == current.bossId());
        Dungeon.hero.HP = Math.max(1, Math.min(Dungeon.hero.HT, current.entryHP()));
        arena.unseal();
        Dungeon.installWhaleLevel(town, returnCell, 0, 0);
        Arrival returned = Arrival.RETURNED;
        if (current.outcome() == Outcome.VICTORY && !bentoClaimed) {
            returned = deliverBento(town, returnCell, bentoQuantity(current.mode()));
            bentoClaimed = true;
        }
        if (!current.complete()) throw new IOException("Cannot complete whale challenge receipt");
        // Persist the reward and its per-save claim together with the completed return.
        commit(town, arena);
        arrival = returned;
        heroDown = bossDown = resultQueued = false;
    }

    private static int bentoQuantity(WhaleChallengeSession.Mode mode) {
        return mode == WhaleChallengeSession.Mode.LOCAL ? 1 : 2;
    }

    private static Arrival deliverBento(Level town, int returnCell, int quantity) throws IOException {
        Item bento = new WhaleBubbleBento().quantity(quantity);
        if (WhaleOwnedAssetLedger.storeWithoutRewards(Dungeon.hero.belongings.backpack, bento)) {
            return Arrival.BENTO_RECEIVED;
        }

        int dropCell = returnCell;
        if (!canLeaveBento(town, dropCell)) {
            int[] distance = distances(town, returnCell, null);
            dropCell = -1;
            for (int cell = 0; cell < distance.length; cell++) {
                if (distance[cell] > 0 && canLeaveBento(town, cell)
                        && (dropCell < 0 || distance[cell] < distance[dropCell])) dropCell = cell;
            }
            if (dropCell < 0) throw new IOException("No safe place for the whale victory reward");
        }
        town.drop(bento, dropCell);
        return Arrival.BENTO_LEFT;
    }

    private static boolean canLeaveBento(Level town, int cell) {
        Heap heap = town.heaps.get(cell);
        return heap == null || heap.type == Heap.Type.HEAP;
    }

    public static void onGameSceneReady() {
        OpeningArrival opening = openingArrival;
        if (opening != null) {
            openingArrival = null;
            if (liveSession() == opening.encounter && opening.encounter.active()) {
                switch (opening.result.status) {
                    case MODEL:
                        DeepSeekWhale boss = ((WhaleArenaLevel) Dungeon.level).boss();
                        if (boss != null && boss.activeEncounter()) {
                            boss.yell(message("opening_model", opening.result.line, opening.result.requestMillis));
                        }
                        break;
                    case UNAVAILABLE:
                        GLog.newLine();
                        GLog.w(message("opening_unavailable"));
                        break;
                    case SKIPPED:
                        GLog.newLine();
                        GLog.i(message("opening_skipped"));
                        break;
                }
            }
        }
        // The committed claim also repairs discovery for older saves and interrupted journal writes.
        if (bentoClaimed && !Catalog.isSeen(WhaleBubbleBento.class)) {
            Catalog.setSeenWithoutBadges(WhaleBubbleBento.class);
        }
        Arrival ended = arrival;
        if (ended == null || Dungeon.depth != 0 || Dungeon.branch != 0) return;
        arrival = null;
        GLog.i(message("returned"));
        if (ended != Arrival.RETURNED) {
            int quantity = bentoQuantity(session.mode());
            GLog.i(message(ended == Arrival.BENTO_RECEIVED ? "bento_received" : "bento_left", quantity));
        }
    }

    private static String message(String key, Object... args) {
        return Messages.get("windows.wndwhalechallenge." + key, args);
    }

    private static int[] entryCells(WhaleArenaLevel arena) {
        ArrayList<Integer> cells = new ArrayList<>();
        int[] distances = distances(arena, arena.heroCell(), null);
        for (int cell = 0; cell < arena.length(); cell++) {
            if (cell != arena.heroCell() && cell != arena.bossCell() && distances[cell] == 1
                    && suitable(arena, cell)) cells.add(cell);
        }
        return cells.stream().limit(8).mapToInt(i -> i).toArray();
    }

    /** Neighbor order is stable and does not sample dungeon RNG. Only mobile non-NPC occupants may be displaced. */
    static int chooseReturnCell(Level town, int npcId) {
        Dongyusangyu npc = null;
        Mob[] occupied = new Mob[town.length()];
        for (Mob mob : town.mobs) {
            if (!mob.isAlive() || !town.insideMap(mob.pos)) continue;
            occupied[mob.pos] = mob;
            if (mob.id() == npcId && mob instanceof Dongyusangyu) npc = (Dongyusangyu) mob;
        }
        if (npc == null) return -1;
        int[] neighbors = neighbors(town, npc.pos);
        for (int cell : neighbors) {
            if (suitable(town, cell) && occupied[cell] == null) return cell;
        }
        for (int cell : neighbors) {
            if (!suitable(town, cell) || occupied[cell] == null || occupied[cell] instanceof NPC
                    || occupied[cell].properties().contains(com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.IMMOVABLE)) continue;
            int best = -1;
            int[] d = distances(town, cell, occupied);
            for (int to = 0; to < town.length(); to++) {
                if (d[to] > 0 && suitable(town, to) && occupied[to] == null
                        && (!occupied[cell].properties().contains(com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.LARGE)
                                || town.openSpace[to])
                        && (best < 0 || d[to] < d[best])) best = to;
            }
            if (best >= 0) {
                occupied[cell].pos = best;
                return cell;
            }
        }
        return -1;
    }

    private static int[] distances(Level level, int start, Mob[] occupied) {
        int[] d = new int[level.length()];
        Arrays.fill(d, -1);
        d[start] = 0;
        ArrayDeque<Integer> todo = new ArrayDeque<>();
        todo.add(start);
        while (!todo.isEmpty()) {
            int from = todo.removeFirst();
            for (int to : neighbors(level, from)) {
                if (d[to] >= 0 || !suitable(level, to) || occupied != null && occupied[to] != null) continue;
                d[to] = d[from] + 1;
                todo.addLast(to);
            }
        }
        return d;
    }

    private static int[] neighbors(Level level, int cell) {
        int x = cell % level.width(), y = cell / level.width();
        int[] cells = new int[8];
        int n = 0;
        for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
            if (dx == 0 && dy == 0 || x + dx < 0 || x + dx >= level.width()
                    || y + dy < 0 || y + dy >= level.height()) continue;
            cells[n++] = cell + dy * level.width() + dx;
        }
        return Arrays.copyOf(cells, n);
    }

    private static boolean suitable(Level level, int cell) {
        return level.insideMap(cell) && level.passable[cell] && !level.pit[cell] && !level.avoid[cell]
                && level.traps.get(cell) == null && level.getTransition(cell) == null;
    }

    private WhaleChallengeRun() { }
}
