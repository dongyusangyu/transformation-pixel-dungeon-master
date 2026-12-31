package com.shatteredpixel.shatteredpixeldungeon.items.rings;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EnhancedRings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.GreatImp;
import com.shatteredpixel.shatteredpixeldungeon.effects.Enchanting;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RoyalJewelry;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.CrystalState;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Crystal;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.RuneString;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndEnchantmentChoice;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.concurrent.Callable;
import java.util.function.BooleanSupplier;

public class RingOfKing extends Ring{
    {
        image = ItemSpriteSheet.RING_KING;
        buffClass = RingOfKing.King.class;
        icon = ItemSpriteSheet.Icons.RING_KING;
        bones = false;
        unique = true;
    }
    @Override
    public int value() {
        return 0;
    }

    public boolean curseInfusionBonus = false;
    public Weapon.Enchantment enchantment;
    public Armor.Glyph glyph;
    public Weapon weapon=new Sword();
    public Armor armor=new ClothArmor();
    private static final String CRYSTAL_STATE = "crystal_state";
    private CrystalState crystalState;

    /** Task initialization must not register enchantments as main-game discoveries. */
    public void initializeVaultMirror(Weapon.Enchantment enchantment, Armor.Glyph glyph) {
        this.enchantment = enchantment;
        this.glyph = glyph;
        crystalState = enchantment instanceof Crystal ? new CrystalState() : null;
    }

    public void applyEnchantment(Weapon.Enchantment enchantment) {
        boolean hadCrystal = hasCrystalEnchantment();
        boolean gainsCrystal = enchantment instanceof Crystal;
        if (gainsCrystal && !hadCrystal) crystalState = new CrystalState();
        else if (!gainsCrystal) crystalState = null;
        this.enchantment = enchantment;
        if (enchantment != null) {
            Catalog.setSeen(enchantment.getClass());
            Statistics.discoverItemType(enchantment.getClass());
        }
    }

    public void applyGlyph(Armor.Glyph glyph) {
        this.glyph = glyph;
        if (glyph != null) {
            Catalog.setSeen(glyph.getClass());
            Statistics.discoverItemType(glyph.getClass());
        }
    }

    Weapon.Enchantment randomEnchantment() {
        Class<? extends Weapon.Enchantment> existing = enchantment != null ? enchantment.getClass() : null;
        return Weapon.Enchantment.random(existing);
    }

    Weapon.Enchantment[] randomEnchantmentChoices() {
        Class<? extends Weapon.Enchantment> existing = enchantment != null ? enchantment.getClass() : null;
        Weapon.Enchantment[] choices = new Weapon.Enchantment[3];
        choices[0] = Weapon.Enchantment.randomCommon(existing);
        choices[1] = Weapon.Enchantment.randomUncommon(existing);
        choices[2] = Weapon.Enchantment.random(existing, choices[0].getClass(), choices[1].getClass());
        return choices;
    }

    @Override
    protected int levelWithBonuses(int persistentLevel) {
        if (isCrystalExhausted()) return 0;
        int lvl = super.levelWithBonuses(persistentLevel);
        if(hero!=null && hero.buff(Talent.RoyalMeal.class) != null){
            lvl+=hero.pointsInTalent(Talent.ROYAL_MEAL);
        }
        return lvl;
    }

    public Weapon getWeapon() {
        if(weapon==null){
            weapon=new Sword();
        }
        weapon.level(truelevel());
        weapon.setCrystalRingOwner(this);
        return weapon;
    }

    public int procEnchantment(Weapon attackingWeapon, Char attacker, Char defender, int damage) {
        if (enchantment == null) return damage;
        Weapon projection = getWeapon();
        projection.setCrystalRingAttackWeapon(attackingWeapon);
        try {
            return enchantment.proc(projection, attacker, defender, damage);
        } finally {
            projection.setCrystalRingAttackWeapon(null);
        }
    }

    public boolean hasCrystalEnchantment() {
        return enchantment instanceof Crystal;
    }

    public float crystalDurability() {
        if (!hasCrystalEnchantment()) return CrystalState.MAX_DURABILITY;
        if (crystalState == null) crystalState = new CrystalState();
        return crystalState.durability();
    }

    public boolean isCrystalExhausted() {
        return hasCrystalEnchantment() && crystalState != null && crystalState.exhausted();
    }

    public CrystalState.Change applyCrystalWear(float amount) {
        if (!hasCrystalEnchantment()) return CrystalState.Change.NONE;
        if (crystalState == null) crystalState = new CrystalState();
        CrystalState.Change change = crystalState.wear(amount);
        if (change != CrystalState.Change.NONE) Item.updateQuickslot();
        if (change == CrystalState.Change.FLAWED) {
            GLog.w(Messages.get(this, "alert_flawed"));
        } else if (change == CrystalState.Change.CRACKED) {
            GLog.n(Messages.get(this, "alert_cracked"));
        } else if (change == CrystalState.Change.EXHAUSTED) {
            GLog.n(Messages.get(this, "alert_exhausted"));
        }
        return change;
    }

