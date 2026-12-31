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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndChallenges;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGame;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndStory;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.input.GameAction;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.RectF;

public class MenuPane extends Component {

	private Image bg;

	private Image depthIcon;
	private BitmapText depthText;
	private Button depthButton;

	private Image challengeIcon;
	private Image redEnvelopeIcon;
    private Image ShuffleIcon;
	private BitmapText challengeText;
	private Button challengeButton;

	private JournalButton btnJournal;
	private MenuButton btnMenu;

	private Toolbar.PickedUpItem pickedUp;

	private BitmapText version;
	private NinePatch versionOverflowBG;

	private DangerIndicator danger;

	public static final int WIDTH = 31;

	@Override
	protected void createChildren() {
		super.createChildren();

		bg = new Image(Assets.Interfaces.menu(), 1, 0, 31, 21);
		add(bg);

		versionOverflowBG = new NinePatch(bg.texture, 1, 22, 6, 8, 3, 0, 2, 0);
		add(versionOverflowBG);

		depthIcon = Icons.get(Dungeon.level.feeling);
		add(depthIcon);

		depthText = new BitmapText(
				Dungeon.displayDepthLabel(Dungeon.depth, Dungeon.branch),
				PixelScene.pixelFont);
		depthText.hardlight( 0xCACFC2 );
		depthText.measure();
		add( depthText );

		depthButton = new Button(){
			@Override
			protected String hoverText() {
				if (Dungeon.level.feeling != Level.Feeling.NONE){
					return Dungeon.level.feeling.desc();
				} else {
					return null;
				}
			}

			@Override
			protected void onClick() {
				super.onClick();

				if (Dungeon.level.feeling == Level.Feeling.NONE){
					GameScene.show(new WndJournal());
				} else {
					GameScene.show(new WndTitledMessage(Icons.getLarge(Dungeon.level.feeling),
							Messages.titleCase(Dungeon.level.feeling.title()),
							Dungeon.level.feeling.desc()));
				}
			}
		};
		add(depthButton);

		addChallengeDisplay();
        if(Dungeon.hero.randomMode){
            ShuffleIcon=Icons.get(Icons.SHUFFLE_LITTLE);
            add(ShuffleIcon);
        }

		btnJournal = new JournalButton();
		add( btnJournal );

		btnMenu = new MenuButton();
		add( btnMenu );

		version = new BitmapText( "v" + Game.version, PixelScene.pixelFont);
		version.alpha( 0.5f );
		add(version);

		danger = new DangerIndicator();
		add( danger );

		add( pickedUp = new Toolbar.PickedUpItem());
	}

	private void addChallengeDisplay() {
		int count = Dungeon.newCycle ? Dungeon.newCycleChallenges.activeCount() : Challenges.activeChallenges();
		if (count == 0 || challengeIcon != null) return;

		Icons icon = Icons.CHAL_COUNT;
		if (!Dungeon.newCycle && Dungeon.isChallenged(Challenges.TEST_MODE)) icon = Icons.TEST_MODE;
		else if (!Dungeon.newCycle && Dungeon.isChallenged(Challenges.EXTREME_ENVIRONMENT)) icon = Icons.REDCHAL_COUNT;
		add(challengeIcon = Icons.get(icon));
		challengeText = new BitmapText(Integer.toString(count), PixelScene.pixelFont);
		challengeText.hardlight(0xCACFC2);
		challengeText.measure();
		add(challengeText);
		challengeButton = new Button() {
			@Override protected void onClick() { GameScene.show(WndChallenges.currentRun()); }
			@Override protected String hoverText() { return Messages.get(WndChallenges.class, "title"); }
		};
		add(challengeButton);
		if (!Dungeon.newCycle && Dungeon.isChallenged(Challenges.RED_ENVELOPE)) {
			add(redEnvelopeIcon = Icons.get(Icons.RED_ENVELOPE));
		}
	}

	public void refreshChallengeDisplay() {
		addChallengeDisplay();
		layout();
	}

