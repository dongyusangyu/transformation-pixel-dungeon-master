package com.shatteredpixel.shatteredpixeldungeon.custom.testmode;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;

public class TestBag extends Bag {
    {
        image = Bag.image(getClass());
    }

    @Override
    public boolean canHold( Item item ) {
        return Bag.canHold(getClass(), item == null ? null : item.getClass()) && super.canHold(item);
    }

    @Override
    public int value() {
        return 40;
    }

    public int capacity(){
        return Bag.capacity(getClass());
    }
}
