//! Independent room/quest stream. Only rooms contributing inventory enter the output.
use crate::{
    data::{CONSUMABLE_SPECIALS, EQUIP_SPECIALS, LAB_GROUP, PIT_GROUP, SECRETS, SECRET_QUOTA,
           SPECIAL_COUNTS, STANDARD, STANDARD_COUNTS},
    protocol::Rng,
};
#[derive(Clone, Copy, Debug, PartialEq, Eq, Default)]
pub enum Room {
    #[default]
    Ground,
    RingPile,
    Ritual,
    Plants,
    Grave,
    Study,
    Suspicious,
    Weak,
    Crypt,
    Pool,
    Armory,
    Sentry,
    Statue,
    Vault,
    Choice,
    Sacrifice,
    Runestone,
    Garden,
    Library,
    Storage,
    Treasury,
    Well,
    Gas,
    Fire,
    Traps,
    Path,
    Pit,
    Lab,
    SGarden,
    SLab,
    SLibrary,
    Larder,
    SWell,
    SStone,
    Artillery,
    Chasm,
    Honey,
    Hoard,
    Maze,
    Summon,
    Rat,
    Shop,
    ImpShop,
    Ghost,
    Wandmaker,
    Smith,
    Imp,
    Mass,
    Candle,
    Rot,
    Stock,
    Objective,
    Final,
}
use Room::*;
const SPECIAL_COUNT: usize = EQUIP_SPECIALS.len() + CONSUMABLE_SPECIALS.len();
pub struct Rooms {
    special: [(Room, u8); SPECIAL_COUNT],
    secrets: [Room; SECRETS.len()],
    left: [usize; SECRET_QUOTA.len()],
    pit: u8,
    lab: u8,
    quests: [bool; 5],
}
impl Rng {
    #[inline(always)]
    pub fn table<T: Copy>(&mut self, slots: &[T]) -> T {
        slots[(self.float() * slots.len() as f32) as usize]
    }
    #[inline]
    pub fn pick(&mut self, n: usize) -> usize {
        self.int(n as u32) as usize
    }
    #[inline]
    pub fn shuffle<T>(&mut self, v: &mut [T]) {
        for i in (2..=v.len()).rev() {
            v.swap(i - 1, self.pick(i));
        }
    }
    #[inline]
    pub fn weights(&mut self, w: &[u8], flat: bool) -> usize {
        let sum = if flat {
            w.iter().filter(|&&x| x > 0).count() as u32
        } else {
            w.iter().map(|&x| x as u32).sum()
        };
        if sum == 0 {
            return usize::MAX;
        }
        let mut n = (self.float() * sum as f32) as i32;
        for (i, &v) in w.iter().enumerate() {
            n -= if flat { (v > 0) as i32 } else { v as i32 };
            if n < 0 {
                return i;
            }
        }
        usize::MAX
    }
    #[inline]
    pub fn three(&mut self) -> usize {
        let n = self.float() * 10.;
        (n >= 6.) as usize + (n >= 9.) as usize
    }
    #[inline]
    pub fn wt(&mut self, w: &[u8]) -> usize {
        self.weights(w, false)
    }
}
fn advance<T: Copy>(a: &mut [T], i: usize) -> T {
    let v = a[i];
    a.copy_within(i + 1.., i);
    a[a.len() - 1] = v;
    v
}
impl Rooms {
    pub fn new(mut r: Rng) -> Self {
        let mut a = EQUIP_SPECIALS;
        let mut b = CONSUMABLE_SPECIALS;
        r.shuffle(&mut a);
        r.shuffle(&mut b);
        // SpecialRoom.initialState starts with a consumable, then drains either remaining tail.
        let paired = a.len().min(b.len()) * 2;
        let special = std::array::from_fn(|i| {
            if i < paired {
                if i % 2 == 0 { b[i / 2] } else { a[i / 2] }
            } else if a.len() > b.len() {
                a[i - b.len()]
            } else {
                b[i - a.len()]
            }
        });
        let left = SECRET_QUOTA.map(|x| x as usize + (r.float() < x.fract()) as usize);
        let mut secrets = SECRETS;
        r.shuffle(&mut secrets);
        Self {
            special,
            secrets,
            left,
            pit: 0,
            lab: 0,
            quests: [false; 5],
        }
    }
    pub fn select(&mut self, d: u8, floor_seed: u64, challenges: crate::Challenges, out: &mut Vec<Room>) -> u8 {
        out.clear();
        let mut r = Rng::game(floor_seed ^ 0x534f555243455336);
        let a = d as usize / 5;
        let pos = d % 5;
        let feel = feeling(d, &mut r, challenges);
        let large = feel == 5;
        if pos == 0 && d != 5 {
            return 0;
        }
        let (minimum, range, w) = STANDARD_COUNTS[a];
        let n = if d == 5 {
            3
        } else {
            let k = minimum + if large { range - 1 } else { r.table(w) as usize };
            if large {
                (k * 3).div_ceil(2)
            } else {
                k
            }
        };
        let row = STANDARD[d as usize - 1];
        for _ in 0..n {
            let t = r.table(row);
            if t != Ground {
                out.push(t)
            }
        }
        if d == 5 {
            out.push(Rat);
            return feel;
        }
        if matches!(d, 6 | 11 | 16) {
            out.push(Shop)
        } else if d == 21 && self.quests[3] {
            out.push(ImpShop)
        }
        let (minimum, range, w) = SPECIAL_COUNTS[a];
        let mut n = minimum + if large { range } else { r.table(w) as usize };
        let mut lab = d / 5 + 1 > self.lab && (pos >= 4 || pos == 3 && r.int(2) == 0);
        if lab {
            self.lab += 1
        }
        // Only the three leading eligible rooms can be picked. Prior selections
        // rotate to the tail of the master list and are masked until the next floor.
        let mut remaining = self.special.len();
        let mut groups = 0u8;
        while n > 0 {
            n -= 1;
            let (room, group) = if d == self.pit {
                self.pit = 0;
                n += 1;
                (Pit, PIT_GROUP)
            } else if lab {
                lab = false;
                (Lab, LAB_GROUP)
            } else {
                let mut rank = r.three();
                let mut chosen = None;
                for (i, &(t, group)) in self.special[..remaining].iter().enumerate() {
                    if (pos == 4 && t == Weak) || groups & group != 0 {
                        continue;
                    }
                    chosen = Some(i);
                    if rank == 0 {
                        break;
                    }
                    rank -= 1;
                }
                let t = advance(&mut self.special, chosen.expect("no eligible special room"));
                remaining -= 1;
                if t.0 == Weak {
                    self.pit = d + 1
                }
                t
            };
            groups |= group;
            out.push(room);
        }
        let mut m = 0;
        if d != 1 {
            let rate = self.left[a] as f32 / (5 - pos) as f32;
            m = rate as usize + (r.float() < rate.fract()) as usize;
            self.left[a] -= m;
        }
        for _ in 0..m + usize::from(feel == 7) {
            out.push(advance(&mut self.secrets, r.three().min(SECRETS.len() - 1)))
        }
        if a < 4 && !self.quests[a] && pos > 1 && r.int(5 - pos as u32) == 0 {
            self.quests[a] = true;
            match a {
                0 => out.push(Ghost),
                1 => {
                    out.push([Mass, Candle, Rot][r.pick(3)]);
                    out.push(Wandmaker)
                }
                2 => out.push(Smith),
                _ => out.push(Imp),
            }
        }
        feel
    }
}

fn feeling(d: u8, r: &mut Rng, challenges: crate::Challenges) -> u8 {
    if d == 1 || d % 5 == 0 || d == 26 {
        return 0;
    }
    match r.int(14) {
        x @ 0..=6 => x as u8 + 1,
        _ => {
            if challenges.dark_roll() {
                if r.float() < 1.0 / 7.0 { return 4; }
                r.advance(2);
            } else {
                r.advance(3);
            }
            0
        }
    }
}
