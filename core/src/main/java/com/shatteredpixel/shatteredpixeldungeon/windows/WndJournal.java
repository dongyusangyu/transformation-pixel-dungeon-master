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

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalSpire;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Pylon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.quest.vault.VaultBossElemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.BlacksmithBossMob;
import com.shatteredpixel.shatteredpixeldungeon.custom.dict.DictionaryPane;
import com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder.SeedFindScene;
import com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder.SeedFinder;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.SpecialPackage;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.InstructionTool;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.treasures.Treasures;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SprayGun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Tatteki;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RitualDagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.OracleTerminal;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.journal.InternalCatalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.journal.TalentCatalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RatSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.TerrainFeaturesTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.AgentMinMenuRow;
import com.shatteredpixel.shatteredpixeldungeon.ui.BadgesGrid;
import com.shatteredpixel.shatteredpixeldungeon.ui.BadgesList;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.CustomNoteButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickRecipe;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingGridPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingListPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentsPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.GameMath;
import com.watabou.utils.RectF;
import com.watabou.utils.Reflection;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;

import javax.swing.Icon;

public class WndJournal extends WndTabbed {
	
	public static final int WIDTH_P     = 126;
	public static final int HEIGHT_P    = 180;
	
	public static final int WIDTH_L     = 216;
	public static final int HEIGHT_L    = 130;
	
	private static final int ITEM_HEIGHT	= 18;
	
	private GuideTab guideTab;
	private AlchemyTab alchemyTab;
	private NotesTab notesTab;
	private CatalogTab catalogTab;
	private BadgesTab badgesTab;
	private DictionaryTab dictionaryTab;

	private boolean guideLoaded;
	private boolean notesLoaded;
	private boolean catalogLoaded;
	private boolean badgesLoaded;
	private boolean dictionaryLoaded;
	
	public static final int DICTIONARY_TAB_INDEX = 5;
	public static int last_index = 0;
	private static WndJournal INSTANCE = null;
	public WndJournal(){
		if (INSTANCE != null){
			INSTANCE.hide();
		}
		
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		int height = PixelScene.landscape() ? HEIGHT_L : HEIGHT_P;
		
		resize(width, height);
		
		guideTab = new GuideTab();
		add(guideTab);
		guideTab.setRect(0, 0, width, height);
		
		alchemyTab = new AlchemyTab();
		add(alchemyTab);
		alchemyTab.setRect(0, 0, width, height);
		
		notesTab = new NotesTab();
		add(notesTab);
		notesTab.setRect(0, 0, width, height);
		
		catalogTab = new CatalogTab();
		add(catalogTab);
		catalogTab.setRect(0, 0, width, height);

		badgesTab = new BadgesTab();
		add(badgesTab);
		badgesTab.setRect(0, 0, width, height);

		dictionaryTab = new DictionaryTab();
		add(dictionaryTab);
		dictionaryTab.setRect(0, 0, width, height);
		
		Tab[] tabs = {
				new IconTab( Icons.JOURNAL.get() ) {
					protected void select( boolean value ) {
						super.select( value );
						notesTab.active = notesTab.visible = value;
						if (value) {
							ensureNotesLoaded();
							last_index = 0;
						}
					}

					@Override
					protected String hoverText() {
						return Messages.get(notesTab, "title");
					}
				},
				new IconTab( new ItemSprite(ItemSpriteSheet.MASTERY, null) ) {
					protected void select( boolean value ) {
						super.select( value );
						guideTab.active = guideTab.visible = value;
						if (value) {
							ensureGuideLoaded();
							last_index = 1;
						}
					}

					@Override
					protected String hoverText() {
						return Messages.get(guideTab, "title");
					}
				},
				new IconTab( Icons.ALCHEMY.get() ) {
					protected void select( boolean value ) {
						super.select( value );
						alchemyTab.active = alchemyTab.visible = value;
						if (value) last_index = 2;
					}

					@Override
					protected String hoverText() {
						return Messages.get(alchemyTab, "title");
					}
				},
				new IconTab( Icons.CATALOG.get() ) {
					protected void select( boolean value ) {
						super.select( value );
						catalogTab.active = catalogTab.visible = value;
						if (value) {
							ensureCatalogLoaded();
							last_index = 3;
						}
					}

					@Override
					protected String hoverText() {
						return Messages.get(catalogTab, "title");
					}
				},
				new IconTab( Icons.BADGES.get() ) {
					protected void select( boolean value ) {
						super.select( value );
						badgesTab.active = badgesTab.visible = value;
						if (value) {
							ensureBadgesLoaded();
							last_index = 4;
						}
					}

					@Override
					protected String hoverText() {
						return Messages.get(badgesTab, "title");
					}
				},
				new IconTab( new ItemSprite(ItemSpriteSheet.GUIDE_PAGE, null) ) {
					protected void select( boolean value ) {
						super.select( value );
						dictionaryTab.active = dictionaryTab.visible = value;
						if (value) {
							ensureDictionaryLoaded();
							last_index = DICTIONARY_TAB_INDEX;
						}
					}

					@Override
					protected String hoverText() {
						return Messages.get("windows.wndjournal$dictionarytab.title");
					}
				}
		};

		String[] tabIds = {"notes", "guide", "alchemy", "catalog", "badges", "dictionary"};
		for (int i = 0; i < tabs.length; i++) {
			tabs[i].agentMinControlId("journal.tab." + tabIds[i]);
			add( tabs[i] );
		}
		
		layoutTabs();
		
		select(Math.max(0, Math.min(last_index, tabs.length - 1)));
		INSTANCE = this;
	}

	public static WndJournal dictionaryPage(){
		last_index = DICTIONARY_TAB_INDEX;
		return new WndJournal();
	}

	public DictionaryPane agentMinCliDictionaryPane() {
		return dictionaryTab;
	}

	public GuideTab agentMinCliGuideTab() {
		return guideTab;
	}

	public NotesTab agentMinCliNotesTab() { return notesTab; }
	public AlchemyTab agentMinCliAlchemyTab() { return alchemyTab; }
	public CatalogTab agentMinCliCatalogTab() { return catalogTab; }
	public BadgesTab agentMinCliBadgesTab() { return badgesTab; }

	public ScrollPane agentMinCliScrollPane() {
		if (guideTab.isVisible()) return guideTab.agentMinCliScrollPane();
		if (notesTab.isVisible()) return notesTab.agentMinCliScrollPane();
		if (alchemyTab.isVisible()) return alchemyTab.agentMinCliScrollPane();
		if (catalogTab.isVisible()) return catalogTab.grid;
		if (badgesTab.isVisible() && badgesTab.agentMinCliActiveBadges() instanceof ScrollPane) {
			return (ScrollPane) badgesTab.agentMinCliActiveBadges();
		}
		return dictionaryTab.isVisible() ? dictionaryTab.agentMinCliScrollPane() : null;
	}

	public boolean agentMinCliOwns(Window window) {
		return guideTab.agentMinCliOwns(window) || notesTab.agentMinCliOwns(window)
				|| alchemyTab.agentMinCliOwns(window) || dictionaryTab.agentMinCliOwns(window)
				|| catalogTab.agentMinCliOwns(window) || badgesTab.agentMinCliOwns(window);
	}

	public void showCustomNote(Notes.CustomRecord record) {
		notesTab.openDetail = new CustomNoteButton.CustomNoteWindow(record, this);
		GameScene.show(notesTab.openDetail);
	}

	private void ensureGuideLoaded(){
		if (!guideLoaded){
			guideTab.updateList();
			guideLoaded = true;
		}
	}

	private void ensureNotesLoaded(){
		if (!notesLoaded){
			notesTab.updateList();
			notesLoaded = true;
		}
	}

	private void ensureCatalogLoaded(){
		if (!catalogLoaded){
			catalogTab.updateList(true);
			catalogLoaded = true;
		}
	}

