package com.fretwise.app.audio

import com.fretwise.app.music.Fingering
import com.fretwise.app.music.Instrument
import com.fretwise.app.music.Tuning
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class PluckedStringsTest {
    @Test fun strumUsesPhysicalOrderAndSkipsMutedStrings() {
        val shape = Fingering(listOf(0, Fingering.MUTED, 3, 0))
        assertEquals(listOf(67, 67, 69), shape.soundingNotes(Tuning.HighG))
        assertEquals(listOf(55, 67, 69), shape.soundingNotes(Tuning.LowG))
        assertTrue(PluckedStrings.render(emptyList(), Instrument.Guitar).isEmpty())
    }

    @Test fun concertARepeatsAfterOnePeriodAndDecays() {
        val pcm = PluckedStrings.render(listOf(69), Instrument.Guitar)
        fun error(lag: Int) = (1000..3000).sumOf { abs(pcm[it] - pcm[it + lag]) }
        val period = (45..65).minBy { error(it) }
        assertEquals(440.0, PluckedStrings.RATE.toDouble() / period, 5.0)
        assertTrue(pcm.take(3000).max() > 5000)
        assertTrue(pcm.takeLast(3000).max() < 500)
    }

    @Test fun chordStartsWithFirstStringAndEndsInSilence() {
        for (tuning in Tuning.entries) {
            val notes = tuning.openStrings
            val chord = PluckedStrings.render(notes, tuning.instrument)
            val first = PluckedStrings.render(notes.take(1), tuning.instrument)
            assertTrue(chord.size > first.size)
            assertEquals(0, chord.first().toInt())
            assertEquals(0, chord.last().toInt())
            assertTrue(chord.none { abs(it.toInt()) == 32767 })
        }
    }
}
