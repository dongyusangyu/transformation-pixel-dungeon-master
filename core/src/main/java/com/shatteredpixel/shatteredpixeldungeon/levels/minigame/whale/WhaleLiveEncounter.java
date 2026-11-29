package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TimeStasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.effects.WhaleTelegraph;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.Arrays;

/** Joins native input and rendering with the exact tickets that were presented to the player. */
public final class WhaleLiveEncounter {
    private static volatile Warning warning;

    private WhaleLiveEncounter() {}

    private static final class Warning {
        final DeepSeekWhale boss;
        final WhaleCombat.Windup ticket;
        final WhaleReactionWindow response = new WhaleReactionWindow();
        volatile HeroAction submitted;
        volatile long generation;
        volatile boolean chosen;

        Warning(DeepSeekWhale boss, WhaleCombat.Windup ticket, long previousGeneration) {
            this.boss = boss;
            this.ticket = ticket;
            response.publish(ticket, previousGeneration);
        }

        boolean canOffer(boolean hasSafeChoice) {
            return ticket.cast().skill().isPunch() || hasSafeChoice;
        }
    }

    public static boolean canHeroRespond(DeepSeekWhale boss, int[] danger) {
        return canHeroRespondToPunch(boss) && hasChoice(Dungeon.hero, allDanger(danger));
    }

    static boolean canHeroRespondToPunch(DeepSeekWhale boss) {
        Hero hero = Dungeon.hero;
        return eligible(hero)
                && WhaleReactionWindow.fitsBeforeRelease(Math.max(0f, hero.cooldown()), Actor.TICK,
                        hero.actPriority() > boss.actPriority());
    }

    public static void windupChanged(DeepSeekWhale boss, WhaleCombat.Windup previous, WhaleCombat.Windup current) {
        Warning old = warning;
        if (old != null && old.boss == boss && old.ticket == current) return;
        if (old != null && old.boss == boss) {
            old.response.clear(old.ticket);
            warning = null;
        }
        if (current == null || !current.cast().skill().dealsDamage()) {
            WhaleTelegraph.change(boss, previous, current, null);
            return;
        }
        Hero hero = Dungeon.hero;
        Warning now = new Warning(boss, current, hero == null ? 0L : hero.inputGeneration());
        warning = now;
        if (hero != null && (current.cast().isTrackingPunch() || contains(current.cast().dangerCells(), hero.pos))) {
            // Interrupt queued travel/rest without acknowledging the warning.
            hero.interrupt();
        }
        WhaleTelegraph.change(boss, previous, current, () -> now.response.painted(current));
    }

    public static void phaseTwoStarted(DeepSeekWhale boss) {
        WhaleTelegraph.syncStance(boss);
        BossHealthBar.bleed(true);
        if (boss.sprite != null && boss.sprite.visible) {
            boss.yellAtCue("phase_two", null);
            GLog.w(Messages.get(DeepSeekWhale.class, "phase_two"));
        }
    }

    /** Renderers are recreated on load, even if the saved Actor already paid for the cast. */
    public static void sceneAttached() {
        Warning old = warning;
        if (old != null) old.response.clear(old.ticket);
        warning = null;
        if (Dungeon.level instanceof WhaleArenaLevel) WhaleTelegraph.showArmedFoam(Dungeon.level);
        DeepSeekWhale boss = activeBoss();
        if (boss != null) {
            BossHealthBar.assignBoss(boss);
            BossHealthBar.bleed(boss.combat().phaseTwo());
            windupChanged(boss, null, boss.combat().windup());
            WhaleTelegraph.syncStance(boss);
            for (LittleWhale fish : ((WhaleArenaLevel) Dungeon.level).schoolMembers()) {
                fish.republishOrder();
            }
        }
    }

    public static void heroReady(Hero hero) {
        if (Dungeon.level instanceof WhaleArenaLevel) ((WhaleArenaLevel) Dungeon.level).onReady(hero);
        DeepSeekWhale boss = activeBoss();
        if (boss != null) {
            boss.settleCompute();
            boss.ai().prefetch(boss);
        }
        Warning now = liveWarning(hero);
        if (now == null) return;
        boolean able = eligible(hero);
        boolean safe = able && hasChoice(hero, allDanger(new int[0]));
        long generation = hero.inputGeneration();
        now.response.offer(now.ticket, generation, able && now.canOffer(safe));
    }

    public static void submitCell(Hero hero, HeroAction action) {
        Warning now = liveWarning(hero);
        if (!eligible(hero) || !hero.ready || action == null) return;
        if (now == null) return;
        long generation = hero.inputGeneration();
        boolean safe = hasChoice(hero, allDanger(new int[0]));
        if (now.response.offer(now.ticket, generation, now.canOffer(safe))) {
            now.generation = generation;
            now.submitted = action;
        }
    }

    public static void completeCell(Hero hero, HeroAction action) {
        if (action == null) return;
        Warning now = liveWarning(hero);
        if (now != null && now.submitted == action
                && now.response.choose(now.ticket, now.generation, true)) {
            now.chosen = true;
            now.boss.recordPlayerResponse(now.ticket);
        }
    }

