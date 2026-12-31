//! Authoritative v6 baseline. No layout/gameplay RNG or shared mutable global state.
use crate::{
    data::*,
    deck::*,
    protocol::{Rng, Sources},
    rooms::{
        Room::{self, *},
        Rooms,
    },
    Record as D,
};
#[derive(Default)]
pub struct Scratch {
    rooms: Vec<Room>,
    drops: Vec<D>,
    spans: Vec<(Room, usize, usize, u8)>,
    pending: Vec<D>,
    extra: Vec<D>,
    shop: Vec<D>,
}
impl Scratch {
    fn end(&mut self, room: Room, start: usize, src: u8) {
        if self.drops.len() > start {
            self.spans.push((room, start, self.drops.len(), src));
        }
    }
    #[cfg(test)]
    pub fn generate(
        &mut self,
        seed: u64,
        hero: usize,
        random: bool,
        to: u8,
        mut emit: impl FnMut(D),
        feel: impl FnMut(u8, u8),
    ) {
        self.walk(
            seed,
            hero,
            random,
            to,
            None,
            |d| {
                emit(d);
                false
            },
            feel,
        )
    }
    pub fn walk(
        &mut self,
        seed: u64,
        hero: usize,
        random: bool,
        to: u8,
        filter: Option<&crate::Plan>,
        mut emit: impl FnMut(D) -> bool,
        mut feel: impl FnMut(u8, u8),
    ) {
        // Lookup-only passes skip the final presentation work on non-candidates.
        // All stateful draws (including mimics) still run in their original order.
        let challenges = filter.map(|p| p.challenges).unwrap_or_default();
        let mut deck = Deck::new(seed, hero, random && hero != RAT_KING, challenges);
        let gear_only = filter.is_some_and(|p| p.gear_only);
        if let Some(p) = filter {
            deck.keep_effects = p.keep_effects;
        }
        let [mut depths, room_rng] = crate::lanes::pair(seed);
        let mut rooms = Rooms::new(room_rng);
        depths.long();
        let mut supplies = [[0u16; 8]; 27];
        let mut count = [0usize; 27];
        let mut bosses = [D::default(); 16];
        let mut n_boss = 0;
        Sources::visit(seed, 1, to, "fixed", challenges, |d| {
            let f = d.floor as usize;
            if d.source == 1 {
                supplies[f][count[f]] = d.item;
                count[f] += 1
            } else {
                bosses[n_boss] = d;
                n_boss += 1
            }
        });
        let mut ib = 0;
        for f in 1..=to.min(25).max(if to == 20 { 21 } else { 0 }) {
            self.spans.clear();
            self.pending.clear();
            self.drops.clear();
            deck.depth = f;
            let floor = depths.long();
            let feeling = rooms.select(f, floor, challenges, &mut self.rooms);
            feel(f, feeling);
            let large = feeling == 5;
            let mut r = Rng::game(floor ^ 0x4954454D53545235);
            if f % 5 != 0 {
                for &id in &supplies[f as usize][..count[f as usize]] {
                    self.pending.push(fixed(id))
                }
                for slot in 0..=large as usize {
                    let mut a = deck.draw(FOOD, false, &mut r);
                    if a.item == Food && r.int(10) < 3 && challenges.rations() {
                        a.item = SmallRation;
                    }
                    self.pending.push(a);
                    if slot == 0 && f > 20 {
                        self.pending.extend([fixed(Torch); 2])
                    }
                }
                for _ in 0..3 + r.three() + if large { 2 } else { 0 } {
                    let mut slot = Rng::game(r.long());
                    self.drops.push(if gear_only {
                        deck.ground_gear(&mut slot)
                    } else {
                        deck.draw(ANY, false, &mut slot)
                    })
                }
                self.end(Ground, 0, 0);
            }
            let mut request = 0;
            for i in 0..self.rooms.len() {
                let room = self.rooms[i];
                let start = self.drops.len();
                match room {
                    Shop | ImpShop => {
                        self.shop.clear();
                        let depth = if room == ImpShop { 20 } else { f };
                        let publish = filter.is_none_or(|p| p.shops & (1 << depth) != 0);
                        deck.shop(seed, &mut r, &mut self.shop, publish);
                        if !publish {
                            continue;
                        }
                        if room == ImpShop {
                            for d in &mut self.shop {
                                d.floor = 20;
                                d.source = 5;
                                d.room = room;
                                if emit(*d) {
                                    return;
                                }
                            }
                        } else {
                            self.drops.extend_from_slice(&self.shop);
                            self.end(room, start, 5)
                        }
                    }
                    Smith | Ghost | Wandmaker | Imp => {
                        if room == Smith {
                            deck.room(Smith, &mut r, &mut self.pending, &mut self.drops);
                            self.end(room, start, 3);
                            request = Pickaxe;
                        }
                        let start = self.drops.len();
                        self.shop.clear();
                        deck.quest(room, &mut r, &mut self.shop);
                        self.drops.extend_from_slice(&self.shop);
                        self.end(room, start, 4);
                        if request != 0 {
                            let i = self.drops.len();
                            self.drops.push(fixed(request));
                            self.end(Objective, i, 6)
                        }
                    }
                    _ => {
                        deck.room(room, &mut r, &mut self.pending, &mut self.drops);
                        request = match room {
                            Mass => CorpseDust,
                            Rot => RotberrySeed,
                            Candle => Embers,
                            _ => 0,
                        };
                        self.end(room, start, if request == 0 { 2 } else { 3 });
                    }
                }
            }
            if f > to {
                break;
            }
            let j = self.drops.len();
            while ib < n_boss && bosses[ib].floor == f {
                self.drops.push(bosses[ib]);
                ib += 1
            }
            if !gear_only && self.pending.iter().any(|a| a.item == TrinketCatalyst) {
                self.drops.push(fixed(GoldenKey))
            }
            self.end(Objective, j, 6);
            // Pending supplies remain live until every room has claimed
            // its rewards. None of the remaining stock can be equipment.
            if !gear_only {
                let j = self.drops.len();
                self.drops.extend_from_slice(&self.pending);
                if challenges.torches() && f % 5 != 0 {
                    self.drops.push(fixed(Torch));
                    if large { self.drops.push(fixed(Torch)); }
                }
                self.end(Stock, j, 1);
            }
            let mut containers = Rng::game(floor ^ 0x434f4e5441494e36);
            let mut group = 0;
            for &(room, start, end, source) in &self.spans {
                let base = &mut self.drops[start..end];
                self.extra.clear();
                if matches!(room, Ground | Vault | Treasury | Chasm | Suspicious) {
                    deck.containers(room, base, &mut containers, &mut self.extra)
                }
                if base.iter().any(|a| a.mask != 0) {
                    group += 1
                }
                let visible = if challenges.no_plants() {
                    match room {
                        Plants | SGarden => continue,
                        Garden => &base[base.len() - 1..],
                        Larder => &base[1..],
                        _ => &base[..],
                    }
                } else { &base[..] };
                for &entry in visible.iter().chain(self.extra.iter()) {
                    if filter.is_some_and(|p| p.candidates[entry.item as usize] == 0) {
                        continue;
                    }
                    let mut d = entry;
                    d.floor = f;
                    d.source = source;
                    d.room = room;
                    if d.mask != 0 {
                        d.group = group
                    }
                    if emit(d) {
                        return;
                    }
                }
            }
            // Depth 20 stock is materialized at 21, never prune before that delivery.
            if f != 20 && filter.is_some_and(|p| p.checkpoints & (1 << f) != 0)
                && emit(D { floor: f, ..D::default() }) {
                return;
            }
        }
        if to == 26 {
            emit(D {
                floor: 26,
                source: 7,
                room: Final,
                ..fixed(Amulet)
            });
        }
    }
}
