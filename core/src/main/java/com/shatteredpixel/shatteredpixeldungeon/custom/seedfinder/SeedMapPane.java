package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.gltextures.TextureCache;
import com.watabou.input.ScrollEvent;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PointF;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import static com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder.WndSeedResult.button;
import static com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder.WndSeedResult.msg;

final class SeedMapPane extends Component {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread worker = new Thread(r, "seed-map");
        worker.setDaemon(true);
        return worker;
    });
    private final SeedQuery query;
    private final long seed;
    private final HeroClass hero;
    private final SeedResult.Profile profile;
    private final int depth;
    private final Map<Integer, SeedMap> cache;
    private final IntConsumer move;
    private final Runnable jump;
    private final Consumer<SeedResult.Reward> list;
    private final boolean[] layers;
    private volatile boolean closed;
    private SeedMap map;
    private Pixmap bitmap;
    private Image terrain;
    private Component markers;
    private RedButton caption;
    private SeedResult.Reward selected;
    private int focus = -1;
    private float cell, fit, pinch;
    ScrollPane pane;

    SeedMapPane(SeedQuery query, long seed, HeroClass hero, SeedResult.Profile profile,
                int depth, SeedResult.Reward target, Map<Integer, SeedMap> cache,
                boolean[] layers, IntConsumer move, Runnable jump, Consumer<SeedResult.Reward> list) {
        this.query = query;
        this.seed = seed;
        this.hero = hero;
        this.profile = profile;
        this.depth = depth;
        this.selected = target;
        this.cache = cache;
        this.layers = layers;
        this.move = move;
        this.jump = jump;
        this.list = list;
    }

    void open(int w, int h) {
        setSize(w, h);
        float step = (w - 3) / 8f;
        button(this, "<", 2, 38, step-1, () -> move.accept(depth-1)).enable(depth > 1);
        button(this, msg("jump", depth), 2+step, 38, 2*step-1, jump);
        button(this, ">", 2+step*3, 38, step-1, () -> move.accept(depth+1)).enable(depth < query.floorLimit());
        button(this, "-", 2+step*4, 38, step-1, () -> zoom(.67f));
        button(this, "+", 2+step*5, 38, step-1, () -> zoom(1.5f));
        button(this, msg("fit"), 2+step*6, 38, step*2-1, () -> {
            if (map != null) layoutMap(fit, map.width/2f, map.height/2f);
        });
        String[] names = {"targets", "items_layer", "rooms", "secrets"};
        for (int i = 0; i < layers.length; i++) {
            final int layer = i;
            RedButton toggle = new RedButton(msg(names[i]), 6) {
                @Override protected void onClick() {
                    layers[layer] = !layers[layer];
                    textColor(layers[layer] ? Window.TITLE_COLOR : 0xBBBBBB);
                    if (map != null) redrawMarkers();
                }
            };
            toggle.textColor(layers[i] ? Window.TITLE_COLOR : 0xBBBBBB);
            toggle.setRect(2+step*2*i, h-53, step*2-1, 16);
            add(toggle);
        }
        caption = button(this, msg("loading"), 2, h-35, w-4, () -> {
            if (selected != null) list.accept(selected);
            else if (map == null) move.accept(depth);
        });
        pane = new ScrollPane(new Component()) {
            @Override protected void createChildren() {
                super.createChildren();
                erase(controller);
                controller.destroy();
                controller = new PointerController() {
                    @Override protected void onScroll(ScrollEvent event) {
                        zoom(event.amount > 0 ? .8f : 1.25f);
                    }
                };
                add(controller);
            }
            @Override public void onClick(float x, float y) {
                if (map == null || x < terrain.x || y < terrain.y) return;
                int col = (int)((x-terrain.x)/cell), row = (int)((y-terrain.y)/cell);
                if (col < map.width && row < map.height) pick(row*map.width+col);
            }
        };
        add(pane);
        pane.setRect(2, 56, w-4, Math.max(1,h-111));
        pane.content().setSize(pane.width(), pane.height());
        int key = hero.ordinal()*32 + depth;
        SeedMap cached = cache.get(key);
        if (cached != null) { display(cached); return; }
        WORKER.execute(() -> {
            if (closed) return;
            try {
                SeedMap data = new SeedMap(SeedMap.loader.generate(seed, depth, hero.ordinal(),
                        query.randomMode(), query.challenges()));
                Gdx.app.postRunnable(() -> {
                    if (closed) return;
                    cache.put(key, data);
                    display(data);
                });
            } catch (Exception | LinkageError failure) {
                Gdx.app.error("SeedMap", "Map preview failed", failure);
                Gdx.app.postRunnable(() -> {
                    if (!closed) {
                        selected = null;
                        caption.text(msg("failed"));
                    }
                });
            }
        });
    }

    private void display(SeedMap data) {
        map = data;
        // Bake only the immutable terrain; markers remain readable at overview scale.
        Pixmap tiles = TextureCache.get(map.tiles).bitmap;
        Pixmap decor = TextureCache.get(map.features).bitmap;
        bitmap = new Pixmap(map.width*16, map.height*16, Pixmap.Format.RGBA8888);
        bitmap.setColor(0x101018FF);
        bitmap.fill();
        for (int i = 0; i < map.ground.length; i++) {
            int x = i%map.width*16, y = i/map.width*16;
            if (map.ground[i] >= DungeonTileSheet.WATER && map.ground[i] < DungeonTileSheet.WATER+16) {
                bitmap.setColor(0x285276FF);
                bitmap.fillRectangle(x, y, 16, 16);
            }
            stamp(tiles, map.ground[i], x, y);
            stamp(decor, map.decor[i], x, y);
            stamp(tiles, map.walls[i], x, y);
        }
        terrain = new Image(TextureCache.get(bitmap));
        pane.content().add(terrain);
        fit = Math.min(pane.width()/map.width, pane.height()/map.height);
        if (selected != null) {
            for (SeedMap.Mark m : map.marks) if (selected.id.equals(m.source)) {
                focus = m.cell;
                break;
            }
            if (focus < 0 && selected.source.carrier != null && selected.source.kind == ContentPlan.Kind.QUEST) {
                for (SeedMap.Mark m : map.marks) if (m.kind == SeedMap.NPC &&
                        selected.source.carrier.getName().equals(m.source)) focus = m.cell;
            }
            describe();
        } else caption.text(msg("hint"));
        if (focus < 0) layoutMap(fit, map.width/2f, map.height/2f);
        else layoutMap(Math.max(12, fit), focus%map.width+.5f, focus/map.width+.5f);
    }

    private void stamp(Pixmap sheet, int id, int x, int y) {
        if (id >= 0) bitmap.drawPixmap(sheet, x, y, id%16*16, id/16*16, 16, 16);
    }

    private void zoom(float factor) {
        if (map == null) return;
        PointF offset = pane.content().camera.scroll;
        layoutMap(cell*factor, (offset.x + pane.width()/2-terrain.x)/cell,
                (offset.y + pane.height()/2-terrain.y)/cell);
    }

    private void layoutMap(float size, float centerX, float centerY) {
        cell = Math.max(fit, Math.min(size, 32));
        terrain.scale.set(cell/16);
        terrain.x = Math.max(0, (pane.width()-map.width*cell)/2);
        terrain.y = Math.max(0, (pane.height()-map.height*cell)/2);
        pane.content().setSize(Math.max(pane.width(), map.width*cell), Math.max(pane.height(), map.height*cell));
        pane.setSize(pane.width(), pane.height());
        pane.scrollTo(terrain.x + centerX*cell-pane.width()/2, terrain.y + centerY*cell-pane.height()/2);
        redrawMarkers();
    }

    private boolean visible(SeedMap.Mark m) {
        switch (m.kind) {
            case SeedMap.DOOR: case SeedMap.TRAP: case SeedMap.SECRET: return layers[3];
            case SeedMap.ROOM: case SeedMap.NPC: return layers[2];
            case SeedMap.PLANT: return false;
            default:
                SeedResult.Reward reward = profile.lookup.get(m.source);
                return layers[1] || (layers[0] && reward != null && reward.hit);
        }
    }

    private void redrawMarkers() {
        if (markers != null) {
            pane.content().erase(markers);
            markers.destroy();
        }
        markers = new Component();
        pane.content().add(markers);
        Set<Integer> icons = new java.util.HashSet<>();
        for (SeedMap.Mark m : map.marks) {
            if (!visible(m)) continue;
            if (m.image >= 0 && cell >= 8 && icons.add(m.cell)) {
                Image icon = new ItemSprite(m.image);
                icon.scale.set(Math.min(1.5f, cell/16));
                icon.x = terrain.x + (m.cell%map.width+.5f)*cell - icon.width()/2;
                icon.y = terrain.y + (m.cell/map.width+.5f)*cell - icon.height()/2;
                markers.add(icon);
            } else if (m.image < 0 || cell < 8) {
                int color = m.kind == SeedMap.TRAP ? 0xFFFF5440 :
                        m.kind <= SeedMap.SECRET ? 0xFFE6A3FF : 0xFFDDDDE0;
                box(m.cell, color, false);
            }
        }
        box(map.entrance, 0xFF56FDCF, true);
        box(map.exit, 0xFF5BC0FF, true);
        if (layers[0]) for (SeedMap.Mark m : map.marks) {
            SeedResult.Reward r = profile.lookup.get(m.source);
            if (r != null && r.hit) box(m.cell, 0xFFFFD333, true);
        }
        if (focus >= 0) box(focus, 0xFFFFFFFF, true);
    }

    private void box(int pos, int color, boolean outline) {
        if (pos < 0 || pos >= map.ground.length) return;
        float side = outline ? Math.max(3,cell) : Math.max(1.5f,cell*.43f);
        float x = terrain.x + (pos%map.width+.5f)*cell-side/2;
        float y = terrain.y + (pos/map.width+.5f)*cell-side/2;
        if (!outline) { rect(x, y, side, side, color); return; }
        rect(x,y,side,1,color);
        rect(x,y+side-1,side,1,color);
        rect(x,y,1,side,color);
        rect(x+side-1,y,1,side,color);
    }

    private void rect(float x, float y, float w, float h, int color) {
        ColorBlock block = new ColorBlock(w,h,color);
        block.x = x;
        block.y = y;
        markers.add(block);
    }

    private void pick(int pos) {
        String label = pos == map.entrance ? "up" : pos == map.exit ? "down" : "hint";
        java.util.List<SeedResult.Reward> rewards = new java.util.ArrayList<>();
        for (SeedMap.Mark m : map.marks) if (m.cell == pos && visible(m)) {
            SeedResult.Reward r = profile.lookup.get(m.source);
            if (r != null) rewards.add(r);
            else label = new String[]{"hint", "door", "trap", "room", "secret", "heap",
                    "mimic", "statue", "npc"}[m.kind];
        }
        int next = focus == pos ? rewards.indexOf(selected) + 1 : 0;
        selected = rewards.isEmpty() ? null : rewards.get(next % rewards.size());
        focus = pos;
        if (selected != null) describe();
        else caption.text(msg(label));
        redrawMarkers();
    }

    private void describe() {
        String name = selected.title + " / " + WndSeedResult.origin(selected);
        if (focus < 0) name = msg("unplaced", name);
        caption.text(name);
        int end = name.length();
        while (caption.reqWidth() > caption.width() && end > 3) caption.text(name.substring(0,--end) + "...");
        caption.textColor(selected.hit ? Window.TITLE_COLOR : Window.WHITE);
    }

    @Override public synchronized void update() {
        super.update();
        if (map != null && Gdx.input != null && Gdx.input.isTouched(0) && Gdx.input.isTouched(1)) {
            // Pinches are polled directly, bypassing the window's usual input blocker.
            com.watabou.noosa.Group window = parent.parent;
            for (int i = window.parent.indexOf(window) + 1; i < window.parent.length; i++) {
                if (window.parent.members.get(i) instanceof Window) { pinch = 0; return; }
            }
            PointF p = camera().screenToCamera(Gdx.input.getX(), Gdx.input.getY());
            if (!pane.inside(p.x, p.y)) { pinch = 0; return; }
            float d = (float)Math.hypot(Gdx.input.getX(0)-Gdx.input.getX(1), Gdx.input.getY(0)-Gdx.input.getY(1));
            if (pinch > 0 && Math.abs(d-pinch) >= 5) zoom(d/pinch);
            else if (pinch > 0) return;
            pinch = d;
        } else pinch = 0;
    }

    @Override public synchronized void destroy() {
        closed = true;
        super.destroy();
        if (bitmap != null) TextureCache.remove(bitmap);
    }
}
