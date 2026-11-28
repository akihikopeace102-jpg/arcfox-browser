package com.arcfox.browser.engine

import android.net.Uri

/**
 * Lightweight built-in blocker for Phase 0/1.
 *
 * This is intentionally simple and fast: a HashSet of blocked hosts plus suffix
 * checks. Phase 3 replaces/augments this with the Rust filter engine for full
 * EasyList/uBO-class coverage.
 */
object AdBlocker {
    @Volatile
    var enabled: Boolean = true

    // Small starter set; expand with bundled lists later.
    private val blockedHosts = hashSetOf(
        "doubleclick.net",
        "googleadservices.com",
        "googlesyndication.com",
        "adservice.google.com",
        "pagead2.googlesyndication.com",
        "tpc.googlesyndication.com",
        "securepubads.g.doubleclick.net",
        "analytics.google.com",
        "google-analytics.com",
        "www.google-analytics.com",
        "connect.facebook.net",
        "graph.facebook.com",
        "pixel.facebook.com",
        "bat.bing.com",
        "ads.yahoo.com",
        "ads.twitter.com",
        "static.ads-twitter.com",
        "adnxs.com",
        "ib.adnxs.com",
        "criteo.com",
        "static.criteo.net",
        "taboola.com",
        "outbrain.com",
        "scorecardresearch.com",
        "quantserve.com",
        "hotjar.com",
        "script.hotjar.com",
        "cdn.segment.com",
        "api.segment.io",
    )

    private val blockedSuffixes = arrayOf(
        ".doubleclick.net",
        ".googlesyndication.com",
        ".googleadservices.com",
        ".adnxs.com",
        ".criteo.com",
        ".taboola.com",
        ".outbrain.com",
    )

    fun shouldBlock(url: String): Boolean {
        if (!enabled) return false
        val host = runCatching { Uri.parse(url).host?.lowercase() }.getOrNull() ?: return false
        if (host in blockedHosts) return true
        return blockedSuffixes.any { host.endsWith(it) }
    }
}
