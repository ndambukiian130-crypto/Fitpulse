package com.example

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp

class FitPulseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            Log.e("FitPulseApp", "Firebase initialization failed, running in offline fallback mode", e)
        }
    }
}
