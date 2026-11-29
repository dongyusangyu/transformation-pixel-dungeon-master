package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarKnight;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController;
import com.watabou.utils.Bundle;

/** Saved identity of the commander's seat, never a cached phase lock. */
public class WarCommander extends Buff {
    private int owner;
    private String token = "";
    public static WarCommander install(Hero hero, WarBattleController battle) {
        if (hero == null || hero != Dungeon.hero || battle == null || battle.liveOwner() == null
                || !battle.protectsHero()) return null;
        WarCommander marker = hero.buff(WarCommander.class);
        if (marker != null && !marker.matches(battle)) {
            if (source(hero) != null) return null;
            HungerKnightMagicLease.releaseWar(hero, marker.owner, marker.token);
            marker.detach();
            marker = null;
        }
        if (marker == null) {
            marker = new WarCommander();
            marker.owner = battle.ownerId(); marker.token = battle.encounterToken();
            if (!marker.attachTo(hero)) return null;
        }
        if (HungerKnightMagicLease.acquireWar(hero,marker.owner,marker.token) == null) {
            marker.detach(); return null;
        }
        return marker;
    }
    private boolean matches(WarBattleController battle) {
        return battle != null && battle.ownerId() == owner && token.equals(battle.encounterToken());
    }
    public static boolean release(Hero hero, WarBattleController battle) {
        WarCommander marker = hero == null ? null : hero.buff(WarCommander.class);
        if (marker == null || !marker.matches(battle)) return false;
        HungerKnightMagicLease.releaseWar(hero,marker.owner,marker.token);
        marker.detach(); return true;
    }
    public static WarBattleController source(Char character) {
        if (character == null) return null;
        if (character instanceof WarKnight) {
            WarBattleController battle = ((WarKnight) character).controller();
            return battle != null && battle.liveOwner() == character && battle.protectsBoss() ? battle : null;
        }
        if (character != Dungeon.hero) return null;
        WarCommander marker = character.buff(WarCommander.class);
        if (marker == null || Dungeon.level == null || Dungeon.level.mobs == null) return null;
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) if (mob instanceof WarKnight) {
            WarBattleController battle = ((WarKnight) mob).controller();
            if (marker.matches(battle) && battle.protectsHero() && battle.liveOwner() == mob) return battle;
        }
        return null;
    }
    public static boolean protects(Char character) { return source(character) != null; }
    public static boolean placeAtSavedSeats(Hero hero, WarBattleController battle) {
        if (battle == null || source(hero) != battle) return false;
        WarKnight boss = battle.liveOwner();
        if (boss == null) return false;
        int[] cells = battle.spectatorCells();
        if (cells.length != 2 || cells[0] == cells[1]) return false;
        for (int cell : cells) {
            if (!Dungeon.level.insideMap(cell) || !Dungeon.level.passable[cell]) return false;
            for (Mob mob : Dungeon.level.mobs) if (mob != boss && mob.pos == cell) return false;
        }
        hero.pos=cells[0]; boss.pos=cells[1];
        if (hero.sprite != null) hero.sprite.place(hero.pos);
        if (boss.sprite != null) boss.sprite.place(boss.pos);
        return true;
    }
    @Override public void storeInBundle(Bundle b) {
        super.storeInBundle(b); b.put("war_owner",owner); b.put("war_token",token);
    }
    @Override public void restoreFromBundle(Bundle b) {
        super.restoreFromBundle(b); owner=b.getInt("war_owner"); token=b.getString("war_token");
    }
}
