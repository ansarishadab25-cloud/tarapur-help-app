package com.example

import android.app.Application
import com.example.data.GeminiRestClient
import com.example.util.AppLanguageStore
import com.example.util.TarapurAlertNotifier

class TarapurApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        GeminiRestClient.init(this)
        AppLanguageStore.init(this)
        TarapurAlertNotifier.ensureChannel(this)
    }
}
