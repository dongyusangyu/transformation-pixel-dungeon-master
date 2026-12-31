//! Room rewards and claims against the pending inventory. Draw order matters.
use crate::{
    data::*,
    deck::*,
    protocol::Rng,
    rooms::Room::{self, *},
    Record as D,
};
fn take(p: &mut Vec<D>, item: u16) -> Option<D> {
    p.iter().position(|d| d.item == item).map(|i| p.remove(i))
}
fn claim(p: &mut Vec<D>, r: &mut Rng) -> Option<D> {
    if p.is_empty() {
        None
    } else {
        take(p, TrinketCatalyst).or_else(|| Some(p.remove(r.pick(p.len()))))
    }
}
const CONSUME: [usize; 4] = [POTION, SCROLL, FOOD, GOLD];
// Crystal path sorts each column by the item's original deck weight.
static PATH_SLOT: [usize; ITEMS.len()] = {
    let mut slots = [usize::MAX; ITEMS.len()];
    let mut col = 0;
    while col < 2 {
        let ids = IDS[[POTION, SCROLL][col]];
        let mut i = 0;
        while i < ids.len() {
            slots[ids[i] as usize] = i;
            i += 1;
        }
        col += 1;
    }
    slots
};

fn secret_rewards<const N: usize>(ids: &[u16; N], mut weights: [u8; N], r: &mut Rng, o: &mut Vec<D>) {
    for _ in 0..2 + r.int(2) {
        let j = r.wt(&weights);
        weights[j] = 0;
        let a = ids[j];
        if EXOTIC[a as usize] != 0 {
            r.float();
        }
        o.push(fixed(a))
    }
}

