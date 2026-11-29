package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.HungerKnight;

final class TowerBossMusic {

	private TowerBossMusic() {
	}

	static String musicFor(String bossId, HungerKnight.Phase hungerPhase) {
		if (TowerBossGenerator.PESTILENCE_KNIGHT_ID.equals(bossId)) {
			return Assets.Music.PESTILENCE_BOSS;
		}
		if (TowerBossGenerator.DEATH_KNIGHT_ID.equals(bossId)) {
			return Assets.Music.DEATH_KNIGHT_BOSS;
		}
		if (TowerBossGenerator.GENTLEMAN_ELF_ID.equals(bossId)) {
			return Assets.Music.GENTLEMAN_ELF_BOSS;
		}
		if (TowerBossGenerator.MEDITATION_ID.equals(bossId)) {
			return Assets.Music.MEDITATION_BOSS;
		}
		if (TowerBossGenerator.HUNGER_KNIGHT_ID.equals(bossId)) {
			return hungerPhase == HungerKnight.Phase.DEPLETION || hungerPhase == HungerKnight.Phase.EXHAUSTION
					? Assets.Music.HUNGER_KNIGHT_BOSS_PHASE2 : Assets.Music.HUNGER_KNIGHT_BOSS_PHASE1;
		}
		return Assets.Music.HALLS_BOSS;
	}
}
