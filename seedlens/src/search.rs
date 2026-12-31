//! One compiled query per JNI batch. Names and categories are resolved by the
//! game's own localized matcher; the hot loop only sees IDs and bit masks.
use crate::{
    data::*,
    protocol::{self, Rng, Sources},
    run::Scratch,
    Record,
};

const TERMS: usize = 32;
const POOL: usize = 64;

// Resolve tier membership once at compile time, including weapons present in several decks.
static WEAPON_LIMITS: [(u8, u32); ITEMS.len()] = {
    let shops = [0u8, 6, 11, 16, 20];
    let mut limits = [(0, 0); ITEMS.len()];
    let mut tier = 0;
    while tier < WEAPONS.len() {
        let items = IDS[WEAPONS[tier]];
        let shop = if tier < shops.len() { shops[tier] } else { 0 };
        let mut i = 0;
        while i < items.len() {
            let id = items[i] as usize;
            let (end, mask) = &mut limits[id];
            if shop > 0 { *mask |= 1 << shop; }
            if shop > *end { *end = shop; }
            if LAST_WEAPON[tier] > *end { *end = LAST_WEAPON[tier]; }
            i += 1;
        }
        tier += 1;
    }
    limits
};

fn percent(matched: usize, total: usize) -> usize {
    if matched >= total {
        100
    } else {
        ((100.0 * matched as f32 / total as f32).round() as usize).min(99)
    }
}

struct Rule {
    level: i32,
    quantity: u32,
    exact: bool,
}

struct Selection {
    weight: usize,
    masks: Vec<u32>,
}

impl Selection {
    fn decode(input: &mut std::slice::Iter<i32>) -> Option<Self> {
        let weight = *input.next()? as usize;
        let len = *input.next()? as usize;
        if weight > TERMS || len > POOL || input.len() < len {
            return None;
        }
        Some(Self {
            weight,
            masks: input.take(len).map(|v| *v as u32).collect(),
        })
    }

    fn shuffled(&self, rng: &mut Rng, choices: usize) -> usize {
        if self.weight == 0 {
            rng.skip_shuffle(self.masks.len());
            return 0;
        }
        let mut slots = [0; POOL];
        let pool = &mut slots[..self.masks.len()];
        pool.copy_from_slice(&self.masks);
        rng.shuffle(pool);
        let hit = pool.iter().take(choices).fold(0, |a, b| a | b);
        if hit.count_ones() as usize == self.weight {
            self.weight
        } else {
            0
        }
    }
}

pub struct Plan {
    pub challenges: crate::Challenges,
    to: u8,
    random: bool,
    all: bool,
    threshold: usize,
    heroes: Vec<usize>,
    rules: Vec<Rule>,
    negative: Selection,
    slots: bool,
    subclasses: Selection,
    abilities: Selection,
    effects: Vec<[u32; EFFECTS.len()]>,
    pub candidates: [u32; ITEMS.len()],
    pub gear_only: bool,
    pub keep_effects: u32,
    pub shops: u32,
    fixed_only: bool,
    pub checkpoints: u32,
    deadlines: [u8; TERMS],
}

