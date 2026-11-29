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

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.TerrainFeaturesTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.Archs;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TitleBackground;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.SparseArray;
import com.watabou.utils.RectF;

public class JournalScene extends PixelScene {

	public static final int WIDTH_P     = 126;
	public static final int WIDTH_L     = 216;
	private static final String[] TAB_IDS = {"badges", "catalog", "guide", "alchemy", "dictionary"};

	private static int lastIDX = 0;
	private int displayedTab;
	private Component page;

	public Component agentMinCliPage() { return page; }

	public String agentMinCliSelectedTabId() { return "journal.tab." + TAB_IDS[displayedTab]; }

	public boolean agentMinCliOwns(Window window) {
		if (page instanceof WndJournal.BadgesTab) return ((WndJournal.BadgesTab) page).agentMinCliOwns(window);
		if (page instanceof WndJournal.CatalogTab) return ((WndJournal.CatalogTab) page).agentMinCliOwns(window);
		if (page instanceof WndJournal.GuideTab) return ((WndJournal.GuideTab) page).agentMinCliOwns(window);
		if (page instanceof WndJournal.AlchemyTab) return ((WndJournal.AlchemyTab) page).agentMinCliOwns(window);
		return page instanceof WndJournal.DictionaryTab && ((WndJournal.DictionaryTab) page).agentMinCliOwns(window);
	}

	public void agentMinCliBack() { onBackPressed(); }

	private abstract static class JournalTabButton extends StyledButton {
		JournalTabButton() { super(Chrome.Type.GREY_BUTTON_TR, ""); }

		@Override public String agentMinControlText() { return hoverText(); }
	}

