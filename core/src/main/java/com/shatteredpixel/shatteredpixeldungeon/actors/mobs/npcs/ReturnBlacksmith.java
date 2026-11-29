package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

/** Neutral, persistent operator; it never inherits the old blacksmith quest's departure. */
public class ReturnBlacksmith extends NPC implements Char.DeathListener {
    {
        spriteClass = BlacksmithSprite.class;
        properties.add(Property.IMMOVABLE);
        HP = HT = 1;
    }
    @Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
    @Override public void damage(int damage, Object source, DamageTag... tags) {}
    @Override public boolean add(Buff buff) { return false; }
    @Override public boolean reset() { return true; }
    @Override public boolean interact(Char character) {
        if (character != Dungeon.hero) return true;
        if (sprite != null) sprite.turnTo(pos, character.pos);
        BlacksmithEncounter encounter = BlacksmithEncounter.current();
        if (encounter == null) return true;
        if (encounter.active()) {
            yell(Messages.get(this, "during_trial"));
            return true;
        }
        if (encounter.phase() == BlacksmithEncounter.COMPLETED) {
            yell(Messages.get(this, "after_trial"));
            return true;
        }
        if (encounter.phase() != BlacksmithEncounter.AVAILABLE) return true;
        if (Dungeon.hero.belongings.getItem(Amulet.class) == null) {
            yell(Messages.get(this, "hello"));
            return true;
        }
        String warning = Messages.get(this, Blacksmith.Quest.completed() ? "warning_completed" : "warning");
        GameScene.showOnRenderThread(() -> {
            if (Dungeon.hero != character || !character.isAlive() || BlacksmithEncounter.current() != encounter
                    || encounter.phase() != BlacksmithEncounter.AVAILABLE) return null;
            return new WndOptions(new ItemSprite(new Amulet()), name(), warning,
                    Messages.get(this, "yes"), Messages.get(this, "no")) {
                {
                    optionControlId(0, "return.blacksmith.start");
                    optionControlId(1, "return.blacksmith.decline");
                }

                @Override protected boolean optionCurrent(int index) {
                    return index != 0 || Dungeon.hero == character && character.isAlive()
                            && BlacksmithEncounter.current() == encounter && encounter.phase() == BlacksmithEncounter.AVAILABLE
                            && !Dungeon.level.locked && Dungeon.hero.belongings.getItem(Amulet.class) != null;
                }

                @Override protected void onSelect(int index) {
                    if (index == 0 && !encounter.tryStart(Dungeon.hero))
                        ReturnBlacksmith.this.yell(Messages.get(ReturnBlacksmith.this, "blocked"));
                }
            };
        });
        return true;
    }
    @Override protected boolean act() {
        BlacksmithEncounter encounter = BlacksmithEncounter.current();
        if (encounter != null) encounter.update(TICK);
        spendConstant(TICK);
        return true;
    }
    @Override public void onCharDied(Char deceased) { onCharDied(deceased, null); }
    @Override public void onCharDied(Char deceased, Object cause) {
        BlacksmithEncounter encounter = BlacksmithEncounter.current();
        if (encounter != null) encounter.onCharDied(deceased, cause);
    }
}
