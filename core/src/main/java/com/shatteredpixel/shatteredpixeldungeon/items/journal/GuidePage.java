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

package com.shatteredpixel.shatteredpixeldungeon.items.journal;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class GuidePage extends DocumentPage {

	public static void dropMetamorphosisGuide(int cell) {
		Journal.loadGlobal();
		String page = Document.GUIDE_METAMORPHOSIS_PRISM;
		if (Document.ADVENTURERS_GUIDE.isPageFound(page)) return;
		// A repeated victory callback must not duplicate a still-uncollected page.
		for (Heap heap : Dungeon.level.heaps.valueList()) {
			for (Item item : heap.items) {
				if (item instanceof GuidePage && page.equals(((GuidePage) item).page())) return;
			}
		}
		GuidePage guide = new GuidePage();
		guide.page(page);
		Heap heap = Dungeon.level.drop(guide, cell);
		if (heap.sprite != null) heap.sprite.drop();
	}
	
	{
		image = ItemSpriteSheet.GUIDE_PAGE;
	}
	
	@Override
	public Document document() {
		return Document.ADVENTURERS_GUIDE;
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", document().pageTitle(page()));
	}
}