	@Override
	protected void layout() {
		super.layout();

		bg.x = x;
		bg.y = y;

		version.scale.set(PixelScene.align(0.5f));
		version.measure();

		float rightMargin = DeviceCompat.isDesktop() ? 1 : 8;
		if (DeviceCompat.isDebug()) rightMargin = 1; //don't care about hiding 'indev'
		float overFlow = version.width()-(bg.width()-4-rightMargin);
		if (overFlow >= 1){
			version.x = x + 2 - overFlow;
			versionOverflowBG.size(overFlow+3, 8);
			versionOverflowBG.x = version.x-3;
			versionOverflowBG.y = y;
		} else {
			version.x = x + 3;
			versionOverflowBG.visible = false;
		}
		version.y = y + 3 - (version.baseLine()*version.scale.y)/2f;
		version.y -= .001f;
		PixelScene.align(version);

		btnMenu.setPos( x + WIDTH - btnMenu.width(), y );

		btnJournal.setPos( btnMenu.left() - btnJournal.width() + 2, y );

		depthText.scale.set(PixelScene.align(0.67f));
		if (challengeText != null) challengeText.scale.set(PixelScene.align(0.67f));

		float depthWidth = badgeWidth(depthIcon, depthText);
		float challengeWidth = badgeWidth(challengeIcon, challengeText);
		float shuffleWidth = badgeWidth(ShuffleIcon, null);
		float redEnvelopeWidth = badgeWidth(redEnvelopeIcon, null);
		float[] badgeLefts = badgeLeftEdges(btnJournal.left(), 1f,
				new float[]{depthWidth, challengeWidth, shuffleWidth, redEnvelopeWidth});
		float badgeTop = y + 8;

		placeCounterBadge(depthIcon, depthText, depthButton, badgeLefts[0], badgeTop, depthWidth);
		if (challengeIcon != null) {
			placeCounterBadge(challengeIcon, challengeText, challengeButton,
					badgeLefts[1], badgeTop, challengeWidth);
		}
		if (ShuffleIcon != null) {
			ShuffleIcon.x = badgeLefts[2] + (shuffleWidth - ShuffleIcon.width()) / 2f;
			ShuffleIcon.y = depthIcon.y;
			if (SPDSettings.interfaceSize() == 0) ShuffleIcon.y++;
			PixelScene.align(ShuffleIcon);
		}
		if (redEnvelopeIcon != null) {
			float shuffleTop = ShuffleIcon != null ? ShuffleIcon.y
					: depthIcon.y + (SPDSettings.interfaceSize() == 0 ? 1 : 0);
			redEnvelopeIcon.x = badgeLefts[3];
			redEnvelopeIcon.y = shuffleTop - 2;
			if (SPDSettings.interfaceSize() == 0) redEnvelopeIcon.y++;
			PixelScene.align(redEnvelopeIcon);
		}


		RectF dangerBounds = dangerBounds(x, y, camera.width, bg.height);
		danger.setRect(dangerBounds.left, dangerBounds.top,
				dangerBounds.width(), dangerBounds.height());
	}

	static RectF dangerBounds(float x, float y, float cameraWidth, float backgroundHeight) {
		float left = x + WIDTH - Tag.SIZE;
		float top = y + backgroundHeight + 1;
		return new RectF(left, top, Math.max(left + Tag.SIZE, cameraWidth), top + DangerIndicator.HEIGHT);
	}

	static float[] badgeLeftEdges(float rightEdge, float gap, float[] widths) {
		float[] leftEdges = new float[widths.length];
		float cursor = rightEdge;
		for (int i = 0; i < widths.length; i++) {
			if (widths[i] > 0f) {
				leftEdges[i] = cursor - widths[i];
				cursor = leftEdges[i] - gap;
			} else {
				leftEdges[i] = Float.NaN;
			}
		}
		return leftEdges;
	}

	private static float badgeWidth(Image icon, BitmapText text) {
		if (icon == null) return 0f;
		return Math.max(icon.width(), text == null ? 0f : text.width());
	}

	private void placeCounterBadge(Image icon, BitmapText text, Button button,
								float left, float top, float width) {
		icon.x = left + (width - icon.width()) / 2f;
		icon.y = top;
		PixelScene.align(icon);

		text.x = left + (width - text.width()) / 2f;
		text.y = icon.y + icon.height();
		PixelScene.align(text);

		float hitLeft = Math.min(icon.x, text.x);
		float hitRight = Math.max(icon.x + icon.width(), text.x + text.width());
		float hitBottom = Math.max(icon.y + icon.height(), text.y + text.height());
		button.setRect(hitLeft, icon.y, hitRight - hitLeft, hitBottom - icon.y);
	}

	public void pickup(Item item, int cell) {
		pickedUp.reset( item,
				cell,
				btnJournal.centerX(),
				btnJournal.centerY());
	}

	public void flashForPage( Document doc, String page ){
		btnJournal.flashingDoc = doc;
		btnJournal.flashingPage = page;
	}

	public void updateKeys(){
		btnJournal.updateKeyDisplay();
	}

	private static class JournalButton extends Button {

		private Image bg;
		private Image journalIcon;
		private KeyDisplay keyIcon;

