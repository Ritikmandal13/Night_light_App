package com.nightlight.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NightLightApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
    }
}
