//! SeedLens v6 generation with TPD's ordered, best-partial-match search.
#[allow(non_upper_case_globals, dead_code)]
mod data {
    include!(env!("TPD_TABLES"));
}
mod bridge;
mod challenges;
use challenges::Challenges;
mod deck;
mod lanes;
mod offers;
mod protocol;
mod rewards;
mod rooms;
mod run;
mod search;

use search::Plan;
const CAP: u64 = 5_429_503_678_976;

#[derive(Clone, Copy, Debug, Default, PartialEq, Eq)]
struct Record {
    item: u16,
    floor: u8,
    source: u8,
    qty: u16,
    level: i8,
    fx: u8,
    cursed: bool,
    group: u8,
    mask: u8,
    conditional: bool,
    room: rooms::Room,
    container: u8,
    offset: i8,
    eye: u8,
}
