package com.shatteredpixel.shatteredpixeldungeon.desktop.cli;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.AlchemyScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Scene;
import com.watabou.input.InputActivity;
import com.watabou.utils.PlatformSupport;

/** The normal rendered game, with a copied, bounded-rate application status publication. */
public class AgentMinCliApplication extends ShatteredPixelDungeon {
    private final AgentMinCliRuntime cli;
    private Scene lastScene;
    private long sceneEpoch;
    private long lastPublish;

    public AgentMinCliApplication(PlatformSupport platform, AgentMinCliRuntime cli) {
        super(platform);
        this.cli = cli;
    }

    @Override public void create() {
        if (cli.evidence() != null) cli.evidence().install(Thread.currentThread());
        super.create();
        InputActivity.setListener(cli::manualInput);
    }

    @Override protected void draw() {
        super.draw();
        if (cli.evidence() != null) {
            Scene drawn = Game.scene();
            cli.evidence().afterDraw(() -> cli.describeFrame(drawn, drawn == lastScene ? sceneEpoch : sceneEpoch + 1));
        }
    }

    @Override protected void logException(Throwable failure) {
        if (cli.evidence() != null) cli.evidence().recordException(failure);
        super.logException(failure);
    }

    @Override public void finish() {
        super.finish();
        cli.nativeFinish();
    }

    @Override public void render() {
        super.render();
        Scene current = Game.scene();
        boolean changed = current != lastScene;
        if (changed) { lastScene = current; sceneEpoch++; }
        boolean awaitingContinue = current instanceof InterlevelScene && ((InterlevelScene) current).agentMinAwaitingContinue();
        boolean loadFailed = current instanceof InterlevelScene && ((InterlevelScene) current).agentMinLoadFailed();
        boolean transition = Game.switchingScene() || current == null
                || current instanceof InterlevelScene && !awaitingContinue && !loadFailed;
        cli.frame(current, sceneEpoch, transition);
        long now = System.nanoTime();
        if (changed || now - lastPublish >= 250_000_000L) {
            String phase = current == null ? "booting" : transition ? "transition" : awaitingContinue
                    ? "awaiting_input" : current instanceof GameScene ? "game" : current instanceof AlchemyScene ? "alchemy" : "menu";
            cli.publish(phase, current == null ? "" : current.getClass().getSimpleName(), sceneEpoch);
            lastPublish = now;
        }
    }

    @Override public void dispose() {
        InputActivity.setListener(null);
        try {
            super.dispose();
            cli.disposedNormally();
        }
        finally { cli.close(); }
    }
}
