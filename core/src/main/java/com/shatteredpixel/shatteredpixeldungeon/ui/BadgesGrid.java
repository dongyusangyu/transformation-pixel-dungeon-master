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
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.effects.BadgeBanner;
import com.shatteredpixel.shatteredpixeldungeon.journal.InternalCatalog;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBadge;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class BadgesGrid extends Component {

	ArrayList<BadgeButton> badgeButtons;
	private final boolean globalView;
	private boolean managementLayout;
	private WndBadge openDetail;

	public BadgesGrid( boolean global ){
		super();
		badgeButtons = new ArrayList<>();
		globalView = global;
		buildButtons();
	}

	public ArrayList<BadgeButton> agentMinCliVisibleRows() {
		ArrayList<BadgeButton> rows = new ArrayList<>();
		for (BadgeButton button : badgeButtons) {
			if (button.agentMinCliAvailable()) rows.add(button);
		}
		return rows;
	}

	public boolean agentMinCliOwns(Window window) { return window != null && window == openDetail; }

	private void buildButtons() {
		managementLayout = globalView && InternalCatalog.canManage();
		if (managementLayout) {
			for (Badges.Badge badge : Badges.Badge.values()) {
				if (badge.image >= 0) addBadge(badge, Badges.isUnlocked(badge));
			}
			return;
		}

		for (Badges.Badge badge : Badges.filterReplacedBadges( globalView )) {

			if (badge.type == Badges.BadgeType.HIDDEN) {
				continue;
			}



			addBadge(badge, true);
		}

		if (globalView) {

			ArrayList<Badges.Badge> lockedBadges = new ArrayList<>();
			for (Badges.Badge badge : Badges.Badge.values()) {
				if (badge.type != Badges.BadgeType.HIDDEN && !Badges.isUnlocked(badge) && badge.type != Badges.BadgeType.SECRET) {
					lockedBadges.add(badge);
				}
			}
			Badges.filterBadgesWithoutPrerequisites(lockedBadges);

			for (Badges.Badge badge : lockedBadges) {
				addBadge(badge, false);
			}

		}

	}

	private void addBadge(Badges.Badge badge, boolean unlocked) {
		BadgeButton button = new BadgeButton(badge, unlocked, globalView);
		add(button);
		badgeButtons.add(button);
	}

	@Override
	public void update() {
		if (managementLayout != (globalView && InternalCatalog.canManage())) {
			for (BadgeButton button : badgeButtons) {
				remove(button);
				button.destroy();
			}
			badgeButtons.clear();
			buildButtons();
			layout();
		}
		super.update();
	}

	@Override
	protected void layout() {
		super.layout();
		if (badgeButtons.isEmpty() || width <= 0 || height <= 0) return;

		//determines roughly how much space each badge will get ideally, determines columns based on that
		float badgeArea = (float) Math.sqrt(width * height / badgeButtons.size());
		int nCols = Math.max(1, Math.round(width / badgeArea));

		int nRows = (int) Math.ceil(badgeButtons.size()/(float)nCols);

		float badgeWidth = width()/nCols;
		float badgeHeight = height()/nRows;

		for (int i = 0; i < badgeButtons.size(); i++){
			int row = i / nCols;
			int col = i % nCols;
			BadgeButton button = badgeButtons.get(i);
			button.setPos(
					left() + col * badgeWidth + (badgeWidth - button.width()) / 2,
					top() + row * badgeHeight + (badgeHeight - button.height()) / 2);
			PixelScene.align(button);
		}
	}

	public final class BadgeButton extends Button implements AgentMinMenuRow {

		private Badges.Badge badge;
		private boolean unlocked;
		private final boolean globalView;

		private Image icon;

		private BadgeButton( Badges.Badge badge, boolean unlocked, boolean globalView ) {
			super();

			this.badge = badge;
			this.unlocked = unlocked;
			this.globalView = globalView;

			icon = BadgeBanner.image(badge.image);
			if (!unlocked) {
				icon.brightness(0.4f);
			}
			add(icon);

			setSize( icon.width(), icon.height() );
		}

		@Override
		protected void layout() {
			super.layout();

			icon.x = x + (width - icon.width()) / 2;
			icon.y = y + (height - icon.height()) / 2;
		}

		@Override
		public void update() {
			super.update();
			if (globalView && unlocked != Badges.isUnlocked(badge)) {
				unlocked = Badges.isUnlocked(badge);
				icon.brightness(unlocked ? 1f : 0.4f);
			}

			if (unlocked && Random.Float() < Game.elapsed * 0.1) {
				BadgeBanner.highlight( icon, badge.image );
			}
		}

		@Override
		protected void onClick() {
			Sample.INSTANCE.play( Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f );
			openDetail = new WndBadge(badge, unlocked);
			Game.scene().addToFront(openDetail);
		}

		@Override public String agentMinCliId() { return "journal.badges.entry." + badge.name(); }
		@Override public String agentMinCliText() { return badge.title(); }

		@Override
		public boolean agentMinCliAvailable() {
			return !managementLayout && parent == BadgesGrid.this && exists && isVisible() && isActive()
					&& badge.type != Badges.BadgeType.HIDDEN && (badge.type != Badges.BadgeType.SECRET || unlocked);
		}

		@Override
		public void agentMinCliOpen() {
			if (!agentMinCliAvailable()) throw new IllegalStateException("CONTROL_UNAVAILABLE");
			onClick();
		}

		@Override
		protected boolean onLongClick() {
			if (!globalView || !InternalCatalog.canManage()) return false;
			com.watabou.noosa.Gizmo owner = this;
			while (owner != null && !(owner instanceof Window)) owner = owner.parent;
			for (int i = Game.scene().members.size()-1; i >= 0; i--) {
				com.watabou.noosa.Gizmo member = Game.scene().members.get(i);
				if (member instanceof Window && member.visible && member.active) {
					if (member != owner) return true;
					break;
				}
			}
			if (Badges.setUnlocked(badge, !Badges.isUnlocked(badge))) {
				unlocked = Badges.isUnlocked(badge);
				icon.brightness(unlocked ? 1f : 0.4f);
			}
			return true;
		}

		@Override
		protected String hoverText() {
			return badge.title();
		}
	}

}
