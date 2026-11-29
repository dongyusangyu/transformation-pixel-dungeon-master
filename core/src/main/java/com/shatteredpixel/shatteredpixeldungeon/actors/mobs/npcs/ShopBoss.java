package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShopkeeperSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;

import java.util.function.BooleanSupplier;

public class ShopBoss extends NPC {
    {
        spriteClass = ShopkeeperSprite.class;

        properties.add(Property.IMMOVABLE);
    }
    @Override
    public int defenseSkill( Char enemy ) {
        return INFINITE_EVASION;
    }

    @Override
    public void damage(int dmg, Object src, DamageTag... damageTags) {
        //do nothing
    }
    @Override
    public boolean add( Buff buff ) {
        return false;
    }

    @Override
    public boolean reset() {
        return true;
    }
    @Override
    public boolean interact(Char c) {
        sprite.turnTo( pos, hero.pos );
        if (c != hero) return true;
        if (hero.belongings.getItem(Amulet.class) == null) {
            yell(Messages.get(this, "hello", Messages.titleCase(hero.name())));
        } else if (!Dungeon.level.locked) {
            challenge(hero, Dungeon.level);
        }
        return true;
    }

    private void challenge(Hero challenger, Level level) {
        BooleanSupplier canStart = () -> Dungeon.level == level && !level.locked && level.mobs.contains(this)
                && hero == challenger && challenger.isAlive() && challenger.belongings.getItem(Amulet.class) != null;
        GameScene.showOnRenderThread(() -> {
            if (!canStart.getAsBoolean()) return null;
            return new WndOptions(new ItemSprite(new Amulet()), Messages.titleCase(name()),
                    Messages.get(this, "warning"), Messages.get(this, "yes"), Messages.get(this, "no")) {
                {
                    optionControlId(0, "return.shopkeeper.start");
                    optionControlId(1, "return.shopkeeper.decline");
                }

                @Override protected boolean optionCurrent(int index) {
                    return index != 0 || canStart.getAsBoolean();
                }

                @Override protected void onSelect(int index) {
                    if (index != 0) return;
                    die(null);
                    level.reseal();
                    ScrollOfTeleportation.appear(challenger, CityBossLevel.throne + 3 * level.width());
                    level.occupyCell(challenger);
                    Dungeon.observe();
                    GameScene.updateFog();
                    Game.runOnRenderThread(() -> Music.INSTANCE.play(Assets.Music.BACKS2, true));
                }

                @Override public void onBackPressed() {}
            };
        });
    }
}
