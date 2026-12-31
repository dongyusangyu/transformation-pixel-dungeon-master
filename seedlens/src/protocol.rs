//! Transformation PD 0.3.2fix2, generation v6. Independent sources only.
//! The schedule follows GenerationPlan.supplies and precedes room claims.
//! Boss objectives follow ContentObjectives.boss, including variant-specific drops.
use super::{data::*, Record};
const MULT: u64 = 0x5deece66d;
const MASK: u64 = (1 << 48) - 1;
#[derive(Clone, Copy)]
pub struct Rng(u64);
impl Rng {
    pub fn new(s: u64) -> Self {
        Self((s ^ MULT) & MASK)
    }
    pub fn game(mut s: u64) -> Self {
        for shift in [32u32, 29, 32] {
            s = (s ^ (s >> shift)).wrapping_mul(0xbea225f9eb34556d);
        }
        Self::new(s ^ (s >> 29))
    }
    #[inline(always)]
    pub fn bits(&mut self, b: u32) -> u32 {
        self.0 = self.0.wrapping_mul(MULT).wrapping_add(11) & MASK;
        (self.0 >> (48 - b)) as u32
    }
    #[inline(always)]
    pub fn int(&mut self, n: u32) -> u32 {
        if n.is_power_of_two() {
            return ((n as u64 * self.bits(31) as u64) >> 31) as u32;
        }
        loop {
            let b = self.bits(31);
            let v = b % n;
            if b - v + n - 1 <= 0x7fffffff {
                return v;
            }
        }
    }
    pub fn long(&mut self) -> u64 {
        let hi = (self.bits(32) as u64) << 32;
        hi.wrapping_add(self.bits(32) as i32 as u64)
    }
    pub fn float(&mut self) -> f32 {
        self.bits(24) as f32 * (1.0 / 16777216.0)
    }
    #[inline(always)]
    fn ahead<const N: u32>(self) -> Self {
        const fn jump(n: u32) -> (u64, u64) {
            let (mut a, mut b, mut i) = (1u64, 0u64, 0);
            while i < n {
                a = a.wrapping_mul(MULT);
                b = b.wrapping_mul(MULT).wrapping_add(11);
                i += 1
            }
            (a & MASK, b & MASK)
        }
        let (a, b) = const { jump(N) };
        Self(self.0.wrapping_mul(a).wrapping_add(b) & MASK)
    }
    // Skip a 12-label permutation, checking every non-power-of-two Java bound
    // for rejection. Each probe depends only on the starting state.
    #[inline(always)]
    pub fn labels(&mut self) {
        macro_rules! rejected {
            ($i:literal) => {{
                let n = 13 - $i;
                self.ahead::<$i>().0 >> 17 >= (1u64 << 31) / n * n
            }};
        }
        let bad = rejected!(1)
            | rejected!(2)
            | rejected!(3)
            | rejected!(4)
            | rejected!(6)
            | rejected!(7)
            | rejected!(8)
            | rejected!(10);
        if bad {
            self.replay_labels()
        } else {
            *self = self.ahead::<12>()
        }
    }
    #[cold]
    fn replay_labels(&mut self) {
        for n in (1..=12).rev() {
            self.int(n);
        }
    }

    // Profile filtering needs the RNG state after Collections.shuffle, not the
    // permutation. Only the highest (bound - 1) values can trigger a Java retry.
    #[inline]
    pub fn skip_shuffle(&mut self, size: usize) {
        if size < 2 {
            return;
        }
        let start = *self;
        let draws = size - 1;
        let cutoff = MASK - ((draws as u64) << 17);
        let mut retry = false;
        // As in labels(), independent probes avoid a dependency on every draw.
        for _ in 0..draws / 4 {
            retry |= (self.ahead::<1>().0 > cutoff)
                | (self.ahead::<2>().0 > cutoff)
                | (self.ahead::<3>().0 > cutoff);
            *self = self.ahead::<4>();
            retry |= self.0 > cutoff;
        }
        for _ in 0..draws % 4 {
            *self = self.ahead::<1>();
            retry |= self.0 > cutoff;
        }
        if retry {
            *self = start;
            for bound in (2..=size).rev() {
                self.int(bound as u32);
            }
        }
    }

