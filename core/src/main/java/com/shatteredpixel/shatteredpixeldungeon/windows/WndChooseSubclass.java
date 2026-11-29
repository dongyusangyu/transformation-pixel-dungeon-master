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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroRandomizer;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinQuestOptions;
import com.shatteredpixel.shatteredpixeldungeon.items.TengusMask;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

public class WndChooseSubclass extends Window implements AgentMinQuestOptions {
	
	private static final int WIDTH		= 130;
	private static final float GAP		= 2;

	private final Map<Button, HeroSubClass> options = new LinkedHashMap<>();
	private final TengusMask tome;
	private final Hero hero;
	private final Level level;
	private final HeroSubClass previousSubclass;

	private boolean choiceCurrent(HeroSubClass candidate) {
		return exists && parent != null && Dungeon.hero == hero && Dungeon.level == level
				&& hero.isAlive() && hero.subClass == previousSubclass && hero.belongings.contains(tome)
				&& Arrays.asList(HeroRandomizer.subClasses(hero)).contains(candidate);
	}

	@Override public Button[] agentMinCliOptionButtons() {
		return options.keySet().toArray(new Button[0]);
	}

	@Override public boolean agentMinCliQuestOptionCurrent(Button button) {
		HeroSubClass candidate = options.get(button);
		return candidate == null ? options.containsKey(button) : choiceCurrent(candidate);
	}
	
	public WndChooseSubclass(final TengusMask tome, final Hero hero ) {
		
		super();
		this.tome = tome;
		this.hero = hero;
		level = Dungeon.level;
		previousSubclass = hero.subClass;

		IconTitle titlebar = new IconTitle();
		titlebar.icon( new ItemSprite( tome.image(), null ) );
		titlebar.label( tome.name() );
		titlebar.setRect( 0, 0, WIDTH, 0 );
		add( titlebar );

		RenderedTextBlock message = PixelScene.renderTextBlock( 6 );
		message.text( Messages.get(this, "message"), WIDTH );
		message.setPos( titlebar.left(), titlebar.bottom() + GAP );
		add( message );

		float pos = message.bottom() + 3*GAP;

		for (HeroSubClass subCls : HeroRandomizer.subClasses(hero)){
			RedButton btnCls = new RedButton( subCls.shortDesc(), 6 ) {
				@Override
				protected void onClick() {
					if (!choiceCurrent(subCls)) return;
					GameScene.show(new WndOptions(new HeroIcon(subCls),
							Messages.titleCase(subCls.title()),
							Messages.get(WndChooseSubclass.this, "are_you_sure"),
							Messages.get(WndChooseSubclass.this, "yes"),
							Messages.get(WndChooseSubclass.this, "no")){
						{
							optionControlId(0, "selection.subclass.confirm");
							optionControlId(1, "selection.subclass.decline");
						}

						@Override
						protected boolean optionCurrent(int index) {
							return index != 0 || choiceCurrent(subCls);
						}

						@Override
						protected void onSelect(int index) {
							if (index == 0 && choiceCurrent(subCls)){
								WndChooseSubclass.this.hide();
								tome.choose(hero, subCls);
							}
						}
					});
				}
			};
			btnCls.agentMinControlId("selection.subclass.choose." + subCls.name());
			options.put(btnCls, subCls);
			btnCls.leftJustify = true;
			btnCls.multiline = true;
			btnCls.setSize(WIDTH-20, btnCls.reqHeight()+2);
			btnCls.setRect( 0, pos, WIDTH-20, btnCls.reqHeight()+2);
			add( btnCls );

			IconButton clsInfo = new IconButton(Icons.get(Icons.INFO)){
				@Override
				public String agentMinControlText() {
					return Messages.titleCase(subCls.title());
				}

				@Override
				protected void onClick() {
					if (choiceCurrent(subCls)) {
						GameScene.show(new WndInfoSubclass.MaskPreview(HeroRandomizer.talentClass(hero), subCls));
					}
				}
			};
			clsInfo.agentMinControlId("selection.subclass.info." + subCls.name());
			options.put(clsInfo, subCls);
			clsInfo.setRect(WIDTH-20, btnCls.top() + (btnCls.height()-20)/2, 20, 20);
			add(clsInfo);

			pos = btnCls.bottom() + GAP;
		}

		RedButton btnCancel = new RedButton( Messages.get(this, "cancel") ) {
			@Override
			protected void onClick() {
				hide();
			}
		};
		btnCancel.agentMinControlId("selection.subclass.cancel");
		options.put(btnCancel, null);
		btnCancel.setRect( 0, pos, WIDTH, 18 );
		add( btnCancel );
		
		resize( WIDTH, (int)btnCancel.bottom() );
	}
}
