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

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TitleBackground;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;

public class SupporterScene extends PixelScene {
	public static final String GROUP_ONE = "1015634881";
	public static final String GROUP_TWO = "940628873";
	public static final String GROUP_THREE = "1107032719";


	private static final int BTN_HEIGHT = 22;
	private static final int GAP = 2;

	@Override
	public void create() {
		super.create();

		uiCamera.visible = false;

		RectF insets = getCommonInsets();
		int w = Camera.main.width - (int) (insets.left + insets.right);
		int h = Camera.main.height - (int) (insets.top + insets.bottom);

		int elementWidth = Math.min(w - 8, PixelScene.landscape() ? 202 : 144);
        TitleBackground BG = new TitleBackground(Camera.main.width, Camera.main.height);
        add( BG );

		ExitButton btnExit = new ExitButton();
		btnExit.setPos(Camera.main.width - insets.right - btnExit.width(), insets.top);
		add(btnExit);

		IconTitle title = new IconTitle(Icons.DISCUSSION.get(), Messages.get(this, "title"));
		title.setSize(elementWidth, 0);
		title.setPos(
				insets.left + (w - title.reqWidth()) / 2f,
				insets.top + (20 - title.height()) / 2f
		);
		align(title);
		add(title);

		SupporterMessage msg = new SupporterMessage();
		msg.setSize(elementWidth, 0);
		ScrollPane pane = new ScrollPane(msg);
		add(pane);

		String[][] groups = {
				{GROUP_ONE, "https://qm.qq.com/q/VNn0HGoreM"},
				{GROUP_TWO, "https://qm.qq.com/q/HjPUNJuu6i"},
				{GROUP_THREE, "https://qm.qq.com/q/yHUfzBjHnE"}
		};
		float contentTop = title.bottom() + GAP;
		float messageHeight = Math.min(msg.height(), h - (contentTop - insets.top) - 4
				- groups.length * (BTN_HEIGHT + GAP));
		float elementHeight = messageHeight + groups.length * (BTN_HEIGHT + GAP);
		float top = contentTop + Math.max(0, (h - (contentTop - insets.top) - elementHeight) / 2f);
		float left = insets.left + (w-elementWidth)/2f;
		pane.setRect(left, top, elementWidth, messageHeight);
		float buttonTop = pane.bottom() + GAP;
		for (String[] group : groups) {
			String number = group[0];
			String invite = group[1];
			StyledButton link = new StyledButton(Chrome.Type.GREY_BUTTON_TR,
					Messages.get(SupporterScene.class, "group_" + number), 8) {
				@Override
				protected void onClick() {
					SupporterScene.this.addToFront(new WndOptions(Icons.DISCUSSION.get(),
							Messages.get(SupporterScene.class, "group_" + number),
							Messages.get(SupporterScene.class, "group_number", number),
							Messages.get(SupporterScene.class, "join_group"), Messages.get(SupporterScene.class, "copy_group")) {
						@Override protected void onSelect(int index) {
							if (index == 1) {
								Gdx.app.getClipboard().setContents(number);
							} else if (index == 0) {
								boolean opened;
								try {
									opened = ShatteredPixelDungeon.platform.openURI(invite);
								} catch (RuntimeException unavailable) {
									opened = false;
								}
								if (!opened) {
									SupporterScene.this.addToFront(new WndMessage(
											Messages.get(SupporterScene.class, "group_unavailable", number)));
								}
							}
						}
					});
				}
			};
			link.icon(Icons.DISCUSSION.get());
			link.textColor(Window.TITLE_COLOR);
			link.setRect(left, buttonTop, elementWidth, BTN_HEIGHT);
			align(link);
			add(link);
			buttonTop = link.bottom() + GAP;
		}
	}

	@Override
	protected void onBackPressed() {
		ShatteredPixelDungeon.switchNoFade( TitleScene.class );
	}

	private static class SupporterMessage extends Component {

		NinePatch bg;
		RenderedTextBlock text;
		RenderedTextBlock author;
		Image icon;

		@Override
		protected void createChildren() {
			bg = Chrome.get(Chrome.Type.GREY_BUTTON_TR);
			add(bg);

			String message = Messages.get(SupporterScene.class, "intro");
			message += "\n\n" + Messages.get(SupporterScene.class, "patreon_msg");

			text = PixelScene.renderTextBlock(message, 6);
			add(text);

			author = PixelScene.renderTextBlock(Messages.get(SupporterScene.class, "author"), 6);
			add(author);
			icon = Icons.get(Icons.TPX);
			add(icon);

		}

		@Override
		protected void layout() {
			bg.x = x;
			bg.y = y;

			text.maxWidth((int)width - bg.marginHor());
			text.setPos(x + bg.marginLeft(), y + bg.marginTop() + 1);

			author.setPos(text.left(), text.bottom() + 4 + (icon.height() - author.height()) / 2f);
			icon.y = text.bottom() + 4;
			icon.x = author.right() + 2;
			height = icon.y + icon.height() + bg.marginBottom() - y;

			bg.size(width, height);

		}

	}

}
