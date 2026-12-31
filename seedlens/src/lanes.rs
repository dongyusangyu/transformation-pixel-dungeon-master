//! Exact parallel initialization of two independent floor streams.
//! Multiplication mod 2^64 = lo*lo + ((hi*lo + lo*hi) << 32).
//! nextInt and all variable-length steps stay scalar to preserve retries.
use crate::protocol::Rng;

#[inline]
pub fn pair(first: u64) -> [Rng; 2] {
    from_seeds([first, first + 1])
}

#[inline]
pub fn from_seeds(input: [u64; 2]) -> [Rng; 2] {
    #[cfg(any(
        target_arch = "x86_64",
        all(target_arch = "aarch64", target_feature = "neon")
    ))]
    const FACTOR: u64 = 0xbea225f9eb34556d;
    // Both input and output arrays are exactly 128 bits, accessed unaligned.
    #[cfg(target_arch = "x86_64")]
    unsafe {
        use std::arch::x86_64::*;
        let mut x = _mm_loadu_si128(input.as_ptr().cast());
        let low = _mm_set1_epi32(FACTOR as i32);
        let high = _mm_set1_epi32((FACTOR >> 32) as i32);
        macro_rules! step {
            ($s:literal) => {{
                let z = _mm_xor_si128(x, _mm_srli_epi64::<$s>(x));
                let cross = _mm_add_epi64(
                    _mm_mul_epu32(z, high),
                    _mm_mul_epu32(_mm_srli_epi64::<32>(z), low),
                );
                x = _mm_add_epi64(_mm_mul_epu32(z, low), _mm_slli_epi64::<32>(cross));
            }};
        }
        step!(32);
        step!(29);
        step!(32);
        x = _mm_xor_si128(x, _mm_srli_epi64::<29>(x));
        let mut result = [0u64; 2];
        _mm_storeu_si128(result.as_mut_ptr().cast(), x);
        result.map(Rng::new)
    }
    #[cfg(all(target_arch = "aarch64", target_feature = "neon"))]
    unsafe {
        use std::arch::aarch64::*;
        let mut x = vld1q_u64(input.as_ptr());
        let low = vdup_n_u32(FACTOR as u32);
        let high = vdup_n_u32((FACTOR >> 32) as u32);
        macro_rules! step {
            ($s:literal) => {{
                let z = veorq_u64(x, vshrq_n_u64::<$s>(x));
                let lo = vmovn_u64(z);
                let hi = vmovn_u64(vshrq_n_u64::<32>(z));
                let cross = vmlal_u32(vmull_u32(lo, high), hi, low);
                x = vaddq_u64(vmull_u32(lo, low), vshlq_n_u64::<32>(cross));
            }};
        }
        step!(32);
        step!(29);
        step!(32);
        let mut result = [0u64; 2];
        vst1q_u64(result.as_mut_ptr(), veorq_u64(x, vshrq_n_u64::<29>(x)));
        result.map(Rng::new)
    }
    #[cfg(not(any(
        target_arch = "x86_64",
        all(target_arch = "aarch64", target_feature = "neon")
    )))]
    input.map(Rng::game)
}

#[test]
fn batch_matches_scalar_even_at_boundaries() {
    let mut r = Rng::new(86701);
    for i in 0..100000 {
        let seeds = match i {
            0 => [0, 1],
            1 => [crate::CAP - 2, crate::CAP - 1],
            2 => [u64::MAX, u64::MAX - 1],
            _ => [r.long(), r.long()],
        };
        let mut vector = from_seeds(seeds);
        for k in 0..2 {
            let mut reference = Rng::game(seeds[k]);
            for _ in 0..4 {
                assert_eq!(vector[k].long(), reference.long());
            }
        }
    }
}
