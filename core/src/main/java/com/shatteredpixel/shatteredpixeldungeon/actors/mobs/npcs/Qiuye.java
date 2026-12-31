package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.QiuyeSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;

public class Qiuye extends NPC {

	{
		spriteClass = QiuyeSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public int defenseSkill(Char enemy) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage(int damage, Object cause, DamageTag... tags) {
	}

	@Override
	public boolean add(Buff buff) {
		return false;
	}

	@Override
	public boolean interact(Char character) {
		if (character != Dungeon.hero) return true;
		showConversation(() -> new WndQuest(this, Messages.get(Qiuye.class, "greeting")));
		return true;
	}
}