	private void ensureBadgesLoaded(){
		if (!badgesLoaded){
			badgesTab.updateList();
			badgesLoaded = true;
		}
	}

	private void ensureDictionaryLoaded(){
		if (!dictionaryLoaded){
			dictionaryTab.updateList();
			dictionaryLoaded = true;
		}
	}

	@Override
	public boolean onSignal(KeyEvent event) {
		if (event.pressed && KeyBindings.getActionForKey( event ) == SPDAction.JOURNAL) {
			onBackPressed();
			return true;
		} else {
			return super.onSignal(event);
		}
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		guideTab.layout();
		alchemyTab.layout();
		notesTab.layout();
		catalogTab.layout();
		badgesTab.layout();
		dictionaryTab.layout();

	}

	public static class DictionaryTab extends DictionaryPane {
	}
	
	public static class GuideTab extends Component {

		private ScrollingListPane list;
		private WndStory openStory;
		
		@Override
		protected void createChildren() {
			list = new ScrollingListPane();
			add( list );
		}
		
		@Override
		protected void layout() {
			super.layout();
			list.setRect( x, y, width, height);
		}
		
		public void updateList(){
			list.addTitle(Document.ADVENTURERS_GUIDE.title());

			for (String page : Document.ADVENTURERS_GUIDE.pageNames()){
				boolean found = Document.ADVENTURERS_GUIDE.isPageFound(page);
				GuidePage item = new GuidePage(page, found);
				if (!found){
					item.hardlight(0x999999);
					item.hardlightIcon(0x999999);
				}
				list.addItem(item);
			}

			list.setRect(x, y, width, height);
		}

		public ScrollPane agentMinCliScrollPane() {
			return list;
		}

		public boolean agentMinCliOwns(Window window) {
			return window != null && isVisible() && window == openStory;
		}

		public ArrayList<GuidePage> agentMinCliVisiblePages() {
			ArrayList<GuidePage> rows = new ArrayList<>();
			if (isVisible()) {
				for (Gizmo child : list.content().members) {
					if (child instanceof GuidePage && ((GuidePage) child).agentMinCliAvailable()) rows.add((GuidePage) child);
				}
			}
			return rows;
		}

		public final class GuidePage extends ScrollingListPane.ListItem implements AgentMinMenuRow {
			private final String page;
			private final boolean discovered;

			private GuidePage(String page, boolean discovered) {
				super(Document.ADVENTURERS_GUIDE.pageSprite(page), Messages.titleCase(discovered
						? Document.ADVENTURERS_GUIDE.pageTitle(page) : Messages.get(GuideTab.this, "missing")));
				this.page = page;
				this.discovered = discovered;
			}

			private boolean canRead() {
				return discovered && Document.ADVENTURERS_GUIDE.isPageFound(page);
			}

			@Override public boolean onClick(float x, float y) {
				if (!inside(x, y) || !canRead()) return false;
				open();
				return true;
			}

			@Override public String agentMinCliId() { return "journal.guide.page." + page; }
			@Override public String agentMinCliText() { return label.text(); }
			@Override public boolean agentMinCliAvailable() {
				return exists && parent == list.content() && isVisible() && isActive() && canRead() && list.content().camera != null
						&& top() >= list.content().camera.scroll.y
						&& bottom() <= list.content().camera.scroll.y + list.content().camera.height;
			}

			@Override public void agentMinCliOpen() {
				if (!agentMinCliAvailable()) throw new IllegalStateException("CONTROL_UNAVAILABLE");
				open();
			}

			private void open() {
				Document guide = Document.ADVENTURERS_GUIDE;
				openStory = new WndStory(guide.pageSprite(page), guide.pageTitle(page), guide.pageBody(page));
				ShatteredPixelDungeon.scene().addToFront(openStory);
				guide.readPage(page);
			}
		}

	}
	
	public static class AlchemyTab extends Component {

		public void moveKeepingScroll(float x, float y) {
			saveScrollPosition();
			setPos(x, y);
		}
		
		private RedButton[] pageButtons;
		private static final int NUM_BUTTONS = 10;
		
		private static final int[] sprites = {
				ItemSpriteSheet.SEED_HOLDER,
				ItemSpriteSheet.STONE_HOLDER,
				ItemSpriteSheet.FOOD_HOLDER,
				ItemSpriteSheet.POTION_HOLDER,
				ItemSpriteSheet.SCROLL_HOLDER,
				ItemSpriteSheet.BOMB_HOLDER,
				ItemSpriteSheet.MISSILE_HOLDER,
				ItemSpriteSheet.ELIXIR_HOLDER,
				ItemSpriteSheet.SPELL_HOLDER,
				ItemSpriteSheet.WEAPON_HOLDER
		};
		
		public static int currentPageIdx   = 0;
		private static float[] scrollPositions = new float[NUM_BUTTONS];
		
		private IconTitle title;
		private RenderedTextBlock body;
		
		private ScrollPane list;
		private ArrayList<QuickRecipe> recipes = new ArrayList<>();
		private int displayedPage = -1;

		public ScrollPane agentMinCliScrollPane() { return agentMinCliPageVisible() ? list : null; }
		public Gizmo agentMinCliTitlebar() { return agentMinCliPageVisible() ? title : null; }
		public Gizmo agentMinCliBody() { return agentMinCliPageVisible() ? body : null; }
		public String agentMinCliPageTitle() {
			return agentMinCliPageVisible() ? Document.ALCHEMY_GUIDE.pageTitle(displayedPage) : "";
		}
		public String agentMinCliPageText() { return agentMinCliPageVisible() ? body.text() : ""; }

		private boolean agentMinCliPageVisible() {
			return isVisible() && displayedPage == currentPageIdx && displayedPage >= 0
					&& Document.ALCHEMY_GUIDE.isPageFound(displayedPage);
		}

		public ArrayList<QuickRecipe> agentMinCliVisibleRecipes() {
			ArrayList<QuickRecipe> visible = new ArrayList<>();
			if (agentMinCliPageVisible()) {
				for (QuickRecipe recipe : recipes) if (list.agentMinCliFullyShows(recipe)) visible.add(recipe);
			}
			return visible;
		}

		public void agentMinCliAddButtons(ArrayList<Button> buttons) {
			if (!isVisible() || !isActive()) return;
			for (int page = 0; page < pageButtons.length; page++) {
				if (Document.ALCHEMY_GUIDE.isPageFound(page) && pageButtons[page].agentMinControlId() != null) {
					buttons.add(pageButtons[page]);
				}
			}
			for (QuickRecipe recipe : agentMinCliVisibleRecipes()) recipe.agentMinCliAddButtons(buttons);
		}

		public boolean agentMinCliOwns(Window window) {
			for (QuickRecipe recipe : recipes) if (recipe.agentMinCliOwns(window)) return true;
			return false;
		}
		
		@Override
		protected void createChildren() {
			pageButtons = new RedButton[NUM_BUTTONS];
			for (int i = 0; i < NUM_BUTTONS; i++){
				final int idx = i;
				pageButtons[i] = new RedButton( "" ){
					@Override
					protected void onClick() {
						saveScrollPosition();
						currentPageIdx = idx;
						updateList();
					}

					@Override
					public String agentMinControlText() {
						return Document.ALCHEMY_GUIDE.isPageFound(idx) ? Document.ALCHEMY_GUIDE.pageTitle(idx) : "";
					}
				};
				if (Document.ALCHEMY_GUIDE.isPageFound(i)) {
					pageButtons[i].agentMinControlId("journal.alchemy.page." + i);
					pageButtons[i].icon(new ItemSprite(sprites[i], null));
				} else {
					pageButtons[i].icon(new ItemSprite(ItemSpriteSheet.SOMETHING, null));
					pageButtons[i].enable(false);
				}
				add( pageButtons[i] );
			}
			
			title = new IconTitle();
			title.icon( new ItemSprite(ItemSpriteSheet.ALCH_PAGE));
			title.visible = false;

			body = PixelScene.renderTextBlock(6);
			
			list = new ScrollPane(new Component());
			add(list);
		}
		
