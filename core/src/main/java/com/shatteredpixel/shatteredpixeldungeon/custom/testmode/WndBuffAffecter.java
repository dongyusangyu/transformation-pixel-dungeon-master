package com.shatteredpixel.shatteredpixeldungeon.custom.testmode;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.*;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoBuff;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Image;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;
import java.util.*;
import static com.shatteredpixel.shatteredpixeldungeon.custom.testmode.BuffAffecter.text;

public class WndBuffAffecter extends Window {
    private static final int BUFF_BUTTON_SIZE = 20;
    private static final int BUFF_BUTTON_GAP = 2;
    private final BuffAffecter tool;
    private final int w = windowWidth(), h = windowHeight();
    private final Component content = new Component();
    private final ScrollPane pane;
    private final RenderedTextBlock selected;
    private final RedButton configure;
    private String search = "";
    private int filter;
    private boolean advanced;
    private BuffEffectCatalog.Entry entry;

    private static final class Selection {
        final String search;
        final int filter;
        final boolean advanced;
        final BuffEffectCatalog.Entry entry;
        final float scrollY;
        Selection(WndBuffAffecter window) {
            search=window.search; filter=window.filter; advanced=window.advanced;
            entry=window.entry; scrollY=window.content.camera.scroll.y;
        }
    }

