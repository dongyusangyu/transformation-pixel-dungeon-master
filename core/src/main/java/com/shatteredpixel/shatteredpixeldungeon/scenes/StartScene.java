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

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Archs;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.TitleBackground;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGameInProgress;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.RectF;

import java.util.ArrayList;


public class StartScene extends PixelScene {

	private static final int SLOT_WIDTH = 120;
	private static final int SLOT_HEIGHT = 22;

	@Override
	public void create() {
		super.create();

		Badges.loadGlobal();
		Journal.loadGlobal();

		uiCamera.visible = false;

		int w = Camera.main.width;
		int h = Camera.main.height;
		RectF insets = getCommonInsets();

		TitleBackground BG = new TitleBackground(w, h);
		add( BG );

		w -= insets.left + insets.right;
		h -= insets.top + insets.bottom;

		ExitButton btnExit = new ExitButton();
		btnExit.agentMinControlId("menu.back");
		btnExit.setPos( insets.left + w - btnExit.width(), insets.top );
		add( btnExit );

		if (GamesInProgress.hasSavesToClear()) {
			IconButton btnClear = new IconButton(Icons.CLOSE.get()) {
				@Override protected String hoverText() {
					return Messages.get(StartScene.class, "clear_title");
				}

				@Override protected void onClick() {
					showClearSavesWarning();
				}
			};
			float left = insets.left + (landscape() && !DeviceCompat.isDesktop() ? 10 : 0);
			btnClear.setRect(left, insets.top, 16, 20);
			add(btnClear);
		}

		IconTitle title = new IconTitle(
				Icons.get(showsNewCycleSaves() ? Icons.STAIRS : Icons.ENTER),
				Messages.get(this, "title"));
		title.setSize(200, 0);
		title.setPos(
				insets.left + (w - title.reqWidth()) / 2f,
				insets.top + (20 - title.height()) / 2f
		);
		align(title);
		add(title);

		ArrayList<GamesInProgress.Info> games =
				GamesInProgress.checkAll(showsNewCycleSaves());
		int emptySlot = GamesInProgress.firstEmpty();
		boolean showNewGame = !showsNewCycleSaves() && emptySlot != -1;

		int slotCount = Math.min(GamesInProgress.MAX_SLOTS,
				games.size() + (showNewGame ? 1 : 0));
		int layoutSlotCount = Math.max(1, slotCount);
		int slotGap = 10 - layoutSlotCount;
		int slotsHeight = layoutSlotCount*SLOT_HEIGHT + (layoutSlotCount-1)*slotGap;
		slotsHeight += 14;

		while (slotGap >= 2 && slotsHeight > (insets.top+h-title.bottom()-2)){
			slotGap--;
			slotsHeight -= slotCount-1;
		}

		float yPos = (insets.top + h - slotsHeight + title.bottom() + 2)/2f - 4;
		yPos = Math.max(yPos, title.bottom()+2);
		float slotLeft = insets.left + (w - SLOT_WIDTH) / 2f;

		for (GamesInProgress.Info game : games) {
			SaveSlotButton existingGame = new SaveSlotButton();
			existingGame.set(game.slot);
			existingGame.setRect(slotLeft, yPos, SLOT_WIDTH, SLOT_HEIGHT);
			yPos += SLOT_HEIGHT + slotGap;
			align(existingGame);
			add(existingGame);

		}

		if (showNewGame){
			SaveSlotButton newGame = new SaveSlotButton();
			newGame.set(emptySlot);
			if (getClass() == StartScene.class) newGame.agentMinControlId("menu.new_game");
			newGame.setRect(slotLeft, yPos, SLOT_WIDTH, SLOT_HEIGHT);
			yPos += SLOT_HEIGHT + slotGap;
			align(newGame);
			add(newGame);
		}

		if (slotCount == 0) {
			RenderedTextBlock empty = PixelScene.renderTextBlock(Messages.get(this, "empty"), 8);
			empty.maxWidth(SLOT_WIDTH);
			empty.setPos(
					slotLeft + (SLOT_WIDTH - empty.width()) / 2f,
					yPos + (SLOT_HEIGHT - empty.height()) / 2f);
			align(empty);
			add(empty);
			yPos += SLOT_HEIGHT + slotGap;
		}

		GamesInProgress.curSlot = 0;

		String sortText = "";
		switch (SPDSettings.gamesInProgressSort()){
			case "level":
				sortText = Messages.get(StartScene.class, "sort_level");
				break;
			case "last_played":
				sortText = Messages.get(StartScene.class, "sort_recent");
				break;
		}

		StyledButton btnSort = new StyledButton(Chrome.Type.TOAST_TR, sortText, 6){
			@Override
			protected void onClick() {
				super.onClick();

				if (SPDSettings.gamesInProgressSort().equals("level")){
					SPDSettings.gamesInProgressSort("last_played");
				} else {
					SPDSettings.gamesInProgressSort("level");
				}

				ShatteredPixelDungeon.seamlessResetScene();
			}
		};
		btnSort.textColor(0xCCCCCC);

		if (yPos + 12 > insets.top + h) {
			btnSort.setRect(slotLeft - btnSort.reqWidth() - 6, insets.top + h - 14, btnSort.reqWidth() + 4, 12);
		} else {
			btnSort.setRect(slotLeft, yPos, btnSort.reqWidth() + 4, 12);
		}
		add(btnSort);

		StyledButton btnCycleSaves = new StyledButton(
				Chrome.Type.TOAST_TR, Messages.get(this, "cycle_saves"), 6) {
			@Override
			protected void onClick() {
				super.onClick();
				ShatteredPixelDungeon.switchNoFade(cycleSavesScene());
			}
		};
		btnCycleSaves.icon(Icons.get(showsNewCycleSaves() ? Icons.ENTER : Icons.STAIRS));
		float cycleButtonWidth = btnCycleSaves.reqWidth() + 6;
		float cycleButtonHeight = btnCycleSaves.reqHeight();
		btnCycleSaves.setRect(
				insets.left + w - cycleButtonWidth,
				insets.top + h - cycleButtonHeight - 2,
				cycleButtonWidth,
				cycleButtonHeight);
		add(btnCycleSaves);
        /*
		// 添加从剪贴板导入按钮
		StyledButton btnImport = new StyledButton(Chrome.Type.TOAST_TR, Messages.get(this, "import_clipboard"), 6){
			@Override
			protected void onClick() {
				super.onClick();

				int newSlot = GamesInProgress.importFromClipboard();
				if (newSlot != -1) {
					Game.scene().add(new Window(){
						{
							resize(120, 60);
							RenderedTextBlock text = PixelScene.renderTextBlock(Messages.get(StartScene.class, "import_success", newSlot), 6);
							text.maxWidth(width);
							text.setPos(0, 5);
							add(text);
						}
					});
					ShatteredPixelDungeon.seamlessResetScene();
				} else {
					Game.scene().add(new Window(){
						{
							resize(120, 60);
							RenderedTextBlock text = PixelScene.renderTextBlock(Messages.get(StartScene.class, "import_failed"), 6);
							text.maxWidth(width);
							text.setPos(0, 5);
							add(text);
						}
					});
				}
			}
		};
		btnImport.textColor(0xCCCCCC);



		if (games.size() >= 2) {
			if (yPos + 26 > Camera.main.height) {
				btnImport.setRect(slotLeft + btnSort.reqWidth() + 8, Camera.main.height - 14, btnImport.reqWidth() + 4, 12);
			} else {
				btnImport.setRect(slotLeft + btnSort.reqWidth() + 8, yPos, btnImport.reqWidth() + 4, 12);
			}
		} else {
			if (yPos + 10 > Camera.main.height) {
				btnImport.setRect(slotLeft - btnImport.reqWidth() - 6, Camera.main.height - 14, btnImport.reqWidth() + 4, 12);
			} else {
				btnImport.setRect(slotLeft, yPos, btnImport.reqWidth() + 4, 12);
			}
		}
		btnImport.setRect(btnSort.right() + 8, btnSort.top(), btnImport.reqWidth() + 4, 12);
		add(btnImport);

         */
		fadeIn();

	}