	@Override
	public void create() {

		super.create();
        int w = Camera.main.width;
        int h = Camera.main.height;
        TitleBackground BG = new TitleBackground(w, h);
        RectF insets = getCommonInsets();
        w -= (int) (insets.left + insets.right);
        h -= (int) (insets.top + insets.bottom);



		Dungeon.hero = null;
		Badges.loadGlobal();
		Journal.loadGlobal();

		Potion.clearColors();
		Scroll.clearLabels();
		Ring.clearGems();
		Wand.clearKnownTypes();


		//need to re-initialize the texture here, as it may be invalid
		new TerrainFeaturesTilemap(new SparseArray<>(), new SparseArray<>());

		Music.INSTANCE.playTracks(
				new String[]{Assets.Music.THEME_1, Assets.Music.THEME_2},
				new float[]{1, 1},
				false);

		uiCamera.visible = false;



		float top = insets.top + 20;

		IconTitle title = new IconTitle( Icons.JOURNAL.get(), Messages.get(this, "title") );
		title.setSize(200, 0);
		title.setPos(
				insets.left + (w - title.reqWidth()) / 2f,
				insets.top + (20 - title.height()) / 2f
		);
		align(title);
		add(title);

		NinePatch panel = Chrome.get(Chrome.Type.TOAST);

		int pw = (landscape() ? WIDTH_L : WIDTH_P) + panel.marginHor();
		int ph = h - 50 + panel.marginVer();

		panel.size(pw, ph);
		panel.x = insets.left + (w - pw) / 2f;
		panel.y = top;
		add(panel);

		displayedTab = lastIDX;
		switch (displayedTab){
			case 0: default:
				WndJournal.BadgesTab badges = new WndJournal.BadgesTab();
				page = badges;
				add(badges);
				badges.setRect(panel.x + panel.marginLeft(),
						panel.y + panel.marginTop(),
						panel.width() - panel.marginHor(),
						panel.height() - panel.marginVer());
				break;
			case 1:
				WndJournal.CatalogTab catalog = new WndJournal.CatalogTab();
				page = catalog;
				add(catalog);
				catalog.setRect(panel.x + panel.marginLeft(),
						panel.y + panel.marginTop(),
						panel.width() - panel.marginHor(),
						panel.height() - panel.marginVer());
				catalog.updateList(true);
				break;
			case 2:
				WndJournal.GuideTab guidebook = new WndJournal.GuideTab();
				page = guidebook;
				add(guidebook);
				guidebook.setRect(panel.x + panel.marginLeft(),
						panel.y + panel.marginTop(),
						panel.width() - panel.marginHor(),
						panel.height() - panel.marginVer());
				guidebook.updateList();
				break;
			case 3:
				WndJournal.AlchemyTab alchemy = new WndJournal.AlchemyTab();
				page = alchemy;
				add(alchemy);
				alchemy.setRect(panel.x + panel.marginLeft(),
						panel.y + panel.marginTop(),
						panel.width() - panel.marginHor(),
						panel.height() - panel.marginVer());
				break;
			case 4:
				WndJournal.DictionaryTab dictionary = new WndJournal.DictionaryTab();
				page = dictionary;
				add(dictionary);
				dictionary.setRect(panel.x + panel.marginLeft(),
						panel.y + panel.marginTop(),
						panel.width() - panel.marginHor(),
						panel.height() - panel.marginVer());
				dictionary.updateList();
				break;
		}

		float tabWidth = pw / (float) TAB_IDS.length + 1.5f;

		StyledButton btnBadges = new JournalTabButton(){
			@Override
			protected void onClick() {
				if (lastIDX != 0) {
					lastIDX = 0;
				}
				ShatteredPixelDungeon.seamlessResetScene();
				super.onClick();
			}

			@Override
			protected String hoverText() {
				return Messages.get(WndJournal.BadgesTab.class, "title");
			}
		};
		btnBadges.icon(Icons.BADGES.get());
		btnBadges.agentMinControlId("journal.tab." + TAB_IDS[0]);
		btnBadges.setRect(panel.x, panel.y + ph - 3, tabWidth, lastIDX == 0 ? 25 : 20);
		align(btnBadges);
		if (lastIDX != 0) btnBadges.icon().brightness(0.6f);
		addToBack(btnBadges);

		StyledButton btnCatalog = new JournalTabButton(){
			@Override
			protected void onClick() {
				if (lastIDX != 1) {
					lastIDX = 1;
				}
				ShatteredPixelDungeon.seamlessResetScene();
				super.onClick();
			}
			@Override
			protected String hoverText() {
				return Messages.get(WndJournal.CatalogTab.class, "title");
			}
		};
		btnCatalog.icon(Icons.CATALOG.get());
		btnCatalog.agentMinControlId("journal.tab." + TAB_IDS[1]);
		btnCatalog.setRect(btnBadges.right()-2, btnBadges.top(), tabWidth, lastIDX == 1 ? 25 : 20);
		align(btnCatalog);
		if (lastIDX != 1) btnCatalog.icon().brightness(0.6f);
		addToBack(btnCatalog);

		StyledButton btnGuide = new JournalTabButton(){
			@Override
			protected void onClick() {
				if (lastIDX != 2) {
					lastIDX = 2;
				}
				ShatteredPixelDungeon.seamlessResetScene();
				super.onClick();
			}
			@Override
			protected String hoverText() {
				return Messages.get(WndJournal.GuideTab.class, "title");
			}
		};
		btnGuide.icon(new ItemSprite(ItemSpriteSheet.MASTERY));
		btnGuide.agentMinControlId("journal.tab." + TAB_IDS[2]);
		btnGuide.setRect(btnCatalog.right()-2, btnBadges.top(), tabWidth, lastIDX == 2 ? 25 : 20);
		align(btnGuide);
		if (lastIDX != 2) btnGuide.icon().brightness(0.6f);
		addToBack(btnGuide);

		StyledButton btnAlchemy = new JournalTabButton(){
			@Override
			protected void onClick() {
				if (lastIDX != 3) {
					lastIDX = 3;
				}
				ShatteredPixelDungeon.seamlessResetScene();
				super.onClick();
			}
			@Override
			protected String hoverText() {
				return Messages.get(WndJournal.AlchemyTab.class, "title");
			}
		};
		btnAlchemy.icon(Icons.ALCHEMY.get());
		btnAlchemy.agentMinControlId("journal.tab." + TAB_IDS[3]);
		btnAlchemy.setRect(btnGuide.right()-2, btnBadges.top(), tabWidth, lastIDX == 3 ? 25 : 20);
		align(btnAlchemy);
		if (lastIDX != 3) btnAlchemy.icon().brightness(0.6f);
		addToBack(btnAlchemy);

		StyledButton btnDictionary = new JournalTabButton(){
			@Override
			protected void onClick() {
				if (lastIDX != 4) {
					lastIDX = 4;
				}
				ShatteredPixelDungeon.seamlessResetScene();
				super.onClick();
			}

			@Override
			protected String hoverText() {
				return Messages.get(WndJournal.DictionaryTab.class, "title");
			}
		};
		btnDictionary.icon(new ItemSprite(ItemSpriteSheet.GUIDE_PAGE));
		btnDictionary.agentMinControlId("journal.tab." + TAB_IDS[4]);
		btnDictionary.setRect(btnAlchemy.right()-2, btnBadges.top(), tabWidth, lastIDX == 4 ? 25 : 20);
		align(btnDictionary);
		if (lastIDX != 4) btnDictionary.icon().brightness(0.6f);
		addToBack(btnDictionary);

		//Archs archs = new Archs();
		//archs.setSize( w, h );
		//addToBack( archs );


		ExitButton btnExit = new ExitButton();
		btnExit.agentMinControlId("journal.exit");
		btnExit.setPos(Camera.main.width - insets.right - btnExit.width(), insets.top);
		add( btnExit );
        addToBack(BG);

		fadeIn();

	}

	@Override
	public void destroy() {

		Badges.saveGlobal();

		super.destroy();
	}

	@Override
	protected void onBackPressed() {
		ShatteredPixelDungeon.switchNoFade( TitleScene.class );
	}

}
