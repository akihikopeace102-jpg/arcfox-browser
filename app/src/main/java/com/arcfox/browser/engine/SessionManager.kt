package com.arcfox.browser.engine

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import java.util.UUID

class SessionManager {

    val tabs = mutableStateListOf<BrowserTab>()
    val activeTabId = mutableStateOf<String?>(null)

    val activeTab: BrowserTab?
        get() = tabs.firstOrNull { it.id == activeTabId.value }

    init {
        if (tabs.isEmpty()) openTab(HOME_URL)
    }

    fun openTab(url: String = HOME_URL): BrowserTab {
        val normalized = normalizeUrl(url)
        val tab = BrowserTab(
            id = UUID.randomUUID().toString(),
            initialUrl = normalized,
            title = "New Tab",
        )
        tabs.add(tab)
        activeTabId.value = tab.id
        return tab
    }

    fun selectTab(id: String) {
        if (tabs.any { it.id == id }) activeTabId.value = id
    }

    fun closeTab(id: String) {
        val index = tabs.indexOfFirst { it.id == id }
        if (index == -1) return
        tabs.removeAt(index)
        if (activeTabId.value == id) {
            activeTabId.value = tabs.getOrNull((index - 1).coerceAtLeast(0))?.id
                ?: tabs.firstOrNull()?.id
        }
        if (tabs.isEmpty()) openTab(HOME_URL)
    }

    fun normalizeUrl(input: String): String {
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
    }
}
