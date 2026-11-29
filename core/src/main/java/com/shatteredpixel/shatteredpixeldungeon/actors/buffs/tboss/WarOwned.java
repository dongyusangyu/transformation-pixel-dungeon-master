package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.watabou.utils.Bundle;

public class WarOwned extends Buff implements TowerBoss.InternalState {
    { revivePersists = true; }
    public enum Role { PRIMORDIAL, SHADOW, REINFORCEMENT, EYE }
    private int ownerId, wave;
    private String token = "";
    private Role role = Role.PRIMORDIAL;
    public static WarOwned install(Mob mob, int owner, String token, int wave, Role role) {
        if (mob == null || owner <= 0 || token == null || token.isEmpty() || wave < 0 || role == null)
            throw new IllegalArgumentException("Invalid ownership");
        for (WarOwned existing : mob.buffs(WarOwned.class)) {
            return existing.belongsTo(owner, token) && existing.wave == wave && existing.role == role ? existing : null;
        }
        WarOwned marker = new WarOwned();
        marker.ownerId = owner; marker.token = token; marker.wave = wave; marker.role = role;
        return marker.attachTo(mob) ? marker : null;
    }
    @Override public boolean attachTo(Char character) {
        if (!(character instanceof Mob) || ownerId <= 0 || token.isEmpty()) return false;
        for (WarOwned existing : character.buffs(WarOwned.class)) if (existing != this) return false;
        return super.attachTo(character);
    }
    public static WarOwned inherit(Mob child, Mob parent) {
        WarOwned source = parent == null ? null : parent.buff(WarOwned.class);
        return source == null ? null : install(child, source.ownerId, source.token, source.wave, source.role);
    }
    public boolean belongsTo(int owner, String token) { return ownerId == owner && this.token.equals(token); }
    /** Retire an orphan using the native no-rewards removal path, not a combat death. */
    public boolean cleanupIfOwnerInvalid(WarKnight owner) {
        if (owner != null && owner.isAlive() && belongsTo(owner.id(), owner.encounterToken())) return false;
        if (target instanceof Mob) ((Mob) target).destroyWithoutRewards();
        if (target != null) { detach(); target = null; }
        return true;
    }
    public int waveId() { return wave; }
    public Role role() { return role; }
    @Override public void storeInBundle(Bundle b) {
        super.storeInBundle(b); b.put("war_owner", ownerId); b.put("war_token", token);
        b.put("war_wave", wave); b.put("war_role", role.name());
    }
    @Override public void restoreFromBundle(Bundle b) {
        super.restoreFromBundle(b); ownerId = b.getInt("war_owner"); token = b.getString("war_token");
        wave = b.getInt("war_wave"); role = Role.valueOf(b.getString("war_role"));
    }
}
