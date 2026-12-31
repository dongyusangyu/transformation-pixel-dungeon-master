//! Quest rewards and initial stock, before any player-dependent changes.
use crate::{
    data::*,
    deck::*,
    protocol::Rng,
    rooms::Room::{self, *},
    Record as D,
};
impl Deck {
    pub fn shop(&mut self, seed: u64, r: &mut Rng, v: &mut Vec<D>, publish: bool) {
        let t = self.depth as usize / 5;
        let w = self.draw(WEAPONS[t], false, r).clear();
        let m = self.draw(MISSILES[t], false, r).clear();
        v.push(fixed(IDS[ARMOR][t]));
        if t == 4 {
            v.extend([fixed(Torch); 3])
        }
        v.extend([w, m]);
        let dart = loop {
            let seed = self.draw(SEED, true, r).item;
            let dart = DART_FOR_SEED[seed as usize];
            if dart != 0 { break dart; }
        };
        v.extend([qty(dart, 2), qty(Alchemize, 2 + r.int(2) as u16)]);
        if t != 4 && !self.challenges.owns_bags() {
            v.push(fixed(u16::MAX))
        } // shop bag is shuffled but not seeded stock
        v.push(fixed(PotionOfHealing));
        for _ in 0..2 {
            v.push(self.draw(POTION, true, r))
        }
        if !self.challenges.no_shop_scrolls() {
            v.extend([
                fixed(ScrollOfIdentify),
                fixed(ScrollOfRemoveCurse),
                fixed(ScrollOfMagicMapping),
            ]);
        }
        for _ in 0..2 {
            v.push(self.draw([POTION, SCROLL][r.pick(2)], true, r))
        }
        v.extend([fixed(SmallRation); 2]);
        v.push(fixed(
            [Bomb, BombDoubleBomb, BombDoubleBomb, Honeypot][r.pick(4)],
        ));
        v.extend([fixed(Ankh), fixed(StoneOfAugmentation)]);
        let rare = r.pick(10);
        if rare < 3 {
            let mut d = self.draw([WAND, RING, ARTIFACT][rare], false, r);
            d.cursed = false;
            if rare < 2 {
                d.level = 0
            }
            v.push(d)
        } else {
            v.push(fixed(Stylus))
        }
        // The shop permutation is isolated. It never affects subsequent drops.
        if !publish {
            return;
        }
        let mut common = Rng::game(seed ^ self.depth as u64 ^ 0x534f555243455336);
        Rng::game(common.long()).shuffle(v);
        v.retain(|a| a.item != u16::MAX);
        if t == 4 && !self.challenges.owns_bags() {
            v.push(fixed(HikingBackpack))
        }
    }
    fn shared(&self, v: &mut [D], smith: bool, r: &mut Rng) {
        let x = r.float();
        let level = (x >= if smith { 0.3 } else { 0.5 }) as i8
            + (x >= if smith { 0.75 } else { 0.8 }) as i8
            + (x >= 0.95) as i8;
        let w = self.effect(false, -1, 0, r);
        let a = self.effect(true, -1, 0, r);
        let keep = r.float() <= if smith { 0.3 } else { 0.2 };
        for d in v {
            d.cursed = false;
            d.level = level;
            d.fx = if !keep {
                0
            } else if d.kind() == ARMOR {
                a
            } else {
                w
            }
        }
    }
    pub fn quest(&mut self, t: Room, r: &mut Rng, v: &mut Vec<D>) {
        match t {
            Ghost => {
                let tier = [10, 6, 3, 1];
                let a = fixed(IDS[ARMOR][1 + r.wt(&tier)]);
                let w = self.draw(WEAPONS[1 + r.wt(&tier)], false, r);
                v.extend([w, a]);
                self.shared(v, false, r);
            }
            Wandmaker => {
                let mut first = self.draw(WAND, false, r);
                r.int(3);
                let mut second = self.draw(WAND, false, r);
                while second.item == first.item {
                    second = self.draw(WAND, false, r)
                }
                r.int(3);
                first.cursed = false;
                second.cursed = false;
                first.level += 1;
                second.level += 1;
                v.extend([first, second])
            }
            Smith => {
                for i in 0..2 {
                    let w = self.tier(WEAPON, true, 3, r);
                    let mut w2 = self.tier(WEAPON, true, 3, r);
                    while w2.item == w.item {
                        w2 = self.tier(WEAPON, true, 3, r)
                    }
                    v.extend([
                        w,
                        w2,
                        self.tier(MISSILE, true, 3, r),
                        self.tier(ARMOR, false, 3, r),
                    ]);
                    self.shared(&mut v[i * 4..], true, r);
                }
            }
            Imp => {
                let kind = self.class(ARTIFACT, false, r);
                let mut first = if kind == u16::MAX {
                    self.draw(RING, false, r)
                } else {
                    self.roll(kind, r)
                };
                first.level = if kind == u16::MAX {
                    2 + r.int(3) as i8
                } else {
                    (CAPS[kind as usize] as i8 + 1) / 2
                };
                first.cursed = false;
                v.push(first);
                let mut ring = self.draw(RING, false, r);
                while ring.item == first.item {
                    ring = self.draw(RING, false, r)
                }
                ring.level = 2 + r.int(3) as i8;
                ring.cursed = false;
                v.push(ring);
                let saved = self.keep_effects;
                self.keep_effects = u32::MAX;
                let melee = r.int(2) == 0;
                for (i, k) in (if melee {
                    [WEP_T5, MIS_T4]
                } else {
                    [MIS_T5, WEP_T4]
                })
                .into_iter()
                .enumerate()
                {
                    let mut x = self.draw(k, false, r);
                    x.fx = self.effect(false, -1, x.fx, r);
                    x.level = 2 + i as i8 + r.int(3) as i8;
                    x.cursed = false;
                    v.push(x);
                }
                self.keep_effects = saved;
                v.push(D {
                    fx: self.effect(true, -1, 0, r),
                    level: 2 + r.int(3) as i8,
                    ..fixed(PlateArmor)
                });
                let mut wand = self.draw(WAND, false, r);
                wand.cursed = false;
                wand.level = 2 + r.int(3) as i8;
                v.push(wand)
            }
            _ => unreachable!(),
        }
        for (i, d) in v.iter_mut().enumerate() {
            if t == Smith && i >= 4 {
                d.conditional = true
            } else {
                d.mask = 1 << i;
            }
        }
    }
    fn golden(d: &mut D, r: &mut Rng) {
        if !d.equip() {
            return;
        }
        d.cursed = false;
        if d.bad() {
            d.fx = 0
        }
        if d.kind() != ARTIFACT && d.level == 0 && r.int(2) == 0 {
            d.level = 1;
            if d.kind() == MISSILE {
                d.qty = QTY[d.item as usize] as u16
            }
            if matches!(d.kind(), WAND | RING) {
                r.int(3);
            }
        }
    }
    pub fn containers(&mut self, t: Room, base: &mut [D], r: &mut Rng, extra: &mut Vec<D>) {
        let n = base.len();
        let depth = self.depth;
        for (i, d) in base.iter_mut().enumerate() {
            let form = match t {
                Ground => {
                    let x = match r.int(20) {
                        0 => 3,
                        1..=4 => {
                            r.float();
                            1
                        }
                        5 => {
                            if depth > 1 {
                                4
                            } else {
                                1
                            }
                        }
                        _ => 0,
                    };
                    if x != 4
                        && ((d.kind() == ARTIFACT && r.int(2) == 0)
                            || (d.equip() && r.int((4 - d.level) as u32) == 0))
                    {
                        if depth > 1 && r.float() < 0.1 {
                            5
                        } else {
                            2
                        }
                    } else {
                        x
                    }
                }
                Suspicious => {
                    if r.float() < 1. / 3. {
                        4
                    } else {
                        1
                    }
                }
                Treasury if n < 9 && i + 1 < n => {
                    if depth > 1 && r.float() < 0.2 {
                        4
                    } else {
                        1
                    }
                }
                Vault if i < 2 => {
                    if i == 1 && r.float() < if self.random { 0.4 } else { 0.1 } {
                        6
                    } else {
                        7
                    }
                }
                Chasm if i < 4 => 2,
                _ => 0,
            };
            d.container = form;
            if form == 2 && t == Ground {
                extra.push(fixed(GoldenKey))
            }
            if form == 6 {
                d.cursed = false;
            }
            if form == 4 || form == 5 {
                let mut rng = Rng::game(r.long());
                let k = [GOLD, MISSILE, ARMOR, WEAPON, RING][rng.pick(5)];
                let mut loot = if k == GOLD {
                    self.roll(Gold, &mut rng)
                } else {
                    self.draw(k, false, &mut rng)
                };
                loot.container = form;
                if form == 5 {
                    Self::golden(d, &mut rng);
                    Self::golden(&mut loot, &mut rng)
                }
                extra.push(loot);
            }
        }
        if t == Vault && base[1].container == 6 {
            for d in base {
                d.mask = 0
            }
        }
    }
}
