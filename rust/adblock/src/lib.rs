//! ArcFox native ad-blocking core.
//!
//! Phase 0 skeleton: exposes a minimal API shape for Kotlin/UniFFI wiring.
//! Phase 3: replace with a real filter engine (e.g. Brave's `adblock` crate)
//! and hook decisions into GeckoView navigation requests.

uniffi::setup_scaffolding!();

#[derive(uniffi::Record)]
pub struct BlockDecision {
    pub should_block: bool,
    pub reason: String,
}

/// Returns a blocking decision for a URL.
/// Placeholder implementation: blocks nothing, keeps API stable for integration.
#[uniffi::export]
pub fn should_block_url(url: String, source_url: String) -> BlockDecision {
    let _ = (url, source_url);
    BlockDecision {
        should_block: false,
        reason: "phase0-placeholder".to_string(),
    }
}

/// Simple sanity check exposed to Kotlin to verify JNI/UniFFI wiring.
#[uniffi::export]
pub fn engine_version() -> String {
    env!("CARGO_PKG_VERSION").to_string()
}
