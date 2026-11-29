/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.Trinity;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.ClericSpell;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.RubbingsTome;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.HorizontalScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.RightClickMenu;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.PointF;

import java.util.ArrayList;

public class WndClericSpells1 extends Window {

	protected static final int WIDTH    = 120;

	public static int BTN_SIZE = 20;
	private static final int BTN_GAP = 4;
	private static final int ROW_HEIGHT = BTN_SIZE + 3;
	private final ArrayList<SpellButton> agentMinSpellButtons = new ArrayList<>();
	private final ArrayList<HorizontalScrollPane> horizontalPanes = new ArrayList<>();
	private final WndClericSpells.AgentMinCliSpellState agentMinCliState;
	private Button agentMinCliModeButton;

	public WndClericSpells1(RubbingsTome tome, Hero cleric, boolean info){
		agentMinCliState = new WndClericSpells.AgentMinCliSpellState(tome, cleric);

		IconTitle title;
		if (!info){
			title = new IconTitle(new ItemSprite(tome), Messages.titleCase(Messages.get(this, "cast_title")));
		} else {
			title = new IconTitle(Icons.INFO.get(), Messages.titleCase(Messages.get(this, "info_title")));
		}

		title.setRect(0, 0, WIDTH, 0);
		add(title);

		IconButton btnInfo = new IconButton(info ? new ItemSprite(tome) : Icons.INFO.get()){
			@Override
			protected void onClick() {
				GameScene.show(new WndClericSpells1(tome, cleric, !info));
				hide();
			}

			@Override
			public String agentMinControlText() {
				return Messages.get(WndClericSpells1.class, info ? "cast_title" : "info_title");
			}
		};
		btnInfo.agentMinControlId(info ? "selection.spells.cast" : "selection.spells.info");
		agentMinCliModeButton = btnInfo;
		btnInfo.setRect(WIDTH-16, 0, 16, 16);
		add(btnInfo);

		RenderedTextBlock msg;
		if (info){
			msg = PixelScene.renderTextBlock( Messages.get( this, "info_desc"), 6);
		} else if (DeviceCompat.isDesktop()){
			msg = PixelScene.renderTextBlock( Messages.get( this, "cast_desc_desktop"), 6);
		} else {
			msg = PixelScene.renderTextBlock( Messages.get( this, "cast_desc_mobile"), 6);
		}
		msg.maxWidth(WIDTH);
		msg.setPos(0, title.bottom()+4);
		add(msg);

		int top = (int)msg.bottom()+4;

		for (int i = 1; i <= Talent.MAX_TALENT_TIERS; i++) {

			ArrayList<ClericSpell> spells = ClericSpell.getSpellList(cleric, i);

			if (!spells.isEmpty() && i != 1){
				top += ROW_HEIGHT + 2;
				ColorBlock sep = new ColorBlock(WIDTH, 1, 0xFF000000);
				sep.y = top;
				add(sep);
				top += 3;
			}

			ArrayList<SpellButton> spellBtns = new ArrayList<>();

			for (ClericSpell spell : spells) {
				SpellButton spellBtn = new SpellButton(spell, tome, info);
				spellBtns.add(spellBtn);
				agentMinSpellButtons.add(spellBtn);
			}

			int rowWidth = spellBtns.size() * BTN_SIZE + Math.max(0, spellBtns.size() - 1) * BTN_GAP;
			if (rowWidth > WIDTH) {
				Component row = new Component();
				int left = 0;
				for (SpellButton btn : spellBtns) {
					row.add(btn);
					btn.setRect(left, 0, BTN_SIZE, BTN_SIZE);
					left += BTN_SIZE + BTN_GAP;
				}
				row.setSize(rowWidth, ROW_HEIGHT);
				HorizontalScrollPane pane = new HorizontalScrollPane(row);
				add(pane);
				pane.setRect(0, top, WIDTH, ROW_HEIGHT);
				horizontalPanes.add(pane);
			} else {
				int left = (WIDTH - rowWidth) / 2;
				for (SpellButton btn : spellBtns) {
					add(btn);
					btn.setRect(left, top, BTN_SIZE, BTN_SIZE);
					left += BTN_SIZE + BTN_GAP;
				}
			}

		}

		resize(WIDTH, top + ROW_HEIGHT);

		//if we are on mobile, offset the window down to just above the toolbar
		if (SPDSettings.interfaceSize() != 2){
			offset(0, (int) (GameScene.uiCamera.height/2 - 30 - height/2));
		}

	}

	@Override
	public void resize(int width, int height) {
		super.resize(width, height);
		for (HorizontalScrollPane pane : horizontalPanes) {
			pane.setPos(pane.left(), pane.top());
		}
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		for (HorizontalScrollPane pane : horizontalPanes) {
			pane.setPos(pane.left(), pane.top());
		}
	}

	public int agentMinOptionCount() {
		return agentMinSpellButtons.size();
	}

