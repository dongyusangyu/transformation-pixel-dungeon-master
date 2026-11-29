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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Berserk;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Combo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.DarkHook;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FightStance;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Momentum;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MonkEnergy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ninja_Energy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Preparation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reason;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SnipersMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.InstructionTool;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.extraction.ExtractionRaidRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndActionList;
import com.watabou.input.GameAction;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;

public class ActionIndicator extends Tag {

	Visual primaryVis;
	Visual secondVis;
	private Image crossB;
	private Image crossM;
	private Char visualTarget;

	public static Action action;
	public static ActionIndicator instance;
	private static volatile long agentMinBindingRevision;

	/** Changes even when an owner rebinds the same Action to a different semantic command. */
	public static long agentMinBindingRevision() { return agentMinBindingRevision; }

	public ActionIndicator() {
		super( 0 );

		instance = this;
		agentMinControlId("ability.primary");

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
		return SPDAction.TAG_ACTION;
	}
	
	@Override
	public void destroy() {
		clearTargetingVisuals();
		super.destroy();
		instance = null;

		longClickListener.destroy();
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

		synchronized (ActionIndicator.class) {
			// auto clear unusable actions
			if (action != null && !canShowAction(action)) clearAction(action);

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

			if (hero == null || !hero.ready) {
				if (primaryVis != null) primaryVis.alpha(0.5f);
				if (secondVis != null) secondVis.alpha(0.5f);
			} else {
				if (primaryVis != null) primaryVis.alpha(1f);
				if (secondVis != null) secondVis.alpha(1f);
			}
			updateTargetingVisuals();
		}

	}

	@Override
	protected void onClick() {
		super.onClick();
		if (action != null && canShowAction(action)) {
			if (hero != null && hero.ready
					&& (!action.isActionInProgress() || action.canHandleClickWhileInProgress())) {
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

	@Override
	protected boolean onLongClick() {
        if(usableActionCount() > 1){
            GameScene.show(new WndActionList());
        }

		return true;
	}

	/** Semantic equivalent of the player's long press; never binds or executes an action itself. */
	public final void agentMinCliChooseActions() { onLongClick(); }

	private final Button longClickListener = new Button() {
		@Override public GameAction keyAction() { return SPDAction.TAG_CYCLE; }
		@Override protected void onClick()      {
			if (usableActionCount() > 1) {
				GameScene.show(new WndActionList());
			}
		}
	};

	public static boolean setAction(Action action){
		if(!canShowAction(action)) return false;
		synchronized (ActionIndicator.class) {
			ActionIndicator.action = action;
			agentMinBindingRevision++;
			refresh();
		}
		return true;
	}

	/**
	 * Restores an action after its owner refreshed state without replacing a
	 * different action that is already selected.
	 */
	public static boolean ensureAction(Action action){
		if (!canShowAction(action)) return false;
		synchronized (ActionIndicator.class) {
			if (ActionIndicator.action == null || !canShowAction(ActionIndicator.action)) {
				ActionIndicator.action = action;
				agentMinBindingRevision++;
				refresh();
				return true;
			}
		}
		return false;
	}

	public static boolean canShowAction(Action action) {
		if (action == null || !action.usable()) return false;
		if (action instanceof Buff) {
			Buff buff = (Buff) action;
			if (hero == null || buff.target != hero || !hero.buffs().contains(buff)) return false;
		}
		if (action instanceof MeleeWeapon.Charger) {
			return hero != null && hero.subClass != null && hero.subClass.is(HeroSubClass.CHAMPION);
		}
		return true;
	}

	public static void reconcileActionState() {
		synchronized (ActionIndicator.class) {
			if (action != null && !canShowAction(action)) {
				action = null;
				agentMinBindingRevision++;
			}
			if (action == null) {
				findAction(false, null);
			}
			refresh();
		}
	}

	// list of action buffs that we should replace it with.
	public static final Class<?extends Buff>[] actionBuffClasses = new Class[]{
			Preparation.class,
			SnipersMark.class,
			Combo.class,
			Momentum.class,
			MonkEnergy.class,
			Berserk.class,
			MeleeWeapon.Charger.class,
			HolyTome.TomeRecharge.class,
			DarkHook.class,
			Ninja_Energy.class,
			FightStance.class,
			Reason.class,
			InstructionTool.toolRecharge.class,
			ExtractionRaidRun.RaidSession.class,
			Talent.NaturalChildAction.class,
			Talent.SmokeMask.class

	};

	public static int usableActionCount() {
		if(hero == null) return 0;
		int count = 0;
		for (Class<? extends Buff> possibleAction : actionBuffClasses){
			for(Buff b : hero.buffs(possibleAction)){
				if (canShowAction((Action)b)){
					count++;
				}
			}
		}
		return count;
	}

	private static boolean findAction(boolean cycle,Action action1) {
		if(hero == null) return false;
		if(action == null) cycle = false;
		int start = -1;
		if(cycle) while(++start < actionBuffClasses.length && !actionBuffClasses[start].isInstance(action));

		for(int i = (start+1)%actionBuffClasses.length; i != start && i < actionBuffClasses.length; i++) {
			for(Buff b : hero.buffs(actionBuffClasses[i])) {
				if( b != action && b!=action1 ){
                    if(setAction( (Action) b )) return true;
                }
			}
			if(cycle && i+1 == actionBuffClasses.length) i = -1;
		}
		return false;
	}

	public static void clearAction(){
		clearAction(null);
	}

	public static void clearAction(Action action){
		synchronized (ActionIndicator.class) {
			if (action == null || ActionIndicator.action == action) {
				ActionIndicator.action = null;
				agentMinBindingRevision++;
				findAction(false,action);
			}
		}
	}

	public static void refresh(){
		synchronized (ActionIndicator.class) {
			if (instance != null) {
				instance.needsRefresh = true;
			}
		}
	}

	public interface Action {

		default String actionName() { return Messages.get(this, "action_name"); };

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