		private Document flashingDoc = null;
		private String flashingPage = null;

		public JournalButton() {
			super();

			width = bg.width + 4;
			height = bg.height + 10;
		}

		@Override
		public GameAction keyAction() {
			return SPDAction.JOURNAL;
		}

		@Override
		protected void createChildren() {
			super.createChildren();

			bg = new Image( Assets.Interfaces.menuButton(), 2, 2, 13, 11 );
			add( bg );

			journalIcon = new Image( Assets.Interfaces.menuButton(), 31, 0, 11, 6);
			add( journalIcon );

			keyIcon = new KeyDisplay();
			add(keyIcon);
			updateKeyDisplay();
		}

		@Override
		protected void layout() {
			super.layout();

			bg.x = x + 2;
			bg.y = y + 8;

			journalIcon.x = bg.x + (bg.width() - journalIcon.width())/2f;
			journalIcon.y = bg.y + (bg.height() - journalIcon.height())/2f;
			PixelScene.align(journalIcon);

			keyIcon.x = bg.x + 1;
			keyIcon.y = bg.y + 1;
			keyIcon.width = bg.width - 2;
			keyIcon.height = bg.height - 2;
			PixelScene.align(keyIcon);
		}

		private float time;

		@Override
		public void update() {
			super.update();

			if (flashingPage != null){
				journalIcon.am = (float)Math.abs(Math.cos( StatusPane.FLASH_RATE * (time += Game.elapsed) ));
				keyIcon.am = journalIcon.am;
				bg.brightness(0.5f + journalIcon.am);
				if (time >= Math.PI/StatusPane.FLASH_RATE) {
					time = 0;
				}
			}
		}

		public void updateKeyDisplay() {
			keyIcon.updateKeys();
			keyIcon.visible = keyIcon.keyCount() > 0;
			journalIcon.visible = !keyIcon.visible;
			if (keyIcon.keyCount() > 0) {
				bg.brightness(.8f - (Math.min(6, keyIcon.keyCount()) / 20f));
			} else {
				bg.resetColor();
			}
		}

		@Override
		protected void onPointerDown() {
			bg.brightness( 1.5f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp() {
			if (keyIcon.keyCount() > 0) {
				bg.brightness(.8f - (Math.min(6, keyIcon.keyCount()) / 20f));
			} else {
				bg.resetColor();
			}
		}

		@Override
		protected void onClick() {
			time = 0;
			keyIcon.am = journalIcon.am = 1;
			if (flashingPage != null){
				if (flashingDoc == Document.ALCHEMY_GUIDE){
					WndJournal.last_index = 2;
					GameScene.show( new WndJournal() );
				} else if (flashingDoc.pageNames().contains(flashingPage)){
					if (flashingDoc == Document.ADVENTURERS_GUIDE){
						WndJournal.last_index = 1;
					} else if (flashingDoc.isLoreDoc()){
						WndJournal.last_index = 3;
						WndJournal.CatalogTab.currentItemIdx = 3;
					}
					GameScene.show( new WndStory( flashingDoc.pageSprite(flashingPage),
							flashingDoc.pageTitle(flashingPage),
							flashingDoc.pageBody(flashingPage) ){
						@Override
						public void hide() {
							super.hide();
							if (SPDSettings.intro()){
								GameScene.endIntro();
							}
						}
					});
					flashingDoc.readPage(flashingPage);
				} else {
					GameScene.show( new WndJournal() );
				}
				flashingPage = null;
			} else {
				GameScene.show( new WndJournal() );
			}
		}

		@Override
		protected String hoverText() {
			return Messages.titleCase(Messages.get(WndKeyBindings.class, "journal"));
		}
	}

	private static class MenuButton extends Button {

		private Image image;

		public MenuButton() {
			super();
			agentMinControlId("game.menu");

			width = image.width + 4;
			height = image.height + 10;
		}

		@Override
		protected void createChildren() {
			super.createChildren();

			image = new Image( Assets.Interfaces.menuButton(), 17, 2, 12, 11 );
			add( image );
		}

		@Override
		protected void layout() {
			super.layout();

			image.x = x + 2;
			image.y = y + 8;
		}

		@Override
		protected void onPointerDown() {
			image.brightness( 1.5f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp() {
			image.resetColor();
		}

		@Override
		protected void onClick() {
			GameScene.show( new WndGame() );
		}

		@Override
		public GameAction keyAction() {
			return GameAction.BACK;
		}

		@Override
		protected String hoverText() {
			return Messages.titleCase(Messages.get(WndKeyBindings.class, "menu"));
		}
	}
}
