package com.arcfox.browser.engine

import android.util.Log
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.WebExtension

/**
 * Installs bundled WebExtensions. uBlock Origin is bundled for immediate
 * high-quality blocking; the native Rust engine remains the long-term fast path.
 */
class ExtensionManager(private val runtime: GeckoRuntime) {

    fun installBundledExtensions() {
        installUBlockOrigin()
    }

    private fun installUBlockOrigin() {
        // Bundled at app/src/main/assets/extensions/uBlock0.xpi
        val uri = "resource://android/assets/extensions/uBlock0.xpi"
        val id = "uBlock0@raymondhill.net"
        runCatching {
            runtime.webExtensionController.ensureBuiltIn(uri, id)
                .accept(
                    { ext: WebExtension? ->
                        Log.i(TAG, "uBlock Origin installed: ${ext?.metaData?.name}")
                    },
                    { err ->
                        Log.w(TAG, "uBlock Origin install failed", err)
                    },
                )
        }.onFailure { Log.w(TAG, "uBlock Origin install error", it) }
    }

    companion object {
        private const val TAG = "ArcFoxExtensions"
    }
}
