package com.fretwise.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import com.fretwise.app.data.FretwiseSettings
import com.fretwise.app.data.SettingsRepository
import com.fretwise.app.music.Fingering
import com.fretwise.app.music.Instrument
import kotlinx.coroutines.flow.StateFlow

class FretwiseViewModel(
    application: Application,
    private val savedState: SavedStateHandle,
) : AndroidViewModel(application) {
    private val repository = SettingsRepository(application)

    val settings: StateFlow<FretwiseSettings> = repository.settings

    /** The fingering and fret window survive process death, but are not kept across launches. */
    inner class NeckState(private val instrument: Instrument) {
        private val fretsKey = "frets_${instrument.name}"
        private val baseKey = "base_fret_${instrument.name}"
        val frets = savedState.getStateFlow(fretsKey, Fingering.initial(instrument).frets)
        val baseFret = savedState.getStateFlow(baseKey, MIN_BASE_FRET)

        fun setFret(string: Int, fret: Int) {
            savedState[fretsKey] = Fingering(frets.value).withFret(string, fret).frets
        }

        fun clearFrets() {
            savedState[fretsKey] = Fingering.cleared(instrument).frets
        }

        fun shiftWindow(delta: Int) {
            savedState[baseKey] = (baseFret.value + delta).coerceIn(MIN_BASE_FRET, MAX_BASE_FRET)
        }
    }

    private val necks = Instrument.entries.associateWith { NeckState(it) }

    fun neck(instrument: Instrument) = necks.getValue(instrument)

    fun updateSettings(transform: (FretwiseSettings) -> FretwiseSettings) = repository.update(transform)

    companion object {
        const val MIN_BASE_FRET = 1
        const val MAX_BASE_FRET = 12
        const val VISIBLE_FRETS = 6
    }
}
