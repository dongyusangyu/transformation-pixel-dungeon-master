/*
 * Shattered Pixel Dungeon, Copyright (C) 2014-2026 Evan Debenham
 * Licensed under GNU GPL version 3 or later.
 */
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.SlimeArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.vault.VaultMirrorProfile;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.vault.VaultMirrorRewardFactory;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatsword;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.VaultMirrorSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class VaultMirror extends NPC {
    {
        spriteClass = VaultMirrorSprite.class;
        properties.add(Property.IMMOVABLE);
        properties.add(Property.OBJECT);
    }

    // Retained for saves made by the upstream single-reward implementation.
    public Item reward;
    private final ArrayList<Item> pending = new ArrayList<>();
    private VaultMirrorProfile profile = VaultMirrorProfile.WAITING;
    private long rewardSeed;
    private boolean seedSet, generated, claiming;

    public void createReward(HeroClass cls) {
        if (generated || claiming || Imp.Quest.mirrorUsed) return;
        if (!seedSet) { rewardSeed = Random.Long(); seedSet = true; }
        profile = VaultMirrorRewardFactory.resolveProfile(cls, Imp.Quest.mirrorPackageChoice);
        generate();
    }

    private void generate() {
        if (!generated && profile != VaultMirrorProfile.WAITING) {
            pending.addAll(VaultMirrorRewardFactory.createRewards(Dungeon.hero, profile, rewardSeed));
            generated = true;
            reward = pending.isEmpty() ? null : pending.get(0);
        }
    }

    public boolean selectTemplate(int stableCode) {
        if (!canSelectTemplate()) return false;
        if (stableCode < 1 || stableCode > 6) return false;
        profile = VaultMirrorProfile.fromCode(stableCode);
        generate();
        return generated;
    }

    private boolean canSelectTemplate() {
        return !generated && !claiming && !Imp.Quest.mirrorUsed && seedSet;
    }

    public int pendingRewards() { return pending.size(); }

    private boolean canClaimRewards() {
        return !pending.isEmpty() && (claiming || !Imp.Quest.mirrorUsed);
    }

    /** Starts once and resumes the same pending items after an interrupted grant. */
    public void grantRewards(Hero hero) {
        if (!canClaimRewards()) return;
        claiming = true;
        Imp.Quest.mirrorUsed = true;
        while (!pending.isEmpty()) {
            Item item = pending.get(0);
            if (item instanceof SlimeArmor && hero.heroClass == HeroClass.SLIMEGIRL) {
                hero.belongings.replaceArmorForVault((SlimeArmor)item);
            } else if (!item.collect(hero.belongings.backpack)) {
                int cell = rewardDropCell(hero);
                if (cell == -1) return; //Keep the same pending gift until safe ground is available.
                Dungeon.level.drop(item, cell);
            }
            pending.remove(0);
            reward = pending.isEmpty() ? null : pending.get(0);
        }
    }

    private int rewardDropCell(Hero hero) {
        if (safeRewardCell(hero.pos)) return hero.pos;
        if (safeRewardCell(pos)) return pos;
        int width = Dungeon.level.width();
        for (int dy=-1; dy<=1; dy++) for (int dx=-1; dx<=1; dx++) {
            int cell=pos+dy*width+dx;
            if (cell>=0 && cell<Dungeon.level.length() && Math.abs(cell%width-pos%width)<=1
                    && safeRewardCell(cell)) return cell;
        }
        return -1;
    }

    private boolean safeRewardCell(int cell) {
        return cell>=0 && cell<Dungeon.level.length()
                && Dungeon.level.passable[cell] && !Dungeon.level.avoid[cell] && !Dungeon.level.pit[cell];
    }

    @Override public boolean interact(Char c) {
        if (!(c instanceof Hero)) return false;
        Hero hero = (Hero)c;
        GameScene.showOnRenderThread(() -> Dungeon.hero == hero && hero.isAlive() ? rewardWindow(hero) : null);
        return false;
    }

    private Window rewardWindow(Hero hero) {
        if (!generated && !Imp.Quest.mirrorUsed) createReward(hero.heroClass);
        String title = Messages.titleCase(name());
        if (profile == VaultMirrorProfile.WAITING && canSelectTemplate()) {
            String[] keys = {"warrior", "mage", "rogue", "huntress", "duelist", "cleric"};
            String[] options = new String[keys.length];
            for (int i = 0; i < options.length; i++) {
                options[i] = Messages.get(VaultMirror.class, "choice_" + keys[i]);
            }
            return new WndOptions(sprite(), title, Messages.get(VaultMirror.class, "choose_missing"), options) {
                {
                    for (int i = 0; i < keys.length; i++) optionControlId(i, "vault.mirror.template." + keys[i]);
                }

                @Override protected boolean optionCurrent(int index) {
                    return Dungeon.hero == hero && hero.isAlive() && canSelectTemplate();
                }

                @Override protected void onSelect(int index) {
                    if (selectTemplate(index + 1)) GameScene.show(rewardWindow(hero));
                }
            };
        }
        if (canClaimRewards()) {
            String key = "scene_" + profile.name().toLowerCase(java.util.Locale.ROOT);
            String scene = hero.heroClass == HeroClass.FREEMAN
                    ? Messages.get(VaultMirror.class, "scene_freeman", pending.get(0).name())
                    : Messages.get(VaultMirror.class, key);
            String text = Messages.get(VaultMirror.class, "approach") + "\n\n"
                    + scene + "\n\n" + Messages.get(VaultMirror.class, "scene_final");
            return new WndOptions(sprite(), title, text, Messages.get(VaultMirror.class, "take")) {
                { optionControlId(0, "vault.mirror.take"); }

                @Override protected boolean optionCurrent(int index) {
                    return Dungeon.hero == hero && hero.isAlive() && canClaimRewards();
                }

                @Override protected void onSelect(int index) {
                    grantRewards(hero);
                    GameScene.show(new WndTitledMessage(sprite(), title, Messages.get(VaultMirror.class, "scene_take")));
                }
            };
        }
        return new WndTitledMessage(sprite(), title, Messages.get(VaultMirror.class, "scene_nothing"));
    }

    @Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
    @Override public void damage(int dmg, Object src, DamageTag... tags) {}
    @Override public boolean add(Buff buff) { return false; }
    @Override public boolean reset() { return true; }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("mirror_profile", profile.code);
        bundle.put("reward_seed", rewardSeed);
        bundle.put("seed_set", seedSet);
        bundle.put("generated", generated);
        bundle.put("claiming", claiming);
        bundle.put("pending_rewards", pending);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        profile = VaultMirrorProfile.fromCode(bundle.getInt("mirror_profile"));
        rewardSeed = bundle.getLong("reward_seed");
        seedSet = bundle.getBoolean("seed_set");
        generated = bundle.getBoolean("generated");
        claiming = bundle.getBoolean("claiming");
        pending.clear();
        for (Bundlable item : bundle.getCollection("pending_rewards")) if (item instanceof Item) pending.add((Item)item);
        if (!bundle.contains("pending_rewards") && bundle.contains("reward")) {
            Item legacyReward = (Item)bundle.get("reward");
            if (legacyReward != null) { pending.add(legacyReward); generated = true; }
        }
        reward = pending.isEmpty() ? null : pending.get(0);
    }

    public static class MirrorSword extends Greatsword { { unique = true; } }
}
