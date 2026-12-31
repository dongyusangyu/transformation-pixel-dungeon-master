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
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Archs;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TitleBackground;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDailies;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndRanking;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndVictoryCongrats;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameMath;
import com.watabou.utils.RectF;

import java.util.ArrayList;

public class RankingsScene extends PixelScene {
	
	private static final float ROW_HEIGHT_MAX	= 20;
	private static final float ROW_HEIGHT_MIN	= 12;

	private static final float MAX_ROW_WIDTH    = 160;

	private static final float GAP	= 4;
	
	private Archs archs;

	@Override
	public void create() {
		
		super.create();

		Music.INSTANCE.playTracks(
				new String[]{Assets.Music.THEME_1, Assets.Music.THEME_2},
				new float[]{1, 1},
				false);

		uiCamera.visible = false;
		
		int w = Camera.main.width;
		int h = Camera.main.height;
		RectF insets = getCommonInsets();

		TitleBackground BG = new TitleBackground(w, h);
		add( BG );

		w -= insets.left + insets.right;
		h -= insets.top + insets.bottom;

		Rankings.INSTANCE.load();
		ArrayList<Rankings.Record> visibleRecords =
				Rankings.INSTANCE.recordsForCycle(showsNewCycleRecords());
		Rankings.Record latestRecord = null;
		if (Rankings.INSTANCE.lastRecord >= 0
				&& Rankings.INSTANCE.lastRecord < Rankings.INSTANCE.records.size()) {
			latestRecord = Rankings.INSTANCE.records.get(Rankings.INSTANCE.lastRecord);
		}

		IconTitle title = new IconTitle( Icons.RANKINGS.get(), Messages.get(this, "title"));
		title.setSize(200, 0);
		title.setPos(
				insets.left + (w - title.reqWidth()) / 2f,
				insets.top + (20 - title.height()) / 2f
		);
		align(title);
		add(title);

		StyledButton btnCycleRankings = new StyledButton(
				Chrome.Type.TOAST_TR, Messages.get(this, "cycle_rankings"), 6) {
			@Override
			protected void onClick() {
				super.onClick();
				ShatteredPixelDungeon.switchNoFade(cycleRankingsScene());
			}
		};
		btnCycleRankings.icon(Icons.get(
				showsNewCycleRecords() ? Icons.RANKINGS : Icons.STAIRS));
		btnCycleRankings.agentMinControlId(showsNewCycleRecords() ? "ranking.normal" : "ranking.new-cycle");
		float cycleButtonWidth = btnCycleRankings.reqWidth() + 6;
		float cycleButtonHeight = btnCycleRankings.reqHeight();
		float cycleButtonTop = insets.top + h - cycleButtonHeight - 2;
		btnCycleRankings.setRect(
				insets.left + w - cycleButtonWidth,
				cycleButtonTop,
				cycleButtonWidth,
				cycleButtonHeight);

		StyledButton btnHeroHall = null;
		if (!showsNewCycleRecords()) {
			btnHeroHall = new StyledButton(
					Chrome.Type.TOAST_TR, Messages.get(this, "hero_hall"), 6) {
				@Override
				protected void onClick() {
					super.onClick();
					ShatteredPixelDungeon.switchNoFade(HeroHallScene.class);
				}
			};
			btnHeroHall.icon(new ItemSprite(EXItemSpriteSheet.HERO_HALL));
			btnHeroHall.agentMinControlId("ranking.hall");
			float hallButtonWidth = btnHeroHall.reqWidth() + 6;
			btnHeroHall.setRect(
					insets.left,
					cycleButtonTop,
					hallButtonWidth,
					cycleButtonHeight);
		}
		
		if (!visibleRecords.isEmpty()) {

			//attempts to give each record as much space as possible, ideally as much space as portrait mode
			float rowHeight = GameMath.gate(
					ROW_HEIGHT_MIN, (h - 26)/visibleRecords.size(), ROW_HEIGHT_MAX);

			float left = (w - Math.min( MAX_ROW_WIDTH, w )) / 2 + GAP;
			float top = (h - rowHeight * visibleRecords.size()) / 2;
			
			int pos = 0;
			
			for (Rankings.Record rec : visibleRecords) {
				Record row = new Record(pos, rec == latestRecord, rec);
				float offset = 0;
				if (rowHeight <= 14){
					offset = (pos % 2 == 1) ? 5 : -5;
				}
				row.setRect( insets.left + left+offset, insets.top + top + pos * rowHeight, w - left * 2, rowHeight );
				add(row);
				
				pos++;
			}
			
			int totalNumber = Rankings.INSTANCE.totalNumber(showsNewCycleRecords());
			int wonNumber = Rankings.INSTANCE.wonNumber(showsNewCycleRecords());
			if (totalNumber >= Rankings.TABLE_SIZE) {
				
				RenderedTextBlock label = PixelScene.renderTextBlock( 8 );
				label.hardlight( 0xCCCCCC );
				label.setHightlighting(true, Window.SHPX_COLOR);
				label.text(Messages.get(RankingsScene.class, "total")
						+ " _" + wonNumber + "_/" + totalNumber);
				add( label );
				
				label.setPos(
						insets.left + (w - label.width()) / 2,
						cycleButtonTop - label.height() - 2
				);
				align(label);

			}
			
		} else {

			RenderedTextBlock noRec = PixelScene.renderTextBlock(Messages.get(this, "no_games"), 8);
			noRec.hardlight( 0xCCCCCC );
			noRec.setPos(
					insets.left + (w - noRec.width()) / 2,
					insets.top + (h - noRec.height()) / 2
			);
			align(noRec);
			add(noRec);
			
		}

		ExitButton btnExit = new ExitButton();
		btnExit.setPos( Camera.main.width - btnExit.width() - insets.right, insets.top );
		add( btnExit );

		float left = insets.left + (PixelScene.landscape() && !DeviceCompat.isDesktop() ? 10 : 0);

		if (!showsNewCycleRecords() && (Rankings.INSTANCE.latestDaily != null
				|| Rankings.INSTANCE.latestDailyReplay != null || !Rankings.INSTANCE.dailyScoreHistory.isEmpty())) {
			IconButton btnDailies = new IconButton(Icons.CALENDAR.get()) {
				@Override
				protected void onClick() {
					ShatteredPixelDungeon.scene().addToFront(new WndDailies());
				}

				@Override
				protected void onPointerUp() {
					icon.hardlight(0.5f, 1f, 2f);
				}
			};
			btnDailies.agentMinControlId("ranking.daily");
			btnDailies.icon().hardlight(0.5f, 1f, 2f);
			btnDailies.setRect( left, insets.top, 16, 20 );
			left += 16;
			add(btnDailies);
		}

		if (!showsNewCycleRecords() && Dungeon.daily){
			addToFront(new WndDailies());
		} else if (!showsNewCycleRecords()
				&& Badges.isUnlocked(Badges.Badge.VICTORY)
				&& !SPDSettings.victoryNagged()) {
			SPDSettings.victoryNagged(true);
			add(new WndVictoryCongrats());
		}

		IconButton btnClear = new IconButton(Icons.CLOSE.get()) {
			@Override protected String hoverText() {
				return Messages.get(RankingsScene.class, "clear_title");
			}
			@Override protected void onClick() {
				addToFront(new WndOptions(Icons.get(Icons.WARNING),
						Messages.get(RankingsScene.class, "clear_title"),
						Messages.get(RankingsScene.class, "clear_confirm"),
						Messages.get(RankingsScene.class, "delete_yes"),
						Messages.get(RankingsScene.class, "delete_no")) {
					@Override protected void onSelect(int index) {
						if (index != 0) return;
						if (Rankings.INSTANCE.clearRecords()) {
							ShatteredPixelDungeon.switchNoFade(RankingsScene.this.getClass());
						} else {
							addToFront(new WndMessage(Messages.get(RankingsScene.class, "delete_failed")));
						}
					}
				});
			}
		};
		btnClear.setRect(left, insets.top, 16, 20);
		add(btnClear);

		add(btnCycleRankings);
		if (btnHeroHall != null) {
			add(btnHeroHall);
		}

		fadeIn();
	}