    static int windowWidth() { return Math.min(160,(int)PixelScene.uiCamera.width - 28); }
    static int windowHeight() { return Math.min(240,(int)PixelScene.uiCamera.height - 32); }
    static RenderedTextBlock label(Component parent, String value, int size, int width, float x, float y) {
        RenderedTextBlock label = PixelScene.renderTextBlock(size);
        parent.add(label); label.text(value,width); label.setPos(x,y); return label;
    }
    static RedButton command(String value, Runnable click) {
        return new RedButton(value,6) { @Override protected void onClick() { click.run(); } };
    }
    static RedButton icon(Icons icon, String name, Runnable click) {
        RedButton button = new RedButton("",6) {
            @Override protected void onClick() { click.run(); }
            @Override protected String hoverText() { return name; }
        };
        button.icon(Icons.get(icon)); return button;
    }
    private static void clearContent(Component content) {
        for (Gizmo child:content.members.toArray(new Gizmo[0])) child.destroy();
        content.clear();
    }
    public WndBuffAffecter(BuffAffecter tool) {
        this(tool,null);
    }
    private WndBuffAffecter(BuffAffecter tool,Selection selection) {
        this.tool = tool;
        if (selection != null) {
            search=selection.search; filter=selection.filter; advanced=selection.advanced; entry=selection.entry;
        }
        resize(w,h);
        RenderedTextBlock title = PixelScene.renderTextBlock(text("name"),8);
        add(title); title.maxWidth(w-24); title.setPos(0,2); title.hardlight(TITLE_COLOR);
        RedButton searchButton = icon(Icons.MAGNIFY,text("search"),() -> GameScene.show(new WndTextInput(
                text("search"),null,search,80,false,text("confirm"),text("cancel")) {
            @Override public void onSelect(boolean positive,String value) {
                if (positive) { search = value; refresh(); }
            }
        }));
        add(searchButton); searchButton.setRect(w-22,0,22,18);
        String[] filters = {"all","positive","negative","neutral"};
        for (int i=0;i<filters.length;i++) {
            final int index=i;
            RedButton tab=command(text(filters[i]),() -> { filter=index; refresh(); });
            add(tab); tab.setRect(i*w/4f,22,w/4f-1,16);
        }
        CheckBox context = new CheckBox(text("advanced")) {
            @Override protected void onClick() { super.onClick(); advanced=checked(); refresh(); }
        };
        context.checked(advanced); add(context); context.setRect(0,40,w,18);
        pane = new ScrollPane(content);
        add(pane);
        pane.setRect(0,62,w,h-112);
        selected = PixelScene.renderTextBlock(6); add(selected);
        selected.maxWidth(w); selected.setPos(0,h-46);
        RedButton cancel=command(text("cancel"),this::hide);
        add(cancel); cancel.setRect(0,h-20,w/2f-2,18);
        configure=command(text("configure"),() -> {
            if (entry == null || !entry.supported()) return;
            BuffEffectConfig config = tool.config != null && tool.config.typeName.equals(entry.type.getName())
                    ? tool.config.copy() : BuffEffectConfig.forType(entry.type);
            Selection state=new Selection(this);
            hide(); GameScene.show(new Parameters(tool,config,state));
        });
        add(configure); configure.setRect(w/2f+2,h-20,w/2f-2,18);
        refresh();
        if (selection != null) pane.scrollTo(0,selection.scrollY);
    }
    private void refresh() {
        clearContent(content);
        List<BuffEffectCatalog.Entry> entries=new ArrayList<>();
        for (BuffEffectCatalog.Entry candidate:BuffEffectCatalog.entries()) {
            if (candidate.supported() == advanced || !candidate.matches(search)) continue;
            if (filter != 0 && (!candidate.supported() || candidate.preview().type.ordinal() != filter-1)) continue;
            entries.add(candidate);
        }
        entries.sort(Comparator.comparing(BuffEffectCatalog.Entry::name).thenComparing(e -> e.type.getName()));
        int stride=BUFF_BUTTON_SIZE+BUFF_BUTTON_GAP;
        int cols=Math.max(1,(w+BUFF_BUTTON_GAP)/stride);
        int gridWidth=cols*stride-BUFF_BUTTON_GAP;
        int gridLeft=(w-gridWidth)/2;
        float y=0;
        for (int i=0;i<entries.size();i++) {
            final BuffEffectCatalog.Entry candidate=entries.get(i);
            if (advanced) {
                RedButton row=command(candidate.name(),() -> showCandidate(candidate));
                row.multiline=true; content.add(row); row.setRect(0,y,w,26);
                row.setSize(w,Math.max(26,row.reqHeight())); y=row.bottom()+2;
            } else {
                BuffCell cell=new BuffCell(candidate,() -> { entry=candidate; updateSelection(); });
                content.add(cell); cell.setRect(gridLeft+(i%cols)*stride,(i/cols)*stride,BUFF_BUTTON_SIZE,BUFF_BUTTON_SIZE);
                y=(i/cols)*stride+BUFF_BUTTON_SIZE;
                if (tool.config != null && candidate.type.getName().equals(tool.config.typeName) && entry==null) entry=candidate;
            }
        }
        if (entries.isEmpty()) label(content,text("no_matches"),6,w,0,2);
        content.setSize(w,Math.max(26,y));
        pane.scrollTo(0,0); updateSelection();
    }
    @Override public boolean inheritsPreviousOffset() { return false; }
    @Override public void offset(int xOffset, int yOffset) {
        super.offset(xOffset, yOffset);
        if (pane != null) pane.setPos(pane.left(), pane.top());
    }
    @Override public void onSafeInsetsChanged(RectF insets) {
        super.onSafeInsetsChanged(insets);
        offset(xOffset, yOffset);
    }
    private void updateSelection() {
        boolean usable=entry != null && entry.supported() && !advanced;
        for (Gizmo member:content.members) {
            if (member instanceof BuffCell) {
                BuffCell cell=(BuffCell)member;
                cell.selected(usable && cell.entry.type == entry.type);
            }
        }
        selected.text(usable ? text("selected",entry.name()) : text("select_effect"),w);
        configure.enable(usable);
    }
    private void showCandidate(BuffEffectCatalog.Entry candidate) {
        GameScene.show(new WndTitledMessage(Icons.get(Icons.INFO),candidate.name(),
                text(candidate.reason())+"\n\n"+candidate.type.getName(),w));
    }
    private static class BuffCell extends RedButton {
        private final BuffEffectCatalog.Entry entry;
        private boolean chosen;
        BuffCell(BuffEffectCatalog.Entry entry,Runnable click) {
            super("",5);
            this.entry=entry;
            this.click=click;
            Buff preview=entry.preview();
            Image image=new BuffIcon(entry.icon(),true); preview.tintIcon(image); icon(image);
        }
        private final Runnable click;
        @Override protected void onClick() { click.run(); }
        @Override protected String hoverText() { return entry.name(); }
        @Override protected void onPointerUp() {
            super.onPointerUp();
            selected(chosen);
        }
        void selected(boolean value) {
            chosen=value;
            if (value) bg.hardlight(TITLE_COLOR);
            else bg.resetColor();
        }
    }
    public static class Parameters extends Window {
        private final BuffAffecter tool;
        private final BuffEffectConfig config;
        private final Selection selection;
        private final int w=windowWidth(),h=windowHeight();
        private final Component content=new Component();
        private final ScrollPane pane;
        public Parameters(BuffAffecter tool,BuffEffectConfig config) {
            this(tool,config,null);
        }
        private Parameters(BuffAffecter tool,BuffEffectConfig config,Selection selection) {
            this.tool=tool; this.config=config; this.selection=selection;
            resize(w,h);
            BuffEffectSupport.Spec spec=BuffEffectSupport.spec(config.typeName);
            RenderedTextBlock title=PixelScene.renderTextBlock(new BuffEffectCatalog.Entry(spec.type).name(),8);
            add(title); title.maxWidth(w); title.setPos(0,0); title.hardlight(TITLE_COLOR);
            pane=new ScrollPane(content); add(pane); pane.setRect(0,22,w,h-48);
            fields();
            RedButton back=command(text("back"),this::returnToSelector);
            add(back); back.setRect(0,h-20,w/2f-2,18);
            RedButton apply=command(text("choose_target"),() -> {
                if (!BuffEffectSupport.valid(config)) return;
                tool.config=config.copy(); hide(); tool.selectTarget(false);
            });
            add(apply); apply.setRect(w/2f+2,h-20,w/2f-2,18);
        }
        @Override public boolean inheritsPreviousOffset() { return false; }
        @Override public void offset(int xOffset, int yOffset) {
            super.offset(xOffset, yOffset);
            if (pane != null) pane.setPos(pane.left(), pane.top());
        }
        @Override public void onSafeInsetsChanged(RectF insets) {
            super.onSafeInsetsChanged(insets);
            offset(xOffset, yOffset);
        }
        private void returnToSelector() {
            hide(); GameScene.show(new WndBuffAffecter(tool,selection));
        }
        @Override public void onBackPressed() { returnToSelector(); }
        private void fields() {
            clearContent(content); float y=0;
            BuffEffectSupport.Spec spec=BuffEffectSupport.spec(config.typeName);
            for (int i=0;i<spec.parameters.length;i++) {
                final int index=i;
                final BuffEffectSupport.Parameter parameter=spec.parameters[i];
                RenderedTextBlock name=label(content,text(parameter.key),6,w/2-4,0,y+6);
                RedButton edit=command(Float.toString(config.values[i]),() -> GameScene.show(new WndTextInput(
                        text(parameter.key),text("range",parameter.min,parameter.max),Float.toString(config.values[index]),
                        20,false,text("confirm"),text("cancel")) {
                    @Override public void onSelect(boolean positive,String value) {
                        if (!positive) return;
                        try {
                            float parsed=Float.parseFloat(value.trim());
                            if (!parameter.accepts(parsed)) throw new IllegalArgumentException();
                            config.values[index]=parsed; fields();
                        } catch (IllegalArgumentException invalid) {
                            GameScene.show(new WndTitledMessage(Icons.get(Icons.WARNING),text("invalid_config"),text("range",parameter.min,parameter.max)));
                        }
                    }
                }));
                content.add(edit); edit.setRect(w/2f,y,w/2f,Math.max(22,name.height()+8)); y=edit.bottom()+4;
            }
            if (spec.needsSource) {
                Char source=tool.source();
                RedButton choose=command(text("source",source==null ? text("none") : source.name()),this::selectSource);
                choose.multiline=true; content.add(choose); choose.setRect(0,y,w,28); y+=32;
            }
            CheckBox repeat=new CheckBox(text("continuous")) {
                @Override protected void onClick() { super.onClick(); tool.continuous=checked(); }
            };
            repeat.checked(tool.continuous); content.add(repeat); repeat.setRect(0,y,w,18); y+=24;
            RenderedTextBlock rule=label(content,text("native_rules"),6,w,0,y);
            y=rule.bottom()+6;
            if (spec.risky) y=label(content,text("confirm_risk"),6,w,0,y).bottom()+6;
            content.setSize(w,Math.max(1,y)); pane.scrollTo(0,0);
        }
        private void selectSource() {
            final Level level=Dungeon.level; final Hero hero=Dungeon.hero;
            hide();
            GameScene.selectCell(new CellSelector.Listener() {
                private boolean resolved;
                @Override public String prompt() { return text("prompt_source"); }
                @Override public void onSelect(Integer cell) {
                    if (resolved || !BuffAffecter.interactive(level,hero)) return;
                    resolved=true;
                    if (cell != null && cell >= 0 && cell < level.length()) {
                        Char source=Actor.findChar(cell);
                        if (BuffAffecter.current(source)) tool.source(source);
                    }
                    // Cancellation resets the selector only after this callback returns.
                    Game.runOnRenderThread(() -> {
                        if (BuffAffecter.interactive(level,hero)) GameScene.show(new Parameters(tool,config,selection));
                    });
                }
            });
        }
    }
    public static class Target extends Window {
        private final BuffAffecter tool;
        private final Char target;
        private final Level level=Dungeon.level;
        private final int w=windowWidth(),h=windowHeight();
        private final Component content=new Component();
        private final ScrollPane pane;
        public Target(BuffAffecter tool,Char target) {
            this.tool=tool; this.target=target;
            resize(w,h);
            RenderedTextBlock title=PixelScene.renderTextBlock(target.name(),8);
            add(title); title.text(target.name(),w); title.setPos(0,0); title.hardlight(TITLE_COLOR);
            HealthBar health=new HealthBar(); add(health); health.level(target); health.setRect(0,title.bottom()+3,w,4);
            pane=new ScrollPane(content); add(pane); pane.setRect(0,health.bottom()+5,w,h-health.bottom()-31);
            RedButton close=command(text("close"),this::hide); add(close); close.setRect(0,h-20,w/2f-2,18);
            RedButton next=command(text("continue"),() -> { hide(); tool.selectTarget(false); });
            next.enable(BuffEffectSupport.valid(tool.config)); add(next); next.setRect(w/2f+2,h-20,w/2f-2,18);
            refresh();
        }
        @Override public boolean inheritsPreviousOffset() { return false; }
        @Override public void offset(int xOffset, int yOffset) {
            super.offset(xOffset, yOffset);
            if (pane != null) pane.setPos(pane.left(), pane.top());
        }
        @Override public void onSafeInsetsChanged(RectF insets) {
            super.onSafeInsetsChanged(insets);
            offset(xOffset, yOffset);
        }
        private boolean validTarget() { return Dungeon.level==level && BuffAffecter.current(target); }
        private void refresh() {
            clearContent(content); float y=0;
            for (Buff buff:target.buffs()) {
                final boolean safe=BuffEffectSupport.removable(buff);
                String name=safe ? buff.name() : new BuffEffectCatalog.Entry(buff.getClass()).name();
                if (safe && !buff.iconTextDisplay().isEmpty()) name+="  "+buff.iconTextDisplay();
                RedButton info=command(name,() -> {
                    if (!validTarget() || !target.buffs().contains(buff)) return;
                    if (safe && buff.icon()!=BuffIndicator.NONE) GameScene.show(new WndInfoBuff(buff));
                    else GameScene.show(new WndTitledMessage(Icons.get(Icons.INFO),nameFor(buff),text("managed_context")+"\n\n"+buff.getClass().getName(),w));
                });
                info.multiline=true; info.leftJustify=true;
                if (safe && buff.icon()!=BuffIndicator.NONE) info.icon(new BuffIcon(buff,true));
                content.add(info); info.setRect(0,y,w-24,28);
                RedButton remove=icon(Icons.CLOSE,text("remove"),() -> {
                    if (!validTarget()) return;
                    BuffEffectSupport.remove(buff); refresh();
                });
                remove.enable(safe); content.add(remove); remove.setRect(w-22,y,22,28);
                y+=30;
            }
            if (y==0) label(content,text("no_buffs"),6,w,0,2);
            content.setSize(w,Math.max(y,22)); pane.scrollTo(0,0);
        }
        private String nameFor(Buff buff) { return new BuffEffectCatalog.Entry(buff.getClass()).name(); }
        @Override public void onBackPressed() {
            hide();
            if (tool.continuous && validTarget() && BuffEffectSupport.valid(tool.config)) tool.selectTarget(false);
        }
    }
}