		@Override
		protected void layout() {
			super.layout();

			int buttonsPerRow = width() >= 180 ? NUM_BUTTONS : 5;
			float buttonWidth = width() / buttonsPerRow;
			for (int i = 0; i < NUM_BUTTONS; i++) {
				pageButtons[i].setRect(
						x + (i % buttonsPerRow) * buttonWidth,
						y + (i / buttonsPerRow) * ITEM_HEIGHT,
						buttonWidth, ITEM_HEIGHT);
				PixelScene.align(pageButtons[i]);
			}
			
			list.setRect(x, pageButtons[NUM_BUTTONS-1].bottom() + 1, width,
					height - pageButtons[NUM_BUTTONS-1].bottom() + y - 1);
			
			updateList();
		}

		private void saveScrollPosition() {
			if (list != null && currentPageIdx >= 0 && currentPageIdx < scrollPositions.length) {
				scrollPositions[currentPageIdx] = list.content().camera.scroll.y;
			}
		}
		
		public void updateList() {

			if (currentPageIdx != -1 && !Document.ALCHEMY_GUIDE.isPageFound(currentPageIdx)){
				currentPageIdx = -1;
			}

			for (int i = 0; i < NUM_BUTTONS; i++) {
				if (i == currentPageIdx) {
					pageButtons[i].icon().color(TITLE_COLOR);
				} else {
					pageButtons[i].icon().resetColor();
				}
			}
			
			if (currentPageIdx == -1){
				displayedPage = -1;
				return;
			}
			
			for (QuickRecipe r : recipes){
				if (r != null) {
					r.killAndErase();
					r.destroy();
				}
			}
			recipes.clear();
			
			Component content = list.content();
			
			content.clear();
			
			title.visible = true;
			title.label(Document.ALCHEMY_GUIDE.pageTitle(currentPageIdx));
			title.setRect(0, 0, width(), 10);
			content.add(title);
			
			body.maxWidth((int)width());
			body.text(Document.ALCHEMY_GUIDE.pageBody(currentPageIdx));
			body.setPos(0, title.bottom());
			content.add(body);

			Document.ALCHEMY_GUIDE.readPage(currentPageIdx);
			
			ArrayList<QuickRecipe> toAdd = QuickRecipe.getRecipes(currentPageIdx);
			
			float left;
			float top = body.bottom()+2;
			int w;
			ArrayList<QuickRecipe> toAddThisRow = new ArrayList<>();
			while (!toAdd.isEmpty()){
				if (toAdd.get(0) == null){
					toAdd.remove(0);
					top += 6;
				}
				
				w = 0;
				while(!toAdd.isEmpty() && toAdd.get(0) != null
						&& (toAddThisRow.isEmpty() || w + toAdd.get(0).width() <= width())){
					QuickRecipe next = toAdd.remove(0);
					toAddThisRow.add(next);
					w += next.width();
				}
				
				float spacing = (width() - w)/(toAddThisRow.size() + 1);
				left = spacing;
				while (!toAddThisRow.isEmpty()){
					QuickRecipe r = toAddThisRow.remove(0);
					r.setPos(left, top);
					left += r.width() + spacing;
					if (!toAddThisRow.isEmpty()) {
						ColorBlock spacer = new ColorBlock(1, 16, 0xFF222222);
						spacer.y = top;
						spacer.x = left - spacing / 2 - 0.5f;
						PixelScene.align(spacer);
						content.add(spacer);
					}
					r.agentMinCliTag(currentPageIdx, recipes.size());
					recipes.add(r);
					content.add(r);
				}
				
				if (!toAdd.isEmpty() && toAdd.get(0) == null){
					toAdd.remove(0);
				}
				
				if (!toAdd.isEmpty() && toAdd.get(0) != null) {
					ColorBlock spacer = new ColorBlock(width(), 1, 0xFF222222);
					spacer.y = top + 16;
					spacer.x = 0;
					content.add(spacer);
				}
				top += 17;
				toAddThisRow.clear();
			}
			top -= 1;
			content.setSize(width(), Math.max(top, list.height()));
			list.setSize(list.width(), list.height());
			list.scrollTo(0, scrollPositions[currentPageIdx]);
			displayedPage = currentPageIdx;
		}
	}
	
	static ArrayList<Integer> recentTowerNoteFloors(int deepestFloor) {
		ArrayList<Integer> floors = new ArrayList<>();
		if (deepestFloor <= 0) return floors;
		int firstFloor = Math.max(1, deepestFloor - 19);
		for (int floor = deepestFloor; floor >= firstFloor; floor--) floors.add(floor);
		return floors;
	}

	public final class NotesTab extends Component {
		
		private ScrollingGridPane grid;
		private CustomNoteButton custom;
		private final ArrayList<NoteRow> rows = new ArrayList<>();
		private Window openDetail;

		public ScrollPane agentMinCliScrollPane() { return grid; }
		public boolean agentMinCliOwns(Window window) {
			return window != null && isVisible() && (window == openDetail
					|| custom != null && custom.agentMinCliOwns(window)
					|| openDetail instanceof CustomNoteButton.CustomNoteWindow
						&& ((CustomNoteButton.CustomNoteWindow) openDetail).agentMinCliOwns(window));
		}

		public CustomNoteButton agentMinCliAddButton() {
			return grid.agentMinCliFullyShows(custom) ? custom : null;
		}

		public ArrayList<NoteRow> agentMinCliVisibleRows() {
			ArrayList<NoteRow> visible = new ArrayList<>();
			for (NoteRow row : rows) if (row.agentMinCliAvailable()) visible.add(row);
			return visible;
		}
		
		@Override
		protected void createChildren() {
			grid = new ScrollingGridPane();
			add(grid);
		}
		
		@Override
		protected void layout() {
			super.layout();
			grid.setRect( x, y, width, height);
		}
		
		private void updateList(){

			grid.addHeader("_" + Messages.get(this, "title") + "_", 9, true);

			grid.addHeader(Messages.get(this, "desc"), 6, true);

			ArrayList<Notes.CustomRecord> customRecs = Notes.getRecords(Notes.CustomRecord.class);

			if (!customRecs.isEmpty()){
				grid.addHeader("_" + Messages.get(this, "custom_notes") + "_ (" + customRecs.size() + "/" + Notes.customRecordLimit() + ")");

				for (Notes.CustomRecord rec : customRecs){
					addRecord(rec, "journal.notes.custom.");
				}
			}

			for (int i = Statistics.deepestFloor; i > 0; i--){
				ArrayList<Notes.Record> recs = Notes.getRecords(i);
				recs.removeIf(rec -> rec.branch() == TowerLevel.BRANCH);
				addFloorRecords(Messages.get(this, "floor_header", i),
						recs, Dungeon.branch == 0 && i == Dungeon.depth);
			}

			for (int i : recentTowerNoteFloors(Statistics.deepestTowerFloor)){
				addFloorRecords(Dungeon.displayDepthLabel(i, TowerLevel.BRANCH),
						Notes.getRecords(i, TowerLevel.BRANCH),
						Dungeon.branch == TowerLevel.BRANCH && i == Dungeon.depth);
			}

			custom = new CustomNoteButton();
			grid.content().add(custom);
			custom.setPos(width-custom.width()-1, 0);

			grid.setRect(x, y, width, height);

		}

		private void addFloorRecords(String header,
				ArrayList<Notes.Record> records, boolean currentFloor){
			grid.addHeader(currentFloor ? "_" + header + "_" : header);
			for (Notes.Record rec : records){
				addRecord(rec, "journal.notes.floor." + rec.branch() + "." + rec.depth() + ".");
			}
		}

