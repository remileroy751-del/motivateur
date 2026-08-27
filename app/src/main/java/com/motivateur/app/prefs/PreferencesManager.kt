package com.motivateur.app.prefs

import android.content.Context
import android.content.SharedPreferences
import com.motivateur.app.model.TimeSlot

/**
 * Centralise toute la configuration utilisateur :
 * - langue choisie
 * - catégorie choisie
 * - activation matin / midi / soir
 * - heure réglée pour chaque créneau (stockée en minutes depuis minuit)
 * - premier lancement de l'app
 */
class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("motivateur_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_FIRST_LAUNCH = "first_launch"
        private const val KEY_LANGUAGE = "language" // "fr" ou "en"
        private const val KEY_CATEGORY = "category"

        private const val DEFAULT_MORNING_MINUTES = 7 * 60      // 07:00
        private const val DEFAULT_MIDDAY_MINUTES = 12 * 60 + 30 // 12:30
        private const val DEFAULT_EVENING_MINUTES = 21 * 60     // 21:00
    }

    var isFirstLaunch: Boolean
        get() = prefs.getBoolean(KEY_FIRST_LAUNCH, true)
        set(value) = prefs.edit().putBoolean(KEY_FIRST_LAUNCH, value).apply()

    var language: String
        get() = prefs.getString(KEY_LANGUAGE, "fr") ?: "fr"
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    var category: String
        get() = prefs.getString(KEY_CATEGORY, "development") ?: "development"
        set(value) = prefs.edit().putString(KEY_CATEGORY, value).apply()

    fun isSlotEnabled(slot: TimeSlot): Boolean =
        prefs.getBoolean("enabled_${slot.key}", slot == TimeSlot.MORNING)

    fun setSlotEnabled(slot: TimeSlot, enabled: Boolean) {
        prefs.edit().putBoolean("enabled_${slot.key}", enabled).apply()
    }

    /** Heure du créneau, en minutes depuis minuit (ex: 7h30 => 450) */
    fun getSlotMinutes(slot: TimeSlot): Int {
        val default = when (slot) {
            TimeSlot.MORNING -> DEFAULT_MORNING_MINUTES
            TimeSlot.MIDDAY -> DEFAULT_MIDDAY_MINUTES
            TimeSlot.EVENING -> DEFAULT_EVENING_MINUTES
        }
        return prefs.getInt("time_${slot.key}", default)
    }

    fun setSlotMinutes(slot: TimeSlot, minutes: Int) {
        prefs.edit().putInt("time_${slot.key}", minutes).apply()
    }
}
