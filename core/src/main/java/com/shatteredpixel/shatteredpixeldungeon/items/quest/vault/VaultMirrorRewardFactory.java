package com.shatteredpixel.shatteredpixeldungeon.items.quest.vault;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.VaultMirror;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.SpecialPackageChoice;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.SlimeArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.InstructionTool;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Shuriken_Box;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SprayGun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Creates independent task equipment without consuming inventory or the main RNG. */
public final class VaultMirrorRewardFactory {
    private VaultMirrorRewardFactory() {}

    public static VaultMirrorProfile resolveProfile(HeroClass cls, int packageChoice) {
        if (cls == null) return VaultMirrorProfile.WAITING;
        if (cls == HeroClass.FREEMAN) {
            SpecialPackageChoice choice = SpecialPackageChoice.fromCode(packageChoice);
            return VaultMirrorProfile.fromCode(choice.code());
        }
        switch (cls) {
            case WARRIOR: return VaultMirrorProfile.WARRIOR;
            case MAGE: return VaultMirrorProfile.MAGE;
            case ROGUE: return VaultMirrorProfile.ROGUE;
            case HUNTRESS: return VaultMirrorProfile.HUNTRESS;
            case DUELIST: return VaultMirrorProfile.DUELIST;
            case CLERIC: return VaultMirrorProfile.CLERIC;
            case NINJA: return VaultMirrorProfile.NINJA;
            case DM400: return VaultMirrorProfile.DM400;
            case SLIMEGIRL: return VaultMirrorProfile.SLIMEGIRL;
            case PRINCESS: return VaultMirrorProfile.PRINCESS;
            case FRIAR: return VaultMirrorProfile.FRIAR;
            case RATKING: return VaultMirrorProfile.RATKING;
            default: return VaultMirrorProfile.WAITING;
        }
    }

    public static ArrayList<Item> createRewards(Hero hero, VaultMirrorProfile profile, long seed) {
        ArrayList<Item> items = new ArrayList<>();
        Random.pushGenerator(seed);
        try {
            if (profile == VaultMirrorProfile.RATKING) {
                for (int code = 1; code <= 6; code++) items.add(create(hero, VaultMirrorProfile.fromCode(code)));
            } else if (profile != VaultMirrorProfile.WAITING) {
                items.add(create(hero, profile));
            }
            for (Item item : items) {
                item.cursed = false;
                item.identify(false);
            }
            return items;
        } finally {
            Random.popGenerator();
        }
    }

    private static Item create(Hero hero, VaultMirrorProfile profile) {
        switch (profile) {
            case WARRIOR:
                BrokenSeal seal = new BrokenSeal(); seal.upgrade(); seal.setGlyph(Armor.Glyph.random()); return seal;
            case MAGE:
                MagesStaff staff = new MagesStaff(); staff.upgrade(3); staff.enchant(); return staff;
            case ROGUE:
                CloakOfShadows cloak = new CloakOfShadows(); cloak.upgrade(8); cloak.directCharge(8); return cloak;
            case HUNTRESS:
                SpiritBow bow = new SpiritBow(); bow.enchant(); return bow;
            case DUELIST:
                VaultMirror.MirrorSword sword = new VaultMirror.MirrorSword(); sword.upgrade(3); sword.enchant(); return sword;
            case CLERIC:
                HolyTome tome = new HolyTome(); tome.upgrade(8); tome.directCharge(8); return tome;
            case NINJA:
                Shuriken_Box box = new Shuriken_Box(); box.upgrade(8); box.directCharge(8); return box;
            case DM400:
                InstructionTool tool = new InstructionTool(); tool.upgrade(8); tool.initializeVaultMirror(hero); return tool;
            case SLIMEGIRL:
                SlimeArmor armor = new SlimeArmor(); armor.tier = Math.min(1 + hero.lvl / 6, 5); armor.inscribe(Armor.Glyph.random()); return armor;
            case PRINCESS:
                RingOfKing ring = new RingOfKing(); ring.initializeVaultMirror(Weapon.Enchantment.random(), Armor.Glyph.random()); return ring;
            case FRIAR:
                SprayGun gun = new SprayGun(); gun.initializeVaultMirror(hero); return gun;
            default:
                throw new IllegalArgumentException("No reward for " + profile);
        }
    }
}