    public CrystalState.Change repairCrystal(float amount) {
        if (!hasCrystalEnchantment()) return CrystalState.Change.NONE;
        if (crystalState == null) crystalState = new CrystalState();
        CrystalState.Change change = crystalState.repair(amount);
        if (change != CrystalState.Change.NONE) Item.updateQuickslot();
        if (change == CrystalState.Change.RECOVERED) {
            GLog.p(Messages.get(this, "alert_recovered"));
        } else if (change == CrystalState.Change.CRACK_REPAIRED) {
            GLog.p(Messages.get(this, "alert_nocrack"));
        } else if (change == CrystalState.Change.FLAW_REPAIRED) {
            GLog.p(Messages.get(this, "alert_noflaw"));
        } else if (change == CrystalState.Change.FULL_REPAIR) {
            GLog.p(Messages.get(this, "alert_fixed"));
        }
        return change;
    }

    public void setCrystalDurability(float amount) {
        if (!hasCrystalEnchantment()) return;
        if (crystalState == null) crystalState = new CrystalState();
        crystalState.resetTo(amount);
        Item.updateQuickslot();
    }

    public void consumeCrystalProcWear(Weapon attackingWeapon, Char attacker) {
        if (!hasCrystalEnchantment() || isCrystalExhausted()) return;
        Weapon source = attackingWeapon != null ? attackingWeapon : getWeapon();
        applyCrystalWear(Crystal.wearAmount(
                truelevel(), source.delayFactor(attacker), Random.Float(0.5f, 1.5f)));
    }
    public Armor getArmor() {
        if(armor==null){
            armor=new ClothArmor();
        }
        armor.level(truelevel());
        return armor;
    }
    @Override
    public boolean doEquip(Hero hero) {
        if (super.doEquip(hero)){
            hero.updateHT( false );
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean doUnequip(Hero hero, boolean collect, boolean single) {
        if (super.doUnequip(hero, collect, single)){
            hero.updateHT( false );
            return true;
        } else {
            return false;
        }
    }
    @Override
    public boolean isKnown(){
        return true;
    }
    @Override
    public boolean isUpgradable(){
        return false;
    }
    public void enchant(Item source) {
        enchant(curUser, source);
    }

    public void enchant(Hero user, Item source) {
        GameScene.show(new WndEnchantmentType(this, user, Dungeon.level, source));
    }

    public WndEnchantmentType randomRuneWindow(Hero user, String title, BooleanSupplier canApply, Runnable onApplied) {
        return new WndEnchantmentType(this, user, Dungeon.level, null, title, canApply, onApplied);
    }

    private void applyRandomRune(int index) {
        if (index == 0) {
            applyEnchantment(randomEnchantment());
        } else {
            Class<? extends Armor.Glyph> existing = glyph != null ? glyph.getClass() : null;
            applyGlyph(Armor.Glyph.random(existing));
        }
    }

    public static final class WndEnchantmentType extends WndOptions {
        private final RingOfKing ring;
        private final Hero user;
        private final Level level;
        private final Item source;
        private final String title;
        private final BooleanSupplier canApply;
        private final Runnable onApplied;

        private WndEnchantmentType(RingOfKing ring, Hero user, Level level, Item source) {
            this(ring, user, level, source,
                    Messages.titleCase((source instanceof ScrollOfEnchantment ? ring : source).name()), null, null);
        }

        private WndEnchantmentType(RingOfKing ring, Hero user, Level level, Item source,
                                   String title, BooleanSupplier canApply, Runnable onApplied) {
            super(new ItemSprite(ItemSpriteSheet.RING_KING), title,
                    Messages.get(ring, "desc7"), Messages.get(ring, "desc8"), Messages.get(ring, "desc9"));
            this.ring = ring;
            this.user = user;
            this.level = level;
            this.source = source;
            this.title = title;
            this.canApply = canApply;
            this.onApplied = onApplied;
        }

        private boolean current() {
            return Dungeon.hero == user && Dungeon.level == level && user.isAlive();
        }

        @Override
        protected boolean optionCurrent(int index) {
            return current() && user.belongings.contains(ring)
                    && (canApply == null || canApply.getAsBoolean());
        }

        @Override
        protected void onSelect(int index) {
            if (onApplied != null) {
                ring.applyRandomRune(index);
                onApplied.run();
                return;
            }
            ScrollOfEnchantment scroll = source instanceof ScrollOfEnchantment ? (ScrollOfEnchantment) source : null;
            boolean strongRune = (source instanceof StoneOfEnchantment || source instanceof RuneString)
                    && user.hasTalent(Talent.STR_RUNE);
            if (index == 0) {
                if (scroll != null || strongRune) {
                    GameScene.show(WndEnchantmentChoice.weapon(user, ring, scroll,
                            ring.randomEnchantmentChoices(), ring::applyEnchantment));
                    return;
                }
            } else {
                Class<? extends Armor.Glyph> existing = ring.glyph != null ? ring.glyph.getClass() : null;
                if (scroll != null || strongRune) {
                    Armor.Glyph common = Armor.Glyph.randomCommon(existing);
                    Armor.Glyph uncommon = Armor.Glyph.randomUncommon(existing);
                    Armor.Glyph random = Armor.Glyph.random(existing, common.getClass(), uncommon.getClass());
                    Armor.Glyph[] choices = scroll != null ? new Armor.Glyph[]{common, uncommon, random}
                            : new Armor.Glyph[]{random, common, uncommon};
                    GameScene.show(WndEnchantmentChoice.glyph(user, ring, scroll, choices, ring::applyGlyph));
                    return;
                }
            }
            ring.applyRandomRune(index);
            GLog.p(Messages.get(StoneOfEnchantment.class, "ring"));
            user.sprite.emitter().start(Speck.factory(Speck.LIGHT), 0.1f, 5);
            Enchanting.show(user, ring);
        }

        @Override
        public boolean agentMinCliCanCancel() {
            return onApplied != null || !optionCurrent(0);
        }

        @Override
        public void onBackPressed() {
            if (agentMinCliCanCancel()) hide();
        }

        @Override
        public Callable<? extends Window> sceneRestoreFactory() {
            return () -> current()
                    ? new WndEnchantmentType(ring, user, level, source, title, canApply, onApplied) : null;
        }
    }
    public String statsInfo() {
        String crystalCondition = hasCrystalEnchantment()
                ? "\n\n" + Messages.get(this, Crystal.conditionKey(
                crystalDurability(), isCrystalExhausted()).replace("desc_", "crystal_")) : "";
        if (isIdentified()){
            String info = Messages.get(this, "desc1", truelevel()) + crystalCondition;
            if (isEquipped(Dungeon.hero) && !cursed){
                if(enchantment != null){
                    info += "\n\n" + Messages.get(this, "desc2", enchantment.name());
                    if(Text.shouldShowRunemarkText(hero.subClass, enchantment)){
                        info += "\n\n" + Messages.get(enchantment, "runemark");
                    }
                }
                if(glyph != null){
                    info += "\n\n" + Messages.get(this, "desc3", glyph.name());
                    if(Text.shouldShowCombatMasterText(hero.subClass, glyph)){
                        info += "\n\n" + Messages.get(glyph, "combat");
                    }
                }
            }else if(isEquipped(Dungeon.hero) && cursed){
                info += "\n\n" + Messages.get(this, "desc4");
            }
            return info;
        } else {
            return Messages.get(this, "stats") + crystalCondition;
        }
    }

    static class Text {

        static boolean shouldShowRunemarkText(HeroSubClass subClass, Weapon.Enchantment enchantment) {
            return subClass != null && subClass.is(HeroSubClass.RUNEMAGE) && enchantment != null && !enchantment.curse();
        }

        static boolean shouldShowCombatMasterText(HeroSubClass subClass, Armor.Glyph glyph) {
            return subClass != null && subClass.is(HeroSubClass.COMBATMASTER) && glyph != null && !glyph.curse();
        }
    }

    private static final String GLYPH			= "glyph";
    private static final String CURSE_INFUSION_BONUS = "curse_infusion_bonus";
    private static final String ENCHANT			= "enchant";
    @Override
    public int level() {
        int level = Dungeon.hero == null ? 0 : Dungeon.hero.lvl/5;
        if (curseInfusionBonus) level += 1 + level/6;
        return level;
    }
    @Override
    public void resetUpgradeStateForNewCycle() {
        curseInfusionBonus = false;
        super.resetUpgradeStateForNewCycle();
    }
    public int truelevel() {
        if (isCrystalExhausted()) return 0;
		return normalCrystalLevel();
    }

	public int normalCrystalLevel() {
		int buffedLevel = super.levelWithBonuses(level());
		if (hero != null && hero.buff(Talent.RoyalMeal.class) != null) {
			buffedLevel += hero.pointsInTalent(Talent.ROYAL_MEAL);
		}
        int level = Dungeon.hero == null ? 0 : Dungeon.hero.lvl*2/5+(buffedLevel-level())*2;
        if (curseInfusionBonus) level += 1 + level/6;
        return level;
    }
    @Override
    public void storeInBundle( Bundle bundle ) {
        super.storeInBundle( bundle );
        bundle.put( ENCHANT, enchantment );
        bundle.put( GLYPH, glyph );
        bundle.put( CURSE_INFUSION_BONUS, curseInfusionBonus );
        if (crystalState != null) bundle.put(CRYSTAL_STATE, crystalState);

    }

    @Override
    public void restoreFromBundle( Bundle bundle ) {
        super.restoreFromBundle(bundle);
        enchantment = (Weapon.Enchantment) bundle.get(ENCHANT);
        glyph=(Armor.Glyph) bundle.get(GLYPH);
        curseInfusionBonus = bundle.getBoolean( CURSE_INFUSION_BONUS );
        crystalState = hasCrystalEnchantment() && bundle.contains(CRYSTAL_STATE)
                ? (CrystalState) bundle.get(CRYSTAL_STATE)
                : hasCrystalEnchantment() ? new CrystalState() : null;
        if (crystalState != null) crystalState.normalizeAfterLoad();
    }
    @Override
    protected RingBuff buff( ) {
        return new King();
    }
    public class King extends RingBuff {

    }


}
