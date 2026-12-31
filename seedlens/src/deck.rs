//! Value-only item decks and equipment rolls. All mutations are private to the run.
use crate::{data::*, protocol::Rng, Record as D};
pub const ANY: usize = 99;
pub fn fixed(item: u16) -> D {
    D {
        item,
        qty: 1,
        ..D::default()
    }
}
pub fn qty(item: u16, n: u16) -> D {
    D {
        qty: n,
        ..fixed(item)
    }
}
impl D {
    pub fn kind(&self) -> usize {
        KIND[self.item as usize] as usize
    }
    pub fn bad(&self) -> bool {
        BAD[self.fx as usize]
    }
    pub fn equip(&self) -> bool {
        matches!(
            self.kind(),
            WEAPON | MISSILE | ARMOR | WAND | RING | ARTIFACT
        )
    }
    pub fn clear(mut self) -> Self {
        self.cursed = false;
        self.fx = 0;
        self.level = 0;
        self
    }
}
// Byte-wise prefix sums. v6 weights, including the general deck, total < 128.
// The high bit isolates the 8 comparisons in a machine word. Subtraction of a
// suffix is safe because the chosen slot and all later sums are positive.
const WORDS: usize = (if MAX_DECK > BUCKETS.len() { MAX_DECK } else { BUCKETS.len() }).div_ceil(8);
const CATEGORIES: usize = BASE.len();
#[derive(Clone, Copy)]
struct Cdf([u64; WORDS]);
const UNIT: u64 = 0x0101010101010101;
const HI: u64 = UNIT * 128;
impl Cdf {
    const fn new(w: &[u8], flat: bool) -> Self {
        assert!(w.len() <= WORDS * 8);
        let mut a = [0; WORDS];
        let mut i = 0;
        let mut sum = 0u64;
        while i < WORDS * 8 {
            if i < w.len() {
                sum += if flat { (w[i] > 0) as u64 } else { w[i] as u64 };
            }
            assert!(sum < 128);
            a[i / 8] |= sum << ((i % 8) * 8);
            i += 1;
        }
        Self(a)
    }
    #[inline(always)]
    fn total(&self) -> u8 {
        (self.0[WORDS - 1] >> 56) as u8
    }
    #[inline(always)]
    fn pick(&self, r: &mut Rng) -> usize {
        let needle = ((r.float() * self.total() as f32) as u64 + 1) * UNIT;
        for j in 0..WORDS {
            let m = ((self.0[j] | HI) - needle) & HI;
            if m != 0 {
                return j * 8 + (m.trailing_zeros() as usize >> 3);
            }
        }
        unreachable!("draw from empty deck")
    }
    #[inline(always)]
    fn remove(&mut self, k: usize) {
        let tail = UNIT << ((k % 8) * 8);
        self.0[k / 8] -= tail;
        for sum in &mut self.0[k / 8 + 1..] {
            *sum -= UNIT;
        }
    }
}
const fn decks(tables: [&[u8]; CATEGORIES], fallback: bool, flat: bool) -> [Cdf; CATEGORIES] {
    let mut a = [Cdf([0; WORDS]); CATEGORIES];
    let mut i = 0;
    while i < CATEGORIES {
        a[i] = Cdf::new(if fallback && tables[i].is_empty() {
            BASE[i]
        } else {
            tables[i]
        }, flat && i != ARTIFACT);
        i += 1
    }
    a
}
const HARSH_CDF: [Cdf; 2] = [Cdf::new(HARSH, false), Cdf::new(HARSH, true)];
const HARSH_DEFAULT: [Cdf; 2] = [Cdf::new(HARSH_TOTAL, false), Cdf::new(HARSH_TOTAL, true)];
static START: [[Cdf; CATEGORIES]; 2] = [decks(BASE, false, false), decks(BASE, false, true)];
static ALT: [[Cdf; CATEGORIES]; 2] = [decks(SECOND, false, false), decks(SECOND, false, true)];
static DEFAULT: [[Cdf; CATEGORIES]; 2] = [decks(TOTAL, true, false), decks(TOTAL, true, true)];
static STOCK: [[u8; MAX_DECK]; CATEGORIES] = {
    let mut stock = [[0; MAX_DECK]; CATEGORIES];
    let mut k = 0;
    while k < CATEGORIES {
        let mut i = 0;
        while i < BASE[k].len() {
            stock[k][i] = BASE[k][i];
            i += 1;
        }
        k += 1;
    }
    stock
};
const fn default_weights(k: usize) -> &'static [u8] {
    if TOTAL[k].is_empty() { BASE[k] } else { TOTAL[k] }
}

