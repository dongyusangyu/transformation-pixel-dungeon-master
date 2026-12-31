package com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Transmuting;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MailArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScaleArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.SlimeArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Brew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.Elixir;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.InventoryScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MagicDice;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RitualDagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.TippedDart;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Reflection;

public class ScrollOfUpTier extends ExoticScroll {
    {
        icon = ItemSpriteSheet.Icons.SCROLL_METAMORPH;
        talentFactor = 2f;
        bones = true;
    }
    private static ReadSession activeRead;
    protected boolean identifiedByUse = false;
    protected WndBag.ItemSelector itemSelector;

    @Override
    public void doRead() {
        if (curUser == null || curUser != Dungeon.hero || !curUser.isAlive()
                || (!anonymous && !curUser.belongings.contains(this))) return;

        identifiedByUse = !isKnown();
        if (identifiedByUse) {
            identify();
            curItem = detach( curUser.belongings.backpack );
            if (curItem == null) return;
        }

        activeRead = new ReadSession(curUser, curItem, identifiedByUse);
        itemSelector = activeRead;
        GameScene.selectItem( itemSelector );
    }
    private String inventoryTitle(){
        return Messages.get(this, "inv_title");
    }

    protected Class<?extends Bag> preferredBag = null;


    private final class ReadSession extends WndBag.ItemSelector {
        private final Hero user;
        private final Level level = Dungeon.level;
        private final Item reading;
        private final boolean prepaid;
        private boolean resolved;
        private boolean showingWarning;

        private ReadSession(Hero user, Item reading, boolean prepaid) {
            this.user = user;
            this.reading = reading;
            this.prepaid = prepaid;
        }

        private boolean current() {
            return !resolved && activeRead == this && Dungeon.hero == user && Dungeon.level == level
                    && user.isAlive() && curUser == user && curItem == reading
                    && (prepaid || anonymous || user.belongings.contains(ScrollOfUpTier.this));
        }

        private void finish() {
            resolved = true;
            if (activeRead == this) activeRead = null;
            identifiedByUse = false;
        }

        @Override
        public String textPrompt() {
            return inventoryTitle();
        }

        @Override
        public Class<? extends Bag> preferredBag() {
            return preferredBag;
        }

        @Override
        public boolean itemSelectable(Item item) {
            return !showingWarning && current() && item != null && user.belongings.contains(item)
                    && usableOnItem(item);
        }

        @Override
        public void onSelect( Item item ) {
            if (resolved || showingWarning || activeRead != this) return;
            if (item != null) {
                if (!itemSelectable(item)) return;
                if (!prepaid) {
                    curItem = detach(user.belongings.backpack);
                    if (curItem == null) return;
                }
                // Claim this read before replacement/equipment callbacks can run.
                finish();
                onItemSelected( item );
                readAnimation(user);
                Sample.INSTANCE.play(Assets.Sounds.READ);
            } else if (!current()) {
                finish();
            } else if (prepaid && !anonymous) {
                confirmCancelation();
            } else {
                finish();
                if (anonymous) user.spendAndNext(TIME_TO_READ);
            }
        }

        private void confirmCancelation() {
            showingWarning = true;
            GameScene.show(new WndOptions(new ItemSprite(ScrollOfUpTier.this),
                    Messages.titleCase(name()),
                    Messages.get(InventoryScroll.class, "warning"),
                    Messages.get(InventoryScroll.class, "yes"),
                    Messages.get(InventoryScroll.class, "no")) {
                {
                    optionControlId(0, "selection.uptier.discard");
                    optionControlId(1, "selection.uptier.resume");
                }

                @Override
                protected boolean optionCurrent(int index) {
                    return showingWarning && current();
                }

                @Override
                protected void onSelect(int index) {
                    if (!optionCurrent(index)) return;
                    showingWarning = false;
                    if (index == 0) {
                        finish();
                        user.spendAndNext(TIME_TO_READ);
                    } else if (index == 1) {
                        GameScene.selectItem(ReadSession.this);
                    }
                }

                @Override
                public void onBackPressed() {}
            });
        }
    }

