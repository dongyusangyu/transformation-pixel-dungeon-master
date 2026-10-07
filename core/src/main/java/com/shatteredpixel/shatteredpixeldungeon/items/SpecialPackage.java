package com.shatteredpixel.shatteredpixeldungeon.items;

import static com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth.genHighValueConsumable;
import static com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth.genLowValueConsumable;
import static com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth.genMidValueConsumable;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.journal.SpecialPackageStats;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class SpecialPackage extends Item {
    {
        image = ItemSpriteSheet.SPECIAL_PACKAGE;
        //image = ItemSpriteSheet.GOLD;

        stackable = true;
        unique = true;

        defaultAction = AC_USE;

        bones = false;
    }
    private static final String AC_USE = "USE";
    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    @Override
    public ArrayList<String> actions(Hero hero ) {
        ArrayList<String> actions = super.actions( hero );
        actions.add( AC_USE );
        return actions;
    }

    @Override
    public void execute( Hero hero, String action ) {

        super.execute( hero, action );

        if (action.equals(AC_USE)) {

            /*
            switch (Random.Int(4)){
                case 0 : default:
                    item=new BrokenSeal();
                    break;
                case 1:
                    item=new MagesStaff(new WandOfMagicMissile());
                    break;
                case 2:
                    item=new CloakOfShadows();
                    break;
                case 3:
                    item=new SpiritBow();
                    break;
            }

             */
            GameScene.show(new WndOptions(new ItemSprite(this),
                    Messages.get(this, "prompt"),
                    Messages.get(this, "pack"),
                    Messages.get(new BrokenSeal(), "name"),
                    Messages.get(new MagesStaff(new WandOfMagicMissile()), "name"),
                    Messages.get(new CloakOfShadows(), "name"),
                    Messages.get(new SpiritBow(), "name"),
                    Messages.get(SpecialPackage.class, "martial_mastery"),
                    Messages.get(new HolyTome(), "name")){

                @Override
                protected void onSelect(int index) {
                    SpecialPackageChoice choice = SpecialPackageChoice.fromOptionIndex(index);
                    if (choice == SpecialPackageChoice.NONE) return;

                    boolean firstChoiceThisRun = Statistics.recordSpecialPackageChoice(choice.code());
                    if (firstChoiceThisRun && canRecordChoiceStats(hero)) {
                        Journal.specialPackageStats().recordChoice(choice.code());
                    }

                    Item item=null;
                    if (index == 0){
                        item=new BrokenSeal();
                    } else if(index == 1){
                        item=new MagesStaff(new WandOfMagicMissile());
                    }else if(index == 2){
                        item=new CloakOfShadows();
                    }else if(index == 3){
                        item=new SpiritBow();
                    }else if(index == 4){
                        hero.grantMartialMastery();
                        curUser = hero;
                        curItem.detach(curUser.belongings.backpack);
                        Catalog.countUse(curItem.getClass());
                    }else if(index == 5){
                        item=new HolyTome();
                    }
                    if(item!=null){
						if (item instanceof Artifact && !Generator.claimArtifact(((Artifact) item).getClass())) {
							item = new Gold(100);
						}
                        item.identify();
                        Dungeon.level.drop(item,hero.pos).sprite.drop(hero.pos);
                        curUser = hero;
                        curItem.detach(curUser.belongings.backpack);
                        Catalog.countUse(curItem.getClass());
                    }


                    updateQuickslot();
                }


                @Override
                public void onBackPressed() {
                    //do nothing
                }
            });

        }
    }

    public String catalogDesc() {
        SpecialPackageStats stats = Journal.specialPackageStats();
        if (stats.totalChoices() == 0) {
            return Messages.get(this, "catalog_stats_none");
        }

        StringBuilder desc = new StringBuilder(Messages.get(this, "catalog_stats_title"));
        int[] counts = stats.choiceCounts();
        appendChoiceCount(desc, Messages.get(BrokenSeal.class, "name"), SpecialPackageChoice.BROKEN_SEAL, counts);
        appendChoiceCount(desc, Messages.get(MagesStaff.class, "name"), SpecialPackageChoice.MAGES_STAFF, counts);
        appendChoiceCount(desc, Messages.get(CloakOfShadows.class, "name"), SpecialPackageChoice.CLOAK_OF_SHADOWS, counts);
        appendChoiceCount(desc, Messages.get(SpiritBow.class, "name"), SpecialPackageChoice.SPIRIT_BOW, counts);
        appendChoiceCount(desc, Messages.get(this, "martial_mastery"), SpecialPackageChoice.MARTIAL_MASTERY, counts);
        appendChoiceCount(desc, Messages.get(HolyTome.class, "name"), SpecialPackageChoice.HOLY_TOME, counts);
        desc.append("\n").append(Messages.get(this, "catalog_choice_total", stats.totalChoices()));
        return desc.toString();
    }

    private static void appendChoiceCount(StringBuilder desc, String label, SpecialPackageChoice choice,
                                          int[] counts) {
        desc.append("\n").append(Messages.get(SpecialPackage.class, "catalog_choice_count",
                label, counts[choice.code() - 1]));
    }

    private static boolean canRecordChoiceStats(Hero hero) {
        return hero != null && hero.heroClass == HeroClass.FREEMAN
                && !Dungeon.isChallenged(Challenges.TEST_MODE)
                && (Dungeon.customSeedText == null || Dungeon.customSeedText.isEmpty())
                && (SPDSettings.customSeed() == null || SPDSettings.customSeed().isEmpty());
    }
}