impl Plan {
    pub fn decode(words: &[i32]) -> Option<Self> {
        let mut input = words.iter();
        let depth = *input.next()?;
        let flags = *input.next()?;
        let threshold = *input.next()? as usize;
        let count = *input.next()? as usize;
        if !(0..=25).contains(&depth)
            || threshold > 100
            || !(1..=HEROES.len()).contains(&count)
            || input.len() < count
        {
            return None;
        }
        let heroes: Vec<_> = input.by_ref().take(count).map(|&i| i as usize).collect();
        if heroes.iter().any(|&h| h >= HEROES.len()) {
            return None;
        }
        let negative = Selection::decode(&mut input)?;
        let subclasses = Selection::decode(&mut input)?;
        let abilities = Selection::decode(&mut input)?;
        if negative.weight > 0 && negative.masks.len() < 8 {
            return None;
        }
        let size = *input.next()? as usize;
        if size > TERMS || (size > 0 && depth == 0) {
            return None;
        }
        let mut rules = Vec::with_capacity(size);
        for _ in 0..size {
            let level = *input.next()?;
            let quantity = *input.next()?;
            if quantity <= 0 {
                return None;
            }
            rules.push(Rule {
                level,
                quantity: quantity as u32,
                exact: *input.next()? != 0,
            });
        }
        let mut effects = if size == 0 {
            Vec::new()
        } else {
            vec![[0; EFFECTS.len()]; ITEMS.len()]
        };
        let mut candidates = [0; ITEMS.len()];
        let mut gear_only = true;
        let mut keep_effects = 0;
        while let Some(&key) = input.next() {
            let id = key as usize / EFFECTS.len();
            let fx = key as usize % EFFECTS.len();
            let bits = *input.next()? as u32;
            if id >= ITEMS.len() || (bits as u64) >= 1u64 << size || bits == 0 {
                return None;
            }
            effects[id][fx] = bits;
            candidates[id] |= bits;
            let kind = KIND[id] as usize;
            gear_only &= matches!(kind, WEAPON | MISSILE | ARMOR | RING | WAND | ARTIFACT);
            keep_effects |= 1 << kind;
        }
        let mut deadlines = [0; TERMS];
        let mut fixed_only = true;
        let mut shops = 0;
        for (id, &bits) in candidates.iter().enumerate().filter(|(_, bits)| **bits != 0) {
            // Only use an upper bound for items whose sources are known. In
            // random mode even late floors can roll low-tier weapons.
            #[allow(non_upper_case_globals)]
            let fixed = match id as u16 {
                TrinketCatalyst => 3,
                GooBlob | SealShard => 5,
                TengusMask | CloakScrap => 10,
                MetalShard | BowFragment => 15,
                KingsCrown => 20,
                ScrollOfMetamorphosis | PotionOfStrength | ScrollOfUpgrade => 24,
                _ => 0,
            };
            fixed_only &= fixed != 0;
            let mut last = if fixed == 0 { 25 } else { fixed };
            if KIND[id] as usize == WEAPON {
                let (end, mask) = WEAPON_LIMITS[id];
                shops |= mask;
                if end == 0 {
                    shops = u32::MAX;
                } else if flags & 1 == 0 {
                    // The smith also supplies a pickaxe outside the normal draws.
                    last = end.max(if id == Pickaxe as usize { 14 } else { 0 });
                }
            } else if fixed == 0 {
                shops = u32::MAX;
            }
            for (i, end) in deadlines[..size].iter_mut().enumerate() {
                if bits & (1 << i) != 0 {
                    *end = (*end).max(last.min(depth as u8));
                }
            }
        }
        let to = deadlines.iter().copied().max().unwrap_or(0);
        let mut checkpoints = 0;
        for &end in &deadlines[..size] {
            if end < to { checkpoints |= 1 << end; }
        }
        Some(Self {
            to, deadlines, checkpoints, fixed_only,
            challenges: crate::Challenges((flags >> 8) as u16),
            random: flags & 1 != 0,
            all: flags & 2 != 0,
            slots: flags & 4 != 0,
            heroes,
            threshold,
            negative,
            subclasses,
            abilities,
            rules,
            effects,
            candidates,
            gear_only,
            keep_effects,
            shops,
        })
    }

    fn negative_score(&self, seed: u64) -> usize {
        let query = &self.negative;
        if query.weight == 0 {
            return 0;
        }
        let mut hits = 0;
        for (i, index) in protocol::negatives(seed, query.masks.len())
            .into_iter()
            .enumerate()
        {
            let bits = query.masks[index as usize];
            hits |= if self.slots {
                bits & (1 << (i / 2))
            } else {
                bits
            };
        }
        let score = hits.count_ones() as usize;
        if self.slots || score == query.weight {
            score
        } else {
            0
        }
    }

    fn profile_score(&self, seed: u64, hero: usize) -> usize {
        if !self.random || hero == RAT_KING || self.subclasses.weight + self.abilities.weight == 0 {
            return 0;
        }
        let mut r = Rng::new(seed ^ PROFILE_SEED ^ ((hero as u64) << 32));
        for size in SHUFFLES {
            r.skip_shuffle(size);
        }
        let (subs, abilities) = CHOICES[hero];
        self.subclasses.shuffled(&mut r, subs) + self.abilities.shuffled(&mut r, abilities)
    }