    #[inline]
    pub fn advance(&mut self, mut steps: u32) {
        let (mut mul, mut plus) = (MULT, 11u64);
        while steps > 0 {
            if steps & 1 != 0 {
                self.0 = self.0.wrapping_mul(mul).wrapping_add(plus);
            }
            plus = plus.wrapping_mul(mul.wrapping_add(1));
            mul = mul.wrapping_mul(mul);
            steps >>= 1;
        }
        self.0 &= MASK;
    }
}
pub fn floor_seed(s: u64, depth: u32) -> u64 {
    let mut r = Rng::game(s);
    r.advance(2 * depth);
    r.long()
}
fn region(s: u64, d: u64, i: u64) -> Rng {
    let mut z = s ^ d ^ 0x9e3779b97f4a7c15u64.wrapping_mul(i + 1);
    z = (z ^ (z >> 30)).wrapping_mul(0xbf58476d1ce4e5b9);
    z = (z ^ (z >> 27)).wrapping_mul(0x94d049bb133111eb);
    Rng::new(z ^ (z >> 31))
}
pub fn negatives(s: u64, n: usize) -> [u8; 8] {
    let mut ids = [0u8; 64];
    for (i, x) in ids[..n].iter_mut().enumerate() {
        *x = i as u8
    }
    let mut r = Rng::game(s);
    for k in (2..=n).rev() {
        ids.swap(k - 1, r.int(k as u32) as usize);
    }
    ids[..8].try_into().unwrap()
}
pub struct Sources;
pub fn catalyst_floor(seed: u64) -> u8 {
    1 + region(seed, 0x434154414c595354, 0).int(3) as u8
}
impl Sources {
    pub fn visit(seed: u64, from: u8, to: u8, scope: &str, challenges: crate::Challenges, mut put: impl FnMut(Record)) {
        let mut emit = |item: u16, f: u8, n: u16| {
            if f >= from && f <= to {
                put(Record {
                    item,
                    floor: f,
                    source: if f == 26 {
                        7
                    } else if f % 5 == 0 {
                        6
                    } else {
                        1
                    },
                    qty: n,
                    ..Record::default()
                })
            }
        };
        if scope != "boss" {
            for a in 0..5u8 {
                let base = 5 * a;
                if base + 4 < from || base + 1 > to {
                    continue;
                }
                let mut strength = region(seed, 0x535452454e475448, a as u64);
                let p = 1 + strength.int(2) as u8;
                let q = 3 + strength.int(2) as u8;
                let omit = 1 + region(seed, 0x55504752414445, a as u64).int(4) as u8;
                let stylus = 1 + region(seed, 0x5354594c5553, a as u64).int(4) as u8;
                for i in 1..=4 {
                    emit(ScrollOfMetamorphosis, base + i, 1);
                    if i == p || i == q {
                        emit(PotionOfStrength, base + i, 1);
                    }
                    if challenges.upgrade(a, i, omit) {
                        emit(ScrollOfUpgrade, base + i, 1);
                    }
                    if i == stylus {
                        emit(Stylus, base + i, 1);
                    }
                }
            }
            let stone = 6 + region(seed, 0x454e434853544f, 0).int(8) as u8;
            emit(StoneOfEnchantment, stone + (stone >= 10) as u8, 1);
            emit(StoneOfIntuition, 1 + region(seed, 0x494e54554954494f, 0).int(3) as u8, 1);
            emit(TrinketCatalyst, catalyst_floor(seed), 1);
        }
        if scope != "supplies" {
            let count = |r: &mut Rng| {
                let x = r.float();
                2 + u16::from(x >= 0.6) + u16::from(x >= 0.9)
            };
            let objective = |d| Rng::game(floor_seed(seed, d) ^ 0x4f424a4543545636);
            if from <= 5 && to >= 5 {
                emit(WornKey, 5, 1);
                let n = count(&mut objective(5));
                if Rng::game(seed).int(2) == 0 {
                    emit(GooBlob, 5, n)
                } else {
                    emit(SealShard, 5, 1);
                    emit(Food, 5, n - 1);
                }
            }
            if from <= 10 && to >= 10 {
                emit(TengusMask, 10, 1);
                emit(IronKey, 10, 1);
                if Rng::game(seed + 1_000_000).int(2) != 0 {
                    emit(CloakScrap, 10, 1);
                    emit(Shuriken, 10, 3);
                }
            }
            if from <= 15 && to >= 15 {
                let mut r = objective(15);
                let n = count(&mut r);
                if Rng::game(seed + 1_500_000).int(2) == 0 {
                    emit(MetalShard, 15, n)
                } else {
                    emit(BowFragment, 15, 1);
                    for _ in 0..n {
                        emit(IDS[SEED][r.table(SEED_DRAW)], 15, 1)
                    }
                    emit(BlindingDart, 15, 2)
                }
            }
            emit(KingsCrown, 20, 1);
            emit(Amulet, 26, 1);
        }
    }
}
#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn skip_and_long() {
        assert_eq!(Rng::new(0).long() as i64, -4962768465676381896);
        for s in [0, 1, 987654321, 5429503678975] {
            let mut r = Rng::game(s);
            for depth in 0..=26 {
                assert_eq!(r.long(), floor_seed(s, depth))
            }
        }
    }

    #[test]
    fn skipped_shuffles_preserve_profile_rng_even_on_retries() {
        let compare = |mut fast: Rng, size: usize| {
            let mut reference = fast;
            fast.skip_shuffle(size);
            for bound in (2..=size).rev() {
                reference.int(bound as u32);
            }
            assert_eq!(fast.0, reference.0);
        };
        for size in [0, 1, 2, 3, 17, 64, 99, 118, 126] {
            for seed in 0..1024 {
                compare(Rng::game(seed), size);
            }
            for state in retry_states(size) {
                compare(state, size);
            }
        }
    }

    // Put the highest possible next(31) at successive positions of a shuffle.
    pub(super) fn retry_states(count: usize) -> impl Iterator<Item = Rng> {
        let mut inverse = 1u64;
        for _ in 0..6 {
            inverse = inverse.wrapping_mul(2u64.wrapping_sub(MULT.wrapping_mul(inverse)));
        }
        [0, 1, 77, 0x1ffff].into_iter().flat_map(move |low| {
            let mut state = (0x7fffffffu64 << 17) | low;
            (0..count).map(move |_| {
                state = state.wrapping_sub(11).wrapping_mul(inverse) & MASK;
                Rng(state)
            })
        })
    }
}

#[test]
fn accelerated_labels_preserve_rejections() {
    fn compare(mut fast: Rng) {
        let mut reference = fast;
        for _ in 0..3 {
            fast.labels();
            for n in (1..=12).rev() {
                reference.int(n);
            }
            assert_eq!(fast.0, reference.0);
        }
    }
    for seed in 0..200000 {
        compare(Rng::game(seed));
    }
    // Force nextInt retries at every position, including the last permutation.
    for state in tests::retry_states(36) {
        compare(state);
    }
}
