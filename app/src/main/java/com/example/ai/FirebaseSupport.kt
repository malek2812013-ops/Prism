package com.example.ai

import android.content.Context
import com.google.firebase.FirebaseApp

object FirebaseSupport {
    const val MISSING_CONFIG_MESSAGE =
        "AI features need Firebase configuration (app/google-services.json). Add it to the build to enable Gemini."

    fun isConfigured(context: Context): Boolean =
        FirebaseApp.getApps(context).isNotEmpty() ||
            runCatching { FirebaseApp.initializeApp(context) }.getOrNull() != null
}