    fn bits(&self, d: Record) -> u32 {
        if d.conditional {
            return 0;
        }
        let mut bits = self.effects[d.item as usize][d.fx as usize];
        let mut pending = bits;
        while pending != 0 {
            let index = pending.trailing_zeros();
            let rule = &self.rules[index as usize];
            if (d.level as i32) < rule.level
                || rule.exact && (d.level as i32 != rule.level || d.qty as u32 != rule.quantity)
            {
                bits &= !(1 << index);
            }
            pending &= pending - 1;
        }
        bits
    }

    fn item_score(
        &self,
        sc: &mut Scratch,
        choices: &mut Vec<Choice>,
        seed: u64,
        hero: usize,
        min_score: usize,
    ) -> usize {
        let mut amounts = Amounts::default();
        choices.clear();
        if self.fixed_only {
            Sources::visit(seed, 1, self.to, "fixed", self.challenges, |d| {
                amounts.add(self, self.bits(d), d.qty);
            });
            return amounts.score(self);
        }
        sc.walk(
            seed,
            hero,
            self.random,
            self.to,
            Some(self),
            |d| {
                if d.qty == 0 {
                    let possible = self.rules.iter().enumerate().filter(|(i, rule)| {
                        self.deadlines[*i] > d.floor || amounts.counts[*i] >= rule.quantity
                            || choices.iter().any(|c| c.bits & (1 << i) != 0)
                    }).count();
                    return possible < min_score;
                }
                let bits = self.bits(d);
                if bits == 0 {
                    return false;
                }
                if d.mask == 0 {
                    amounts.add(self, bits, d.qty);
                    amounts.score == self.rules.len() && amounts.shared.is_empty()
                } else {
                    choices.push(Choice {
                        group: (d.floor, d.group),
                        options: d.mask,
                        bits,
                        qty: d.qty,
                    });
                    false
                }
            },
            |_, _| {},
        );
        amounts.best(self, choices)
    }

    pub fn batch(&self, seeds: &[i64]) -> [i64; 8] {
        let mut sc = Scratch::default();
        let mut choices = Vec::new();
        let mut result = [0; 8];
        let mut best = None;
        let weight = self.negative.weight
            + self.subclasses.weight
            + self.abilities.weight
            + self.rules.len();
        let total = weight * if self.all { self.heroes.len() } else { 1 };
        result[0] = seeds.len() as i64;
        for (index, &seed) in seeds.iter().enumerate() {
            let seed = seed as u64;
            let negatives = self.negative_score(seed);
            let mut scores = [0; HEROES.len()];
            let mut upper = 0;
            for &hero in &self.heroes {
                scores[hero] = negatives + self.profile_score(seed, hero);
                let max = scores[hero] + self.rules.len();
                upper = if self.all {
                    upper + max
                } else {
                    upper.max(max)
                };
            }
            let deferred = !self.rules.is_empty() && percent(upper, total) < self.threshold;
            let precise = !deferred && !self.rules.is_empty();
            let mut matched = 0;
            let mut selected = self.heroes[0];
            let mut item_scores = [0; HEROES.len()];
            for (i, &hero) in self.heroes.iter().enumerate() {
                if precise {
                    // Class only affects the starting artifact claim and Rat King's mode.
                    let same = self.heroes[..i].iter().find(|&&h| {
                        CLAIM[h] == CLAIM[hero]
                            && (!self.random || (h == RAT_KING) == (hero == RAT_KING))
                    });
                    item_scores[hero] = match same {
                        Some(&h) => item_scores[h],
                        None => {
                            // Below both the threshold and the first exact incumbent,
                            // a candidate cannot change either the count or the winner.
                            let mut min_score = 0;
                            if self.heroes.len() == 1 && self.checkpoints != 0 {
                                if let Some((true, incumbent)) = best {
                                    while scores[hero] + min_score <= incumbent
                                        && percent(scores[hero] + min_score, total) < self.threshold {
                                        min_score += 1;
                                    }
                                }
                            }
                            self.item_score(&mut sc, &mut choices, seed, hero, min_score)
                        }
                    };
                    scores[hero] += item_scores[hero];
                }
                if self.all {
                    matched += scores[hero];
                    selected = hero;
                } else if scores[hero] > matched {
                    matched = scores[hero];
                    selected = hero;
                    if matched == total {
                        break;
                    }
                }
            }
            let score = percent(matched, total);
            result[1] += (!deferred && score >= self.threshold) as i64;
            result[2] += precise as i64;
            let rank = (!deferred, matched);
            if best.is_none_or(|old| rank > old) {
                best = Some(rank);
                result[3..].copy_from_slice(&[
                    index as i64,
                    matched as i64,
                    total as i64,
                    selected as i64,
                    deferred as i64,
                ]);
            }
            if !deferred && matched == total {
                result[0] = (index + 1) as i64;
                break;
            }
        }
        result
    }
}

