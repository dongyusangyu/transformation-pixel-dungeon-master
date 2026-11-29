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

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.effects.ShadowBox;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.PointerArea;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.Point;
import com.watabou.utils.RectF;
import com.watabou.utils.Signal;

import java.util.ArrayDeque;
import java.util.concurrent.Callable;

public class Window extends Group implements Signal.Listener<KeyEvent> {

	private Object sceneRestoreIdentity;

	public final Object sceneRestoreIdentity() {
		if (sceneRestoreIdentity == null) sceneRestoreIdentity = new Object();
		return sceneRestoreIdentity;
	}

	/** Modal layers in the same pending interaction may share one identity. */
	protected final void shareSceneRestoreIdentity(Object identity) {
		sceneRestoreIdentity = identity;
	}

	/** Retain logical identity without retaining the old window or its controls. */
	public final Callable<? extends Window> preserveForSceneRestore() {
		Callable<? extends Window> factory = sceneRestoreFactory();
		if (factory == null) return null;
		Object identity = sceneRestoreIdentity();
		return () -> {
			Window restored = factory.call();
			if (restored != null) restored.sceneRestoreIdentity = identity;
			return restored;
		};
	}

	/** Optional factory for an in-process scene rebuild. Capture data, not the old window. */
	protected Callable<? extends Window> sceneRestoreFactory() {
		return null;
	}

	protected int width;
	protected int height;

	protected int xOffset;
	protected int yOffset;
	private RectF positionedSafeInsets;

	protected PointerArea blocker;
	protected ShadowBox shadow;
	protected NinePatch chrome;

	public static final int WHITE = 0xFFFFFF;
	public static final int TITLE_COLOR = 0xFFFF44;
	public static final int SHPX_COLOR = 0x33BB33;

	public static final int TPX_COLOR = 0xA570FF;

	public Window() {
		this( 0, 0, Chrome.get( Chrome.Type.WINDOW ) );
	}

	public Window( int width, int height ) {
		this( width, height, Chrome.get( Chrome.Type.WINDOW ) );
	}

	public Window( int width, int height, NinePatch chrome ) {
		super();

		blocker = new PointerArea( 0, 0, PixelScene.uiCamera.width, PixelScene.uiCamera.height ) {
			@Override
			protected void onClick( PointerEvent event ) {
				if (Window.this.parent != null && !Window.this.chrome.overlapsScreenPoint(
					(int) event.current.x,
					(int) event.current.y )) {

					onBackPressed();
				}
			}
		};
		blocker.camera = PixelScene.uiCamera;
		add( blocker );

		this.chrome = chrome;

		this.width = width;
		this.height = height;

		shadow = new ShadowBox();
		shadow.am = 0.5f;
		shadow.camera = PixelScene.uiCamera.visible ?
				PixelScene.uiCamera : Camera.main;
		add( shadow );

		chrome.x = -chrome.marginLeft();
		chrome.y = -chrome.marginTop();
		chrome.size(
			width - chrome.x + chrome.marginRight(),
			height - chrome.y + chrome.marginBottom() );
		add( chrome );

		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
		positionedSafeInsets = new RectF(insets);
		int screenW = (int)(Game.width - insets.left - insets.right);
		int screenH = (int)(Game.height - insets.top - insets.bottom);

		camera = new Camera( 0, 0,
			(int)chrome.width,
			(int)chrome.height,
			PixelScene.defaultZoom );
		camera.x = (int)(insets.left + (screenW - camera.width * camera.zoom) / 2);
		camera.y = (int)(insets.top + (screenH - camera.height * camera.zoom) / 2);
		camera.y -= yOffset * camera.zoom;
		camera.scroll.set( chrome.x, chrome.y );
		Camera.add( camera );

		shadow.boxRect(
				camera.x / camera.zoom,
				camera.y / camera.zoom,
				chrome.width(), chrome.height );

		KeyEvent.addKeyListener( this );
	}

	public void resize( int w, int h ) {
		this.width = w;
		this.height = h;

		chrome.size(
			width + chrome.marginHor(),
			height + chrome.marginVer() );

		camera.resize( (int)chrome.width, (int)chrome.height );

		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
		positionedSafeInsets = new RectF(insets);
		int screenW = (int)(Game.width - insets.left - insets.right);
		int screenH = (int)(Game.height - insets.top - insets.bottom);

		camera.x = (int)(screenW - camera.screenWidth()) / 2;
		camera.x += insets.left;
		camera.x += xOffset * camera.zoom;

		camera.y = (int)(screenH - camera.screenHeight()) / 2;
		camera.y += insets.top;
		camera.y += yOffset * camera.zoom;

		shadow.boxRect( camera.x / camera.zoom, camera.y / camera.zoom, chrome.width(), chrome.height );
	}

