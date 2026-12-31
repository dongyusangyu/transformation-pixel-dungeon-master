package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.NewCycleChallenges;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

/** Shows the strongest visible call, including enemies tracking an ally. */
public final class SwarmIntelTracker extends Buff {
	private int range;
	private float hideAt;

	@Override public boolean act() {
		if (target != Dungeon.hero || !Dungeon.isTowerChallenged(NewCycleChallenges.Option.SWARM_INTELLIGENCE)) {
			detach();
			return true;
		}
		float now = Actor.absoluteTime();
		float delay = TICK;
		int maximum = 0;
		boolean[] visible = target.fieldOfView;
		for (Mob mob : Dungeon.level.mobs) {
			if (visible == null || visible.length != Dungeon.level.length()
					|| mob.pos < 0 || mob.pos >= visible.length || !visible[mob.pos]
					|| mob.alignment != Mob.Alignment.ENEMY || !mob.isAlive() || mob.paralysed > 0
					|| mob.state != mob.HUNTING) continue;
			maximum = Math.max(maximum, mob.towerSwarmRange(now));
			if (mob.cooldown() > 0) delay = Math.min(delay, mob.cooldown());
		}
		if (maximum > 0) hideAt = now + 5;
		else if (now >= hideAt) {
			detach();
			return true;
		}
		if (range != maximum) {
			range = maximum;
			BuffIndicator.refreshHero();
		}
		spend(delay);
		return true;
	}

	@Override public int icon() { return range == 0 && hideAt == 0 ? BuffIndicator.NONE : BuffIndicator.TARGETED; }
	@Override public float iconFadePercent() { return (12 - range) / 12f; }
	@Override public void tintIcon(Image icon) {
		if (range == 0) icon.brightness(0.5f);
		else icon.resetColor();
	}
	@Override public String iconTextDisplay() { return Integer.toString(range); }
	@Override public String desc() { return Messages.get(this, "desc", range); }

	@Override public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("range", range);
		bundle.put("hide_at", hideAt);
	}

	@Override public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		range = bundle.getInt("range");
		hideAt = bundle.getFloat("hide_at");
	}
}
