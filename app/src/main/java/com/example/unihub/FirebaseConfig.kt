package com.example.unihub

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.storage.FirebaseStorage

object FirebaseConfig {
    
    // Environment detection - Always production mode
    val isDevelopment: Boolean
        get() = false // Always false for production mode
    
    val isProduction: Boolean
        get() = true // Always true for production mode
    
    // Firebase instances
    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }
    
    // Ensure Firestore settings are applied only once to avoid re-initialization errors
    @Volatile
    private var isFirestoreConfigured: Boolean = false
    
    fun getAnalytics(context: Context): FirebaseAnalytics {
        val analytics = FirebaseAnalytics.getInstance(context)
        
        // Configure analytics based on environment
        analytics.setAnalyticsCollectionEnabled(isProduction)
        
        // Set user properties
        analytics.setUserProperty("environment", BuildConfig.FIREBASE_ENVIRONMENT)
        analytics.setUserProperty("app_version", BuildConfig.VERSION_NAME)
        
        return analytics
    }
    
    // Firestore settings for production
    fun configureFirestore() {
        if (isFirestoreConfigured) return
        synchronized(this) {
            if (isFirestoreConfigured) return
            val settings = FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .setCacheSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                .build()
            firestore.firestoreSettings = settings
            isFirestoreConfigured = true
        }
    }
    
    // Log events with environment context
    fun logEvent(analytics: FirebaseAnalytics, eventName: String, parameters: Bundle? = null) {
        val eventParams = parameters ?: Bundle()
        eventParams.putString("environment", BuildConfig.FIREBASE_ENVIRONMENT)
        eventParams.putString("timestamp", System.currentTimeMillis().toString())
        
        analytics.logEvent(eventName, eventParams)
    }
    
    // Development-only logging
    fun logDebugEvent(analytics: FirebaseAnalytics, eventName: String, parameters: Bundle? = null) {
        if (isDevelopment) {
            logEvent(analytics, "debug_$eventName", parameters)
        }
    }
}
