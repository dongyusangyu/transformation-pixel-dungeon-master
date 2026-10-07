package com.shatteredpixel.shatteredpixeldungeon.sprites.tmobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.Sweeper;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DronesSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Callback;

/** Rendering never decides damage, attack count, or reboot timing. */
public class SweeperSprite extends MobSprite {
    private static final int FRAME_SIZE = 16;
    private final TextureFilm frames;
    private final Animation[] repairing = new Animation[4];
    private boolean down;
    private int repairTurns = 3;
    private Callback activeShot;

    public SweeperSprite() {
        this(Assets.Sprites.SWEEPER);
    }

    /** Allows a variant to preserve the exact one-row frame layout with another texture. */
    protected SweeperSprite(String textureAsset) {
        texture(textureAsset);
        // Native drone row: idle 0-1, fly 2-7, collapse 8-12, shoot 13-17.
        // Palette/detail edits preserve original pixel positions and alpha; never trim/recenter.
        frames = new TextureFilm(texture, FRAME_SIZE, FRAME_SIZE);
        idle=new Animation(2,true); idle.frames(frames,0,1);
        run=new Animation(10,true); run.frames(frames,2,3,4,5,6,7);
        attack=new Animation(15,false); attack.frames(frames,13,14,15,16,17,0);
        zap=attack.clone();
        die=new Animation(8,false); die.frames(frames,8,9,10,11,12);
        repairing[3]=new Animation(3,false); repairing[3].frames(frames,12,12);
        repairing[2]=new Animation(5,false); repairing[2].frames(frames,12,11,10);
        repairing[1]=new Animation(5,false); repairing[1].frames(frames,10,9,8);
        repairing[0]=new Animation(3,true); repairing[0].frames(frames,8,0,8);
        play(idle);
    }

    public void shoot(int cell, Callback completion) {
        final Char owner=ch;
        final boolean[] done={false};
        Callback once=() -> { if(!done[0]) { done[0]=true;activeShot=null;completion.call(); } };
        activeShot=once;
        if (owner==null || parent==null || !visible || !SPDSettings.charAnimations()) { once.call();return; }
        super.zap(cell,() -> {
            idle();
            if(ch!=owner || !owner.isActive() || parent==null) { once.call();return; }
            ((MissileSprite)parent.recycle(MissileSprite.class)).reset(this,cell,createBullet(),once);
        });
    }

    protected Item createBullet() {
        return new SweeperBullet();
    }

    public void showRebootProgress(int turns) {
        if(health!=null) health.killAndErase();
        hideEmo();sleeping=false;down=true;
        animCallback=null;
        activeShot=null;
        for(State state:State.values()) remove(state);
        repairTurns = Math.max(0, Math.min(3, turns));
        play(repairing[repairTurns],true);
    }

    @Override protected Animation noAnimationAnim() {
        return down ? repairing[repairTurns] : super.noAnimationAnim();
    }

    public void restored() { down=false;idle(); }
    @Override public void update() {
        // CharSprite replaces zap with a frozen idle pose when animations are toggled off.
        // Resolve that waiting shot before the animation (and its completion) is discarded.
        if (!SPDSettings.charAnimations() && activeShot != null && animCallback != null) {
            animCallback = null;
            Callback pending = activeShot;
            pending.call();
        }
        super.update();
        if(down && ch!=null && Dungeon.level!=null) visible=Dungeon.level.heroFOV[ch.pos];
    }
    @Override public int blood() { return 0xFF8B949F; }
    @Override public void onComplete(Animation anim) {
        if(down) return; // A repair phase must hold its last pose until a game tick advances it.
        super.onComplete(anim);
    }
    @Override public void destroy() {
        Callback pending=activeShot;
        activeShot=null;
        cancelOwnerShot();
        super.destroy();
        if(pending!=null) pending.call();
    }

    /** Releases an in-flight attack when the sprite is removed from the scene. */
    protected void cancelOwnerShot() {
        if (ch instanceof Sweeper) ((Sweeper)ch).cancelBurst();
    }

    public static class SweeperBullet extends DronesSprite.Bullet {
        @Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(0xF1C638,.1f); }
        @Override public Emitter emitter() {
            Emitter emitter=new Emitter();
            emitter.pos(5,5,0,0);emitter.fillTarget=false;
            emitter.pour(YellowTrail.FACTORY,.025f);
            return emitter;
        }
    }
    public static class YellowTrail extends PixelParticle {
        static final Emitter.Factory FACTORY=new Emitter.Factory() {
            @Override public void emit(Emitter emitter,int index,float x,float y) {
                ((YellowTrail)emitter.recycle(YellowTrail.class)).reset(x,y);
            }
            @Override public boolean lightMode() { return true; }
        };
        void reset(float x,float y) {
            revive();this.x=x;this.y=y;color(0xF1C638);
            size(2);left=lifespan=.18f;speed.set(0);acc.set(0);
        }
        @Override public void update() { super.update();am=left/lifespan; }
    }
}
