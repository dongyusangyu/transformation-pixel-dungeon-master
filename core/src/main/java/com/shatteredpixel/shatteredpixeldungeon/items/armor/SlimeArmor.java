package com.shatteredpixel.shatteredpixeldungeon.items.armor;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PlantPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public class SlimeArmor extends Armor {

    {
        image = ItemSpriteSheet.ARMOR_SLIME;
        //image = ItemSpriteSheet.ARMOR_CLOTH;

        bones = false; //Finding them in bones would be semi-frequent and disappointing.
        unique = true;
    }

    static final String AC_SPROUT = "PLANT_IN_BODY";
    static final String AC_POWER = "PLANT_POWER";

    public SlimeArmor() {
        super(1);
    }

    @Override
    public String defaultAction() {
        if (!canUse(hero, this)) return super.defaultAction();
        return PlantPower.current(hero) == null ? AC_SPROUT : AC_POWER;
    }

    static boolean canUse(Hero wearer, Armor armor) {
        return (armor instanceof SlimeArmor || armor instanceof SlimeGirlArmor)
                && wearer != null && wearer.heroClass == HeroClass.SLIMEGIRL
                && wearer.belongings != null && wearer.belongings.armor() == armor;
    }

    static void selectSeed(Hero wearer, Armor armor) {
        if (PlantPower.waiting(wearer)) {
            GLog.w(Messages.get(SlimeArmor.class, "waiting"));
            return;
        }
        GameScene.selectItem(new WndBag.ItemSelector() {
            @Override
            public String textPrompt() {
                return Messages.get(SlimeArmor.class, "prompt");
            }

            @Override
            public Class<? extends Bag> preferredBag() {
                return VelvetPouch.class;
            }

            @Override
            public boolean itemSelectable(Item item) {
                return item instanceof Plant.Seed && PlantPower.Kind.of((Plant.Seed) item) != null;
            }

            @Override
            public void onSelect(Item item) {
                if (!itemSelectable(item) || wearer != hero || !canUse(wearer, armor)) return;
                Plant.Seed seed = (Plant.Seed) item;
                PlantPower.Kind old = PlantPower.current(wearer);
                PlantPower.Kind next = PlantPower.Kind.of(seed);
                if (old == next) {
                    GLog.w(Messages.get(SlimeArmor.class, "same"));
                } else if (old == null) {
                    sprout(wearer, armor, seed, null);
                } else {
                    GameScene.show(new WndOptions(new ItemSprite(seed), seed.name(),
                            Messages.get(SlimeArmor.class, "replace", old.nameText(), next.nameText()),
                            Messages.get(SlimeArmor.class, "yes"), Messages.get(SlimeArmor.class, "no")) {
                        @Override
                        protected void onSelect(int index) {
                            if (index == 0) sprout(wearer, armor, seed, old);
                        }
                    });
                }
            }
        });
    }

    // The selection and the confirmation can be separated by another window or a scene change.
    static void sprout(Hero wearer, Armor armor, Plant.Seed seed, PlantPower.Kind expected) {
        if (wearer != hero || !canUse(wearer, armor) || !wearer.isAlive() || WarCommander.protects(wearer)
                || PlantPower.waiting(wearer) || PlantPower.current(wearer) != expected
                || !wearer.belongings.backpack.contains(seed) || seed.quantity() <= 0) return;
        PlantPower.Kind next = PlantPower.Kind.of(seed);
        if (next == null || next == expected) return;

        boolean greenhouse = wearer.hasTalent(Talent.SLIME_GREENHOUSE);
        int delay = Dungeon.isChallenged(Challenges.NO_HERBALISM) ? (greenhouse ? 15 : 20) : 0;
        if (!PlantPower.grow(wearer, seed, next, delay)) return;
        if (expected == PlantPower.Kind.ROTBERRY) {
            wearer.STR++;
            if (wearer.sprite != null) wearer.sprite.showStatusWithIcon(CharSprite.POSITIVE, "1", FloatingText.STRENGTH);
            Badges.validateStrengthAttained();
            Badges.validateDuelistUnlock();
            GLog.p(Messages.get(SlimeArmor.class, "strength"));
        }
        if (delay > 0) GLog.i(Messages.get(SlimeArmor.class, "growing"));
        else GLog.p(Messages.get(SlimeArmor.class, "grown", next.nameText()));
        if (greenhouse) PlantPower.nourish(wearer);
        else wearer.spend(1f);
        updateQuickslot();
        if (wearer.sprite != null) {
            wearer.busy();
            Sample.INSTANCE.play(Assets.Sounds.PLANT);
            wearer.sprite.operate(wearer.pos);
        }
    }


    @Override
    public int level() {
        if(hero != null){
            return super.level() + Math.min((hero.lvl+3)/6,5);
        }else{
            return super.level();
        }

    }
    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public int STRReq(int lvl){
        /*
        int req = STRReq(tier, lvl);
        if (masteryPotionBonus){
            req -= 2;
        }
        return req -1;

         */
        if(hero !=null && hero.heroClass== HeroClass.SLIMEGIRL){
            return hero.STR;
        }else{
            int req = STRReq(tier, lvl);
            if (masteryPotionBonus){
                req -= 2;
            }
            return req;
        }
    }

    @Override
    public boolean doUnequip(Hero hero, boolean collect, boolean single) {
        return false;
    }

    private static final String TIER = "tier";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(TIER, tier);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        tier = bundle.getInt(TIER);
    }
    @Override
    public int value() {
        return 0;
    }
}