	public boolean agentMinSelectOption(int index) {
		if (index < 0 || index >= agentMinSpellButtons.size()) {
			return false;
		}
		agentMinSpellButtons.get(index).onClick();
		return true;
	}

	/** CLI only: the final mode button is never added to the training action space. */
	public Button[] agentMinCliOptionButtons() {
		ArrayList<Button> buttons = new ArrayList<>(agentMinSpellButtons);
		buttons.add(agentMinCliModeButton);
		return buttons.toArray(new Button[0]);
	}

	public HorizontalScrollPane[] agentMinCliScrollPanes() {
		return horizontalPanes.toArray(new HorizontalScrollPane[0]);
	}

	public boolean agentMinCliScrollEnabled(HorizontalScrollPane pane) {
		return agentMinCliState != null && agentMinCliState.valid() && horizontalPanes.contains(pane)
				&& WndClericSpells.agentMinCliInViewport(pane, this);
	}

	public boolean agentMinCliOptionEnabled(Button button) {
		if (agentMinCliState == null || !agentMinCliState.valid()
				|| !WndClericSpells.agentMinCliInViewport(button, this)) return false;
		if (button == agentMinCliModeButton) return true;
		if (!agentMinSpellButtons.contains(button)) return false;
		SpellButton spell = (SpellButton) button;
		// Check the owned RubbingsTome, not its lazy HolyTome casting proxy.
		return spell.tome1 == agentMinCliState.tome && (spell.info
				|| !spell.tome1.cursed && spell.tome1.canCast(Dungeon.hero, spell.spell));
	}

	public class SpellButton extends IconButton {

		ClericSpell spell;
		HolyTome tome;
		RubbingsTome tome1;
		boolean info;

		NinePatch bg;

		public SpellButton(ClericSpell spell, RubbingsTome tome, boolean info){
			super(new HeroIcon(spell));

			this.spell = spell;
			this.tome = tome.castingTome();
			this.tome1=tome;
			this.info = info;
			agentMinControlId("selection.spell." + spell.getClass().getSimpleName());

			if (!tome1.canCast(Dungeon.hero, spell)){
				icon.alpha( 0.3f );
			} else if (spell.highlightFreeCast(Dungeon.hero)){
				icon.brightness(3);
			}

			bg = Chrome.get(Chrome.Type.TOAST);
			addToBack(bg);
		}

		@Override
		protected void onPointerUp() {
			super.onPointerUp();
			if (!tome1.canCast(Dungeon.hero, spell)){
				icon.alpha( 0.3f );
			} else if (spell.highlightFreeCast(Dungeon.hero)){
				icon.brightness(3);
			}
		}

		@Override
		protected void layout() {
			super.layout();

			if (bg != null) {
				bg.size(width, height);
				bg.x = x;
				bg.y = y;
			}
		}

		@Override
		protected void onClick() {
			if (info){
				GameScene.show(new WndTitledMessage(new HeroIcon(spell), Messages.titleCase(spell.name()), spell.desc()));
			} else {
				hide();


				if(!tome1.canCast(Dungeon.hero, spell)){
					GLog.w(Messages.get(HolyTome.class, "no_spell"));
				} else {
					spell.onCast(tome, Dungeon.hero);
				}

			}
		}



		@Override
		protected void onRightClick() {
			super.onRightClick();
			RightClickMenu r = new RightClickMenu(new Image(icon),
					Messages.titleCase(spell.name()),
					Messages.get(WndClericSpells.class, "cast"),
					Messages.get(WndClericSpells.class, "info"),
					Messages.get(WndClericSpells.class, "quick_cast")){
				@Override
				public void onSelect(int index) {
					switch (index){
						default:
							//do nothing
							break;
						case 0:
							hide();
							if(!tome1.canCast(Dungeon.hero, spell)){
								GLog.w(Messages.get(HolyTome.class, "no_spell"));
							} else {
								spell.onCast(tome, Dungeon.hero);

								if (spell.targetingFlags() != -1 && Dungeon.quickslot.contains(tome)){
									tome.targetingSpell = spell;
									QuickSlotButton.useTargeting(Dungeon.quickslot.getSlot(tome));
								}
							}
							break;
						case 1:
							GameScene.show(new WndTitledMessage(new HeroIcon(spell), Messages.titleCase(spell.name()), spell.desc()));
							break;
						case 2:
							hide();
							break;
					}
				}
			};
			WndClericSpells1.this.addToFront(r);
			r.camera = WndClericSpells1.this.camera();
			PointF mousePos = PointerEvent.currentHoverPos();
			mousePos = camera.screenToCamera((int)mousePos.x, (int)mousePos.y);
			r.setPos(mousePos.x-3, mousePos.y-3);
		}

		@Override
		public String agentMinControlText() {
			return Messages.get(WndClericSpells.class, info ? "info" : "cast") + ": " + spell.name();
		}

		@Override
		protected String hoverText() {
			return "_" + Messages.titleCase(spell.name()) + "_\n" + spell.shortDesc();
		}
	}

}
