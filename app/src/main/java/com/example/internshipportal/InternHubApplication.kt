package com.example.internshipportal

import android.app.Application
import com.google.firebase.FirebaseApp

class InternHubApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize Firebase
        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            // Firebase initialization might fail if google-services.json is missing
            e.printStackTrace()
        }
    }
}
