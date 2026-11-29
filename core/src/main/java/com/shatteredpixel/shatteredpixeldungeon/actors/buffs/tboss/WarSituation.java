package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarVictory;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.Locale;

/** A read-only view of the encounter; only its ownership is saved. */
public class WarSituation extends Buff {
    private static final HeroClass[] REWARD_ROLES = {
            HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE, HeroClass.HUNTRESS
    };

    private int ownerId;
    private String token = "";

    public static void install(Hero hero, WarBattleController battle) {
        if (hero == null || hero != Dungeon.hero || !(Dungeon.level instanceof TowerBossLevel)
                || ((TowerBossLevel) Dungeon.level).warSituationSource(battle.ownerId(), battle.encounterToken()) != battle) return;
        WarSituation indicator = hero.buff(WarSituation.class);
        if (indicator != null) {
            if (indicator.matches(battle)) return;
            indicator.detach();
        }
        indicator = new WarSituation();
        indicator.ownerId = battle.ownerId();
        indicator.token = battle.encounterToken();
        indicator.attachTo(hero);
    }

    public static void release(Hero hero, WarBattleController battle) {
        WarSituation indicator = hero == null ? null : hero.buff(WarSituation.class);
        if (indicator != null && indicator.matches(battle)) indicator.detach();
    }

    private boolean matches(WarBattleController battle) {
        return ownerId == battle.ownerId() && token.equals(battle.encounterToken());
    }

    private WarBattleController formalDuel() {
        if (target != Dungeon.hero || !(Dungeon.level instanceof TowerBossLevel)) return null;
        WarBattleController battle = ((TowerBossLevel) Dungeon.level).warSituationSource(ownerId, token);
        return battle == null || battle.protectsBoss() ? null : battle;
    }

    @Override public int icon() { return BuffIndicator.WAR_SITUATION; }

    @Override public void tintIcon(Image icon) {
        WarBattleController duel = formalDuel();
        if (duel == null) {
            icon.resetColor();
            return;
        }
        switch (duel.wins()) {
            case 0: icon.hardlight(1f, 0f, 0f); break;
            case 1: icon.hardlight(1f, 0.6f, 0f); break;
            case 2: icon.hardlight(1f, 1f, 0f); break;
            case 3: icon.hardlight(0f, 1f, 0f); break;
        }
    }

    @Override public String desc() {
        String description = Messages.get(this, "desc");
        WarBattleController duel = formalDuel();
        if (duel == null) return description;
        StringBuilder result = new StringBuilder(description);
        result.append("\n\n").append(Messages.get(this, "result_" + duel.wins()));
        for (HeroClass role : REWARD_ROLES) {
            if (WarVictory.rewards(duel, role)) {
                result.append("\n\n").append(Messages.get(this, role.name().toLowerCase(Locale.ROOT)));
            }
        }
        return result.append("\n\n").append(Messages.get(this, "cleanup")).toString();
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("war_owner", ownerId);
        bundle.put("war_token", token);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        ownerId = bundle.getInt("war_owner");
        token = bundle.getString("war_token");
    }
}
