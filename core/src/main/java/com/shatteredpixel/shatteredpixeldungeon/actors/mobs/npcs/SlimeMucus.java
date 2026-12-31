package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.WaterSolidification;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SlimeMucusSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SlimeMucus extends NPC{
    {

        HP = HT = 10;
        spriteClass = SlimeMucusSprite.class;

        alignment = Alignment.ALLY;

        properties.add(Property.IMMOVABLE);

        viewDistance = 2;
        immunities.add( Sleep.class );
        immunities.add( Terror.class );
        immunities.add( Dread.class );
        immunities.add( Vertigo.class );
        immunities.add( AllyBuff.class );
    }
    public static void split(Hero owner) {
        int cost = Math.max(1, owner.HP / (owner.pointsInTalent(Talent.WATER_REVIVAL) == 3 ? 20 : 10));
        if (owner.HP <= cost) return;

        Level level = Dungeon.level;
        ArrayList<Integer> cells = new ArrayList<>();
        PathFinder.buildDistanceMap(owner.pos, BArray.not(level.solid, null), 4);
        for (int i = 0; i < level.length(); i++) {
            if (i != owner.pos && PathFinder.distance[i] != Integer.MAX_VALUE && level.passable[i]
                    && !level.pit[i] && level.map[i] != Terrain.EMPTY_SP
                    && level.traps.get(i) == null && Actor.findChar(i) == null) {
                cells.add(i);
            }
        }
        if (cells.isEmpty()) return;

        Buff.affect(owner, Talent.SlimeMucusCooldown.class, 30f);
        owner.HP -= cost;
        if (owner.sprite != null) {
            owner.sprite.showStatusWithIcon(CharSprite.NEGATIVE, Integer.toString(cost), FloatingText.PHYS_DMG_NO_BLOCK);
        }
        WaterSolidification.sync(owner, true);
        int points = owner.pointsInTalent(Talent.WATER_SPLASH);
        boolean extra = cells.size() > 1 && points > 0
                && (points == 3 || Random.Int(100) < (points == 1 ? 33 : 67));
        SlimeMucus first = spawn(cells);
        if (extra) spawn(cells);
        first.splash(owner);
    }

    private static SlimeMucus spawn(ArrayList<Integer> cells) {
        SlimeMucus slime = new SlimeMucus();
        slime.pos = cells.remove(Random.Int(cells.size()));
        GameScene.add(slime, 1f);
        Dungeon.level.occupyCell(slime);
        return slime;
    }

    private void splash(Hero owner) {
        int points = owner.pointsInTalent(Talent.WATER_SPLASH);
        if (points == 0) return;
        int damage = HT * (points + 1) / 2;
        for (int offset : PathFinder.NEIGHBOURS8) {
            Char victim = Actor.findChar(owner.pos + offset);
            if (Actor.isHostile(owner, victim) && victim.isAlive()) {
                victim.damage(damage, this, DamageTag.PHYSICAL, DamageTag.NO_ARMOR);
            }
        }
    }

    @Override
    public int drRoll() {
        int dr = super.drRoll();
        if (hero != null){
            return dr + hero.drRoll()/2;
        } else {
            return dr;
        }
    }
    @Override
    protected boolean act() {
        damage(1,this);
        return !isAlive() || super.act();
    }

    @Override
    public int defenseSkill(Char enemy) {
        return 0;
    }

    @Override
    protected boolean canAttack( Char enemy ) {
        return false;
    }
    /*
    @Override
    public CharSprite sprite() {
        SlimeMucusSprite sprite = (SlimeMucusSprite) super.sprite();
        sprite.linkVisuals(this);
        return sprite;
    }
    @Override
    public void updateSpriteState() {
        super.updateSpriteState();
        sprite.place(pos);
    }

     */

    @Override
    public boolean canInteract(Char ch) {
        return true;
    }

    @Override
    public boolean interact( Char ch ) {
        if (ch != hero){
            return super.interact(ch);
        }
        Hero visitor = hero;
        Level level = Dungeon.level;
        if (!canAbsorb(visitor, level)) return false;
        GameScene.showOnRenderThread(() -> {
            if (!canAbsorb(visitor, level)) return null;
            return new WndOptions(sprite(),
                    Messages.get(SlimeMucus.class, "absorb_title"),
                    Messages.get(SlimeMucus.class, "absorb_body"),
                    Messages.get(SlimeMucus.class, "absorb_confirm"),
                    Messages.get(SlimeMucus.class, "absorb_cancel")) {
                {
                    optionControlId(0, "quest.slime-mucus.absorb");
                    optionControlId(1, "quest.slime-mucus.decline");
                }

                @Override protected boolean optionCurrent(int index) {
                    return index != 0 || canAbsorb(visitor, level);
                }

                @Override protected void onSelect(int index) {
                    if (index == 0) absorb(visitor, level);
                }
            };
        });
        return true;
    }
    private void absorb(Hero visitor, Level level) {
        if (!canAbsorb(visitor, level)) return;
        die(null);
        visitor.heal((int)(visitor.HT * Math.min(0.1 + 0.025 * visitor.pointsInTalent(Talent.WATER_REVIVAL), 0.15)));
        splash(visitor);
    }

    private boolean canAbsorb(Hero visitor, Level level) {
        return Dungeon.level == level && hero == visitor && visitor.isAlive()
                && isAlive() && level.mobs.contains(this) && level.distance(pos, visitor.pos) <= 1;
    }

}
