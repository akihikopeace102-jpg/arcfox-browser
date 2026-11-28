package com.arcfox.browser.ui

import android.graphics.Bitmap
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arcfox.browser.engine.AdBlocker
import com.arcfox.browser.engine.BrowserTab
import java.io.ByteArrayInputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(vm: BrowserViewModel = viewModel()) {
    val activeTab = vm.activeTab
    var showTabs by remember { mutableStateOf(false) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var lastTabId by remember { mutableStateOf<String?>(null) }

    // Switch tabs: save old WebView state, restore/load new tab.
    LaunchedEffect(activeTab?.id, webView) {
        val wv = webView ?: return@LaunchedEffect
        val newId = activeTab?.id ?: return@LaunchedEffect
        if (lastTabId == newId) return@LaunchedEffect

        // Save state for previous tab.
        val prevId = lastTabId
        if (prevId != null) {
            val prevTab = vm.tabs.firstOrNull { it.id == prevId }
            if (prevTab != null) {
                val bundle = Bundle()
                wv.saveState(bundle)
                prevTab.webState = bundle
            }
        }

        // Restore or load new tab.
        val tab = activeTab
        val state = tab.webState
        if (state != null) {
            wv.restoreState(state)
        } else {
            wv.loadUrl(tab.url)
        }
        lastTabId = newId
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding(),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            BrowserWebView(
                activeTab = activeTab,
                onWebViewReady = { webView = it },
                onUrlChange = { url ->
                    activeTab?.url = url
                    activeTab?.canGoBack = webView?.canGoBack() == true
                    activeTab?.canGoForward = webView?.canGoForward() == true
                },
                onTitleChange = { title -> if (!title.isNullOrBlank()) activeTab?.title = title },
                onProgress = { p ->
                    activeTab?.progress = p
                    activeTab?.isLoading = p in 0..99
                },
                onLoadingChange = { loading -> activeTab?.isLoading = loading },
                onBlocked = { activeTab?.let { it.blockedCount++ } },
                modifier = Modifier.fillMaxSize(),
            )

            if (activeTab?.isLoading == true) {
                LinearProgressIndicator(
                    progress = { (activeTab.progress / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .align(Alignment.BottomCenter),
                    trackColor = Color.Transparent,
                )
            }
        }

        BottomBar(
            tab = activeTab,
            tabCount = vm.tabs.size,
            blockedCount = activeTab?.blockedCount ?: 0,
            onBack = { webView?.takeIf { it.canGoBack() }?.goBack() },
            onForward = { webView?.takeIf { it.canGoForward() }?.goForward() },
            onReload = { webView?.reload() },
            onStop = { webView?.stopLoading() },
            onLoad = { input ->
                val url = vm.normalizeUrl(input)
                activeTab?.url = url
                webView?.loadUrl(url)
            },
            onTabsClick = { showTabs = true },
        )
    }

    if (showTabs) {
        TabSheet(
            tabs = vm.tabs,
            activeTabId = activeTab?.id,
            onSelect = { vm.selectTab(it); showTabs = false },
            onClose = { vm.closeTab(it) },
            onNewTab = { vm.openTab(); showTabs = false },
            onDismiss = { showTabs = false },
        )
    }
}

@Composable
private fun BrowserWebView(
    activeTab: BrowserTab?,
    onWebViewReady: (WebView) -> Unit,
    onUrlChange: (String) -> Unit,
    onTitleChange: (String?) -> Unit,
    onProgress: (Int) -> Unit,
    onLoadingChange: (Boolean) -> Unit,
    onBlocked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentTab by rememberUpdatedState(activeTab)
    val currentOnUrlChange by rememberUpdatedState(onUrlChange)
    val currentOnTitleChange by rememberUpdatedState(onTitleChange)
    val currentOnProgress by rememberUpdatedState(onProgress)
    val currentOnLoadingChange by rememberUpdatedState(onLoadingChange)
    val currentOnBlocked by rememberUpdatedState(onBlocked)

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.loadsImagesAutomatically = true
                settings.useWideViewPort = true
                settings.loadWithOverviewMode = true
                settings.setSupportZoom(true)
                settings.builtInZoomControls = true
                settings.displayZoomControls = false

                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView,
                        request: WebResourceRequest,
                    ): WebResourceResponse? {
                        val url = request.url?.toString().orEmpty()
                        return if (AdBlocker.shouldBlock(url)) {
                            view.post { currentOnBlocked() }
                            WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                        } else {
                            null
                        }
                    }

                    override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                        if (!url.isNullOrBlank()) currentOnUrlChange(url)
                        currentOnLoadingChange(true)
                    }

                    override fun onPageFinished(view: WebView, url: String?) {
                        if (!url.isNullOrBlank()) currentOnUrlChange(url)
                        currentOnLoadingChange(false)
                        currentOnProgress(100)
                    }

                    override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
                        if (!url.isNullOrBlank()) currentOnUrlChange(url)
                    }
                }

                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView, newProgress: Int) {
                        currentOnProgress(newProgress)
                    }

                    override fun onReceivedTitle(view: WebView, title: String?) {
                        currentOnTitleChange(title)
                    }
                }

                onWebViewReady(this)
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun BottomBar(
    tab: BrowserTab?,
    tabCount: Int,
    blockedCount: Int,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReload: () -> Unit,
    onStop: () -> Unit,
    onLoad: (String) -> Unit,
    onTabsClick: () -> Unit,
) {
    var editingUrl by remember(tab?.id) { mutableStateOf(tab?.url.orEmpty()) }
    LaunchedEffect(tab?.url) {
        if (editingUrl != tab?.url) editingUrl = tab?.url.orEmpty()
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, enabled = tab?.canGoBack == true) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                IconButton(onClick = onForward, enabled = tab?.canGoForward == true) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Forward")
                }

                TextField(
                    value = editingUrl,
                    onValueChange = { editingUrl = it },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text("Search or enter URL", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { onLoad(editingUrl) }),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                    ),
                )

                IconButton(onClick = { if (tab?.isLoading == true) onStop() else onReload() }) {
                    Icon(
                        if (tab?.isLoading == true) Icons.Filled.Stop else Icons.Filled.Refresh,
                        contentDescription = if (tab?.isLoading == true) "Stop" else "Reload",
                    )
                }

                if (blockedCount > 0) {
                    Text(
                        text = "\uD83D\uDEE1$blockedCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 2.dp),
                    )
                }

                TabCountButton(count = tabCount, onClick = onTabsClick)
            }
        }
    }
}

@Composable
private fun TabCountButton(count: Int, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = count.coerceAtMost(99).toString(),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TabSheet(
    tabs: List<BrowserTab>,
    activeTabId: String?,
    onSelect: (String) -> Unit,
    onClose: (String) -> Unit,
    onNewTab: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Tabs",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onNewTab) {
                Icon(Icons.Filled.Add, contentDescription = "New tab")
            }
        }
        HorizontalDivider()
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
        ) {
            items(tabs, key = { it.id }) { tab ->
                val active = tab.id == activeTabId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(tab.id) }
                        .background(
                            if (active) MaterialTheme.colorScheme.primaryContainer
                            else Color.Transparent
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            tab.title.ifBlank { "New Tab" },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            tab.url,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (active) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    IconButton(onClick = { onClose(tab.id) }) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Close tab",
                            tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
