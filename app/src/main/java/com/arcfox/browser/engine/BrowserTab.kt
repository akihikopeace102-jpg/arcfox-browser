package com.arcfox.browser.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.mozilla.geckoview.GeckoSession

/**
 * Lightweight tab model. GeckoSession is the expensive object; keep it alive only
 * while needed and close it explicitly when the tab is removed.
 */
class BrowserTab(
    val id: String,
    session: GeckoSession,
    initialUrl: String = "about:blank",
    title: String = "New Tab",
) {
    var session: GeckoSession? by mutableStateOf(session)
    var url: String by mutableStateOf(initialUrl)
    var title: String by mutableStateOf(title)
    var progress: Int by mutableIntStateOf(0)
    var isLoading: Boolean by mutableStateOf(false)
    var canGoBack: Boolean by mutableStateOf(false)
    var canGoForward: Boolean by mutableStateOf(false)
    var blockedCount: Int by mutableIntStateOf(0)
    var isParked: Boolean by mutableStateOf(false)
    var sessionState: GeckoSession.SessionState? = null
}