const fn spellbook_draws(weights: &[u8]) -> u32 {
    let mut n = 0;
    let mut i = 0;
    while i < weights.len() {
        n += (weights[i] > 0) as u32;
        i += 1;
    }
    n
}
#[derive(Clone)]
pub struct Deck {
    pub challenges: crate::Challenges,
    packed: [Cdf; CATEGORIES],
    categories: Cdf,
    pub random: bool,
    pub depth: u8,
    pub keep_effects: u32,
    first: bool,
    general: [u8; BUCKETS.len()],
    left: [[u8; MAX_DECK]; CATEGORIES],
    second: [bool; CATEGORIES],
    rng: [Rng; CATEGORIES],
    we: [u8; WE.len()],
    gl: [u8; GL.len()],
}
const fn compact(table: [u8; CATEGORIES]) -> [u8; BUCKETS.len()] {
    let mut a = [0; BUCKETS.len()];
    let mut i = 0;
    while i < BUCKETS.len() {
        a[i] = table[BUCKETS[i]];
        i += 1;
    }
    a
}
const SHORT_A: [u8; BUCKETS.len()] = compact(GENA);
const SHORT_B: [u8; BUCKETS.len()] = compact(GENB);
const SHORT_DEFAULT: [u8; BUCKETS.len()] = compact(GENDEF);
const FIRST: [Cdf; 2] = [Cdf::new(&SHORT_A, false), Cdf::new(&SHORT_A, true)];
const NEXT: [Cdf; 2] = [Cdf::new(&SHORT_B, false), Cdf::new(&SHORT_B, true)];
const GENERAL: [Cdf; 2] = [Cdf::new(&SHORT_DEFAULT, false), Cdf::new(&SHORT_DEFAULT, true)];
// Keep rejection sampling identical to java.util.Random even for rare rejected draws.
pub(crate) fn item_stream(seed: u64) -> (Rng, bool) {
    let mut r = Rng::game((seed + 1) ^ 0x4954454d53545235);
    for (available, draws) in LABELS {
        if (available, draws) == (12, 12) {
            r.labels();
        } else {
            for i in 0..draws {
                r.pick(available - i);
            }
        }
    }
    let first = r.int(2) == 0;
    (r, first)
}
impl Deck {
    pub fn new(seed: u64, hero: usize, random: bool, challenges: crate::Challenges) -> Self {
        let (mut r, first) = item_stream(seed);
        let mut s = Self {
            challenges,
            random,
            packed: START[random as usize],
            categories: if first { FIRST } else { NEXT }[random as usize],
            depth: 1,
            keep_effects: u32::MAX,
            first,
            general: if first { SHORT_A } else { SHORT_B },
            left: STOCK,
            second: [false; CATEGORIES],
            rng: [Rng::new(0); CATEGORIES],
            we: WE,
            gl: GL,
        };
        for k in 0..CATEGORIES {
            s.second[k] = !SECOND[k].is_empty() && r.int(2) != 0;
            if s.second[k] || (k == SCROLL && challenges.harsh_scrolls()) {
                s.reset(k)
            }
            if SEEDED[k] {
                s.rng[k] = Rng::game(r.long());
            }
        }
        if CLAIM_SLOT[hero] >= 0 {
            let i = CLAIM_SLOT[hero] as usize;
            if BASE[ARTIFACT][i] != 0 {
                s.packed[ARTIFACT].remove(i)
            }
        }
        if random {
            Rng::new(seed ^ 0x5EED5A11A71E1).shuffle(&mut s.we);
            Rng::new(seed ^ 0x5EED5A11A7102).shuffle(&mut s.gl);
        }
        s
    }
    fn reset(&mut self, k: usize) {
        let mode = self.random as usize;
        if k == SCROLL && !self.second[k] && self.challenges.harsh_scrolls() {
            self.packed[k] = HARSH_CDF[mode];
            if self.random {
                self.left[k][..HARSH.len()].copy_from_slice(HARSH);
            }
            return;
        }
        self.packed[k] = if self.second[k] { ALT[mode][k] } else { START[mode][k] };
        if self.random {
            let v = if self.second[k] { SECOND[k] } else { BASE[k] };
            self.left[k][..v.len()].copy_from_slice(v)
        }
    }
    pub fn class(&mut self, k: usize, defaults: bool, r: &mut Rng) -> u16 {
        let names = IDS[k];
        if k == GOLD {
            r.float();
            return Gold;
        }
        if defaults && k != ARTIFACT {
            let mode = self.random as usize;
            let cdf = if k == SCROLL && self.challenges.harsh_scrolls() {
                HARSH_DEFAULT[mode]
            } else {
                DEFAULT[mode][k]
            };
            return names[cdf.pick(r)];
        }
        if self.packed[k].total() == 0 {
            if k == ARTIFACT {
                return u16::MAX;
            }
            if !SECOND[k].is_empty() {
                self.second[k] = !self.second[k];
            }
            self.reset(k);
        }
        let pos = self.packed[k].pick(&mut self.rng[k]);
        self.rng[k].bits(1); // one nextLong per prior draw in seededCategoryIndex
        // In random mode every nonempty slot has weight one, regardless of stock.
        if self.random && k != ARTIFACT {
            self.left[k][pos] -= 1;
            if self.left[k][pos] != 0 { return names[pos]; }
        }
        self.packed[k].remove(pos);
        names[pos]
    }
    #[cfg(test)]
    fn sequence(&self, k: usize, n: usize) -> Vec<u16> {
        let mut clone = self.clone();
        let mut r = Rng::new(0);
        let mut v = Vec::new();
        for _ in 0..n {
            let id = clone.class(k, false, &mut r);
            if id == u16::MAX {
                break;
            }
            v.push(id)
        }
        v
    }
    pub fn effect(&self, armor: bool, quality: i8, ignore: u8, r: &mut Rng) -> u8 {
        let (pool, bounds): (&[u8], [usize; 5]) = if armor {
            (&self.gl, GL_BOUNDS)
        } else {
            (&self.we, WE_BOUNDS)
        };
        let list = if quality < 0 && self.random {
            &pool[..bounds[3]]
        } else {
            let k = if quality < 0 {
                r.wt(&[50, 40, 10])
            } else {
                quality as usize
            };
            &pool[bounds[k]..bounds[k + 1]]
        };
        let skip = if ignore == 0 {
            None
        } else {
            list.iter().position(|&x| x == ignore)
        };
        let j = r.pick(list.len() - skip.is_some() as usize);
        list[j + skip.is_some_and(|k| k <= j) as usize]
    }
    pub fn roll(&self, mut item: u16, r: &mut Rng) -> D {
        let k = KIND[item as usize] as usize;
        if k == CATEGORIES && r.int(4) == 0 {
            item = BombDoubleBomb
        }
        let mut d = fixed(item);
        if item == Gold {
            let n = 30 + 10 * self.depth as u16;
            d.qty = n + r.int(n as u32 + 1) as u16;
            return d;
        }
        if item == UnstableSpellbook {
            // setupScrolls draws every positive slot once, even the page removed afterwards.
            r.advance(if self.challenges.harsh_scrolls() {
                const { spellbook_draws(HARSH_TOTAL) }
            } else {
                const { spellbook_draws(default_weights(SCROLL)) }
            })
        }
        if item == TwinDemonEyes {
            d.eye = 1 + r.int(2) as u8;
        }
        if k == ARTIFACT {
            d.cursed = r.float() < 0.3;
            return d;
        }
        let wep = matches!(k, WEAPON | ARMOR | MISSILE);
        if !wep && !matches!(k, RING | WAND) {
            return d;
        }
        let mut owned;
        let g = if wep {
            owned = Rng::game(r.long());
            &mut owned
        } else {
            r
        };
        d.level = if !wep && self.random {
            g.wt(&[75, 20, 4, 1]) as i8
        } else if g.int(if wep { 4 } else { 3 }) == 0 {
            1 + (g.int(5) == 0) as i8
        } else {
            0
        };
        if !wep {
            d.cursed = g.float() < 0.3;
            return d;
        }
        // Weapon effects, offset and stack use a private RNG. The level
        // remains necessary for the container stream. The Imp re-enables
        // effects for its replacement roll (which excludes the prior effect).
        if self.keep_effects & (1 << k) == 0 {
            return d;
        }
        if k == MISSILE {
            d.qty = if self.random {
                1 + g.wt(&[5, 20, 75]) as u16
            } else {
                QTY[item as usize] as u16
            }
        } else if self.random {
            d.offset = g.int(4) as i8 - 2;
        }
        let mut ef = Rng::game(g.long());
        let x = ef.float();
        if x < 0.3 {
            d.cursed = true;
            d.fx = self.effect(k == ARMOR, 3, 0, &mut ef)
        } else if x >= if k == ARMOR { 0.85 } else { 0.9 } {
            d.fx = self.effect(k == ARMOR, -1, 0, &mut ef)
        }
        d
    }
    // Compact out permanently empty categories, preserving draw order.
    #[inline]
    fn category(&mut self, defaults: bool, r: &mut Rng) -> usize {
        let mode = self.random as usize;
        if defaults {
            return BUCKETS[GENERAL[mode].pick(r)];
        }
        if self.categories.total() == 0 {
            self.first = !self.first;
            self.categories = if self.first { FIRST } else { NEXT }[mode];
            self.general = if self.first { SHORT_A } else { SHORT_B };
        }
        let k = self.categories.pick(r);
        if self.random { self.general[k] -= 1; }
        if !self.random || self.general[k] == 0 { self.categories.remove(k); }
        BUCKETS[k]
    }
    // Non-equipment ground draws have a private RNG. Preserve category
    // depletion and the seeded deck draws used by subsequent rooms.
    #[inline]
    pub fn ground_gear(&mut self, r: &mut Rng) -> D {
        let k = self.category(false, r);
        match k {
            GOLD | SEED => fixed(Gold),
            POTION | SCROLL | STONE => fixed(self.class(k, false, r)),
            _ => self.draw(k, false, r),
        }
    }
    pub fn draw(&mut self, k: usize, defaults: bool, r: &mut Rng) -> D {
        self.tier(k, defaults, self.depth as usize / 5, r)
    }
    pub fn tier(&mut self, mut k: usize, mut defaults: bool, region: usize, r: &mut Rng) -> D {
        if k == ANY {
            k = self.category(defaults, r);
            if k == SEED {
                defaults = true
            }
        }
        let region = region.min(4);
        if matches!(k, WEAPON | ARMOR | MISSILE) {
            let (weapon, armor) = TIERS[self.random as usize][self.depth as usize - 1][region];
            let row = TIER_ROWS[if k == ARMOR { armor } else { weapon } as usize];
            let tier = r.table(row) as usize;
            if k == ARMOR {
                return self.roll(IDS[k][tier], r);
            }
            k = if k == MISSILE {
                MISSILES[MISSILE_TIERS[tier]]
            } else {
                WEAPONS[tier]
            };
        }
        let item = self.class(k, defaults, r);
        if item == u16::MAX {
            return self.draw(RING, true, r);
        }
        if EXOTIC[item as usize] != 0 && (!defaults || TOTAL[k].is_empty()) {
            r.float();
        }
        self.roll(item, r)
    }
}

