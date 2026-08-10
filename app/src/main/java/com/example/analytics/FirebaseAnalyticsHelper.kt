package com.example.analytics

import android.content.Context
import android.os.Bundle
import android.util.Log

object FirebaseAnalyticsHelper {
    private const val TAG = "TuneZenFirebase"

    // Remote Config Default Keys & Values
    var minSessionsForRating: Int = 5
        private set
    var minSessionsForShare: Int = 3
        private set
    var smartPromptsEnabled: Boolean = true
        private set

    fun initRemoteConfig(context: Context) {
        try {
            Log.d(TAG, "Initializing Firebase Remote Config & Analytics defaults...")
            // Fallback defaults or remote config fetch
            minSessionsForRating = 5
            minSessionsForShare = 3
            smartPromptsEnabled = true
        } catch (e: Exception) {
            Log.w(TAG, "Remote config initialization deferred: ${e.message}")
        }
    }

    fun logEvent(context: Context, eventName: String, params: Bundle? = null) {
        try {
            Log.d(TAG, "Analytics Event -> $eventName: $params")
            // FirebaseAnalytics.getInstance(context).logEvent(eventName, params)
        } catch (e: Exception) {
            Log.w(TAG, "Analytics event log skipped: ${e.message}")
        }
    }

    fun logTuningSession(context: Context, instrumentName: String, targetNote: String, inTune: Boolean, frequency: Double) {
        val bundle = Bundle().apply {
            putString("instrument", instrumentName)
            putString("note", targetNote)
            putBoolean("in_tune", inTune)
            putDouble("frequency_hz", frequency)
        }
        logEvent(context, "tuning_session_completed", bundle)
    }

    fun logPresetChanged(context: Context, presetName: String) {
        val bundle = Bundle().apply {
            putString("preset_name", presetName)
        }
        logEvent(context, "preset_selected", bundle)
    }

    fun logTemperamentChanged(context: Context, temperament: String) {
        val bundle = Bundle().apply {
            putString("temperament", temperament)
        }
        logEvent(context, "temperament_selected", bundle)
    }

    fun logRatePromptShown(context: Context, sessionCount: Int) {
        val bundle = Bundle().apply {
            putInt("completed_sessions", sessionCount)
        }
        logEvent(context, "rate_prompt_shown", bundle)
    }

    fun logRateAppAction(context: Context, rating: Int, action: String) {
        val bundle = Bundle().apply {
            putInt("user_rating", rating)
            putString("action_type", action)
        }
        logEvent(context, "rate_app_action", bundle)
    }

    fun logSharePromptShown(context: Context, sessionCount: Int) {
        val bundle = Bundle().apply {
            putInt("completed_sessions", sessionCount)
        }
        logEvent(context, "share_prompt_shown", bundle)
    }

    fun logShareAppAction(context: Context, action: String) {
        val bundle = Bundle().apply {
            putString("action_type", action)
        }
        logEvent(context, "share_app_action", bundle)
    }

    fun logNonFatalException(e: Throwable, contextTag: String) {
        try {
            Log.e(TAG, "Non-fatal exception logged ($contextTag): ${e.localizedMessage}", e)
            // FirebaseCrashlytics.getInstance().recordException(e)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }
}
