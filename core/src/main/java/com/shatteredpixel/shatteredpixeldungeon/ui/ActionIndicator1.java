package com.shatteredpixel.shatteredpixeldungeon.ui;

/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */



import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WeaponSpecialAction;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.input.GameAction;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.noosa.Scene;

public class ActionIndicator1 extends Tag {

    Visual primaryVis;
    Visual secondVis;
    private Image crossB;
    private Image crossM;
    private Char visualTarget;

    public static Action action;
    private static Action registeredAction;
    public static ActionIndicator1 instance;
    private static volatile long agentMinBindingRevision;

    public static long agentMinBindingRevision() { return agentMinBindingRevision; }

    private Action agentMinUsableAction;
    private Hero agentMinHero;
    private Level agentMinLevel;
    private Scene agentMinScene;
    private long agentMinInputGeneration;
    private float agentMinActorTime;
    private int agentMinPosition;

    public ActionIndicator1() {
        super( 0 );

        instance = this;
        agentMinControlId("ability.secondary");

        setSize( SIZE, SIZE );
        visible = false;

        crossB = Icons.TARGET.get();
        crossB.visible = false;
        add(crossB);
        crossM = new Image();
        crossM.copy(crossB);
    }

    @Override
    public GameAction keyAction() {
        return SPDAction.TAG_ACTION1;
    }

    @Override
    public void destroy() {
        clearTargetingVisuals();
        super.destroy();
        instance = null;
    }

    @Override
    protected synchronized void layout() {
        super.layout();

        if (primaryVis != null){
            if (!flipped)   primaryVis.x = x + (SIZE - primaryVis.width()) / 2f + 1;
            else            primaryVis.x = x + width - (SIZE + primaryVis.width()) / 2f - 1;
            primaryVis.y = y + (height - primaryVis.height()) / 2f;
            PixelScene.align(primaryVis);
            if (crossB != null) {
                crossB.x = x + (width - crossB.width) / 2f;
                crossB.y = y + (height - crossB.height) / 2f;
                PixelScene.align(crossB);
            }
            if (secondVis != null){
                if (secondVis.width() > 16) secondVis.x = primaryVis.center().x - secondVis.width()/2f;
                else                        secondVis.x = primaryVis.center().x + 8 - secondVis.width();
                if (secondVis instanceof BitmapText){
                    //need a special case here for text unfortunately
                    secondVis.y = primaryVis.center().y + 8 - ((BitmapText) secondVis).baseLine();
                } else {
                    secondVis.y = primaryVis.center().y + 8 - secondVis.height();
                }
                PixelScene.align(secondVis);
            }
        }
    }

    private boolean needsRefresh = false;

    @Override
    public void update() {
        super.update();

        reconcileActionState();
        synchronized (ActionIndicator1.class) {
            if (!visible && action != null) {
                visible = true;
                needsRefresh = true;
                flash();
            } else {
                visible = action != null;
            }

            if (needsRefresh) {
                if (primaryVis != null) {
                    primaryVis.destroy();
                    primaryVis.killAndErase();
                    primaryVis = null;
                }
                if (secondVis != null) {
                    secondVis.destroy();
                    secondVis.killAndErase();
                    secondVis = null;
                }
                if (action != null) {
                    primaryVis = action.primaryVisual();
                    add(primaryVis);

                    secondVis = action.secondaryVisual();
                    if (secondVis != null) {
                        add(secondVis);
                    }

                    setColor(action.indicatorColor());
                }

                layout();
                needsRefresh = false;
            }

            if (Dungeon.hero == null || !Dungeon.hero.ready) {
                if (primaryVis != null) primaryVis.alpha(0.5f);
                if (secondVis != null) secondVis.alpha(0.5f);
            } else {
                if (primaryVis != null) primaryVis.alpha(1f);
                if (secondVis != null) secondVis.alpha(1f);
            }

            updateTargetingVisuals();
            cacheAgentMinUsability();
        }

    }

    // Only normal update may populate this: reconcile above has already checked usable().
    // Some implementations refresh UI from usable(), so CLI queries must not call it again.
    private void cacheAgentMinUsability() {
        agentMinUsableAction = null;
        if (action != null && Game.instance != null && GameScene.agentMinPlayerReady()) {
            agentMinHero = Dungeon.hero;
            agentMinLevel = Dungeon.level;
            agentMinScene = Game.scene();
            agentMinInputGeneration = agentMinHero.inputGeneration();
            agentMinActorTime = Actor.absoluteTime();
            agentMinPosition = agentMinHero.pos;
            agentMinUsableAction = action;
        }
    }

    /** Pure read of the last normal UI usability check, never a request to reconcile or refresh. */
    public boolean agentMinCachedUsable(Action expected) {
        return expected != null && expected == action && expected == agentMinUsableAction
                && Game.instance != null && Game.scene() == agentMinScene
                && Dungeon.hero == agentMinHero && Dungeon.level == agentMinLevel
                && agentMinHero.pos == agentMinPosition
                && agentMinHero.inputGeneration() == agentMinInputGeneration
                && Float.compare(Actor.absoluteTime(), agentMinActorTime) == 0;
    }

