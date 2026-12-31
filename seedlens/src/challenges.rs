//! The stored mask is the exact set enabled at run start. Only rules which
//! affect the game's v6 floor planner change the item stream.
#[derive(Clone, Copy, Debug, Default, PartialEq, Eq)]
pub(crate) struct Challenges(pub u16);

impl Challenges {
    const TEST_MODE: u16 = 32768;
    const NO_FOOD: u16 = 1;
    const NO_HERBALISM: u16 = 8;
    const DARKNESS: u16 = 32;
    const NO_SCROLLS: u16 = 64;
    const HARSH: u16 = 8192;
    const EXTREME: u16 = 16384;
    #[inline] fn has(self, flags: u16) -> bool { self.0 & flags == flags }
    #[inline] pub fn owns_bags(self) -> bool { self.has(Self::TEST_MODE) }
    #[inline] pub fn rations(self) -> bool { self.has(Self::NO_FOOD | Self::HARSH) }
    #[inline] pub fn no_plants(self) -> bool { self.has(Self::NO_HERBALISM) }
    #[inline] pub fn torches(self) -> bool { self.has(Self::DARKNESS) }
    #[inline] pub fn dark_roll(self) -> bool { self.has(Self::DARKNESS | Self::HARSH) }
    #[inline] pub fn harsh_scrolls(self) -> bool { self.has(Self::NO_SCROLLS | Self::HARSH) }
    #[inline] pub fn no_shop_scrolls(self) -> bool { self.has(Self::NO_SCROLLS | Self::EXTREME) }
    #[inline] pub fn fewer_upgrades(self) -> bool { self.has(Self::NO_SCROLLS) }
    // The quota advances even for the upgrades withheld by Forbidden Runes.
    #[inline]
    pub fn upgrade(self, region: u8, floor: u8, omit: u8) -> bool {
        floor != omit && (!self.fewer_upgrades() ||
            (3 * region + floor - u8::from(floor > omit)) % 2 == 1)
    }
}
