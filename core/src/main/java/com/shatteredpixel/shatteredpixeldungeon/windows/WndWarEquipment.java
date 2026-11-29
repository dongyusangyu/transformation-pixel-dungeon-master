package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.PrimordialHero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarEquipmentLoans;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarEquipmentLoans.Loan;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarEquipmentLoans.LoanFailure;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarEquipmentLoans.Rejection;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarEquipmentLoans.Slot;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinQuestOptions;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.RectF;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/** Native preparation selectors; only the controller book owns borrowed items. */
public class WndWarEquipment extends Window implements AgentMinQuestOptions {
    private static final int PREFERRED_WIDTH = 116;
    private static final int SLOT_SIZE = 32;
    private static final int SLOT_GAP = 12;
    private static final int GAP = 2;
    private final WarBattleController controller;
    private final PrimordialHero unit;
    private final Map<Slot,ItemButton> buttons=new EnumMap<>(Slot.class);
    private final Map<Slot,Loan> displayedLoans = new EnumMap<>(Slot.class);
    public WndWarEquipment(WarBattleController controller, PrimordialHero unit) {
        if(controller==null || unit==null) throw new IllegalArgumentException("Missing encounter or unit");
        this.controller=controller; this.unit=unit;

        RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
        int safeWidth = (int) ((Game.width - insets.left - insets.right) / camera.zoom);
        int contentWidth = Math.min(PREFERRED_WIDTH, safeWidth - chrome.marginHor());
        RenderedTextBlock title=PixelScene.renderTextBlock(text("title"),9);
        title.maxWidth(contentWidth); title.hardlight(TITLE_COLOR); title.setPos(0,0); add(title);
        RenderedTextBlock desc=PixelScene.renderTextBlock(text("desc"),6);
        desc.maxWidth(contentWidth); desc.setPos(0,title.bottom()+GAP); add(desc);

        Slot[] slots = WarEquipmentLoans.slots(unit.heroClass());
        float y = desc.bottom() + GAP;
        float bottom = desc.bottom();
        int rowWidth = slots.length * SLOT_SIZE + Math.max(0, slots.length - 1) * SLOT_GAP;
        float x = (contentWidth - rowWidth) / 2f;
        for (Slot selected : slots) {
            String slotKey = selected.name().toLowerCase(Locale.ROOT);
            String slotLabel = text(slotKey);
            ItemButton button=new ItemButton() {
                @Override protected void onClick() {
                    if(!current()) { rejected(Rejection.PHASE); return; }
                    Loan loan=controller.loans().loanFor(unit.id(),selected);
                    if (loan != displayedLoans.get(selected)) { refresh(); return; }
                    if(loan==null) GameScene.selectItem(selector(selected));
                    else {
                        try { controller.loans().takeBack(loan.id()); refresh(); }
                        catch(LoanFailure failure) { rejected(failure.reason); }
                    }
                }
                @Override protected boolean onLongClick() {
                    if (!current()) return false;
                    Loan loan=controller.loans().loanFor(unit.id(),selected);
                    if(loan==null) return false;
                    GameScene.show(new WndInfoItem(loan.item())); return true;
                }
            };
            button.slot().agentMinControlId("selection.war.slot." + slotKey);
            button.setRect(x, y, SLOT_SIZE, SLOT_SIZE);
            buttons.put(selected, button);
            add(button);

            RenderedTextBlock label = PixelScene.renderTextBlock(slotLabel, 6);
            label.maxWidth(slots.length == 1 ? contentWidth : SLOT_SIZE + SLOT_GAP - GAP);
            label.align(RenderedTextBlock.CENTER_ALIGN);
            label.setPos(PixelScene.align(x + (SLOT_SIZE - label.width()) / 2f), button.bottom() + GAP);
            add(label);
            bottom = Math.max(bottom, label.bottom());
            x += SLOT_SIZE + SLOT_GAP;
        }
        refresh();
        resize(contentWidth, (int) Math.ceil(bottom + GAP));
    }
    @Override public Button[] agentMinCliOptionButtons() {
        return buttons.values().stream().map(ItemButton::slot).toArray(Button[]::new);
    }

    @Override public boolean agentMinCliQuestOptionCurrent(Button button) {
        if (!current()) return false;
        for (Map.Entry<Slot, ItemButton> entry : buttons.entrySet()) {
            if (entry.getValue().slot() == button) {
                Slot slot = entry.getKey();
                return controller.loans().loanFor(unit.id(), slot) == displayedLoans.get(slot);
            }
        }
        return false;
    }

    private static String text(String key,Object... args) { return Messages.get(WndWarEquipment.class,key,args); }
    private boolean current() { return controller.controls(unit) && controller.loans().canConfigure(unit.id()); }
    private void rejected(Rejection reason) { GLog.w(text("reject_"+reason.name().toLowerCase(Locale.ROOT))); }
    private void refresh() {
        for(Map.Entry<Slot,ItemButton> entry:buttons.entrySet()) {
            Loan loan=controller.loans().loanFor(unit.id(),entry.getKey());
            displayedLoans.put(entry.getKey(), loan);
            int placeholder=entry.getKey()==Slot.ARMOR?ItemSpriteSheet.ARMOR_HOLDER:
                    entry.getKey()==Slot.WAND?ItemSpriteSheet.WAND_HOLDER:
                    entry.getKey()==Slot.MISSILE?ItemSpriteSheet.MISSILE_HOLDER:ItemSpriteSheet.WEAPON_HOLDER;
            entry.getValue().item(loan==null?new WndBag.Placeholder(placeholder):loan.item());
        }
    }
    private void borrow(Slot slot,Item item,int amount) {
        if(!current()) { rejected(Rejection.PHASE); return; }
        try { controller.loans().lend(unit.id(),slot,item,amount); refresh(); }
        catch(LoanFailure failure) { rejected(failure.reason); }
    }
    protected WndBag.ItemSelector selector(Slot slot) {
        return new WndBag.ItemSelector() {
            public String textPrompt() { return text("prompt"); }
            @Override public Class<? extends Bag> preferredBag() { return Belongings.Backpack.class; }
            public boolean itemSelectable(Item item) {
                return current() && WarEquipmentLoans.accepts(unit.heroClass(), slot, item);
            }
            public void onSelect(Item item) {
                if(item==null) return;
                if(!current()) { rejected(Rejection.PHASE); return; }
                Rejection invalid=controller.loans().rejection(unit.id(),slot,item,item.quantity());
                if(invalid!=null) { rejected(invalid); return; }
                if(item.stackable && item.quantity()>1) GameScene.show(amountChoice(slot,item));
                else borrow(slot,item,item.quantity());
            }
        };
    }
    protected WndOptions amountChoice(Slot slot,Item item) {
        final int whole=item.quantity();
        WndOptions choice = new WndOptions(text("amount_title"),text("amount_desc",whole),text("one"),text("whole",whole)) {
            @Override protected boolean optionCurrent(int index) {
                return (index == 0 || index == 1) && item.quantity() == whole
                        && controller.loans().rejection(unit.id(), slot, item, index == 0 ? 1 : whole) == null;
            }
            @Override protected void onSelect(int index) {
                if(index==0 || index==1) borrow(slot,item,index==0?1:whole);
            }
        };
        choice.optionControlId(0, "selection.war.loan.one");
        choice.optionControlId(1, "selection.war.loan.whole");
        return choice;
    }
}
