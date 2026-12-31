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

package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.SparseArray;
import java.util.ArrayList;

public class TargetedCell extends Image implements Bundlable {

	public int pos;
	public float time;

	public static final int DEFAULT_COLOR = 0xFF4444;
	private static final float PAUSE_TIME = 0.6f;
	// Keep the warning at 80% opacity and size while the game awaits input.
	private static final float SCALE_FACTOR = 0.4368f;
	private float left;
	private boolean persistent = true;
	private int color = DEFAULT_COLOR;
	private Icons markerIcon = Icons.TARGET;
	private RitualSigil sigil;
	private int ownerId = -1;
	private String warningGroup = "";
	private static final ArrayList<TargetedCell> liveWarnings = new ArrayList<>();

	public static SparseArray<TargetedCell> cells = new SparseArray<>();

	public TargetedCell() {
	}

	public void reset( int pos, float time ) {
		unregister();
		revive();
		persistent = true;
		ownerId = -1;
		warningGroup = "";
		markerIcon = Icons.TARGET;
		sigil = null;
		resetVisuals(pos, time);
		synchronized (cells) {
			cells.put(pos, this);
			liveWarnings.add(this);
		}
	}

	private void resetVisuals(int pos, float time) {
		copy(sigil == null ? Icons.get(markerIcon) : sigil.image());
		origin.set(width/2f, height/2f);
		camera = null;

		this.pos = pos;
		centerOnTile();
		hardlight(DEFAULT_COLOR);
		color = DEFAULT_COLOR;

		left = 1f;
		this.time = time;
		alpha(1f);
		scale.set(1f);

	}

	/** Initializes saved warnings only after the destination level is active. */
	public void restoreVisuals() {
		int savedColor = color;
		resetVisuals(pos, time);
		warningColor(savedColor);
		camera = null;
		revive();
	}

	public TargetedCell( int pos, int color ) {
		this(pos, color, Actor.TICK);
	}

	public TargetedCell( int pos, int color, float timeUntilEffect ) {
		this();
		// A turn-based warning must survive while the game is idle in menus or
		// while the player is deciding. Its callers refresh it as the action waits.
		persistent = true;
		resetVisuals(pos, Actor.now() + Math.max(Actor.TICK, timeUntilEffect));
		warningColor(color);
		synchronized (cells) { liveWarnings.add(this); }
	}

	public TargetedCell warningColor(int color) {
		this.color = color;
		hardlight(color);
		return this;
	}

	public TargetedCell warningIcon(Icons icon) {
		sigil = null;
		markerIcon = icon;
		copy(Icons.get(icon));
		origin.set(width/2f, height/2f);
		centerOnTile();
		hardlight(color);
		return this;
	}

	public void warningStyle(Icons icon, int color) {
		if (sigil != null || markerIcon != icon) warningIcon(icon);
		if (this.color != color) warningColor(color);
	}

	public void warningSigil(RitualSigil shape) {
		markerIcon = Icons.TARGET;
		sigil = shape;
		copy(shape.image());
		origin.set(width/2f, height/2f);
		centerOnTile();
		hardlight(color);
	}

	private void centerOnTile() {
		point(DungeonTilemap.tileToWorld(pos).offset(
				(DungeonTilemap.SIZE - width) / 2f, (DungeonTilemap.SIZE - height) / 2f));
	}

	// Pending actions own their warnings; animation time must not end them.
	public TargetedCell ownedBy(Actor owner) {
		return ownedBy(owner, "");
	}

	public TargetedCell ownedBy(Actor owner, String group) {
		synchronized (cells) {
			if (cells.get(pos) == this) cells.remove(pos);
			ownerId = owner.id();
			warningGroup = group;
		}
		return this;
	}

	public boolean belongsTo(Actor owner, String group) {
		return ownerId == owner.id() && warningGroup.equals(group);
	}

	/** Source actor, if it is still scheduled. The marker never exposes the raw id to consumers. */
	public Actor warningOwner() {
		return ownerId < 0 ? null : Actor.findById(ownerId);
	}

	public static ArrayList<TargetedCell> all() {
		synchronized (cells) { return new ArrayList<>(liveWarnings); }
	}

	public static void clear(Actor owner) {
		clear(owner, null);
	}

	public static void clear(Actor owner, String group) {
		clearOwner(owner.id(), group);
	}

	/** Saved source identity remains available when its Actor no longer exists. */
	public static void clearOwner(int ownerId) {
		clearOwner(ownerId, null);
	}

	private static void clearOwner(int id, String group) {
		for (TargetedCell warning : all()) {
			if (warning.ownerId == id && (group == null || group.equals(warning.warningGroup))) {
				warning.killAndErase();
			}
		}
	}

	public static void clearAll() {
		for (TargetedCell warning : all()) warning.killAndErase();
		synchronized (cells) { cells.clear(); }
	}

	@Override
	public void update() {
		if (ownerId < 0 && persistent && Actor.now() >= time) {
			killAndErase();
			return;
		}
		left -= Game.elapsed;
		if (persistent && (ownerId >= 0 || time >= Actor.now())) {
			left = Math.max(left, PAUSE_TIME);
		}
		if (left > 0) {
			float intensity = (float)Math.pow(left, SCALE_FACTOR);
			alpha(intensity);
			scale.set(intensity);
		} else {
			time = 0;
			if (persistent) kill();
			else killAndErase();
		}
	}

	private void unregister() {
		synchronized (cells) {
			if (cells.get(pos) == this) cells.remove(pos);
			liveWarnings.remove(this);
		}
	}

	@Override
	public void kill() {
		unregister();
		super.kill();
	}

	@Override
	public void killAndErase() {
		super.killAndErase();
		final com.watabou.glwrap.Vertexbuffer released = buffer;
		buffer = null;
		dirty = true;
		if (released != null) Game.runOnRenderThread(released::delete);
	}

	@Override
	public void destroy() {
		super.destroy();
		// A saved warning may be reattached when GameScene is recreated.
		buffer = null;
	}

	public static void fixTime(float min) {
		synchronized (cells) {
			for (TargetedCell c : liveWarnings) {
				c.time -= min;
			}
		}
	}

	private static final String POS = "pos";
	private static final String TIME = "time";

	@Override
	public void storeInBundle(Bundle bundle) {
		bundle.put(POS, pos);
		bundle.put(TIME, time);
		bundle.put("color", color);
		if (markerIcon != Icons.TARGET) bundle.put("warning_icon", markerIcon);
		if (sigil != null) bundle.put("warning_sigil", sigil);
		bundle.put("warning_owner", ownerId);
		bundle.put("warning_group", warningGroup);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		unregister();
		pos = bundle.getInt(POS);
		time = bundle.getFloat(TIME);
		persistent = true;
		color = bundle.contains("color") ? bundle.getInt("color") : DEFAULT_COLOR;
		markerIcon = bundle.contains("warning_icon") ? bundle.getEnum("warning_icon", Icons.class) : Icons.TARGET;
		sigil = bundle.contains("warning_sigil") ? bundle.getEnum("warning_sigil", RitualSigil.class) : null;
		ownerId = bundle.contains("warning_owner") ? bundle.getInt("warning_owner") : -1;
		warningGroup = bundle.contains("warning_group") ? bundle.getString("warning_group") : "";
		synchronized (cells) {
			if (ownerId < 0) cells.put(pos, this);
			liveWarnings.add(this);
		}
	}
}
