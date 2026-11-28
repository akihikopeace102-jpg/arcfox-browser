package com.arcfox.browser.ui

import androidx.lifecycle.ViewModel
import com.arcfox.browser.ArcFoxApp
import com.arcfox.browser.engine.BrowserTab
import com.arcfox.browser.engine.SessionManager

class BrowserViewModel : ViewModel() {
    val sessionManager = SessionManager(ArcFoxApp.instance.runtime)

    val tabs: List<BrowserTab> get() = sessionManager.tabs
    val activeTab: BrowserTab? get() = sessionManager.activeTab

    fun openTab(url: String = SessionManager.HOME_URL) = sessionManager.openTab(url)
    fun selectTab(id: String) = sessionManager.selectTab(id)
    fun closeTab(id: String) = sessionManager.closeTab(id)
    fun load(url: String) = sessionManager.load(url)
    fun back() = sessionManager.back()
    fun forward() = sessionManager.forward()
    fun reload() = sessionManager.reload()
    fun stop() = sessionManager.stop()
}