		private void addRecord(Notes.Record record, String prefix) {
			NoteRow row = new NoteRow(record, prefix + rows.size());
			Visual secondIcon = record.secondIcon();
			if (secondIcon != null) row.addSecondIcon(secondIcon);
			rows.add(row);
			grid.addItem(row);
		}

		public final class NoteRow extends ScrollingGridPane.GridItem implements AgentMinMenuRow {
			private final Notes.Record record;
			private final String id;

			private NoteRow(Notes.Record record, String id) {
				super(record.icon());
				this.record = record;
				this.id = id;
			}

			@Override public boolean onClick(float x, float y) {
				if (!inside(x, y)) return false;
				open();
				return true;
			}

			@Override public String agentMinCliId() { return id; }
			@Override public String agentMinCliText() { return record.title(); }
			@Override public boolean agentMinCliAvailable() { return grid.agentMinCliFullyShows(this); }
			@Override public void agentMinCliOpen() {
				if (!agentMinCliAvailable()) throw new IllegalStateException("CONTROL_UNAVAILABLE");
				open();
			}

			private void open() {
				if (record instanceof Notes.CustomRecord) {
					showCustomNote((Notes.CustomRecord) record);
				} else {
					openDetail = new WndJournalItem(record.icon(), Messages.titleCase(record.title()), record.desc());
					GameScene.show(openDetail);
				}
			}
		}
		
	}
	
	public static class CatalogTab extends Component{
		
		private RedButton[] itemButtons;
		private static final int NUM_BUTTONS = 5;

		public static int currentItemIdx   = 0;

		public static int lastItemIdx   = -1;

		private static float[] scrollPositions = new float[NUM_BUTTONS];
		
		//sprite locations
		private static final int EQUIP_IDX = 0;
		private static final int CONSUM_IDX = 1;
		//private static final int TREASURE_IDX = 2;
		private static final int BESTIARY_IDX = 2;
		private static final int LORE_IDX = 3;

		private static final int TALENT_IDX = 4;

		private static final String[] CATEGORY_IDS = {"equipment", "consumables", "bestiary", "lore", "talents"};
		private static final String CATEGORY_PREFIX = "journal.catalog.category.";
		private CatalogGrid grid;
		private WndTextInput filter;
		private String internalState;
		private RenderedTextBlock catalogTitle;
		private RedButton searchButton;
		private RedButton talentSortButton;
		private static TalentCatalog.SortMode talentSortMode = TalentCatalog.SortMode.DEFAULT;

		public String agentMinCliCategory() { return CATEGORY_PREFIX + CATEGORY_IDS[currentItemIdx]; }

		public ScrollPane agentMinCliScrollPane() { return grid; }

		public ArrayList<CatalogEntry> agentMinCliVisibleRows() {
			ArrayList<CatalogEntry> rows = new ArrayList<>();
			for (Gizmo row : grid.content().members) {
				if (row instanceof CatalogEntry && ((CatalogEntry) row).agentMinCliAvailable()) {
					rows.add((CatalogEntry) row);
				}
			}
			return rows;
		}

		public boolean agentMinCliOwns(Window window) {
			return isVisible() && window != null && (window == filter || window == grid.detail);
		}
		
		@Override
		protected void createChildren() {
			itemButtons = new RedButton[NUM_BUTTONS];
			for (int i = 0; i < NUM_BUTTONS; i++){
				final int idx = i;
				itemButtons[i] = new RedButton( "" ){
					@Override
					public String agentMinControlText() {
						return Messages.get(CatalogTab.class, "title_" + (idx == TALENT_IDX ? "talent" : CATEGORY_IDS[idx]));
					}

					@Override
					protected void onClick() {
						if (currentItemIdx != idx) {
							currentItemIdx = idx;
							updateList(true);
						}
					}
				};
				itemButtons[i].agentMinControlId(CATEGORY_PREFIX + CATEGORY_IDS[i]);
				add( itemButtons[i] );
			}
			itemButtons[EQUIP_IDX].icon(new ItemSprite(ItemSpriteSheet.WEAPON_HOLDER));
			itemButtons[CONSUM_IDX].icon(new ItemSprite(ItemSpriteSheet.POTION_HOLDER));

			itemButtons[BESTIARY_IDX].icon(new ItemSprite(ItemSpriteSheet.MOB_HOLDER));
			itemButtons[LORE_IDX].icon(new ItemSprite(ItemSpriteSheet.DOCUMENT_HOLDER));
			itemButtons[TALENT_IDX].icon(new ItemSprite(EXItemSpriteSheet.TALENT_CATALOG));
			grid = new CatalogGrid(){
				@Override
				public synchronized void update() {
					super.update();
					scrollPositions[currentItemIdx] = content.camera.scroll.y;
					if (!InternalCatalog.state().equals(internalState)) updateList(false);
				}
			};
			add( grid );
			catalogTitle = PixelScene.renderTextBlock(9);
			catalogTitle.align(RenderedTextBlock.CENTER_ALIGN);
			add(catalogTitle);

			talentSortButton = new RedButton("", 7) {
				@Override
				protected void onClick() {
					talentSortMode = talentSortMode.next();
					updateList(false);
				}
			};
			talentSortButton.agentMinControlId("journal.catalog.sort");
			talentSortButton.icon(Icons.get(Icons.BUFFS));
			talentSortButton.multiline = true;
			talentSortButton.textColor(Window.TITLE_COLOR);
			add(talentSortButton);

			searchButton = new RedButton("") {
				@Override
				public String agentMinControlText() {
					return Messages.get(WndJournal.class, "find");
				}

				@Override
				protected void onClick() {
					filter = new WndTextInput(Messages.get(WndJournal.class, "filter"),
							Messages.get(WndJournal.class, "prompt"), grid.query, 100, false,
							Messages.get(WndJournal.class, "find"), Messages.get(WndJournal.class, "cancel")) {
						@Override
						public void onSelect(boolean positive, String text) {
							if (positive && !grid.query.equals(text)) {
								grid.query = text;
								scrollPositions[currentItemIdx] = 0;
								updateList(false);
							}
						}
					};
					filter.agentMinCliExpose("journal.catalog.query", "cancel");
					ShatteredPixelDungeon.scene().addToFront(filter);
				}
			};
			searchButton.agentMinControlId("journal.catalog.search");
			searchButton.icon(Icons.get(Icons.MAGNIFY));
			add(searchButton);
		}
		
		@Override
		protected void layout() {
			super.layout();
			int perRow = NUM_BUTTONS;
			float buttonWidth = width()/perRow;
			
			for (int i = 0; i < NUM_BUTTONS; i++) {
				itemButtons[i].setRect(x +(i%perRow) * (buttonWidth),
						y + (i/perRow) * (ITEM_HEIGHT ),
						buttonWidth, ITEM_HEIGHT);
				PixelScene.align(itemButtons[i]);
			}
			
			layoutCatalogRow();
		}

		private void layoutCatalogRow() {
			boolean talents = currentItemIdx == TALENT_IDX;
			talentSortButton.visible = talentSortButton.active = talents;
			catalogTitle.visible = !talents;
			float top = itemButtons[NUM_BUTTONS-1].bottom() + 1;
			float available = width - ITEM_HEIGHT - 2;
			float rowHeight = ITEM_HEIGHT;
			if (talents) {
				talentSortButton.setRect(x, top, available, ITEM_HEIGHT);
				talentSortButton.text(talentSortMode.title());
				rowHeight = Math.max(rowHeight, talentSortButton.reqHeight());
				talentSortButton.setSize(available, rowHeight);
			} else {
				catalogTitle.maxWidth((int)available);
				rowHeight = Math.max(rowHeight, catalogTitle.height() + 2);
				float left = Math.min((width - catalogTitle.width()) / 2, available - catalogTitle.width());
				catalogTitle.setPos(x + left, top + (rowHeight - catalogTitle.height()) / 2);
				PixelScene.align(catalogTitle);
			}
			searchButton.setRect(x + width - ITEM_HEIGHT, top, ITEM_HEIGHT, rowHeight);
			float gridTop = searchButton.bottom() + 1;
			grid.setRect(x, gridTop, width, height - (gridTop - y));
		}

