package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.sprites.LandPiranhaSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PiranhaSprite;
import com.watabou.utils.Random;

public class LandPiranha extends Mob{
    {
        spriteClass = LandPiranhaSprite.class;

        baseSpeed = 2f;

        EXP = 0;

        loot = MysteryMeat.class;
        lootChance = 1f;


        state = SLEEPING;

    }
    public LandPiranha() {
        super();

        HP = HT = 10 + Dungeon.scalingDepth() * 5;
        defenseSkill = 10 + Dungeon.scalingDepth() * 2;
    }
    @Override
    public float speed() {
        float speed=super.speed();
        if ((Dungeon.level == null || Dungeon.level.feeling != Level.Feeling.GREAT_LAKE)
                && (hero == null || hero.pointsNegative(Talent.LAND_SWIMMING) < 2)) {
            speed*=0.5f;
        }
        return speed;
    }

    @Override
    protected boolean act() {
        if ((!Dungeon.level.water[pos] || flying) && hero.pointsNegative(Talent.LAND_SWIMMING)==0 && Dungeon.level.feeling != com.shatteredpixel.shatteredpixeldungeon.levels.Level.Feeling.GREAT_LAKE){
            dieOnLand();
            return true;
        } else {
            return super.act();
        }
    }
    @Override
    public int damageRoll() {
        return Random.NormalIntRange( Dungeon.scalingDepth(), 4 + Dungeon.scalingDepth() * 2 );
    }

    @Override
    public int attackSkill( Char target ) {
        return 20 + Dungeon.scalingDepth() * 2;
    }

    @Override
    public int drRoll() {
        return super.drRoll() + Random.NormalIntRange(0, Dungeon.scalingDepth());
    }
    @Override
    public void die( Object cause ) {
        super.die( cause );

        Statistics.piranhasKilled++;
        Badges.validatePiranhasKilled();
    }

    @Override
    public void damage(int dmg, Object src, DamageTag... damageTags) {
        if(hero.hasTalent(Talent.FISHING_TIME)){
            dmg*=1.3;
        }
        super.damage(dmg, src, damageTags);
    }
    public void dieOnLand(){
        die( null );
    }
}
