package com.fretwise.app.data

import android.content.Context
import androidx.core.content.edit
import com.fretwise.app.music.Instrument
import com.fretwise.app.music.Notation
import com.fretwise.app.music.Tuning
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class FretwiseSettings(
    val instrument: Instrument = Instrument.Guitar,
    val guitarTuning: Tuning = Tuning.Standard,
    val ukuleleTuning: Tuning = Tuning.HighG,
    val notation: Notation = Notation.Sharps,
    val leftHanded: Boolean = false,
    val muted: Boolean = false,
    val previewNotes: Boolean = true,
    val showBass: Boolean = false,
    val noteNamesOnDots: Boolean = true,
    val onboarded: Boolean = false,
) {
    val tuning: Tuning get() = when (instrument) {
        Instrument.Guitar -> guitarTuning
        Instrument.Ukulele -> ukuleleTuning
    }

    fun withTuning(value: Tuning) = when (value.instrument) {
        Instrument.Guitar -> copy(guitarTuning = value)
        Instrument.Ukulele -> copy(ukuleleTuning = value)
    }
}

/** Small, synchronous store: the start screen depends on [FretwiseSettings.onboarded] at launch. */
class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("fretwise_settings", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(load())

    val settings: StateFlow<FretwiseSettings> = state.asStateFlow()

    fun update(transform: (FretwiseSettings) -> FretwiseSettings) {
        state.update(transform)
        save(state.value)
    }

    private fun load(): FretwiseSettings {
        val defaults = FretwiseSettings()
        return FretwiseSettings(
            instrument = enumOrDefault(prefs.getString(KEY_INSTRUMENT, null), defaults.instrument),
            guitarTuning = enumOrDefault(prefs.getString(KEY_TUNING, null), defaults.guitarTuning),
            ukuleleTuning = enumOrDefault(prefs.getString(KEY_UKULELE_TUNING, null), defaults.ukuleleTuning),
            notation = enumOrDefault(prefs.getString(KEY_NOTATION, null), defaults.notation),
            leftHanded = prefs.getBoolean(KEY_LEFT_HANDED, defaults.leftHanded),
            muted = prefs.getBoolean(KEY_MUTED, defaults.muted),
            previewNotes = prefs.getBoolean(KEY_PREVIEW_NOTES, defaults.previewNotes),
            showBass = prefs.getBoolean(KEY_SHOW_BASS, defaults.showBass),
            noteNamesOnDots = prefs.getBoolean(KEY_NOTE_NAMES, defaults.noteNamesOnDots),
            onboarded = prefs.getBoolean(KEY_ONBOARDED, defaults.onboarded),
        )
    }

    private fun save(settings: FretwiseSettings) = prefs.edit {
        putString(KEY_INSTRUMENT, settings.instrument.name)
        putString(KEY_TUNING, settings.guitarTuning.name)
        putString(KEY_UKULELE_TUNING, settings.ukuleleTuning.name)
        putString(KEY_NOTATION, settings.notation.name)
        putBoolean(KEY_LEFT_HANDED, settings.leftHanded)
        putBoolean(KEY_MUTED, settings.muted)
        putBoolean(KEY_PREVIEW_NOTES, settings.previewNotes)
        putBoolean(KEY_SHOW_BASS, settings.showBass)
        putBoolean(KEY_NOTE_NAMES, settings.noteNamesOnDots)
        putBoolean(KEY_ONBOARDED, settings.onboarded)
    }

    private inline fun <reified E : Enum<E>> enumOrDefault(name: String?, default: E): E =
        enumValues<E>().firstOrNull { it.name == name } ?: default

    private companion object {
        const val KEY_INSTRUMENT = "instrument"
        const val KEY_UKULELE_TUNING = "ukulele_tuning"
        const val KEY_TUNING = "tuning"
        const val KEY_NOTATION = "notation"
        const val KEY_LEFT_HANDED = "left_handed"
        const val KEY_MUTED = "muted"
        const val KEY_PREVIEW_NOTES = "preview_notes"
        const val KEY_SHOW_BASS = "show_bass"
        const val KEY_NOTE_NAMES = "note_names_on_dots"
        const val KEY_ONBOARDED = "onboarded"
    }
}
