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
import com.shatteredpixel.shatteredpixeldungeon.NewCycleChallenges;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class WndChallenges extends Window {

	private final int WIDTH = 115;
	private static final int TTL_HEIGHT = 16;
	private static final int BTN_HEIGHT = 16;
	private static final int GAP        = 1;

	private boolean editable;
	private final ScrollPane pane;
	private ArrayList<IconButton> infos = new ArrayList<>();
	private ArrayList<ConduitBox> boxes;
	private final List<String> rowIds = new ArrayList<>();
	private final NewCycleChallenges cycle;
	private final String titleKey;

	public WndChallenges( int checked, boolean editable ) {
		this(checked, null, editable, "title");
	}

	public static void showNewCycleSelection() {
		if (Dungeon.canOpenTowerChallengesAtSurface()) {
			NewCycleChallenges snapshot = Dungeon.newCycleChallenges;
			GameScene.show(new WndChallenges(0, snapshot, !snapshot.confirmed(),
					Dungeon.newCycle ? "cycle_title" : "tower_test_title"));
		}
	}

	public static WndChallenges currentRun() {
		return Dungeon.newCycle ? new WndChallenges(Dungeon.newCycleChallenges, false)
				: new WndChallenges(Dungeon.challenges, false);
	}

	public WndChallenges(NewCycleChallenges snapshot, boolean allowSelection) {
		this(0, snapshot, allowSelection && !snapshot.confirmed(), "cycle_title");
	}

	private WndChallenges(int checked, NewCycleChallenges cycle, boolean editable, String titleKey) {
		this.editable = editable;
		this.cycle = cycle;
		this.titleKey = titleKey;

		if (cycle == null) {
			rowIds.addAll(Arrays.asList(Challenges.NAME_IDS));
		} else {
			for (NewCycleChallenges.Option option : NewCycleChallenges.options()) rowIds.add(option.id());
			for (String id : cycle.ids()) {
				if (!rowIds.contains(id)) rowIds.add(id);
			}
		}

		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, titleKey), 12);
		title.hardlight( TITLE_COLOR );
		title.setPos(
				(WIDTH - title.width()) / 2,
				(TTL_HEIGHT - title.height()) / 2
		);
		PixelScene.align(title);
		add( title );

		float paneTop = title.bottom() + 2;
		if (cycle != null) {
			String statusKey = editable ? "cycle_edit" : cycle.confirmed() ? "cycle_locked"
					: cycle.configured() ? "cycle_draft" : "cycle_pending";
			RenderedTextBlock status = PixelScene.renderTextBlock(6);
			status.text(Messages.get(this, statusKey), WIDTH - 2);
			status.setPos(1, paneTop);
			add(status);
			paneTop = status.bottom() + 2;
		}
		int footer = cycle != null && editable ? BTN_HEIGHT + GAP : 0;
		int desiredHeight = cycle == null ? (rowIds.size() + 1) * (BTN_HEIGHT + GAP)
				: (int) Math.ceil(paneTop) + rowIds.size() * (BTN_HEIGHT + GAP) + 2 + footer;
		int height = Math.min(desiredHeight, (int)(PixelScene.uiCamera.height * 0.8f));
		resize(WIDTH, height);
		boxes = new ArrayList<>();

		float pos = 2;
		int i = 0;

		pane = new ScrollPane(new Component()) {
			@Override
			public void onClick(float x, float y) {
				int size = boxes.size();
				if (editable) {
					for (int i = 0; i < size; i++) {
						if (boxes.get(i).onClick(x, y)) {

							break;
						}
					}

				}

				size = infos.size();
				for (int i = 0; i < size; i++) {
					if (infos.get(i).inside(x, y)) {
						String challenge = rowIds.get(i);

						showChallengeInfo(challenge);

						break;
					}
				}
			}
		};
		add(pane);
		pane.setRect(0, paneTop, WIDTH, height - paneTop - footer);
		Component content = pane.content();
		int index = 0;
		for (String challenge : rowIds) {
			int mask = cycle == null ? Challenges.MASKS[i] : 0;
			Image icon;
			if (cycle != null) {
				icon = towerIcon(challenge);
			} else if (mask == Challenges.HARSH_ENVIRONMENT) {
				icon = Challenges.icon(25);
			} else if (mask == Challenges.EXTREME_ENVIRONMENT) {
				icon = Challenges.icon(38);
			} else if (mask == Challenges.RED_ENVELOPE) {
				icon = Challenges.icon(40);
			} else if (mask == Challenges.TEST_MODE) {
				icon = Challenges.icon(12);
			} else {
				int offset = boxes.get(1).checked() ? 26 : boxes.get(0).checked() ? 13 : 0;
				icon = Challenges.icon(index++ + offset);
			}

			ConduitBox cb = new ConduitBox(challengeTitle(challenge), icon);

			cb.checked(cycle == null ? (checked & mask) != 0
					: editable ? NewCycleChallenges.playable(challenge) && cycle.contains(challenge) : cycle.active(challenge));
			cb.active = editable && (cycle == null || NewCycleChallenges.playable(challenge));
			if (mask == Challenges.HARSH_ENVIRONMENT){
				cb.textColor(0xFFA500);
			}else if (mask == Challenges.EXTREME_ENVIRONMENT){
				cb.textColor(0xFF0000);
			}

			if (++i > 0) {
				pos += GAP;
			}
			cb.setRect( 0, pos, WIDTH-16, BTN_HEIGHT );

			content.add( cb );
			boxes.add( cb );

			IconButton info = new IconButton(Icons.get(Icons.INFO)) {
				@Override
				protected void onClick() {
					super.onClick();
					showChallengeInfo(challenge);
				}
				@Override
				protected void layout() {
					super.layout();
					hotArea.y = -5000;
				}
			};
			if (!editable) info.agentMinControlId("ranking.challenge.info." + challenge);
			info.setRect(cb.right(), pos, 16, BTN_HEIGHT);
			content.add(info);
			infos.add(info);

			pos = cb.bottom();

		}

		content.setSize(WIDTH, pos);
		if (footer > 0) {
			RedButton cancel = new RedButton(Messages.get(this, "cycle_cancel")) {
				@Override protected void onClick() { hide(); }
			};
			RedButton confirm = new RedButton(Messages.get(this, "cycle_confirm")) {
				@Override protected void onClick() { confirmCycleSelection(); }
			};
			cancel.setRect(0, height - BTN_HEIGHT, (WIDTH-GAP)/2, BTN_HEIGHT);
			confirm.setRect(cancel.right()+GAP, cancel.top(), cancel.width(), BTN_HEIGHT);
			add(cancel);
			add(confirm);
		}
	}

	private void confirmCycleSelection() {
		ArrayList<String> selected = new ArrayList<>();
		for (int i = 0; i < boxes.size(); i++) {
			if (boxes.get(i).checked()) selected.add(rowIds.get(i));
		}
		GameScene.show(new WndOptions(Icons.get(Icons.CHALLENGE_COLOR), Messages.get(this, titleKey),
				Messages.get(this, "cycle_confirm_body", selected.size()), Messages.get(this, "cycle_confirm"),
				Messages.get(this, "cycle_cancel")) {
			@Override protected void onSelect(int index) {
				if (index != 0) return;
				if (Dungeon.confirmNewCycleChallenges(selected)) {
					WndChallenges.this.hide();
					GameScene.updateChallengeDisplay();
				} else {
					GameScene.show(new WndMessage(Messages.get(WndChallenges.class, "cycle_failed")));
				}
			}
		});
	}

	public ScrollPane agentMinCliScrollPane() {
		return editable ? null : pane;
	}

	static void addInfoWindowToFront(Group scene, Gizmo infoWindow) {
		scene.addToFront(infoWindow);
	}

	private WndTitledMessage infoWindow;

	private String challengeTitle(String id) {
		if (cycle == null) return Messages.titleCase(Messages.get(Challenges.class, id));
		if (NewCycleChallenges.find(id) != null) {
			String title = Messages.titleCase(Messages.get(WndChallenges.class, "cycle_" + id));
			return NewCycleChallenges.Option.COGNITIVE_ANOMALY.id().equals(id)
					? Messages.get(WndChallenges.class, "cycle_preparing", title) : title;
		}
		return Messages.get(WndChallenges.class, "cycle_unknown_title");
	}

	private static Image towerIcon(String id) {
		NewCycleChallenges.Option option = NewCycleChallenges.find(id);
		if (option == null) return Icons.get(Icons.CHALLENGE_COLOR);

		int index = option.iconIndex();
		int size = 16;
		Image icon = new Image(Assets.Interfaces.TOWER_CHALLENGE_ICONS);
		int columns = (int) icon.width / size;
		icon.frame(index % columns * size, index / columns * size, size, size);
		return icon;
	}

	public boolean agentMinCliOwnsInfo(Window window) {
		return window != null && window == infoWindow;
	}

	private void showChallengeInfo(String challenge) {
		String description;
		if (cycle == null) {
			description = challengeDescription(challenge);
		} else {
			String key = "cycle_" + challenge + "_desc";
			description = NewCycleChallenges.find(challenge) != null ? Messages.get(WndChallenges.class, key)
					: Messages.get(WndChallenges.class, "cycle_unknown", challenge);
			if (cycle.contains(challenge) && !cycle.active(challenge)) {
				String status = cycle.confirmed() || !NewCycleChallenges.playable(challenge)
						? "cycle_saved_inactive" : "cycle_draft";
				description = Messages.get(this, status) + "\n\n" + description;
			}
		}
		Image icon = cycle == null ? Icons.get(Icons.CHALLENGE_COLOR) : towerIcon(challenge);
		infoWindow = new WndTitledMessage(icon, challengeTitle(challenge), description);
		addInfoWindowToFront(ShatteredPixelDungeon.scene(), infoWindow);
	}

	public void updateConduitBox() {
		for(int i=0;i<boxes.size();i++){
			int index1 = 0 ;
			if (Challenges.MASKS[i] == Challenges.HARSH_ENVIRONMENT){
				index1 = 25;
			}else if (Challenges.MASKS[i] == Challenges.EXTREME_ENVIRONMENT){
				index1 = 38;
			}else if (Challenges.MASKS[i] == Challenges.RED_ENVELOPE){
				index1 = 40;
			}else if (Challenges.MASKS[i] == Challenges.TEST_MODE){
				index1 = 12;
			}else{
				index1 = i-2;
				if(boxes.get(1).checked()){
					index1+=26;
				}else if(boxes.get(0).checked()){
					index1+=13;
				}
				boxes.get(i).update(index1);
			}

		}
	}


	@Override
	public void onBackPressed() {

		if (editable && cycle == null) {
			int value = 0;
			int mark = 0 ;
			boolean mark1 = false;
			for (int i=0; i < boxes.size(); i++) {
				if (boxes.get( i ).checked()) {
					value |= Challenges.MASKS[i];
					mark = i;
					if(i < 2){
						mark1 = true;
					}
					if (i == 1){
						value |= Challenges.MASKS[i-1];
					}

				}
			}
			if(mark1 && mark <  2){
				value |= Challenges.MASKS[Random.Int(Challenges.MASKS.length-2)+2];
			}
			SPDSettings.challenges( value );
		}

		super.onBackPressed();
	}

	public class ConduitBox extends CheckBox{
		private Image symbolIcon = null;

		public ConduitBox(String label) {
			super(label);
		}
		public ConduitBox( String label, Image icon ) {
			super( label );
			symbolIcon = icon;
			add(symbolIcon);
			icon( Icons.get( Icons.UNCHECKED ) );
		}

		@Override
		protected void onClick() {
			super.onClick();
			if (cycle == null) WndChallenges.this.updateConduitBox();
		}


		protected boolean onClick(float x, float y) {

			if (!inside(x, y) || !active) return false;
			Sample.INSTANCE.play(Assets.Sounds.CLICK);
			onClick();
			return true;
		}
		protected  void update(int index) {

			if (this.symbolIcon != null) {
				remove( this.symbolIcon );
			}
			symbolIcon = Challenges.icon(index);
			if (this.symbolIcon != null) {
				add( this.symbolIcon );
				layout();
			}

		}

		@Override
		protected void layout() {
			super.layout();
			hotArea.width = hotArea.height = 0;

			if (symbolIcon != null) {
				float margin = (height - symbolIcon.height) / 2;

				symbolIcon.x = x + margin;
				symbolIcon.y = y + margin;
				PixelScene.align(symbolIcon);
				float labelX = symbolIcon.x + symbolIcon.width + 2;
				int available = (int) (icon.x - labelX - 2);
				if (cycle != null && available > 0 && text.width() > available) {
					remove(text);
					text = PixelScene.renderTextBlock(text.text(), 7);
					if (text.width() > available) text.maxWidth(available);
					add(text);
				}
				text.setPos(labelX, y + (height - text.height()) / 2);
				PixelScene.align(text);
			}

		}
	}

	private static String challengeDescription(String challenge) {
		if (!"negative".equals(challenge)) {
			return Messages.get(Challenges.class, challenge + "_desc");
		}

		return Messages.get(Challenges.class, challenge + "_desc", currentNegativeTalentGroup());
	}

	private static int currentNegativeTalentGroup() {
		ArrayList<Talent> pool = Talent.getNegativeTalent();
		for (int group = 1; group < Talent.negativeTalent.size(); group++) {
			if (!Talent.negativeTalent.get(group).isEmpty()
					&& pool.contains(Talent.negativeTalent.get(group).get(0))) {
				return group;
			}
		}
		return 1;
	}
}
/*
public class WndChallenges extends Window {

	private static final int WIDTH		= 120;
	private static final int TTL_HEIGHT = 16;
	private static final int BTN_HEIGHT = 16;
	private static final int GAP        = 1;


	private boolean editable;
	private ArrayList<CheckBox> boxes;
	public WndChallenges( int checked, boolean editable ) {

		super();

		this.editable = editable;

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get(this, "title"), 12 );
		title.hardlight( TITLE_COLOR );
		title.setPos(
				(WIDTH - title.width()) / 2,
				(TTL_HEIGHT - title.height()) / 2
		);
		PixelScene.align(title);
		add( title );

		boxes = new ArrayList<>();

		float pos = TTL_HEIGHT;
		for (int i=0; i < Challenges.NAME_IDS.length; i++) {

			final String challenge = Challenges.NAME_IDS[i];

			CheckBox cb = new CheckBox( Messages.titleCase(Messages.get(Challenges.class, challenge)) );
			cb.checked( (checked & Challenges.MASKS[i]) != 0 );
			cb.active = editable;

			if (i > 0) {
				pos += GAP;
			}
			cb.setRect( 0, pos, WIDTH-16, BTN_HEIGHT );

			add( cb );
			boxes.add( cb );

			IconButton info = new IconButton(Icons.get(Icons.INFO)){
				@Override
				protected void onClick() {
					super.onClick();
					ShatteredPixelDungeon.scene().add(
							new WndMessage(Messages.get(Challenges.class, challenge+"_desc"))
					);
				}
			};
			info.setRect(cb.right(), pos, 16, BTN_HEIGHT);
			add(info);

			pos = cb.bottom();
		}
		resize( WIDTH, (int)pos );
	}

	@Override
	public void onBackPressed() {

		if (editable) {
			int value = 0;
			for (int i=0; i < boxes.size(); i++) {
				if (boxes.get( i ).checked()) {
					value |= Challenges.MASKS[i];
				}
			}
			SPDSettings.challenges( value );
		}

		super.onBackPressed();
	}
}

 */


