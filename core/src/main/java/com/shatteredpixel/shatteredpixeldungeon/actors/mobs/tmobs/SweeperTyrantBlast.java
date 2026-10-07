package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;
import java.util.LinkedHashSet;

/** Resolves the Tyrant's fixed-cell blast without reusing Bomb's scaling damage. */
public final class SweeperTyrantBlast extends Bomb {

    private SweeperTyrantBlast() {
        super();
    }

    @Override protected int explosionRange() {
        return 2;
    }

    @Override public boolean explodesDestructively() {
        return false;
    }

    public static void detonate(SweeperTyrant owner, Level level, int center,
                                int radius, int rawDamage) {
        if (level == null || !level.insideMap(center) || Dungeon.level != level) return;

        SweeperTyrantBlast source = new SweeperTyrantBlast();
        LinkedHashSet<Char> affected = new LinkedHashSet<>();
        ArrayList<Integer> cells = blastCells(level, center, radius);
        ArrayList<Integer> flammableCells = new ArrayList<>();

        for (int cell : cells) {
            Char character = Actor.findChar(cell);
            if (character != null && character != owner && character.isAlive()) {
                affected.add(character);
            }
            if (level.flamable[cell]) flammableCells.add(cell);
        }

        // One physical armor roll per victim, matching Bomb's direct-hit behavior.
        for (Char character : affected) {
            int damage = Math.max(0, rawDamage - character.drRoll());
            if (damage > 0) {
                character.damage(damage, source, DamageTag.PHYSICAL, DamageTag.RANGED);
            }
            if (character == Dungeon.hero && !character.isAlive() && Dungeon.fail(owner)) {
                GLog.n(Messages.capitalize(Messages.get(Char.class, "kill", owner.name())));
            }
            if (character.isAlive() && !character.isImmune(Burning.class)) {
                Buff.affect(character, Burning.class).reignite(character);
            }
        }

        // Seed environmental fire only after the direct damage and Burning pass.
        for (int cell : flammableCells) {
            GameScene.add(Blob.seed(cell, 4, Fire.class));
        }

        if (ShatteredPixelDungeon.scene() instanceof GameScene) {
            for (int cell : cells) {
                if (level.heroFOV[cell]) {
                    CellEmitter.get(cell).burst(FlameParticle.FACTORY, 10);
                }
            }
            if (level.heroFOV[center]) {
                WandOfBlastWave.BlastWave.blast(center, radius + 1f);
            }
            Sample.INSTANCE.play(Assets.Sounds.BLAST);
            Sample.INSTANCE.play(Assets.Sounds.BURNING);
        }
    }

    /** Returns passable cells in a Chebyshev-radius blast, clipped by solid terrain. */
    static ArrayList<Integer> blastCells(Level level, int center, int radius) {
        ArrayList<Integer> result = new ArrayList<>();
        int width = level.width();
        int cx = center % width;
        int cy = center / width;
        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                int x = cx + dx;
                int y = cy + dy;
                if (x < 0 || y < 0 || x >= width || y >= level.height()) continue;
                int cell = x + y * width;
                if (!level.insideMap(cell) && cell != center) continue;
                if (level.solid[cell] && cell != center) continue;
                if (cell != center && new Ballistica(center, cell,
                        Ballistica.STOP_SOLID | Ballistica.STOP_TARGET).collisionPos != cell) {
                    continue;
                }
                result.add(cell);
            }
        }
        return result;
    }
}
