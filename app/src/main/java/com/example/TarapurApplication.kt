package com.example

import android.app.Application
import com.example.data.GeminiRestClient

class TarapurApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        GeminiRestClient.init(this)
    }
}