		private void updateCatalogTitle() {
			switch (currentItemIdx) {
				case EQUIP_IDX:
					catalogTitle.text(catalogHeader(Messages.get(this, "title_equipment"), Catalog.equipmentCatalogs));
					break;
				case CONSUM_IDX:
					catalogTitle.text(catalogHeader(Messages.get(this, "title_consumables"), Catalog.consumableCatalogs));
					break;
				case BESTIARY_IDX:
					catalogTitle.text(bestiaryHeader(Messages.get(this, "title_bestiary"), Bestiary.values()));
					break;
				case LORE_IDX:
					catalogTitle.text(documentHeader(Messages.get(this, "title_lore"), Document.values()));
					break;
			}
		}

		public void updateList(boolean resetFilter) {
			internalState = InternalCatalog.state();
			if (resetFilter || currentItemIdx != lastItemIdx) grid.query = "";
			lastItemIdx = currentItemIdx;
			Random.pushGenerator(0L);
			try {
			grid.clear();
			for (int i = 0; i < NUM_BUTTONS; i++){
				if (i == currentItemIdx){
					itemButtons[i].icon().color(TITLE_COLOR);
				} else {
					itemButtons[i].icon().resetColor();
				}
			}
			updateCatalogTitle();
			grid.scrollTo(0, 0);

			if (currentItemIdx == EQUIP_IDX) {

				for (Catalog catalog : Catalog.equipmentCatalogs){
					grid.addHeader(() -> catalogHeader(Messages.titleCase(catalog.title()), java.util.Collections.singleton(catalog)) + ":", 7, false);
					addGridItems(grid, catalog.items());
				}

			} else if (currentItemIdx == CONSUM_IDX){

				for (Catalog catalog : Catalog.consumableCatalogs){
					grid.addHeader(() -> catalogHeader(Messages.titleCase(catalog.title()), java.util.Collections.singleton(catalog)) + ":", 7, false);
					addGridItems(grid, catalog.items());
				}

			} else if (currentItemIdx == BESTIARY_IDX){

				for (Bestiary bestiary : Bestiary.values()){
					grid.addHeader(() -> bestiaryHeader(Messages.titleCase(bestiary.title()), new Bestiary[]{bestiary}) + ":", 7, false);
					addGridEntities(grid, bestiary.entities());
				}

			} else if (currentItemIdx == TALENT_IDX){
				grid.addHeader("_" + Messages.get(this, "title_talent") + "_", 9, true);
				for (TalentCatalog talent: TalentCatalog.values()){
					grid.addHeader("_" + Messages.titleCase(talent.title()) + "_ ", 7, true);
					addGridTalent(grid, talent.entities(talentSortMode));
				}

			} else {
				for (Document doc : Document.values()){
					if (!doc.isLoreDoc()){
						continue;
					}
					grid.addHeader(() -> documentHeader(null, new Document[]{doc}) + ":", 7, false);
					addGridDocuments(grid, doc);
				}
			}

			layoutCatalogRow();
			grid.scrollTo(0, scrollPositions[currentItemIdx]);
			} finally { Random.popGenerator(); }
		}
		
	}

	//also includes item-like things such as enchantments, glyphs, curses.
	private static class CatalogGrid extends ScrollingGridPane {
		private Window detail;
		private VaultBossElemental elementalPreview;
		private String query = "";

		private boolean matches(String title, String desc) {
			return query.isEmpty() || isReplacing() || title.contains(query) || desc.contains(query);
		}

		private VaultBossElemental elementalPreview() {
			// Roll once per journal, independently of the fixed seed used on list rebuilds.
			if (elementalPreview == null) {
				Random.pushGenerator();
				try {
					elementalPreview = new VaultBossElemental();
				} finally {
					Random.popGenerator();
				}
			}
			return elementalPreview;
		}

		private void open(Window window) {
			detail = window;
			if (ShatteredPixelDungeon.scene() instanceof GameScene) {
				GameScene.show(window);
			} else {
				ShatteredPixelDungeon.scene().addToFront(window);
			}
		}
	}

	public abstract static class CatalogEntry extends ScrollingGridPane.GridItem implements AgentMinMenuRow {
		private final CatalogGrid grid;
		private final String title;

		private CatalogEntry(CatalogGrid grid, Image icon, String title) {
			super(icon);
			this.grid = grid;
			this.title = title;
		}

		protected abstract Window createDetail();
		protected void afterOpen() { }

		private void open() {
			grid.open(createDetail());
			afterOpen();
		}

		@Override
		public boolean onClick(float x, float y) {
			if (!inside(x, y)) return false;
			open();
			return true;
		}

		@Override
		public String agentMinCliId() {
			// The native silhouette must not give away the class or document key.
			return "journal.catalog.entry." + CatalogTab.currentItemIdx + "." + grid.content().members.indexOf(this);
		}

		@Override public String agentMinCliText() { return title; }
		@Override public boolean agentMinCliAvailable() { return grid.agentMinCliFullyShows(this); }

		@Override
		public void agentMinCliOpen() {
			if (!agentMinCliAvailable()) throw new IllegalStateException("CONTROL_UNAVAILABLE");
			open();
		}
	}