struct Choice {
    group: (u8, u8),
    options: u8,
    bits: u32,
    qty: u16,
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn filtered_draws_preserve_the_full_stream() {
        let mut full = Scratch::default();
        let mut fast = Scratch::default();
        let mut rng = Rng::new(8871);
        for kind in [WEAPON, ARMOR, MISSILE, RING, WAND, ARTIFACT, POTION, SCROLL] {
            let mut words = vec![25, 0, 100, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 0];
            for (id, &k) in KIND.iter().enumerate().skip(1) {
                if kind == k as usize {
                    words.extend([(id * EFFECTS.len()) as i32, 1]);
                }
            }
            let plan = Plan::decode(&words).unwrap();
            for i in 0..512 {
                let seed = rng.long() % crate::CAP;
                let hero = i % HEROES.len();
                let random = i % 2 != 0;
                let to = [1, 11, 20, 25, 25][i % 5];
                let mut expected = Vec::new();
                let mut observed = Vec::new();
                full.generate(
                    seed,
                    hero,
                    random,
                    to,
                    |d| {
                        if d.kind() == kind {
                            expected.push(d)
                        }
                    },
                    |_, _| {},
                );
                fast.walk(
                    seed,
                    hero,
                    random,
                    to,
                    Some(&plan),
                    |d| {
                        if d.kind() == kind {
                            observed.push(d)
                        }
                        false
                    },
                    |_, _| {},
                );
                assert_eq!(
                    expected, observed,
                    "seed {seed}, kind {kind}, hero {hero}, random {random}"
                );
            }
        }
    }

    #[test]
    fn tier_limits_and_shop_filter_preserve_all_weapon_locations() {
        let mut sc = Scratch::default();
        for random in [false, true] {
            for (tier, &category) in WEAPONS.iter().enumerate().skip(1) {
                let mut words = vec![25, random as i32, 100, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 0];
                for &item in IDS[category].iter() {
                    words.extend([(item as usize * EFFECTS.len()) as i32, 1]);
                }
                let plan = Plan::decode(&words).unwrap();
                for i in 0..128 {
                    let seed = i * 37991;
                    let hero = i as usize % HEROES.len();
                    let mut full = Vec::new();
                    let mut filtered = Vec::new();
                    sc.generate(seed, hero, random, 25, |d| {
                        if plan.bits(d) != 0 { full.push(d); }
                    }, |_, _| {});
                    sc.walk(seed, hero, random, plan.to, Some(&plan), |d| {
                        if d.qty != 0 && plan.bits(d) != 0 { filtered.push(d); }
                        false
                    }, |_, _| {});
                    assert_eq!(full, filtered, "tier {tier}, random {random}, seed {seed}");
                }
            }
        }
    }

    #[test]
    fn only_full_matches_score_one_hundred() {
        assert_eq!(percent(207, 208), 99);
        assert_eq!(percent(208, 208), 100);
    }
}

#[derive(Default, Clone)]
struct Amounts {
    counts: [u32; TERMS],
    score: usize,
    shared: Vec<(u32, u16)>,
}

