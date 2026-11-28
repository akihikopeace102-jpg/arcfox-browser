package com.arcfox.browser

import android.app.Application

class ArcFoxApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: ArcFoxApp
            private set
    }
}