    protected boolean usableOnItem(Item item) {
        //all melee weapons, except pickaxe when in a mining level
        if (item instanceof MeleeWeapon){
            return !(item instanceof Pickaxe && Dungeon.level instanceof MiningLevel) && !(item instanceof RitualDagger);

            //all missile weapons except untipped darts
        } else if (item instanceof MissileWeapon){
            return item.getClass() != Dart.class;

            //all regular or exotic potions. No brews or elixirs
        }else if (item instanceof Armor){
            return !(item instanceof ClassArmor || item instanceof SlimeArmor || ((Armor) item).checkSeal()!=null || ((Armor) item).tier>4);
            //all regular or exotic potions. No brews or elixirs
        } else if (item instanceof Potion){
            return !(item instanceof Elixir || item instanceof Brew);

            //all regular or exotic scrolls, except itself (unless un-ided, in which case it was already consumed)
        } else if (item instanceof Scroll) {
            return item != this || item.quantity() > 1 || identifiedByUse;

            //all non-unique artifacts (no holy tome or cloak of shadows, basically)
        } else if (item instanceof Artifact) {
            return !item.unique;

            //all rings, wands, trinkets, seeds, and runestones
        } else {
            return (item instanceof Ring && !(item instanceof RingOfKing)) || item instanceof Wand || (item instanceof Trinket && !(item instanceof MagicDice))
                    || item instanceof Plant.Seed || item instanceof Runestone;
        }
    }


    protected void onItemSelected(Item item) {

        Item result = changeItem(item);
        if (result != null) {
            result.upgradeScrollUses = item.upgradeScrollUses;
        }

        if (result == null){
            //This shouldn't ever trigger
            GLog.n( Messages.get(this, "nothing") );
            curItem.collect( curUser.belongings.backpack );
        } else {
            if (result != item) {
                int slot = Dungeon.quickslot.getSlot(item);
                if (item.isEquipped(Dungeon.hero)) {
                    item.cursed = false; //to allow it to be unequipped
                    if (item instanceof Artifact && result instanceof Ring){
                        //if we turned an equipped artifact into a ring, ring goes into inventory
                        ((EquipableItem) item).doUnequip(Dungeon.hero, false);
                        if (!result.collect()){
                            Dungeon.level.drop(result, curUser.pos).sprite.drop();
                        }
                    } else if (item instanceof KindOfWeapon && Dungeon.hero.belongings.secondWep() == item){
                        ((EquipableItem) item).doUnequip(Dungeon.hero, false);
                        ((KindOfWeapon) result).equipSecondary(Dungeon.hero);
                    } else {
                        ((EquipableItem) item).doUnequip(Dungeon.hero, false);
                        ((EquipableItem) result).doEquip(Dungeon.hero);
                    }
                    Dungeon.hero.spend(-Dungeon.hero.cooldown()); //cancel equip/unequip time
                } else {
                    if (item instanceof MissileWeapon){
                        item.detachAll(Dungeon.hero.belongings.backpack);
                    } else {
                        item.detach(Dungeon.hero.belongings.backpack);
                    }
                    if (!result.collect()) {
                        Dungeon.level.drop(result, curUser.pos).sprite.drop();
                    } else if (result.stackable && Dungeon.hero.belongings.getSimilar(result) != null){
                        result = Dungeon.hero.belongings.getSimilar(result);
                    }
                }
                if (slot != -1
                        && result.defaultAction() != null
                        && !Dungeon.quickslot.isNonePlaceholder(slot)
                        && Dungeon.hero.belongings.contains(result)){
                    Dungeon.quickslot.setSlot(slot, result);
                }
            }
            if (result.isIdentified()){
                Catalog.setSeen(result.getClass());
                Statistics.itemTypesDiscovered.add(result.getClass());
            }
            Transmuting.show(curUser, item, result);
            curUser.sprite.emitter().start(Speck.factory(Speck.CHANGE), 0.2f, 10);
            GLog.p( Messages.get(this, "morph") );
        }

    }