	private static void addGridItems( CatalogGrid grid, Collection<Class<?>> classes) {
		for (Class<?> itemClass : classes) {

			boolean seen = InternalCatalog.visible("item:" + itemClass.getName(), Catalog.isSeen(itemClass));
			boolean unidentifiedDisplay = !seen;
			Image sprite = null;
			Image secondIcon = null;
			String title = "";
			String desc = "";

			if (Item.class.isAssignableFrom(itemClass)) {

				Item item;
				if (Treasures.class.isAssignableFrom(itemClass)) {
					Random.pushGenerator(0L);
					try {
						item = (Item) Reflection.newInstance(itemClass);
					} finally {
						Random.popGenerator();
					}
				} else {
					item = (Item) Reflection.newInstance(itemClass);
				}
				boolean randomModeUnknownWand = false;

				if (item instanceof Wand) {
					if (hero != null && hero.randomMode) {
						boolean knownWand = seen && Wand.isKnown(itemClass.asSubclass(Wand.class));
						randomModeUnknownWand = !knownWand;
						if (knownWand) {
							item.image = Wand.randomModeImageForClass(itemClass);
						} else {
							// The undiscovered mask reuses the Magic Missile sprite's original alpha.
							item.image = seen ? ItemSpriteSheet.WAND_HOLDER : ItemSpriteSheet.WAND_MAGIC_MISSILE;
						}
						item.icon = seen ? Wand.randomModeIconForClass(itemClass) : -1;
					} else {
						item.icon = -1;
					}
				}

				if (seen) {
					if (item instanceof Ring) {
						((Ring) item).anonymize();
					} else if (item instanceof Potion) {
						((Potion) item).anonymize();
					} else if (item instanceof Scroll) {
						((Scroll) item).anonymize();
					}
				}

				int image = !seen && item instanceof ExoticPotion ? ItemSpriteSheet.POTION_CRIMSON : item.image;
				sprite = new ItemSprite(image, seen && !randomModeUnknownWand ? item.glowing() : null);
				if (!seen)  {
					sprite.lightness(0);
					title = "???";
					desc = Messages.get(CatalogTab.class, "not_seen_item");
					desc += "\n\n" + Messages.get(item, "discover_hint");
				} else {
						title = randomModeUnknownWand ? "???" : Messages.titleCase(item instanceof Wand && SPDSettings.isInternalTester()
								? Messages.get(itemClass, "name") : item.name());
					//some items don't include direct stats, generally when they're not applicable
					if (item instanceof Treasures) {
						desc = ((Treasures) item).journalDesc();
						desc += "\n\n" + Messages.get(
								CatalogTab.class, "treasure_count",
								Catalog.useCount(itemClass));
					} else if (item instanceof ClassArmor || item instanceof SpiritBow || item instanceof Tatteki || item instanceof RitualDagger){
						desc += item.desc();
					} else if (item instanceof SprayGun) {
						desc = Messages.get(item, "desc_unloaded");
					} else if (item instanceof InstructionTool) {
						desc = Messages.get(item, "desc") + "\n\n" + Messages.get(item, "desc_equipped");
					} else if (randomModeUnknownWand) {
						desc += ((Wand) item).catalogInfo();
					} else {
						desc += item.info();
						if (item instanceof SpecialPackage) {
							desc += "\n\n" + ((SpecialPackage) item).catalogDesc();
						} else if (item instanceof OracleTerminal) {
							desc += "\n\n" + ((OracleTerminal) item).catalogDesc();
						}
					}


					if (!(item instanceof Treasures) && !(item instanceof SpecialPackage) && !(item instanceof SprayGun)
							&& Catalog.useCount(itemClass) > 1) {
						if (item.isUpgradable() || item instanceof Artifact) {
							desc += "\n\n" + Messages.get(CatalogTab.class, "upgrade_count", Catalog.useCount(itemClass));
						} else if (item instanceof Trinket) {
							desc += "\n\n" + Messages.get(CatalogTab.class, "trinket_count", Catalog.useCount(itemClass));
						} else if (item instanceof Gold) {
							desc += "\n\n" + Messages.get(CatalogTab.class, "gold_count", Catalog.useCount(itemClass));
						} else if (item instanceof EnergyCrystal) {
							desc += "\n\n" + Messages.get(CatalogTab.class, "energy_count", Catalog.useCount(itemClass));
						} else {
							desc += "\n\n" + Messages.get(CatalogTab.class, "use_count", Catalog.useCount(itemClass));
						}
					}

					//mage's staff normally has 2 pixels extra at the top for particle effects, we chop that off here
					if (item instanceof MagesStaff){
						RectF frame = sprite.frame();
						frame.top += frame.height()/8f;
						sprite.frame(frame);
					}

					if (item.icon != -1) {
						secondIcon = new Image(Assets.Sprites.ITEM_ICONS);
						secondIcon.frame(ItemSpriteSheet.Icons.film.get(item.icon));
					}
				}

			} else if (Weapon.Enchantment.class.isAssignableFrom(itemClass)){

				Weapon.Enchantment ench = (Weapon.Enchantment) Reflection.newInstance(itemClass);

				if (seen){
					sprite = new ItemSprite(ItemSpriteSheet.WORN_SHORTSWORD, ench.glowing());
					title = Messages.titleCase(ench.name());
					desc = ench.desc();
				} else {
					sprite = new ItemSprite(ItemSpriteSheet.WORN_SHORTSWORD);
					sprite.lightness(0f);
					title = "???";
					desc = Messages.get(CatalogTab.class, "not_seen_enchantment");
					desc += "\n\n" + Messages.get(ench, "discover_hint");
				}

			} else if (Armor.Glyph.class.isAssignableFrom(itemClass)){

				Armor.Glyph glyph = (Armor.Glyph) Reflection.newInstance(itemClass);

				if (seen){
					sprite = new ItemSprite(ItemSpriteSheet.ARMOR_CLOTH, glyph.glowing());
					title = Messages.titleCase(glyph.name());
					desc = glyph.desc();
				} else {
					sprite = new ItemSprite(ItemSpriteSheet.ARMOR_CLOTH);
					sprite.lightness(0f);
					title = "???";
					desc = Messages.get(CatalogTab.class, "not_seen_glyph");
					desc += "\n\n" + Messages.get(glyph, "discover_hint");
				}

			}

			String finalTitle = title;
			String finalDesc = desc;
			ScrollingGridPane.GridItem gridItem = new CatalogEntry(grid, sprite, finalTitle) {
				@Override
				protected Window createDetail() {
					Image sprite = icon instanceof ItemSprite ? new ItemSprite() : new Image();
					sprite.copy(icon);
					return new WndJournalItem(sprite, finalTitle, finalDesc);
				}
			};
			attachManagement(grid, gridItem, itemClass, false,
					() -> addGridItems(grid, java.util.Collections.singleton(itemClass)));
			if (secondIcon != null){
				gridItem.addSecondIcon(secondIcon);
			}
			if (unidentifiedDisplay) {
				gridItem.hardLightBG(2f, 1f, 2f);
			}
			if (grid.matches(title, desc)) {
				grid.addItem(gridItem);
			}
			//grid.addItem(gridItem);
		}
	}

	private static void cropMobIcon(Image icon) {
		if (icon.width() <= 17 && icon.height() <= 17) return;
		RectF frame = icon.frame();
		float dx = Math.max(0, frame.width() * (1f - 17f / icon.width()) / 2f);
		float dy = Math.max(0, frame.height() * (1f - 17f / icon.height()) / 2f);
		icon.frame(frame.set(frame.left + dx, frame.top + dy, frame.right - dx, frame.bottom - dy));
	}

	private static void addGridEntities(CatalogGrid grid, Collection<Class<?>> classes) {
		for (Class<?> entityCls : classes){

			boolean seen = InternalCatalog.visible("entity:" + entityCls.getName(), Bestiary.isSeen(entityCls));
			Mob mob = null;
			CharSprite sprite = null;
			Image icon = null;
			String title = null;
			String desc = null;

			if (Mob.class.isAssignableFrom(entityCls)) {

				mob = entityCls == VaultBossElemental.class
						? grid.elementalPreview() : (Mob) Reflection.newInstance(entityCls);

				if (mob instanceof Mimic || mob instanceof Pylon || mob instanceof CrystalSpire) {
					mob.alignment = Char.Alignment.ENEMY;
				}
				if (mob instanceof WandOfWarding.Ward){
					if (mob instanceof WandOfWarding.Ward.WardSentry){
						((WandOfWarding.Ward) mob).upgrade(3);
						((WandOfWarding.Ward) mob).upgrade(3);
						((WandOfWarding.Ward) mob).upgrade(3);
						((WandOfWarding.Ward) mob).upgrade(3);
					} else {
						((WandOfWarding.Ward) mob).upgrade(0);
					}
				}

				sprite = mob.sprite();
				// A journal preview must never fire combat animation callbacks.
				sprite.listener = null;
				sprite.idle();

				icon = new Image(sprite);
				cropMobIcon(icon);
				if (seen) {
					title = Messages.titleCase(mob.name());
					desc = mob.description();
					int defeats = Bestiary.encounterCount(entityCls);
					if (defeats > 1 || (defeats == 1 && mob instanceof BlacksmithBossMob)){
						desc += "\n\n" + Messages.get(CatalogTab.class, "enemy_count", defeats);
					}
				} else {
					icon.lightness(0f);
					title = "???";
					if (mob instanceof WandOfRegrowth.Lotus){
						desc = Messages.get(CatalogTab.class, "not_seen_plant");
					} else if (mob.alignment == Char.Alignment.ENEMY){
						desc = Messages.get(CatalogTab.class, "not_seen_enemy");
					} else {
						desc = Messages.get(CatalogTab.class, "not_seen_ally");
					}
					desc += "\n\n" + Messages.get(mob, "discover_hint");
				}

			} else if (Trap.class.isAssignableFrom(entityCls)){

				Trap trap = (Trap) Reflection.newInstance(entityCls);
				icon = TerrainFeaturesTilemap.getTrapVisual(trap);

				if (seen) {
					title = Messages.titleCase(trap.name());
					desc = trap.desc();
					if (Bestiary.encounterCount(entityCls) > 1){
						desc += "\n\n" + Messages.get(CatalogTab.class, "trap_count", Bestiary.encounterCount(entityCls));
					}
				} else {
					icon.lightness(0f);
					title = "???";
					desc = Messages.get(CatalogTab.class, "not_seen_trap");
					desc += "\n\n" + Messages.get(trap, "discover_hint");
				}

			} else if (Plant.class.isAssignableFrom(entityCls)){

				Plant plant = (Plant) Reflection.newInstance(entityCls);
				icon = TerrainFeaturesTilemap.getPlantVisual(plant);

				if (seen) {
					title = Messages.titleCase(plant.name());
					desc = plant.desc();
					if (Bestiary.encounterCount(entityCls) > 1){
						desc += "\n\n" + Messages.get(CatalogTab.class, "plant_count", Bestiary.encounterCount(entityCls));
					}
				} else {
					icon.lightness(0f);
					title = "???";
					desc = Messages.get(CatalogTab.class, "not_seen_plant");
					desc += "\n\n" + Messages.get(plant, "discover_hint");
				}

			}

			Mob finalMob = mob;
			CharSprite animation = seen ? sprite : null;
			String finalTitle = title;
			String finalDesc = desc;
			ScrollingGridPane.GridItem gridItem = new CatalogEntry(grid, icon, finalTitle) {
				@Override
				public void update() {
					super.update();
					if (animation == null || !icon.isVisible() || !SPDSettings.charAnimations()) return;
					animation.update();
					icon.copy(animation);
					cropMobIcon(icon);
					// Floating sprites can move vertically even with a single idle frame.
					float restY = PixelScene.align(y + (height() - icon.height()) / 2f);
					icon.y = GameMath.gate(y, restY + PixelScene.align(animation.y), bottom() - icon.height());
				}

				@Override
				protected Window createDetail() {
					// Sprite constructors can draw random numbers outside updateList.
					Random.pushGenerator();
					try {
						Image image = seen && finalMob != null ? finalMob.sprite() : new Image(icon);
						return new WndJournalItem(image, finalTitle, finalDesc);
					} finally {
						Random.popGenerator();
					}
				}
			};
			attachManagement(grid, gridItem, entityCls, true,
					() -> addGridEntities(grid, java.util.Collections.singleton(entityCls)));
			if (!seen) {
				gridItem.hardLightBG(2f, 1f, 2f);
			}
			if (grid.matches(title, desc)) {
				grid.addItem(gridItem);
			}
			//grid.addItem(gridItem);
		}
	};