    @Override
    protected void onClick() {
        super.onClick();
        if (action != null && canShowAction(action)) {
            if (Dungeon.hero != null && Dungeon.hero.ready) {
                action.doAction();
            }
        } else if (action != null) {
            clearAction(action);
        }
    }

    @Override
    protected String hoverText() {
        String text = (action == null ? null : action.actionName());
        if (text != null){
            return Messages.titleCase(text);
        } else {
            return null;
        }
    }

    private void updateTargetingVisuals() {
        if (action == null || !action.isActionInProgress()) {
            clearTargetingVisuals();
            return;
        }
        Char target = action.actionTarget();
        if (!isValidTarget(target)) {
            clearTargetingVisuals();
            return;
        }
        if (visualTarget != target) {
            crossM.remove();
            visualTarget = target;
        }
        CharSprite sprite = target.sprite;
        if (sprite != null && sprite.parent != null) {
            sprite.parent.addToFront(crossM);
            crossM.point(sprite.center(crossM));
        }
        addToFront(crossB);
        crossB.visible = true;
    }

    private void clearTargetingVisuals() {
        crossB.visible = false;
        crossM.remove();
        visualTarget = null;
    }

    private static boolean isValidTarget(Char target) {
        return target != null && Actor.chars().contains(target) && target.isAlive()
                && target.alignment != Char.Alignment.ALLY && Dungeon.level != null
                && Dungeon.level.heroFOV != null && target.pos >= 0
                && target.pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[target.pos];
    }

    public static boolean setAction(Action action){
        if (!canShowAction(action)) return false;
        synchronized (ActionIndicator1.class) {
            if (!(action instanceof WeaponSpecialAction)) {
                registeredAction = action;
            }
            Action weaponAction = mainHandWeaponAction();
            ActionIndicator1.action = weaponAction != null ? weaponAction : action;
            agentMinBindingRevision++;
            refresh();
        }
        return true;
    }

    public static boolean canShowAction(Action action) {
        if (action == null || !action.usable()) return false;
        if (action instanceof Buff) {
            Buff buff = (Buff) action;
            return Dungeon.hero != null
                    && buff.target == Dungeon.hero
                    && Dungeon.hero.buffs().contains(buff);
        }
        return true;
    }

    public static void reconcileActionState() {
        synchronized (ActionIndicator1.class) {
            if (registeredAction == null && action != null
                    && !(action instanceof WeaponSpecialAction)
                    && canShowAction(action)) {
                registeredAction = action;
            }
            if (registeredAction != null && !canShowAction(registeredAction)) {
                registeredAction = null;
            }

            Action weaponAction = mainHandWeaponAction();
            Action next = weaponAction != null ? weaponAction : registeredAction;
            if (action != next) {
                if (action instanceof WeaponSpecialAction) {
                    ActionTargeting.clear((WeaponSpecialAction) action);
                }
                action = next;
                agentMinBindingRevision++;
                refresh();
            }
        }
    }

    private static Action mainHandWeaponAction() {
        if (Dungeon.hero == null || Dungeon.hero.belongings == null) return null;
        KindOfWeapon weapon = Dungeon.hero.belongings.weapon();
        if (!(weapon instanceof WeaponSpecialAction)) return null;
        Action weaponAction = (WeaponSpecialAction) weapon;
        return canShowAction(weaponAction) ? weaponAction : null;
    }

    public static void clearAction(){
        clearAction(null);
    }

    public static void clearAction(Action action){
        synchronized (ActionIndicator1.class) {
            if (action == null) {
                ActionIndicator1.action = null;
                agentMinBindingRevision++;
                registeredAction = null;
                ActionTargeting.clearAll();
            } else {
                if (ActionIndicator1.action == action) {
                    ActionIndicator1.action = null;
                    agentMinBindingRevision++;
                }
                if (registeredAction == action) registeredAction = null;
            }
            if (action instanceof WeaponSpecialAction) {
                ActionTargeting.clear((WeaponSpecialAction) action);
            }
            refresh();
        }
    }

    public static void refresh(){
        synchronized (ActionIndicator1.class) {
            if (instance != null) {
                instance.agentMinUsableAction = null;
                instance.needsRefresh = true;
            }
        }
    }

    public interface Action{

        String actionName();

        default int actionIcon(){
            return HeroIcon.NONE;
        }

        //usually just a static icon, unless overridden
        default Visual primaryVisual(){
            return new HeroIcon(this);
        }

        //a smaller visual on the bottom-right, usually a tiny icon or bitmap text
        default Visual secondaryVisual(){
            return null; //no second visual by default
        }

        int indicatorColor();

        void doAction();

        default boolean usable() { return true; }

        default boolean isActionInProgress() { return false; }

        default boolean canHandleClickWhileInProgress() { return false; }

        default Char actionTarget() { return null; }

        default int actionTargetCell() { return -1; }

    }

}