    public static Item changeItem( Item item ){
        if (item instanceof MagicDice) return null;
        if (item instanceof MagesStaff) {
            return changeStaff((MagesStaff) item);
        }else if (item instanceof TippedDart){
            return changeTippedDart( (TippedDart)item );
        } else if (item instanceof MeleeWeapon || item instanceof MissileWeapon) {
            return changeWeapon( (Weapon)item );
        } else if (item instanceof Scroll) {
            return changeScroll( (Scroll)item );
        }else if (item instanceof Armor) {
            return changeArmor( (Armor)item );
        } else if (item instanceof Potion) {
            return changePotion( (Potion)item );
        } else if (item instanceof Ring) {
            return changeRing( (Ring)item );
        } else if (item instanceof Wand) {
            return changeWand( (Wand)item );
        } else if (item instanceof Plant.Seed) {
            return changeSeed((Plant.Seed) item);
        } else if (item instanceof Runestone) {
            return changeStone((Runestone) item);
        } else if (item instanceof Artifact) {
            Artifact a = changeArtifact( (Artifact)item );
            if (a == null){
                //if no artifacts are left, generate a random ring with shared ID/curse state
                //artifact and ring levels are not exactly equivalent, give the ring up to +2
                Item result = Generator.randomUsingDefaults(Generator.Category.RING);
                result.levelKnown = item.levelKnown;
                result.cursed = item.cursed;
                result.cursedKnown = item.cursedKnown;
                if (item.visiblyUpgraded() == 10){
                    result.level(2);
                } else if (item.visiblyUpgraded() >= 5){
                    result.level(1);
                } else {
                    result.level(0);
                }
                return result;
            } else {
                return a;
            }
        } else if (item instanceof Trinket) {
            return changeTrinket( (Trinket)item );
        } else {
            return null;
        }
    }

    private static MagesStaff changeStaff( MagesStaff staff ){
        Class<?extends Wand> wandClass = staff.wandClass();

        if (wandClass == null){
            return null;
        } else {
            Wand n;
            do {
                n = (Wand) Generator.randomUsingDefaults(Generator.Category.WAND);
            } while (Challenges.isItemBlocked(n) || n.getClass() == wandClass);
            n.cursed = false;
            n.level(0);
            n.identify();
            staff.imbueWand(n, null);
        }

        return staff;
    }

    private static TippedDart changeTippedDart( TippedDart dart ){
        TippedDart n;
        do {
            n = TippedDart.randomTipped(1);
        } while (n.getClass() == dart.getClass());

        return n;
    }

    private static Weapon changeWeapon( Weapon w ) {
        Weapon n;
        Generator.Category c;
        if (w instanceof MeleeWeapon) {
            c = Generator.wepTiers[Math.min(((MeleeWeapon)w).tier ,4)];
        } else {
            c = Generator.misTiers[Math.min(((MissileWeapon)w).tier ,4)];
        }

        do {
            n = (Weapon)Generator.randomUsingDefaults(c);
        } while (Challenges.isItemBlocked(n) || n.getClass() == w.getClass());

        n.level(0);
        n.quantity(w.quantity());
        if (w instanceof MissileWeapon && n instanceof MissileWeapon){
            ((MissileWeapon) n).setID = ((MissileWeapon) w).setID;
        }
        int level = w.trueLevel();
        if (level > 0) {
            n.upgrade( level );
        } else if (level < 0) {
            n.degrade( -level );
        }

        // Applying the old upgrade level may refill a thrown set. A transformation cannot add items.
        n.quantity(Math.min(n.quantity(), w.quantity()));
        n.enchantment = w.enchantment;
        n.curseInfusionBonus = w.curseInfusionBonus;
        n.masteryPotionBonus = w.masteryPotionBonus;
        n.levelKnown = w.levelKnown;
        n.cursedKnown = w.cursedKnown;
        n.cursed = w.cursed;
        n.augment = w.augment;
        n.enchantHardened = w.enchantHardened;

        if (w instanceof MissileWeapon && w.isUpgradable() && !w.hasCrystalEnchantment()){
            //also extra missile weapon properties
            ((MissileWeapon) n).damage(100 - ((MissileWeapon)w).durabilityLeft());
        }
        n.copyCrystalStateFrom(w);

        return n;

    }

    private static Armor changeArmor( Armor w ) {
        Armor n;
        switch (w.tier){
            case 1:
                n=new LeatherArmor();
                break;
            case 2:
                n=new MailArmor();
                break;
            case 3:
                n=new ScaleArmor();
                break;
            case 4: default:
                n=new PlateArmor();
                break;
        }

        n.level(0);
        n.quantity(w.quantity());
        int level = w.trueLevel();
        if (level > 0) {
            n.upgrade( level );
        } else if (level < 0) {
            n.degrade( -level );
        }

        n.glyph = w.glyph;
        n.curseInfusionBonus = w.curseInfusionBonus;
        n.masteryPotionBonus = w.masteryPotionBonus;
        n.levelKnown = w.levelKnown;
        n.cursedKnown = w.cursedKnown;
        n.cursed = w.cursed;
        n.augment = w.augment;
        n.glyphHardened = w.glyphHardened;

        //technically a new set, ensure old one is destroyed (except for darts)

        return n;

    }