	private static void addGridDocuments( CatalogGrid grid, Document doc ){
		for (String page : doc.pageNames()) addGridDocument(grid, doc, page);
	}

	private static void addGridDocument(CatalogGrid grid, Document doc, String page) {

			boolean seen = InternalCatalog.visible("document:" + doc.name() + ":" + page, doc.isPageFound(page));
			String title = seen ? doc.pageTitle(page) : "???";
			if (!grid.query.isEmpty() && !grid.matches(title, seen ? doc.pageBody(page) :
					Messages.get(CatalogTab.class, "not_seen_lore") + "\n\n" + doc.discoverHint())) return;

			Image sprite = doc.pageSprite(page);
			boolean read = doc.isPageRead(page);

			if (!seen){
				sprite.lightness(0f);
			}

			ScrollingGridPane.GridItem gridItem = new CatalogEntry(grid, sprite, title) {
				@Override
				protected Window createDetail() {
					Image sprite = new Image(icon);
					return seen ? new WndStory(sprite, doc.pageTitle(page), doc.pageBody(page))
							: new WndJournalItem(sprite, "???",
									Messages.get(CatalogTab.class, "not_seen_lore") + "\n\n" + doc.discoverHint());
				}

				@Override
				protected void afterOpen() {
					if (seen) {
						if (doc.isPageFound(page)) doc.readPage(page);
						hardLightBG(1, 1, 1);
					}
				}
			};
			attachDisplayManagement(grid, gridItem, "document:" + doc.name() + ":" + page, doc.pageTitle(page),
					() -> addGridDocument(grid, doc, page));

			if (seen){
				BitmapText text = new BitmapText(Integer.toString(doc.pageIdx(page)+1), PixelScene.pixelFont);
				text.measure();
				gridItem.addSecondIcon( text );
				if (!read) {
					gridItem.hardLightBG(0.6f, 1f, 2f);
				}
			} else {
				gridItem.hardLightBG(2.2f, 1f, 2.2f);
			}
			grid.addItem(gridItem);

	}

	private static void addGridTalent( CatalogGrid grid, ArrayList<Talent> talents ){
		for (Talent talent : talents){
			boolean visible = InternalCatalog.visible("talent:" + talent.name(), true);
			String title = visible ? talent.title() : "???";
			String unseenKey = "not_seen_talent";
			switch (talent.type()) {
				case BOSS: unseenKey = "not_seen_boss_talent"; break;
				case NEGATIVE: unseenKey = "not_seen_negative_talent"; break;
				case SUBCLASS: unseenKey = "not_seen_subclass_talent"; break;
				case ARMOR: unseenKey = "not_seen_armor_talent"; break;
				default: break;
			}
			String desc = visible ? talent.desc(true) : Messages.get(CatalogTab.class, unseenKey);
			Image talentIcon = new TalentIcon(talent.icon());
			if (!visible) talentIcon.lightness(0);
			ScrollingGridPane.GridItem gridItem = new CatalogEntry(grid, talentIcon, title) {
				@Override
				protected Window createDetail() {
					String metaStats = visible ? talentMetaStats(talent) : "";
					return new WndJournalItem(new Image(icon), title, desc + metaStats);
				}
			};
			attachDisplayManagement(grid, gridItem, "talent:" + talent.name(), talent.title(),
					() -> addGridTalent(grid, new ArrayList<>(java.util.Collections.singleton(talent))));
			switch (talent.type()) {
				case ATTACK:
					gridItem.hardLightBG(3f, 0f, 0f);
					break;
				case MAGIC:
					gridItem.hardLightBG(0f, 0f, 3f);
					break;
				case EFFECT:
					gridItem.hardLightBG(3f, 1.35f, 0f);
					break;
				case RESOURCE:
					gridItem.hardLightBG(0f, 3f, 0f);
					break;
				case SPELL:
					gridItem.hardLightBG(3f, 3f, 0f);
					break;
				case ASSIST:
					gridItem.hardLightBG(0f, 3f, 3f);
					break;
				case OTHER:
					gridItem.hardLightBG(1.5f, 1.5f, 1.5f);
					break;
				default:
					gridItem.hardLightBG(1f, 1f, 2f);
					break;
			}

			//gridItem.hardLightBG(1f, 1f, 2f);
			if (grid.matches(title, desc)) {
				grid.addItem(gridItem);
			}
		}
	}

	private static String progressHeader(String title, int seen, int total) {
		return Messages.get(WndJournal.class, SPDSettings.isInternalTester() ? "visible_progress" : "progress",
				title, seen, total);
	}

	private static String catalogHeader(String title, Iterable<Catalog> catalogs) {
		int seen = 0, total = 0;
		for (Catalog catalog : catalogs) {
			seen += InternalCatalog.visibleCount(catalog.items(), false);
			total += catalog.totalItems();
		}
		return progressHeader(title, seen, total);
	}

	private static String bestiaryHeader(String title, Bestiary[] catalogs) {
		int seen = 0, total = 0;
		for (Bestiary catalog : catalogs) {
			seen += InternalCatalog.visibleCount(catalog.entities(), true);
			total += catalog.totalEntities();
		}
		return progressHeader(title, seen, total);
	}

	private static String documentHeader(String title, Document[] docs) {
		int seen = 0, total = 0;
		for (Document doc : docs) {
			if (!doc.isLoreDoc()) continue;
			for (String page : doc.pageNames()) {
				total++;
				if (InternalCatalog.visible("document:" + doc.name() + ":" + page, doc.isPageFound(page))) seen++;
			}
		}
		return progressHeader(title == null ? (seen == 0 ? "???" : Messages.titleCase(docs[0].title())) : title, seen, total);
	}

