package com.fretwise.app.music

/**
 * Fret per string, in physical tuning order. [MUTED] means the string is not played,
 * 0 means it is played open.
 */
data class Fingering(val frets: List<Int>) {
    fun withFret(string: Int, fret: Int): Fingering =
        Fingering(frets.toMutableList().also { it[string] = fret })

    /** Absolute MIDI pitches in physical order, including doubled notes. */
    fun soundingNotes(tuning: Tuning): List<Int> {
        require(frets.size == tuning.openStrings.size)
        return frets.mapIndexedNotNull { string, fret ->
            if (fret == MUTED) null else tuning.openStrings[string] + fret
        }
    }

    fun soundingPitchClasses(tuning: Tuning): List<Int> =
        soundingNotes(tuning).sorted().map { it % 12 }

    companion object {
        const val MUTED = -1

        /** C major in open position, the shape shown on first launch. */
        fun initial(instrument: Instrument) = when (instrument) {
            Instrument.Guitar -> Fingering(listOf(0, 3, 2, 0, 1, 0))
            Instrument.Ukulele -> Fingering(listOf(0, 0, 0, 3))
        }

        fun cleared(instrument: Instrument) = Fingering(List(instrument.stringCount) { 0 })
    }
}