    private static Ring changeRing( Ring r ) {
        Ring n;
        do {
            n = (Ring)Generator.randomUsingDefaults( Generator.Category.RING );
        } while (Challenges.isItemBlocked(n) || n.getClass() == r.getClass());

        n.level(0);

        int level = r.level();
        if (level > 0) {
            n.upgrade( level );
        } else if (level < 0) {
            n.degrade( -level );
        }

        n.levelKnown = r.levelKnown;
        n.cursedKnown = r.cursedKnown;
        n.cursed = r.cursed;

        return n;
    }

    private static Artifact changeArtifact( Artifact a ) {
        Artifact n;
        do {
            n = Generator.randomArtifact();
        } while ( n != null && (Challenges.isItemBlocked(n) || n.getClass() == a.getClass()));

        if (n != null){

            if (a instanceof DriedRose){
                if (((DriedRose) a).ghostWeapon() != null){
                    Dungeon.level.drop(((DriedRose) a).ghostWeapon(), Dungeon.hero.pos);
                }
                if (((DriedRose) a).ghostArmor() != null){
                    Dungeon.level.drop(((DriedRose) a).ghostArmor(), Dungeon.hero.pos);
                }
            }

            n.cursedKnown = a.cursedKnown;
            n.cursed = a.cursed;
            n.levelKnown = a.levelKnown;
            n.transferUpgrade(a.visiblyUpgraded());
            return n;
        }

        return null;
    }

    private static Trinket changeTrinket( Trinket t ){
        Trinket n;
        do {
            n = (Trinket)Generator.random(Generator.Category.TRINKET);
        } while ( Challenges.isItemBlocked(n) || n.getClass() == t.getClass());

        n.level(t.trueLevel());
        n.levelKnown = t.levelKnown;
        n.cursedKnown = t.cursedKnown;
        n.cursed = t.cursed;

        return n;
    }

    private static Wand changeWand( Wand w ) {
        Wand n;
        do {
            n = (Wand)Generator.randomUsingDefaults( Generator.Category.WAND );
        } while ( Challenges.isItemBlocked(n) || n.getClass() == w.getClass());

        n.level( 0 );
        int level = w.trueLevel();
        n.upgrade( level );

        n.levelKnown = w.levelKnown;
        n.curChargeKnown = w.curChargeKnown;
        n.cursedKnown = w.cursedKnown;
        n.cursed = w.cursed;
        n.curseInfusionBonus = w.curseInfusionBonus;
        n.resinBonus = w.resinBonus;
        if (Dungeon.hero != null && Dungeon.hero.randomMode && !Wand.isKnown((Class<? extends Wand>) n.getClass())) {
            n.levelKnown = false;
            n.curChargeKnown = false;
        }

        n.curCharges =  w.curCharges;
        n.updateLevel();

        return n;
    }

    private static Plant.Seed changeSeed( Plant.Seed s ) {
        Plant.Seed n;

        do {
            n = (Plant.Seed)Generator.randomUsingDefaults( Generator.Category.SEED );
        } while (n.getClass() == s.getClass());

        return n;
    }

    private static Runestone changeStone( Runestone r ) {
        Runestone n;

        do {
            n = (Runestone) Generator.randomUsingDefaults( Generator.Category.STONE );
        } while (n.getClass() == r.getClass());

        return n;
    }

    private static Scroll changeScroll( Scroll s ) {
        if (s instanceof ExoticScroll) {
            return Reflection.newInstance(ExoticScroll.exoToReg.get(s.getClass()));
        } else {
            return Reflection.newInstance(ExoticScroll.regToExo.get(s.getClass()));
        }
    }

    private static Potion changePotion( Potion p ) {
        if	(p instanceof ExoticPotion) {
            return Reflection.newInstance(ExoticPotion.exoToReg.get(p.getClass()));
        } else {
            return Reflection.newInstance(ExoticPotion.regToExo.get(p.getClass()));
        }
    }

    @Override
    public int value() {
        return com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll.value(getClass(), quantity, isKnown());
    }

    @Override
    public int energyVal() {
        return isKnown() ? 16 * quantity : super.energyVal();
    }



}