	private static boolean managementAvailable(ScrollingGridPane grid) {
		if (!InternalCatalog.canManage()) return false;
		com.watabou.noosa.Gizmo owner = grid;
		while (owner != null && !(owner instanceof Window)) owner = owner.parent;
		java.util.ArrayList<com.watabou.noosa.Gizmo> members = com.watabou.noosa.Game.scene().members;
		for (int i = members.size()-1; i >= 0; i--) {
			com.watabou.noosa.Gizmo member = members.get(i);
			if (member instanceof Window && member.visible && member.active) return member == owner;
		}
		return owner == null;
	}

	private static void attachManagement(ScrollingGridPane grid, ScrollingGridPane.GridItem item,
			Class<?> type, boolean bestiary, Runnable create) {
		if (!InternalCatalog.canManage()) return;
		item.longClickAction = () -> {
			if (!managementAvailable(grid)) return;
			boolean seen = bestiary ? Bestiary.isSeen(Bestiary.canonicalClass(type)) : Catalog.isSeen(type);
			ShatteredPixelDungeon.scene().addToFront(new WndOptions(Messages.get(type, "name"),
					Messages.get(WndJournal.class, seen ? "seen" : "unseen"),
					Messages.get(WndJournal.class, "set_seen"), Messages.get(WndJournal.class, "set_unseen")) {
				@Override public void update() { super.update(); if (!InternalCatalog.canManage()) hide(); }
				@Override protected void onSelect(int index) {
					if (!InternalCatalog.canManage()) return;
					if (InternalCatalog.setSeen(type, bestiary, index == 0)) refreshEntry(grid, item, create);
					else ShatteredPixelDungeon.scene().addToFront(new WndMessage(Messages.get(InternalCatalog.class, "save_failed")));
				}
			});
		};
	}

	private static void attachDisplayManagement(ScrollingGridPane grid, ScrollingGridPane.GridItem item,
			String id, String title, Runnable create) {
		if (!InternalCatalog.canManage()) return;
		item.longClickAction = () -> {
			if (!managementAvailable(grid)) return;
			ShatteredPixelDungeon.scene().addToFront(new WndOptions(title, Messages.get(WndJournal.class, "display_settings"),
					Messages.get(WndJournal.class, "show"), Messages.get(WndJournal.class, "hide"),
					Messages.get(WndJournal.class, "restore")) {
				@Override public void update() { super.update(); if (!InternalCatalog.canManage()) hide(); }
				@Override protected void onSelect(int index) {
					if (!InternalCatalog.canManage()) return;
					InternalCatalog.override(id, index == 2 ? null : index == 0);
					refreshEntry(grid, item, create);
				}
			});
		};
	}

	private static void refreshEntry(ScrollingGridPane grid, ScrollingGridPane.GridItem item, Runnable create) {
		Random.pushGenerator(0L);
		try { grid.replaceItem(item, create); grid.refreshHeaders(); }
		finally { Random.popGenerator(); }
		if (grid.parent instanceof CatalogTab) {
			CatalogTab tab = (CatalogTab) grid.parent;
			tab.internalState = InternalCatalog.state();
			tab.updateCatalogTitle();
			tab.layoutCatalogRow();
		}
	}

	private static String talentMetaStats(Talent talent) {
		int localCount = TalentCatalog.useCount(talent);
		int serverCount = TalentCatalog.serverUseCount(talent);
		switch (talent.type()) {
			case NEGATIVE:
				return Messages.get(TalentCatalog.class, "meta_negative", localCount, serverCount);
			case SUBCLASS:
				return Messages.get(TalentCatalog.class, "meta_subclass",
						localCount, formatPercent(TalentCatalog.useRate(talent)),
						serverCount, formatPercent(TalentCatalog.serverUseRate(talent)));
			case ARMOR:
				return "";
            case BOSS:
                return Messages.get(TalentCatalog.class, "meta_boss",
                        localCount, formatPercent(TalentCatalog.useRate(talent)), TalentCatalog.transformSpellCount(talent),
                        serverCount, formatPercent(TalentCatalog.serverUseRate(talent)), TalentCatalog.serverTransformSpellCount(talent));
			default:
				return Messages.get(TalentCatalog.class, "meta_common",
						localCount, formatPercent(TalentCatalog.useRate(talent)), TalentCatalog.transformSpellCount(talent),
						serverCount, formatPercent(TalentCatalog.serverUseRate(talent)), TalentCatalog.serverTransformSpellCount(talent));
		}
	}

	private static String formatPercent(float value) {
		return String.format(Locale.ENGLISH, "%.2f", value * 100f);
	}






	public static class BadgesTab extends Component {

		private static final String LOCAL_SCOPE = "journal.badges.scope.local";
		private static final String OVERALL_SCOPE = "journal.badges.scope.overall";
		private RedButton btnLocal;
		private RedButton btnGlobal;

		private RenderedTextBlock title;

		private Component badgesLocal;
		private Component badgesGlobal;

		public static boolean global = false;

		public Component agentMinCliActiveBadges() {
			if (!isVisible()) return null;
			return badgesGlobal.isVisible() ? badgesGlobal : badgesLocal;
		}

		public String agentMinCliScope() {
			return agentMinCliActiveBadges() == badgesGlobal ? OVERALL_SCOPE : LOCAL_SCOPE;
		}

		public boolean agentMinCliOwns(Window window) {
			Component active = agentMinCliActiveBadges();
			return active instanceof BadgesGrid && ((BadgesGrid) active).agentMinCliOwns(window)
					|| active instanceof BadgesList && ((BadgesList) active).agentMinCliOwns(window);
		}

		@Override
		protected void createChildren() {

			if (hero != null) {
				btnLocal = new RedButton(Messages.get(this, "this_run")) {
					@Override
					protected void onClick() {
						super.onClick();
						global = false;
						updateList();
					}
				};
				btnLocal.agentMinControlId(LOCAL_SCOPE);
				btnLocal.icon(Icons.BADGES.get());
				add(btnLocal);

				btnGlobal = new RedButton(Messages.get(this, "overall")) {
					@Override
					protected void onClick() {
						super.onClick();
						global = true;
						updateList();
					}
				};
				btnGlobal.agentMinControlId(OVERALL_SCOPE);
				btnGlobal.icon(Icons.BADGES.get());
				add(btnGlobal);

				if (Badges.filterReplacedBadges(false).size() <= 8){
					badgesLocal = new BadgesList(false);
				} else {
					badgesLocal = new BadgesGrid(false);
				}
				add( badgesLocal );
			} else {
				title = PixelScene.renderTextBlock(Messages.get(this, "title_main_menu"), 9);
				title.hardlight(Window.TITLE_COLOR);
				add(title);
			}

			badgesGlobal = new BadgesGrid(true);
			add( badgesGlobal );
		}

		@Override
		protected void layout() {
			super.layout();

			if (btnLocal != null) {
				btnLocal.setRect(x, y, width / 2, 18);
				btnGlobal.setRect(x + width / 2, y, width / 2, 18);

				badgesLocal.setRect(x, y + 20, width, height-20);
				badgesGlobal.setRect( x, y + 20, width, height-20);
			} else {
				title.setPos( x + (width - title.width())/2, y + (12-title.height())/2);

				badgesGlobal.setRect( x, y + 14, width, height-14);
			}
		}

		private void updateList(){
			if (btnLocal != null) {
				badgesLocal.visible = badgesLocal.active = !global;
				badgesGlobal.visible = badgesGlobal.active = global;

				btnLocal.textColor(global ? Window.WHITE : Window.TITLE_COLOR);
				btnGlobal.textColor(global ? Window.TITLE_COLOR : Window.WHITE);
			} else {
				badgesGlobal.visible = badgesGlobal.active = true;
			}
		}

	}


	
}