	private void showClearSavesWarning() {
		addToFront(new WndOptions(Icons.get(Icons.WARNING),
				Messages.get(StartScene.class, "clear_title"),
				Messages.get(StartScene.class, "clear_confirm"),
				Messages.get(StartScene.class, "clear_yes"),
				Messages.get(StartScene.class, "clear_no")) {
			@Override protected void onSelect(int index) {
				if (index != 0) return;
				boolean complete = GamesInProgress.clearAll();
				ShatteredPixelDungeon.switchNoFade(StartScene.this.getClass(), new Game.SceneChangeCallback() {
					@Override public void beforeCreate() {}

					@Override public void afterCreate() {
						if (!complete) {
							Game.scene().addToFront(new WndMessage(Messages.get(StartScene.class, "clear_failed")));
						}
					}
				});
			}
		});
	}

	@Override
	protected void onBackPressed() {
		ShatteredPixelDungeon.switchNoFade( TitleScene.class );
	}

	protected boolean showsNewCycleSaves() {
		return false;
	}

	protected Class<? extends PixelScene> cycleSavesScene() {
		return NewCycleStartScene.class;
	}

	private class SaveSlotButton extends Button {

		private NinePatch bg;

		private Image hero;
		private RenderedTextBlock name;
		private RenderedTextBlock lastPlayed;

		private Image steps;
		private BitmapText depth;
		private Image classIcon;
		private BitmapText level;

		private int slot;
		private boolean newGame;

		@Override
		protected void createChildren() {
			super.createChildren();

			bg = Chrome.get(Chrome.Type.TOAST_TR);
			add( bg );

			name = PixelScene.renderTextBlock(9);
			add(name);

			lastPlayed = PixelScene.renderTextBlock(6);
			add(lastPlayed);
		}

