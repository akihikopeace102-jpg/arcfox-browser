package com.arcfox.browser

import android.app.Application
import com.arcfox.browser.engine.ExtensionManager
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings

class ArcFoxApp : Application() {

    lateinit var runtime: GeckoRuntime
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        // Single runtime for the whole app - creating GeckoRuntime is expensive.
        val settings = GeckoRuntimeSettings.Builder()
            .consoleOutput(BuildConfig.DEBUG)
            .loginAutofillEnabled(true)
            .build()
        runtime = GeckoRuntime.create(this, settings)

        // Install bundled blocking extensions (uBlock Origin).
        ExtensionManager(runtime).installBundledExtensions()
    }

    companion object {
        lateinit var instance: ArcFoxApp
            private set
    }
}
