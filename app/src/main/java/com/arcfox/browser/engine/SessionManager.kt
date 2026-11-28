package com.arcfox.browser.engine

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import java.util.UUID

class SessionManager(private val runtime: GeckoRuntime) {

    val tabs = mutableStateListOf<BrowserTab>()
    val activeTabId = mutableStateOf<String?>(null)

    val activeTab: BrowserTab?
        get() = tabs.firstOrNull { it.id == activeTabId.value }

    init {
        if (tabs.isEmpty()) openTab(HOME_URL)
    }

    fun openTab(url: String = HOME_URL): BrowserTab {
        val session = createSession()
        val tab = BrowserTab(
            id = UUID.randomUUID().toString(),
            session = session,
            initialUrl = url,
        )
        attachDelegates(tab, session)
        tabs.add(tab)
        activeTabId.value = tab.id
        session.loadUri(normalizeUrl(url))
        trimBackgroundSessions()
        return tab
    }

    fun selectTab(id: String) {
        val tab = tabs.firstOrNull { it.id == id } ?: return
        activeTabId.value = id
        ensureUnparked(tab)
        trimBackgroundSessions()
    }

    fun closeTab(id: String) {
        val index = tabs.indexOfFirst { it.id == id }
        if (index == -1) return
        val tab = tabs.removeAt(index)
        runCatching { tab.session?.close() }
        tab.session = null

        if (activeTabId.value == id) {
            activeTabId.value = tabs.getOrNull((index - 1).coerceAtLeast(0))?.id
                ?: tabs.firstOrNull()?.id
        }
        if (tabs.isEmpty()) openTab(HOME_URL)
    }

    fun load(url: String) {
        val tab = activeTab ?: return
        ensureUnparked(tab)
        val normalized = normalizeUrl(url)
        tab.url = normalized
        tab.session?.loadUri(normalized)
    }

    fun back() { ensureActiveUnparked()?.goBack() }
    fun forward() { ensureActiveUnparked()?.goForward() }
    fun reload() { ensureActiveUnparked()?.reload() }
    fun stop() { activeTab?.session?.stop() }

    private fun createSession(): GeckoSession = GeckoSession().apply { open(runtime) }

    private fun ensureActiveUnparked(): GeckoSession? {
        val tab = activeTab ?: return null
        ensureUnparked(tab)
        return tab.session
    }

    private fun ensureUnparked(tab: BrowserTab) {
        if (!tab.isParked && tab.session != null) return
        val session = createSession()
        tab.session = session
        tab.isParked = false
        attachDelegates(tab, session)
        val state = tab.sessionState
        if (state != null) {
            runCatching { session.restoreState(state) }
                .onFailure { session.loadUri(tab.url.ifBlank { HOME_URL }) }
        } else {
            session.loadUri(tab.url.ifBlank { HOME_URL })
        }
    }

    private fun parkTab(tab: BrowserTab) {
        if (tab.id == activeTabId.value || tab.isParked) return
        val session = tab.session ?: run {
            tab.isParked = true
            return
        }
        tab.isParked = true
        tab.isLoading = false
        // Best-effort async save; close after save completes or fails.
        runCatching {
            session.saveState().accept(
                { state ->
                    tab.sessionState = state
                    runCatching { session.close() }
                    if (tab.session === session) tab.session = null
                },
                { _ ->
                    runCatching { session.close() }
                    if (tab.session === session) tab.session = null
                },
            )
        }.onFailure {
            runCatching { session.close() }
            if (tab.session === session) tab.session = null
        }
    }

    private fun trimBackgroundSessions() {
        val activeId = activeTabId.value
        val liveBackground = tabs.filter { it.id != activeId && !it.isParked }
        val excess = liveBackground.size - MAX_BACKGROUND_LIVE_SESSIONS
        if (excess <= 0) return
        // Park oldest background live tabs first.
        liveBackground.take(excess).forEach { parkTab(it) }
    }

    private fun attachDelegates(tab: BrowserTab, session: GeckoSession) {
        session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                tab.url = url
                tab.isLoading = true
            }

            override fun onPageStop(session: GeckoSession, success: Boolean) {
                tab.isLoading = false
                tab.progress = 100
            }

            override fun onProgressChange(session: GeckoSession, progress: Int) {
                tab.progress = progress
                tab.isLoading = progress in 0..99
            }
        }

        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                tab.canGoBack = canGoBack
            }

            override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
                tab.canGoForward = canGoForward
            }

            override fun onLocationChange(session: GeckoSession, url: String?) {
                if (!url.isNullOrBlank()) tab.url = url
            }

            override fun onLoadRequest(
                session: GeckoSession,
                request: GeckoSession.NavigationDelegate.LoadRequest,
            ): GeckoResult<AllowOrDeny>? {
                val uri = request.uri
                return if (AdBlocker.shouldBlock(uri)) {
                    tab.blockedCount++
                    GeckoResult.fromValue(AllowOrDeny.DENY)
                } else {
                    GeckoResult.fromValue(AllowOrDeny.ALLOW)
                }
            }
        }

        session.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onTitleChange(session: GeckoSession, title: String?) {
                tab.title = title?.takeIf { it.isNotBlank() } ?: tab.url
            }
        }
    }

    private fun normalizeUrl(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return HOME_URL
        val hasScheme = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://").containsMatchIn(trimmed)
        val looksLikeUrl = trimmed.contains(".") || trimmed.startsWith("localhost")
        return when {
            hasScheme -> trimmed
            looksLikeUrl -> "https://$trimmed"
            else -> "https://duckduckgo.com/?q=" + trimmed.replace(" ", "+")
        }
    }

    companion object {
        const val HOME_URL = "https://duckduckgo.com"
        private const val MAX_BACKGROUND_LIVE_SESSIONS = 4
    }
}