		public void set( int slot ){
			this.slot = slot;
			GamesInProgress.Info info = GamesInProgress.check(slot);
			newGame = info == null;
			if (newGame){
				name.text( Messages.get(StartScene.class, "new"));

				if (hero != null){
					remove(hero);
					hero = null;
					remove(steps);
					steps = null;
					remove(depth);
					depth = null;
					remove(classIcon);
					classIcon = null;
					remove(level);
					level = null;
				}
			} else {

				if (info.subClass != HeroSubClass.NONE){
					name.text(Messages.titleCase(info.subClass.title()));
				} else {
					name.text(Messages.titleCase(info.heroClass.title()));
				}

				if (hero == null){
					hero = HeroSprite.avatar(info.heroClass, info.armorTier, info.skin);
					add(hero);

					steps = new Image(Icons.get(Icons.STAIRS));
					add(steps);
					depth = new BitmapText(PixelScene.pixelFont);
					add(depth);

					classIcon = new Image(Icons.get(info.heroClass));
					add(classIcon);
					level = new BitmapText(PixelScene.pixelFont);
					add(level);
				} else {
					hero.copy(HeroSprite.avatar(info.heroClass, info.armorTier, info.skin));

					classIcon.copy(Icons.get(info.heroClass));
				}

				long diff = Game.realTime - info.lastPlayed;
				if (diff > 99L * 30 * 24 * 60 * 60_000){
					lastPlayed.text(" "); //show no text for >99 months ago
				} else if (diff < 60_000){
					lastPlayed.text(Messages.get(StartScene.class, "one_minute_ago"));
				} else if (diff < 2 * 60 * 60_000){
					lastPlayed.text(Messages.get(StartScene.class, "minutes_ago", diff / 60_000));
				} else if (diff < 2 * 24 * 60 * 60_000){
					lastPlayed.text(Messages.get(StartScene.class, "hours_ago", diff / (60 * 60_000)));
				} else if (diff < 2L * 30 * 24 * 60 * 60_000){
					lastPlayed.text(Messages.get(StartScene.class, "days_ago", diff / (24 * 60 * 60_000)));
				} else {
					lastPlayed.text(Messages.get(StartScene.class, "months_ago", diff / (30L * 24 * 60 * 60_000)));
				}

				depth.text(Dungeon.displayDepthLabel(info.depth, info.branch));
				depth.measure();

				level.text(Integer.toString(info.level));
				level.measure();

				if (info.newCycle ? info.newCycleChallenges.activeCount() > 0 : info.challenges > 0){
					name.hardlight(Window.TITLE_COLOR);
					lastPlayed.hardlight(Window.TITLE_COLOR);
					depth.hardlight(Window.TITLE_COLOR);
					level.hardlight(Window.TITLE_COLOR);
				} else {
					name.resetColor();
					lastPlayed.resetColor();
					depth.resetColor();
					level.resetColor();
				}

				if (info.daily){
					if (info.dailyReplay){
						steps.hardlight(1f, 0.5f, 2f);
					} else {
						steps.hardlight(0.5f, 1f, 2f);
					}
				} else if (!info.customSeed.isEmpty()){
					steps.hardlight(1f, 1.5f, 0.67f);
				}

			}

			layout();
		}

		@Override
		protected void layout() {
			super.layout();

			bg.x = x;
			bg.y = y;
			bg.size( width, height );

			if (hero != null){
				hero.x = x + 8;
				hero.y = y + (height - hero.height())/2f;
				align(hero);

				name.setPos(
						hero.x + hero.width() + 6,
						y + (height - name.height() - lastPlayed.height() - 2)/2f
				);
				align(name);

				lastPlayed.setPos(
						hero.x + hero.width() + 6,
						name.bottom()+2
				);

				classIcon.x = x + width - 24 + (16 - classIcon.width())/2f;
				classIcon.y = y + (height - classIcon.height())/2f;
				align(classIcon);

				level.x = classIcon.x + (classIcon.width() - level.width()) / 2f;
				level.y = classIcon.y + (classIcon.height() - level.height()) / 2f + 1;
				align(level);

				steps.x = x + width - 40 + (16 - steps.width())/2f;
				steps.y = y + (height - steps.height())/2f;
				align(steps);

				depth.x = steps.x + (steps.width() - depth.width()) / 2f;
				depth.y = steps.y + (steps.height() - depth.height()) / 2f + 1;
				align(depth);

			} else {
				name.setPos(
						x + (width - name.width())/2f,
						y + (height - name.height())/2f
				);
				align(name);
			}


		}

		@Override
		public String agentMinControlText() { return Messages.get(StartScene.class, "new"); }

		@Override
		protected void onClick() {
			if (newGame) {
				GamesInProgress.selectedClass = null;
				GamesInProgress.curSlot = slot;
				ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
			} else {
				ShatteredPixelDungeon.scene().add(
						new WndGameInProgress(slot, StartScene.this.getClass()));
			}
		}
	}
}
