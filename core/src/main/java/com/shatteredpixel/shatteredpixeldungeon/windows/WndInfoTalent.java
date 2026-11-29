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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.watabou.utils.Callback;

public class WndInfoTalent extends Window {

	private static final float GAP	= 2;

	private static final int WIDTH = 120;
	private Button agentMinCliButton;
	private TalentButtonCallback agentMinCliCallback;
	private final boolean agentMinCliReadOnly;
	private Window agentMinCliHeroOwner;

	public void agentMinCliHeroOwner(Window owner) {
		agentMinCliHeroOwner = owner;
	}

	public boolean agentMinCliBelongsTo(Window owner) {
		return owner != null && owner == agentMinCliHeroOwner;
	}

	public WndInfoTalent(Talent talent, int points, TalentButtonCallback buttonCallback){
		this(talent, points, buttonCallback, false);
	}

	public WndInfoTalent(Talent talent, int points, TalentButtonCallback buttonCallback, boolean agentMinCliReadOnly){
		super();
		this.agentMinCliReadOnly = agentMinCliReadOnly && buttonCallback == null;

		IconTitle titlebar = new IconTitle();

		titlebar.icon( new TalentIcon( talent ) );
		String title = Messages.titleCase(talent.title());
		if (points > 0){
			title += " +" + points;
		}
		titlebar.label( title, Window.TITLE_COLOR );
		titlebar.setRect( 0, 0, WIDTH, 0 );
		add( titlebar );

		RenderedTextBlock txtInfo = PixelScene.renderTextBlock(
				description(Dungeon.hero, talent, buttonCallback != null && buttonCallback.metamorphDesc()), 6);
		txtInfo.maxWidth(WIDTH);
		txtInfo.setPos(titlebar.left(), titlebar.bottom() + 2*GAP);
		add( txtInfo );
		resize( WIDTH, (int)(txtInfo.bottom() + GAP) );

		if (buttonCallback != null) {
			agentMinCliCallback = buttonCallback;
			RedButton button = new RedButton( buttonCallback.prompt() ) {
				@Override
				protected void onClick() {
					if (buttonCallback.agentMinCliControlId() != null && !buttonCallback.agentMinCliEnabled()) return;
					super.onClick();
					hide();
					buttonCallback.call();
				}
			};
			agentMinCliButton = button;
			String controlId = buttonCallback.agentMinCliControlId();
			if (controlId != null) button.agentMinControlId(controlId);
			button.icon(Icons.get(Icons.TALENT));
			button.setRect(0, txtInfo.bottom() + 2*GAP, WIDTH, 18);
			add(button);
			resize( WIDTH, (int)button.bottom()+1 );
		}

	}

	public static String description(Hero hero, Talent talent, boolean previewReplacement) {
		boolean metamorphed = previewReplacement || hero != null && (hero.metamorphedTalents.containsValue(talent)
				|| HeroRandomizer.randomInitialTalentNeedsMetaDesc(hero, talent));
		if (hero != null && hero.randomMode && HeroRandomizer.nativeClassTalent(hero.heroClass, talent)) {
			metamorphed = false;
		}
		return talent.desc(metamorphed);
	}

	public boolean agentMinCliSupported() {
		return agentMinCliReadOnly || agentMinCliButton != null && agentMinCliButton.agentMinControlId() != null;
	}

	public Button[] agentMinCliOptionButtons() {
		return agentMinCliButton == null ? new Button[0] : new Button[]{agentMinCliButton};
	}

	public boolean agentMinCliOptionEnabled(Button button) {
		return button != null && button == agentMinCliButton && agentMinCliSupported() && agentMinCliCallback.agentMinCliEnabled();
	}

	public static abstract class TalentButtonCallback implements Callback {
		public String agentMinCliControlId() { return null; }
		public boolean agentMinCliEnabled() { return false; }

		public abstract String prompt();

		public boolean metamorphDesc(){
			return false;
		}

	}

}