	@Override
	public void destroy() {
		super.destroy();
		//so that opening daily records does not trigger WndDailies opening on future visits
		Dungeon.daily = Dungeon.dailyReplay = false;
	}

	@Override
	protected void onBackPressed() {
		ShatteredPixelDungeon.switchNoFade(TitleScene.class);
	}

	public void agentMinCliBack() { onBackPressed(); }

	protected boolean showsNewCycleRecords() {
		return false;
	}

	protected Class<? extends PixelScene> cycleRankingsScene() {
		return NewCycleRankingsScene.class;
	}
	
	public static class Record extends Button {
		
		private static final float GAP	= 4;
		
		private static final int[] TEXT_WIN	= {0xFFFF88, 0xB2B25F};
		private static final int[] TEXT_LOSE= {0xDDDDDD, 0x888888};
		private static final int FLARE_WIN	= 0x888866;
		private static final int FLARE_LOSE	= 0x666666;
		
		private Rankings.Record rec;
		private boolean fromHeroHall;
		
		protected Image shield;
		private Flare flare;
		private BitmapText position;
		private RenderedTextBlock desc;
		private Image steps;
		private BitmapText depth;
		private Image classIcon;
		private BitmapText level;
		
		public Record( int pos, boolean latest, Rankings.Record rec ) {
			this(pos, latest, rec, false);
		}

