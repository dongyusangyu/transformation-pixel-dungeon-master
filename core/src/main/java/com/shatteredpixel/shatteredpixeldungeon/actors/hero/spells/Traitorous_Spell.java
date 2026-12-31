package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;

public class Traitorous_Spell extends TargetedClericSpell {
	@Override protected boolean isAttackSpell() { return true; }
    public static final Traitorous_Spell INSTANCE = new Traitorous_Spell();
    @Override
    public int icon() {
        return HeroIcon.TRAITOROUS_SPELL;
    }
    @Override
    public boolean canCast(Hero hero) {
        return super.canCast(hero) && hero.hasTalent(Talent.TRAITOROUS_SPELL);
    }
    @Override
    public float chargeUse(Hero hero) {
        return 3-hero.pointsInTalent(Talent.TRAITOROUS_SPELL);
    }

    @Override
    protected void onTargetSelected(HolyTome tome, Hero hero, Integer target) {
        if (target == null) {
            return;
        }
        Level floor = Dungeon.level;
        // Quick spells bypass Item.execute; a random wand effect still needs the caster.
        tome.setCurrent(hero);
        hero.busy();
        hero.sprite.operate(target, hero.sprite::finishOperateAnimation);
        Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);

        // The wand is only the curse source. The spell owns the cost and the turn.
        Ballistica bolt = new Ballistica(hero.pos, target, Ballistica.MAGIC_BOLT);
        CursedWand.cursedZap(new WandOfBlastWave(), hero, bolt, () -> {
            if (hero != Dungeon.hero || floor != Dungeon.level) return;
            hero.spend(1f);
            onSpellCast(tome, hero);
            hero.next();
        });
    }

}