#[test]
fn artifacts_exclude_starting_claims_and_fall_back_to_rings() {
    for seed in 0..64 {
        for (hero, claim) in CLAIM.iter().enumerate() {
            let mut deck = Deck::new(seed, hero, seed & 1 == 1 && hero != RAT_KING, Default::default());
            let draws = deck.sequence(ARTIFACT, IDS[ARTIFACT].len() + 1);
            let mut rng = Rng::new(seed);
            assert!(!draws.is_empty());
            assert!(!draws.contains(claim));
            for (i, &id) in draws.iter().enumerate() {
                assert!(!draws[..i].contains(&id));
                assert_eq!(id, deck.draw(ARTIFACT, false, &mut rng).item);
            }
            assert_eq!(RING, deck.draw(ARTIFACT, false, &mut rng).kind());
        }
    }
}

#[test]
fn packed_matches_linear() {
    for weights in BASE.into_iter().chain(SECOND).chain(TOTAL).chain([
        HARSH, HARSH_TOTAL,
        &SHORT_A[..],
        &SHORT_B[..],
        &SHORT_DEFAULT[..],
    ]) {
        for seed in 0..256 {
            let mut a = Rng::game(seed);
            let mut b = a;
            let mut w = weights.to_vec();
            let flat = seed % 2 == 0;
            let mut c = Cdf::new(weights, flat);
            while c.total() != 0 {
                let i = c.pick(&mut a);
                assert_eq!(i, b.weights(&w, flat));
                w[i] -= 1;
                if !flat || w[i] == 0 { c.remove(i); }
            }
            assert!(w.iter().all(|&i| i == 0));
        }
    }
}
