package com.example.medicinereminder

import android.content.Context
import android.media.MediaPlayer

object AlarmToneManager {

    data class Tone(
        val id: String,
        val name: String,
        val resourceId: Int
    )

    val tones = listOf(
        Tone("double_beep", "Clear Double Beep", R.raw.clear_double_beep),
        Tone("gentle_chime", "Gentle Chime", R.raw.gentle_chime),
        Tone("rising_melody", "Rising Melody", R.raw.rising_melody),
        Tone("soft_marimba", "Soft Marimba", R.raw.soft_marimba)
    )

    private const val PREFS = "dosewell_settings"
    private const val KEY_TONE = "selected_alarm_tone"

    fun getSelectedTone(context: Context): Tone {
        val preferences = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        val selectedId = preferences.getString(
            KEY_TONE,
            "gentle_chime"
        )

        return tones.firstOrNull { it.id == selectedId }
            ?: tones[1]
    }

    fun saveSelectedTone(context: Context, toneId: String) {
        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).edit()
            .putString(KEY_TONE, toneId)
            .apply()
    }

    fun preview(context: Context, tone: Tone) {
        val player = MediaPlayer.create(context, tone.resourceId)
        player?.setOnCompletionListener { it.release() }
        player?.start()
    }
}