    public static void explicitWait(Hero hero) {
        Warning now = liveWarning(hero);
        if (now == null || !eligible(hero) || !hero.ready || hero.resting || hero.curAction != null) return;
        if (!now.ticket.cast().isTrackingPunch()) {
            acknowledgeAction(hero, now);
        } else if (now.response.chooseFreshWait(now.ticket, hero.inputGeneration())) {
            now.chosen = true;
            if (now.boss.recordPunchBrace(now.ticket)) {
                GLog.i(Messages.get(DeepSeekWhale.class, "punch_braced"));
            }
        }
    }

    /** Ordinary acknowledgement is not a deliberate brace command. */
    public static void acknowledgeAction(Hero hero) {
        acknowledgeAction(hero, liveWarning(hero));
    }

    /** A committed ranged attack or newly started long rest has no HeroAction. Neither braces. */
    public static void acknowledgeDirectAction(Hero hero) {
        Warning now = liveWarning(hero);
        if (now != null && now.ticket.cast().isTrackingPunch() && !hero.resting && hero.curAction == null) {
            acknowledgeAction(hero, now);
        }
    }

    private static void acknowledgeAction(Hero hero, Warning now) {
        if (now == null || !eligible(hero) || !hero.ready) return;
        long generation = hero.inputGeneration();
        boolean safe = hasChoice(hero, allDanger(new int[0]));
        if (now.response.offer(now.ticket, generation, now.canOffer(safe))
                && now.response.choose(now.ticket, generation, true)) {
            now.chosen = true;
            now.boss.recordPlayerResponse(now.ticket);
        }
    }

    static void beforeRelease(DeepSeekWhale boss, WhaleCombat.Windup ticket) {
        Warning now = warning;
        if (now != null && now.boss == boss && now.ticket == ticket && now.chosen) {
            boss.recordPlayerResponse(ticket);
        }
    }

    public static void observe() {
        DeepSeekWhale boss = activeBoss();
        if (boss != null) {
            boss.sampleVisibleTrend();
            boss.prefetchPunchAim(true);
        }
    }

    public static WhaleCombat.Windup currentPlayerWarning() {
        DeepSeekWhale boss = activeBoss();
        return boss == null ? null : boss.combat().windup();
    }

    /** CLI has its own visible publication boundary; it doesn't need to synthesize a sprite draw. */
    public static void visiblePlayerWarningPublished(WhaleCombat.Windup warned) {
        Warning now = liveWarning(Dungeon.hero);
        if (now != null && now.ticket == warned) now.response.painted(warned);
    }

    private static DeepSeekWhale activeBoss() {
        if (!(Dungeon.level instanceof WhaleArenaLevel)) return null;
        DeepSeekWhale boss = ((WhaleArenaLevel) Dungeon.level).boss();
        return boss != null && boss.activeEncounter() ? boss : null;
    }

    private static Warning liveWarning(Hero hero) {
        Warning now = warning;
        return hero != null && hero == Dungeon.hero && now != null && now.boss == activeBoss()
                && now.ticket == now.boss.combat().windup() ? now : null;
    }

    private static boolean eligible(Hero hero) {
        return hero != null && hero.isAlive() && hero.paralysed <= 0 && hero.buff(TimeStasis.class) == null
                && !WarCommander.protects(hero);
    }

    private static int[] allDanger(int[] proposed) {
        WhaleCombat.Windup current = currentPlayerWarning();
        int[] bossCells = current != null && current.damaging() ? current.cast().dangerCells() : new int[0];
        int[] danger = Arrays.copyOf(proposed, proposed.length + bossCells.length);
        System.arraycopy(bossCells, 0, danger, proposed.length, bossCells.length);
        return danger;
    }

    private static boolean hasChoice(Hero hero, int[] danger) {
        if (!contains(danger, hero.pos)) return true;
        if (hero.rooted || hero.buff(Vertigo.class) != null || !(Dungeon.level instanceof WhaleArenaLevel)) return false;
        WhaleArenaLevel level = (WhaleArenaLevel) Dungeon.level;
        int x = hero.pos % level.width(), y = hero.pos / level.width();
        for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
            if (dx == 0 && dy == 0 || x + dx < 0 || x + dx >= level.width()
                    || y + dy < 0 || y + dy >= level.height()) continue;
            int cell = hero.pos + dx + dy * level.width();
            if (dx != 0 && dy != 0 && (level.solid[hero.pos + dx] || level.solid[hero.pos + dy * level.width()])) continue;
            if (level.passable[cell] && !level.avoid[cell] && !level.pit[cell] && !contains(danger, cell)
                    && Actor.findChar(cell) == null && (level.traps.get(cell) == null || !level.traps.get(cell).active)) {
                return true;
            }
        }
        return false;
    }

    private static boolean contains(int[] cells, int target) {
        for (int cell : cells) if (cell == target) return true;
        return false;
    }
}