impl Amounts {
    fn add(&mut self, plan: &Plan, mut bits: u32, qty: u16) {
        if bits.count_ones() > 1 { self.shared.push((bits, qty)); }
        while bits != 0 {
            let i = bits.trailing_zeros() as usize;
            let have = &mut self.counts[i];
            let needed = plan.rules[i].quantity;
            let before = *have;
            *have += qty as u32;
            self.score += (before < needed && *have >= needed) as usize;
            bits &= bits - 1;
        }
    }

    fn score(&self, plan: &Plan) -> usize {
        if self.shared.is_empty() { return self.score; }
        // Exclusive units always go to their own row. Only overlapping
        // identities require a capacitated matching pass.
        let mut own = self.counts;
        let mut lots = Vec::with_capacity(self.shared.len());
        for &(mut bits, qty) in &self.shared {
            lots.push(Lot { bits, left: qty, used: [0; TERMS] });
            while bits != 0 {
                own[bits.trailing_zeros() as usize] -= qty as u32;
                bits &= bits - 1;
            }
        }
        let mut rows = Vec::new();
        let mut score = 0;
        for (i, r) in plan.rules.iter().enumerate() {
            if own[i] >= r.quantity { score += 1; }
            else if self.counts[i] >= r.quantity { rows.push((r.quantity - own[i], i)); }
        }
        rows.sort_unstable();
        score + allocate(&mut lots, &rows)
    }

    // A single choice can contain several drops (crystal paths), but different
    // alternatives from the same source must never contribute simultaneously.
    fn best(&self, plan: &Plan, choices: &[Choice]) -> usize {
        let mut score = self.score(plan);
        if choices.is_empty() || score == plan.rules.len() {
            return score;
        }
        let mut options = 0;
        let mut end = 0;
        for entry in choices {
            if entry.group != choices[0].group {
                break;
            }
            options |= entry.options;
            end += 1;
        }
        while options != 0 {
            let mask = options & options.wrapping_neg();
            let mut next = self.clone();
            for entry in &choices[..end] {
                if entry.options & mask != 0 {
                    next.add(plan, entry.bits, entry.qty);
                }
            }
            score = score.max(next.best(plan, &choices[end..]));
            if score == plan.rules.len() {
                break;
            }
            options &= options - 1;
        }
        score
    }
}

#[derive(Clone)]
struct Lot {
    bits: u32,
    left: u16,
    used: [u16; TERMS],
}

fn augment(lots: &mut [Lot], row: usize, need: u16, seen: &mut u32) -> u16 {
    if *seen & (1 << row) != 0 { return 0; }
    *seen |= 1 << row;
    for j in 0..lots.len() {
        if lots[j].bits & (1 << row) == 0 { continue; }
        if lots[j].left != 0 {
            let moved = lots[j].left.min(need);
            lots[j].left -= moved;
            lots[j].used[row] += moved;
            return moved;
        }
        for old in 0..TERMS {
            let n = lots[j].used[old];
            if n == 0 { continue; }
            let moved = augment(lots, old, need.min(n), seen);
            if moved != 0 {
                lots[j].used[old] -= moved;
                lots[j].used[row] += moved;
                return moved;
            }
        }
    }
    0
}

fn allocate(lots: &mut [Lot], rows: &[(u32, usize)]) -> usize {
    let Some((&(mut need, row), rest)) = rows.split_first() else { return 0; };
    let original = (need > 1).then(|| lots.to_vec());
    while need > 0 {
        let moved = augment(lots, row, need.min(u16::MAX as u32) as u16, &mut 0);
        if moved == 0 { break; }
        need -= moved as u32;
    }
    let score = if need == 0 { 1 + allocate(lots, rest) } else { 0 };
    if let Some(mut before) = original {
        if score >= rest.len() { return score; }
        // Skipping a multi-unit row can make several smaller stacks feasible.
        let skip = rest.iter().take_while(|&&(n, other)| n == rows[0].0 &&
            before.iter().all(|l| (l.bits >> other) & 1 == (l.bits >> row) & 1)).count();
        score.max(allocate(&mut before, &rest[skip..]))
    } else if need > 0 { allocate(lots, rest) } else { score }
}