fn equipment(r: &mut Rng) -> usize {
    [WEAPON, WEAPON, MISSILE, ARMOR, ARMOR][r.pick(5)]
}
impl Deck {
    fn room_gear(&mut self, t: Room, r: &mut Rng) -> D {
        let k = match t {
            Maze | Traps => [WEAPON, ARMOR][r.pick(2)],
            Pool | Sentry => equipment(r),
            Crypt => ARMOR,
            _ => WEAPON,
        };
        let mut a = self.tier(k, t == Maze, self.depth as usize / 5 + 1, r);
        let upgraded;
        if matches!(t, Crypt | Sacrifice) {
            upgraded = !a.cursed;
            let fx = self.effect(k == ARMOR, 3, 0, r);
            if upgraded && (a.fx == 0 || a.bad()) {
                a.fx = fx
            }
            a.cursed = true;
        } else {
            if a.bad() {
                a.fx = 0
            }
            a.cursed = false;
            upgraded = r.int(3) == 0;
        }
        if upgraded {
            a.level += 1;
            if k == MISSILE {
                a.qty = QTY[a.item as usize] as u16
            }
        }
        a
    }
    fn prize(&mut self, t: Room, r: &mut Rng, p: &mut Vec<D>) -> D {
        let cat = match t {
            Study | Ritual => {
                if r.int(2) == 0 {
                    if let Some(x) = claim(p, r) {
                        return x;
                    }
                }
                [POTION, SCROLL][r.pick(2)]
            }
            Treasury | Gas => {
                return take(p, TrinketCatalyst).unwrap_or_else(|| self.roll(Gold, r))
            }
            Suspicious => return claim(p, r).unwrap_or_else(|| self.roll(Gold, r)),
            Lab | Library | Runestone => {
                if let Some(x) = take(p, TrinketCatalyst) {
                    return x;
                }
                let ty = if t == Lab {
                    POTION
                } else if t == Library {
                    SCROLL
                } else {
                    STONE
                };
                if let Some(i) = p.iter().position(|x| {
                    if t == Lab {
                        x.item == PotionOfStrength
                    } else {
                        x.kind() == ty
                    }
                }) {
                    return p.remove(i);
                }
                if t == Lab && r.int(2) != 0 {
                    STONE
                } else {
                    ty
                }
            }
            _ => {
                let roll = r.int(if t == Sentry { 2 } else { 3 });
                if (roll == 0) == matches!(t, Pool | Sentry) {
                    if let Some(x) = claim(p, r) {
                        return x;
                    }
                }
                if matches!(t, Pool | Sentry | Traps) {
                    return self.room_gear(t, r);
                }
                CONSUME[r.pick(4)]
            }
        };
        self.draw(cat, false, r)
    }
    fn path(&mut self, r: &mut Rng, o: &mut Vec<D>) {
        let mut v = [[D::default(); 3]; 2];
        let side = r.pick(2);
        for i in 0..3 {
            for j in 0..2 {
                if i == 0 && side != j {
                    r.float();
                    v[j][i] = fixed(if j == 0 {
                        PotionOfExperience
                    } else {
                        ScrollOfTransmutation
                    });
                } else {
                    loop {
                        let a = self.draw(if j == 0 { POTION } else { SCROLL }, false, r);
                        if !v[j][..i].iter().any(|x| x.item == a.item) {
                            v[j][i] = a;
                            break;
                        }
                    }
                }
            }
        }
        for (j, k) in [POTION, SCROLL].into_iter().enumerate() {
            let weights = if k == SCROLL && self.challenges.harsh_scrolls() {
                HARSH_TOTAL
            } else { TOTAL[k] };
            v[j].sort_by_key(|a| {
                std::cmp::Reverse(weights[PATH_SLOT[a.item as usize]])
            });
        }
        for i in 0..3 {
            for (j, col) in v.iter().enumerate() {
                let mut a = col[i];
                a.mask = [12, 3, 14, 7, 8, 1][2 * i + j];
                o.push(a)
            }
        }
        o.extend([fixed(CrystalKey); 3]);
    }
    pub fn room(&mut self, t: Room, r: &mut Rng, p: &mut Vec<D>, o: &mut Vec<D>) {
        match t {
            Ground | Weak | SWell => {}
            RingPile => {
                if let Some(d) = claim(p, r) {
                    o.push(d)
                }
            }
            Study | Ritual | Suspicious | Pool | Traps | Sentry => {
                o.push(self.prize(t, r, p));
                match t {
                    Pool => o.push(fixed(PotionOfInvisibility)),
                    Traps => o.push(fixed(PotionOfLevitation)),
                    Sentry => o.push(fixed(PotionOfHaste)),
                    _ => {}
                }
            }
            Plants => {
                for _ in 0..[1, 2, 4][r.pick(3)] {
                    loop {
                        let a = self.draw(SEED, true, r);
                        if a.item != FirebloomSeed {
                            o.push(a);
                            break;
                        }
                    }
                }
            }
            Grave => {
                let n = 1 + r.int(4);
                o.push(self.draw(ANY, false, r));
                for _ in 0..n {
                    o.push(self.roll(Gold, r))
                }
            }
            Treasury => {
                for _ in 0..2 + r.int(2) {
                    o.push(self.prize(t, r, p))
                }
                if r.int(2) == 0 {
                    for _ in 0..6 {
                        o.push(qty(Gold, 5 + r.int(8) as u16))
                    }
                }
                o.push(fixed(IronKey));
            }
            Gas => {
                let mut a = self.roll(Gold, r);
                a.qty *= 2;
                o.push(a);
                for _ in 0..2 {
                    o.push(self.prize(t, r, p))
                }
                o.push(fixed(PotionOfPurity))
            }
            Garden => {
                match r.int(3) {
                    0 => o.push(fixed(SungrassSeed)),
                    1 => o.push(fixed(BlandfruitBushSeed)),
                    _ => {
                        if r.int(5) == 0 {
                            o.extend([fixed(SungrassSeed), fixed(BlandfruitBushSeed)])
                        }
                    }
                }
                o.push(fixed(IronKey))
            }
            Well | Rot => o.push(fixed(IronKey)),
            Armory => {
                let mut weights = [1; 4];
                for _ in 0..2 + r.int(2) {
                    let i = r.wt(&weights);
                    weights[i] = 0;
                    o.push(if i == 0 {
                        fixed(if r.int(4) == 0 { BombDoubleBomb } else { Bomb })
                    } else {
                        self.draw([0, WEAPON, ARMOR, MISSILE][i], false, r)
                    });
                }
                if let Some(a) = take(p, TrinketCatalyst) {
                    o.push(a)
                }
                o.push(fixed(IronKey));
            }
            Storage | Fire => {
                let honey = r.int(2) == 0;
                for i in 0..3 + r.int(2) {
                    o.push(if honey && i == 0 {
                        fixed(Honeypot)
                    } else {
                        self.prize(t, r, p)
                    })
                }
                o.push(fixed(if t == Storage {
                    PotionOfLiquidFlame
                } else {
                    PotionOfFrost
                }));
            }
            Lab | Library | Runestone => {
                let n = (r.float() + r.float()) * if t == Library { 1.5 } else { 1.0 };
                for i in 0..n as usize + if t == Runestone { 2 } else { 1 } {
                    o.push(if i == 0 && t == Library {
                        fixed([ScrollOfIdentify, ScrollOfRemoveCurse][r.pick(2)])
                    } else {
                        self.prize(t, r, p)
                    })
                }
                if t == Lab {
                    o.push(qty(EnergyCrystal, 5))
                } else if t == Library {
                    o.push(fixed(RubbingsTome))
                }
                o.push(fixed(IronKey));
            }
            Pit => {
                let k = match r.int(3) {
                    0 => RING,
                    1 => ARTIFACT,
                    _ => equipment(r),
                };
                o.push(self.draw(k, false, r));
                for _ in 0..1 + r.int(2) {
                    o.push(self.draw(CONSUME[r.pick(4)], false, r))
                }
                o.push(fixed(CrystalKey));
            }
            Mass => {
                o.extend([fixed(Gold); 2]);
                for _ in 0..2 {
                    if r.float() <= 0.3 {
                        o.push(fixed(Gold))
                    }
                }
                if r.float() <= 0.6 {
                    o.push(self.draw(ANY, false, r))
                }
                if r.float() <= 0.3 {
                    o.push(self.draw(ARMOR, false, r))
                }
                o.push(fixed(PotionOfLiquidFlame));
            }
            Candle => o.extend([fixed(CeremonialCandle); 4]),
            Crypt | Maze => {
                o.push(self.room_gear(t, r));
                if t == Crypt {
                    o.push(fixed(IronKey))
                }
            }
            Sacrifice => o.push(if r.float() < 0.1 {
                fixed(SoulBlade)
            } else {
                self.room_gear(t, r)
            }),
            Statue => {
                let armored = r.float() < if self.random { 0.4 } else { 0.1 };
                for armor in [false, true] {
                    if armor && !armored {
                        break;
                    }
                    let mut a = self.draw(if armor { ARMOR } else { WEAPON }, false, r);
                    a.cursed = false;
                    a.fx = self.effect(armor, -1, 0, r);
                    o.push(a)
                }
                o.push(fixed(IronKey))
            }
            Vault => {
                let mut set = [WAND, RING, ARTIFACT];
                r.shuffle(&mut set);
                for (i, k) in set.into_iter().take(2).enumerate() {
                    let mut a = self.draw(k, false, r);
                    a.mask = 1 << i;
                    o.push(a)
                }
                o.extend([fixed(CrystalKey), fixed(IronKey)]);
            }
            Choice => {
                for _ in 0..3 + (r.float() + r.float()) as usize {
                    let mut a = self.draw([POTION, SCROLL][r.pick(2)], false, r);
                    a.mask = 1;
                    o.push(a)
                }
                let mut a = self.draw([WAND, RING, ARTIFACT][r.pick(3)], false, r);
                a.mask = 2;
                o.push(a);
                o.extend([fixed(CrystalKey), fixed(IronKey)]);
            }
            Path => self.path(r, o),
            Honey => o.extend([
                fixed(HoneypotShatteredPot),
                fixed(Honeypot),
                self.roll(Bomb, r),
            ]),
            SGarden => o.extend([
                fixed(StarflowerSeed),
                fixed(SeedpodSeed),
                fixed(DewcatcherSeed),
                fixed([SeedpodSeed, DewcatcherSeed][r.pick(2)]),
            ]),
            Larder => {
                o.push(fixed(BlandfruitBushSeed));
                let n = 1 + self.depth / 5;
                for _ in 0..n / 3 {
                    o.push(fixed(Pasty))
                }
                for _ in 0..n % 3 {
                    o.push(fixed(ChargrilledMeat))
                }
            }
            SLab => {
                for _ in 0..2 {
                    o.push(qty(EnergyCrystal, 3 + r.int(3) as u16))
                }
                secret_rewards(&POTS, POTW, r, o);
            }
            SLibrary => {
                secret_rewards(&SCRS, SCRW, r, o);
                o.push(fixed(RubbingsTome))
            }
            Summon => o.push(self.draw(ANY, false, r)),
            Chasm => {
                for _ in 0..4 {
                    o.push(self.draw(ANY, true, r))
                }
                o.extend([fixed(GoldenKey); 4]);
                o.push(fixed(PotionOfLevitation))
            }
            Artillery | SStone => {
                for _ in 0..2 {
                    o.push(self.draw(if t == Artillery { MISSILE } else { STONE }, true, r))
                }
                if t == Artillery {
                    o.push(fixed(BombDoubleBomb))
                } else {
                    o.extend([fixed(StoneOfEnchantment), fixed(PotionOfLiquidFlame)])
                }
            }
            Hoard => {
                let n = 8 + r.int(9);
                for _ in 0..n {
                    let mut a = self.roll(Gold, r);
                    a.qty = (a.qty as f32 * (8. / n as f32)).round().max(1.) as u16;
                    o.push(a)
                }
            }
            Rat => {
                o.push(qty(Gold, 10 + r.int(11) as u16));
                for _ in 1..17 {
                    o.push(qty(Gold, 5 + r.int(16) as u16))
                }
            }
            Smith => {
                for _ in 0..2 {
                    o.push(self.draw([ARMOR, WEAPON, MISSILE][r.pick(3)], false, r))
                }
            }
            _ => unreachable!(),
        }
    }
}
