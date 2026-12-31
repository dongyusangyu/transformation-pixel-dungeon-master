package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;


import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Chains;
import com.shatteredpixel.shatteredpixeldungeon.effects.Effects;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.EtherealChains;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public class DarkHook extends Buff implements ActionIndicator.Action{

    {
        revivePersists = true;
    }
    public boolean usesTargeting;

    public float energy;
    public int cooldown; //currently unused, abilities had cooldowns prior to v2.5


    @Override
    public boolean act() {
        if(target.buff(Talent.DarkHookCooldown.class)!=null){
            ActionIndicator.clearAction(this);
        }else{
            ActionIndicator.setAction(this);
            BuffIndicator.refreshHero();
        }

        spend(TICK);
        return true;
    }

    @Override
    public void detach() {
        super.detach();
        ActionIndicator.clearAction(this);
    }

    @Override
    public int icon() {
        return BuffIndicator.DARK_HOOK;
    }
    @Override
    public String desc() {
        String desc = super.desc();
        if (target instanceof Hero && ((Hero) target).hasTalent(Talent.PHANTOM_LIQUID_BODY)) {
            desc += "\n\n" + Messages.get(this, "phantom");
        }
        return desc;
    }


    @Override
    public String actionName() {
        return Messages.get(this, "action_name");
    }

    @Override
    public int actionIcon() {
        return HeroIcon.DARK_HOOK;
    }

    @Override
    public int indicatorColor() {
        return 0x444444;
    }
    @Override
    public void doAction() {
        GameScene.selectCell(caster);
    }

    @Override
    public boolean usable() {
        return target != null && target == Dungeon.hero && target.buff(DarkHook.class) == this
                && target.buff(Talent.DarkHookCooldown.class) == null && !WarCommander.protects(target);
    }

    private int pullDestination(Hero hero, Char enemy) {
        if (!enemy.isAlive() || WarCommander.protects(enemy)
                || Char.hasProp(enemy, Char.Property.IMMOVABLE)) {
            GLog.w(Messages.get(this, "cant_pull"));
            return -1;
        }
        Ballistica chain = new Ballistica(hero.pos, enemy.pos, Ballistica.STOP_TARGET);
        for (int cell : chain.subPath(1, chain.dist)) {
            if (!Dungeon.level.solid[cell] && Actor.findChar(cell) == null
                    && (!Char.hasProp(enemy, Char.Property.LARGE) || Dungeon.level.openSpace[cell])) {
                return cell;
            }
        }
        GLog.i(Messages.get(this, "does_nothing"));
        return -1;
    }

    private boolean canPullSelf(Hero hero, Level level, int cell) {
        if (hero.rooted) {
            GLog.w(Messages.get(EtherealChains.class, "rooted"));
        } else if (level.solid[cell] || !(level.passable[cell] || level.avoid[cell])) {
            GLog.i(Messages.get(this, "inside_wall"));
        } else if (!EtherealChains.canReach(level, hero.pos, cell)) {
            GLog.w(Messages.get(this, "cant_reach"));
        } else if (!EtherealChains.hasAnchor(level, cell)) {
            GLog.i(Messages.get(EtherealChains.class, "nothing_to_grab"));
        } else {
            return true;
        }
        return false;
    }

    private void pull(Hero hero, Char moving, int destination, int cooldown) {
        Level level = Dungeon.level;
        int from = moving.pos;
        Group scene = hero.sprite == null ? null : hero.sprite.parent;
        hero.busy();
        Buff.affect(hero, Talent.DarkHookCooldown.class, cooldown);
        ActionIndicator.clearAction(this);

        Callback land = () -> {
            if (hero != Dungeon.hero || level != Dungeon.level
                    || (scene != null && (hero.sprite == null || hero.sprite.parent != scene))) return;
            try {
                if (!moving.isAlive() || moving.pos != from || Actor.findChar(from) != moving
                        || Actor.findChar(destination) != null || level.solid[destination]
                        || WarCommander.protects(hero) || WarCommander.protects(moving)) {
                    if (moving.sprite != null) moving.sprite.place(moving.pos);
                    return;
                }
                moving.pos = destination;
                if (moving.sprite != null) moving.sprite.place(destination);
                Invisibility.dispel(hero);
                if (moving != hero) {
                    int liquid = hero.pointsInTalent(Talent.DARK_LIQUID);
                    Buff.affect(moving, Roots.class, liquid >= 1 ? 4f : 2f);
                    if (liquid >= 2) Buff.affect(moving, Ooze.class).set(Ooze.DURATION);
                    // Resolve the burst at the landing cell before water washes away ooze.
                    Ooze ooze = moving.buff(Ooze.class);
                    if (ooze != null && (moving.flying || !level.pit[destination])) {
                        ooze.burst(hero.pointsInTalent(Talent.OOZE_SPLASH));
                    }
                }
                if (moving.isAlive() && moving.pos == destination) level.occupyCell(moving);
                if (level == Dungeon.level && hero == Dungeon.hero) {
                    Dungeon.observe();
                    GameScene.updateFog();
                }
            } finally {
                if (hero == Dungeon.hero && level == Dungeon.level) hero.next();
            }
        };

        if (scene != null) Sample.INSTANCE.play(Assets.Sounds.CHAINS);
        if (scene == null || moving.sprite == null || !SPDSettings.charAnimations()) {
            land.call();
            return;
        }
        scene.add(new Chains(hero.sprite.center(), moving == hero
                ? DungeonTilemap.raisedTileCenterToWorld(destination) : moving.sprite.center(),
                Effects.Type.DARK_HOOK, () -> {
            if (hero != Dungeon.hero || level != Dungeon.level
                    || hero.sprite == null || hero.sprite.parent != scene) return;
            if (!moving.isAlive() || moving.pos != from || moving.sprite == null) {
                land.call();
                return;
            }
            new Pushing(moving, from, destination, land).startImmediately();
        }));
    }

    public final CellSelector.Listener caster = new CellSelector.Listener(){
        @Override
        public void onSelect(Integer cell) {
            Hero hero = Dungeon.hero;
            Level level = Dungeon.level;
            if (cell == null || !usable() || level == null || !hero.isAlive()) return;
            if (cell == hero.pos) {
                GLog.i(Messages.get(EtherealChains.class, "does_nothing"));
                return;
            }
            if (!level.insideMap(cell) || !(level.visited[cell] || level.mapped[cell])
                    || level.distance(hero.pos, cell) > 12) {
                GLog.w(Messages.get(DarkHook.class, "more_distance"));
                return;
            }
            Char ch = Actor.findChar(cell);
            if (ch != null) {
                int destination = pullDestination(hero, ch);
                if (destination != -1) pull(hero, ch, destination, 65);
                return;
            }
            int points = hero.pointsInTalent(Talent.PHANTOM_LIQUID_BODY);
            if (points == 0) {
                GLog.w(Messages.get(DarkHook.class, "more_distance"));
            } else if (canPullSelf(hero, level, cell)) {
                // Instant self-pulls leave the current turn in the buff's displayed duration.
                pull(hero, hero, cell, 65 - 10 * points - 1);
            }
        }

        @Override
        public String prompt() {
            return Messages.get(EtherealChains.class, "prompt");
        }
    };

}