	/** Recenter an open window when system bars change, keeping its contents intact. */
	public void onSafeInsetsChanged() {
		onSafeInsetsChanged(Game.platform.getSafeInsets(PlatformSupport.INSET_BLK));
	}

	public void onSafeInsetsChanged(RectF insets) {
		if (positionedSafeInsets == null) {
			positionedSafeInsets = new RectF(insets);
			return;
		}
		int screenW = (int)(Game.width - insets.left - insets.right);
		int screenH = (int)(Game.height - insets.top - insets.bottom);
		camera.x = (int)(screenW - camera.screenWidth()) / 2;
		camera.x += insets.left + xOffset * camera.zoom;
		camera.y = (int)(screenH - camera.screenHeight()) / 2;
		camera.y += insets.top + yOffset * camera.zoom;
		positionedSafeInsets.set(insets.left, insets.top, insets.right, insets.bottom);
		shadow.boxRect(camera.x / camera.zoom, camera.y / camera.zoom,
				chrome.width(), chrome.height());
		// Scroll content owns a separate camera, including panes nested inside tabs.
		ArrayDeque<Group> groups = new ArrayDeque<>();
		groups.add(this);
		while (!groups.isEmpty()) {
			Group group = groups.removeFirst();
			if (group.members == null) continue;
			for (Gizmo child : group.members.toArray(new Gizmo[0])) {
				if (child instanceof ScrollPane) {
					ScrollPane pane = (ScrollPane) child;
					pane.setPos(pane.left(), pane.top());
				}
				if (child instanceof Group) groups.add((Group) child);
			}
		}
	}

	static int safeCenteredX(int screenWidth, float windowWidth, RectF insets) {
		return (int)(insets.left + (screenWidth - insets.left - insets.right - windowWidth)/2f);
	}

	static int safeCenteredY(int screenHeight, float windowHeight, RectF insets) {
		return (int)(insets.top + (screenHeight - insets.top - insets.bottom - windowHeight)/2f);
	}

	public Point getOffset(){
		return new Point(xOffset, yOffset);
	}

	/** Whether GameScene should inherit the previous inventory window offset. */
	public boolean inheritsPreviousOffset() {
		return true;
	}

	public final void offset( Point offset ){
		offset(offset.x, offset.y);
	}

	//windows with scroll panes will likely need to override this and refresh them when offset changes
	public void offset( int xOffset, int yOffset ){
		camera.x -= this.xOffset * camera.zoom;
		this.xOffset = xOffset;
		camera.x += xOffset * camera.zoom;

		camera.y -= this.yOffset * camera.zoom;
		this.yOffset = yOffset;
		camera.y += yOffset * camera.zoom;

		shadow.boxRect( camera.x / camera.zoom, camera.y / camera.zoom, chrome.width(), chrome.height );
	}

	//ensures the window, with offset, does not go beyond a given margin
	public void boundOffsetWithMargin( int margin ){
		float x = camera.x / camera.zoom;
		float y = camera.y / camera.zoom;

		Camera sceneCam = PixelScene.uiCamera.visible ? PixelScene.uiCamera : Camera.main;

		int newXOfs = xOffset;
		if (x < margin){
			newXOfs += margin - x;
		} else if (x + camera.width > sceneCam.width - margin){
			newXOfs += (sceneCam.width - margin) - (x + camera.width);
		}

		int newYOfs = yOffset;
		if (y < margin){
			newYOfs += margin - y;
		} else if (y + camera.height > sceneCam.height - margin){
			newYOfs += (sceneCam.height - margin) - (y + camera.height);
		}

		offset(newXOfs, newYOfs);
	}

	public void hide() {
		if (parent != null) {
			parent.erase(this);
		}
		destroy();
	}

	@Override
	public void destroy() {
		super.destroy();

		Camera.remove( camera );
		KeyEvent.removeKeyListener( this );
	}

	@Override
	public boolean onSignal( KeyEvent event ) {
		if (event.pressed) {
			if (KeyBindings.getActionForKey( event ) == SPDAction.BACK
				|| KeyBindings.getActionForKey( event ) == SPDAction.WAIT){
				onBackPressed();
			}
		}

		return true;
	}
	public final void setWidth(int width)   { resize(width, height); }
	public final void setHeight(int height) { resize(width, height); }
	public final int contentWidth() { return width; }
	public final int contentHeight() { return height; }

	public void onBackPressed() {
		hide();
	}

}
