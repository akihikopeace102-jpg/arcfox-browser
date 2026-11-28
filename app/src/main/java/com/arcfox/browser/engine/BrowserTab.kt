package com.arcfox.browser.engine

import android.os.Bundle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class BrowserTab(
    val id: String,
    initialUrl: String = "about:blank",
    title: String = "New Tab",
) {
    var url: String by mutableStateOf(initialUrl)
    var title: String by mutableStateOf(title)
    var progress: Int by mutableIntStateOf(0)
    var isLoading: Boolean by mutableStateOf(false)
    var canGoBack: Boolean by mutableStateOf(false)
    var canGoForward: Boolean by mutableStateOf(false)
    var blockedCount: Int by mutableIntStateOf(0)
    var webState: Bundle? = null
}
