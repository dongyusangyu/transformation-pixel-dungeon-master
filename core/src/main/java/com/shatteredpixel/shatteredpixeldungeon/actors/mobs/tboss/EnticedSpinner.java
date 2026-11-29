package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.MeditationEncounter;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class EnticedSpinner extends Spinner {

    private static final int WEB_LIFETIME = 20;
    private static final float WEB_COOLDOWN = 10f;

    private static final String WEB_READY_AT = "enticed_web_ready_at";
    private static final String LAST_TARGET_ID = "enticed_web_target_id";
    private static final String LAST_TARGET_CELL = "enticed_web_target_cell";
    private static final String PENDING_WEB = "enticed_web_pending";
    private static final String PENDING_OWNER = "enticed_web_owner";

    private float webReadyAt;
    private int lastTargetId = -1;
    private int lastTargetCell = -1;
    private int[] pendingWeb;
    private int webOwner = -1;
    private boolean replayWeb;
    private Level webLevel;
    private CharSprite webSprite;

    {
        HP = HT = 200;
        defenseSkill = 30;
        baseSpeed = 2f;
        viewDistance = 8;
        EXP = 0;
        maxLvl = -2;
        loot = null;
        lootChance = 0;
        properties.add(Property.MINIBOSS);
        properties.add(Property.BOSS_MINION);
        properties.add(Property.UNSLEEP);

        HUNTING = new WebHunting();
        FLEEING = new Mob.Fleeing() {};
        state = WANDERING;
    }

    @Override public int attackSkill(Char target) {
        return 50;
    }

    @Override public void rollToDropLoot() {
        // The encounter owns all rewards, including when drop modifiers are active.
    }

    @Override protected void applyPoisonOnHit(Char enemy) {
        if (Random.Int(3) == 0) {
            Buff.affect(enemy, Poison.class).set(Random.IntRange(7, 9));
        }
    }

    @Override protected boolean act() {
        if (replayWeb) {
            replayWeb = false;
            webLevel = Dungeon.level;
            webSprite = sprite;
            shootWeb();
            return true;
        }
        if (state != HUNTING) {
            lastTargetId = lastTargetCell = -1;
        }
        return super.act();
    }

    private class WebHunting extends Mob.Hunting {
        @Override public boolean act(boolean enemyInFOV, boolean justAlerted) {
            if (!enemyInFOV || enemy == null || !canSeeTarget(enemy)) {
                lastTargetId = lastTargetCell = -1;
                return super.act(enemyInFOV, justAlerted);
            }

            int cell = enemy.pos;
            int id = enemy.id();
            int previous = id == lastTargetId ? lastTargetCell : -1;
            lastTargetId = id;
            lastTargetCell = cell;

            if (previous != -1 && Actor.absoluteTime() >= webReadyAt
                    && !isCharmedBy(enemy) && !canAttack(enemy)) {
                int[] web = planWeb(previous, cell);
                if (web != null) {
                    target = cell;
                    enemySeen = true;
                    pendingWeb = web;
                    webLevel = Dungeon.level;
                    webSprite = sprite;
                    webOwner = MeditationEncounter.guardOwnerId(EnticedSpinner.this);
                    webReadyAt = Actor.absoluteTime() + WEB_COOLDOWN;
                    spendConstant(TICK);
                    if (Dungeon.hero != null && Dungeon.level.heroFOV[cell]) {
                        Dungeon.hero.interrupt();
                    }
                    if (sprite != null && sprite.parent != null
                            && (sprite.visible || enemy.sprite != null && enemy.sprite.visible)) {
                        sprite.zap(webPos());
                        return false;
                    }
                    shootWeb();
                    return true;
                }
            }
            return super.act(enemyInFOV, justAlerted);
        }
    }

    private int[] planWeb(int previous, int cell) {
        Level level = Dungeon.level;
        int toward;
        if (previous == cell) {
            // A stationary target gets the normal spinner's web toward its approach.
            Ballistica approach = new Ballistica(cell, pos, Ballistica.WONT_STOP);
            toward = approach.path.size() > 1 ? approach.path.get(1) : cell;
        } else {
            toward = EnticedTargetMotion.project(previous, cell);
        }
        if (!level.adjacent(cell, toward) || !canWebCell(level, toward)) {
            return null;
        }

        int[] offsets = PathFinder.CIRCLE8;
        for (int i = 0; i < offsets.length; i++) {
            if (cell + offsets[i] == toward) {
                int left = cell + offsets[(i + offsets.length - 1) % offsets.length];
                int right = cell + offsets[(i + 1) % offsets.length];
                return new int[]{toward, canWebCell(level, left) ? left : -1,
                        canWebCell(level, right) ? right : -1};
            }
        }
        return null;
    }

    private boolean canWebCell(Level level, int cell) {
        return level.insideMap(cell) && level.passable[cell]
                && new Ballistica(pos, cell, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID).collisionPos == cell;
    }

    @Override public int webPos() {
        return pendingWeb == null ? -1 : pendingWeb[0];
    }

    @Override public void shootWeb() {
        int[] web = pendingWeb;
        if (web == null || replayWeb) return;
        Level level = webLevel;
        boolean sameCast = isAlive() && level != null && level == Dungeon.level && webSprite == sprite
                && webOwner == MeditationEncounter.guardOwnerId(this);
        pendingWeb = null;
        webLevel = null;
        webSprite = null;
        webOwner = -1;
        try {
            if (sameCast) {
                // Check the whole snapshotted cast before its first cell becomes a solid web.
                for (int i = 0; i < web.length; i++) {
                    if (web[i] >= 0 && !canWebCell(level, web[i])) web[i] = -1;
                }
                for (int cell : web) if (cell >= 0) applyWebToCell(cell);
            }
        } finally {
            next();
        }
    }

    @Override protected void applyWebToCell(int cell) {
        int added = WEB_LIFETIME - Blob.volumeAt(cell, Web.class);
        if (added <= 0) return;
        int owner = MeditationEncounter.guardOwnerId(this);
        if (owner < 0) {
            GameScene.add(Blob.seed(cell, added, Web.class));
        } else {
            Web web = Blob.seed(cell, 0, Web.class);
            web.seedMeditation(Dungeon.level, cell, added, owner);
            GameScene.add(web);
        }
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(WEB_READY_AT, webReadyAt);
        bundle.put(LAST_TARGET_ID, lastTargetId);
        bundle.put(LAST_TARGET_CELL, lastTargetCell);
        if (pendingWeb != null) {
            bundle.put(PENDING_WEB, pendingWeb);
            bundle.put(PENDING_OWNER, webOwner);
        }
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        webReadyAt = bundle.getFloat(WEB_READY_AT);
        lastTargetId = bundle.contains(LAST_TARGET_ID) ? bundle.getInt(LAST_TARGET_ID) : -1;
        lastTargetCell = bundle.contains(LAST_TARGET_CELL) ? bundle.getInt(LAST_TARGET_CELL) : -1;
        int[] restored = bundle.contains(PENDING_WEB) ? bundle.getIntArray(PENDING_WEB) : null;
        pendingWeb = restored != null && restored.length == 3 ? restored : null;
        webOwner = pendingWeb != null && bundle.contains(PENDING_OWNER) ? bundle.getInt(PENDING_OWNER) : -1;
        replayWeb = pendingWeb != null;
        webLevel = null;
        webSprite = null;
    }
}