		public Record( int pos, boolean latest, Rankings.Record rec, boolean fromHeroHall ) {
			super();
			
			this.rec = rec;
			if (rec.gameID != null && rec.gameID.matches("[A-Za-z0-9_.:-]{1,100}")) {
				agentMinControlId("ranking.record." + rec.gameID);
			}
			this.fromHeroHall = fromHeroHall;
			
			if (latest) {
				flare = new Flare( 6, 24 );
				flare.angularSpeed = 90;
				flare.color( rec.win ? FLARE_WIN : FLARE_LOSE );
				addToBack( flare );
			}

			if (fromHeroHall || pos != Rankings.TABLE_SIZE-1) {
				position.text(Integer.toString(pos + 1));
			} else
				position.text(" ");
			position.measure();
			
			desc.text( Messages.titleCase(rec.desc()) );

			int odd = pos % 2;
			
			if (rec.win) {
				shield.copy( new ItemSprite(ItemSpriteSheet.AMULET, null) );
				position.hardlight( TEXT_WIN[odd] );
				desc.hardlight( TEXT_WIN[odd] );
				depth.hardlight( TEXT_WIN[odd] );
				level.hardlight( TEXT_WIN[odd] );
			} else {
				position.hardlight( TEXT_LOSE[odd] );
				desc.hardlight( TEXT_LOSE[odd] );
				depth.hardlight( TEXT_LOSE[odd] );
				level.hardlight( TEXT_LOSE[odd] );

				if (rec.depth != 0){
					depth.text(rec.newCycle
							? Dungeon.displayDepthLabel(rec.depth, TowerLevel.BRANCH)
							: Integer.toString(rec.depth));
					depth.measure();
					steps.copy(Icons.STAIRS.get());

					add(steps);
					add(depth);
				}

				if (rec.ascending){
					shield.copy( new ItemSprite(ItemSpriteSheet.AMULET, null) );
					shield.hardlight(0.4f, 0.4f, 0.7f);
				}

			}

			if (rec.daily){
				shield.copy( Icons.get(Icons.CALENDAR) );
				shield.hardlight(0.5f, 1f, 2f);
			} else if (!rec.customSeed.isEmpty()){
				shield.copy( Icons.get(Icons.SEED) );
				shield.hardlight(1f, 1.5f, 0.67f);
			}

			if (rec.herolevel != 0){
				level.text( Integer.toString(rec.herolevel) );
				level.measure();
				add(level);
			}
			
			classIcon.copy( Icons.get( rec.heroClass ) );
			if (rec.heroClass == HeroClass.ROGUE){
				//cloak of shadows needs to be brightened a bit
				classIcon.brightness(2f);
			}
		}
		
		@Override
		protected void createChildren() {
			
			super.createChildren();
			
			shield = new Image(new ItemSprite( ItemSpriteSheet.TOMB, null ));
			add( shield );
			
			position = new BitmapText( PixelScene.pixelFont);
			add( position );
			
			desc = renderTextBlock( 7 );
			add( desc );

			depth = new BitmapText( PixelScene.pixelFont);

			steps = new Image();
			
			classIcon = new Image();
			add( classIcon );

			level = new BitmapText( PixelScene.pixelFont);
		}
		
		@Override
		protected void layout() {
			
			super.layout();
			
			shield.x = x + (16 - shield.width) / 2f;
			shield.y = y + (height - shield.height) / 2f;
			align(shield);
			
			position.x = shield.x + (shield.width - position.width()) / 2f;
			position.y = shield.y + (shield.height - position.height()) / 2f + 1;
			align(position);
			
			if (flare != null) {
				flare.point( shield.center() );
			}

			classIcon.x = x + width - 16 + (16 - classIcon.width())/2f;
			classIcon.y = shield.y + (16 - classIcon.height())/2f;
			align(classIcon);

			level.x = classIcon.x + (classIcon.width - level.width()) / 2f;
			level.y = classIcon.y + (classIcon.height - level.height()) / 2f + 1;
			align(level);

			steps.x = x + width - 32 + (16 - steps.width())/2f;
			steps.y = shield.y + (16 - steps.height())/2f;
			align(steps);

			depth.x = steps.x + (steps.width - depth.width()) / 2f;
			depth.y = steps.y + (steps.height - depth.height()) / 2f + 1;
			align(depth);

			desc.maxWidth((int)(steps.x - (x + 16 + GAP)));
			desc.setPos(x + 16 + GAP, shield.y + (shield.height - desc.height()) / 2f + 1);
			align(desc);
		}
		
		@Override
		protected void onClick() {
			openDetails();
		}

		void openDetails() {
			ShatteredPixelDungeon.scene().addToFront(new WndRanking(rec, fromHeroHall));
		}

		@Override protected boolean onLongClick() {
			if (fromHeroHall) return false;
			parent.add(new WndOptions(Icons.get(Icons.WARNING),
					Messages.get(RankingsScene.class, "delete_title"),
					Messages.get(RankingsScene.class, "delete_confirm"),
					Messages.get(RankingsScene.class, "delete_yes"),
					Messages.get(RankingsScene.class, "delete_no")) {
				@Override protected void onSelect(int index) {
					if (index != 0) return;
					if (Rankings.INSTANCE.removeRecord(rec)) {
						ShatteredPixelDungeon.switchNoFade(rec.newCycle ? NewCycleRankingsScene.class : RankingsScene.class);
					} else {
						ShatteredPixelDungeon.scene().add(new WndMessage(Messages.get(RankingsScene.class, "delete_failed")));
					}
				}
			});
			return true;
		}
	}
}
