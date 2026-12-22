package com.fretwise.app.music

import com.fretwise.app.data.FretwiseSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChordIdentifierTest {
    private val m = Fingering.MUTED

    private fun read(vararg frets: Int, tuning: Tuning = Tuning.Standard, notation: Notation = Notation.Sharps) =
        ChordIdentifier.read(Fingering(frets.toList()).soundingPitchClasses(tuning), notation)

    private fun bestName(vararg frets: Int, tuning: Tuning = Tuning.Standard, notation: Notation = Notation.Sharps): String {
        val reading = read(*frets, tuning = tuning, notation = notation)
        assertTrue("Expected a chord, got $reading", reading is ChordReading.Chord)
        return (reading as ChordReading.Chord).best.name(notation)
    }

    @Test fun openShapes() {
        assertEquals("C", bestName(m, 3, 2, 0, 1, 0))
        assertEquals("G", bestName(3, 2, 0, 0, 0, 3))
        assertEquals("Am", bestName(m, 0, 2, 2, 1, 0))
        assertEquals("E7", bestName(0, 2, 0, 1, 0, 0))
        assertEquals("Dmaj7", bestName(m, m, 0, 2, 2, 2))
        assertEquals("E5", bestName(0, 2, 2, m, m, m))
    }

    @Test fun inversionNamesTheBass() {
        val reading = read(0, 3, 2, 0, 1, 0) as ChordReading.Chord
        assertEquals("C/E", reading.best.name(Notation.Sharps))
        assertEquals("C major, E in the bass", reading.best.description(Notation.Sharps))
        assertEquals("C", reading.best.name(Notation.Sharps, showBass = false))
        assertEquals("C major", reading.best.description(Notation.Sharps, showBass = false))
    }

    @Test fun ambiguousShapeOffersAlternates() {
        // A C E G in root position on A: Am7, also C6.
        val reading = read(m, 0, 2, 0, 1, 0) as ChordReading.Chord
        assertEquals("Am7", reading.best.name(Notation.Sharps))
        assertEquals(listOf("C6/A"), reading.alternates.map { it.name(Notation.Sharps) })
        assertEquals("C6", reading.alternates.single().name(Notation.Sharps, showBass = false))
    }

    @Test fun flatsAndTunings() {
        assertEquals("B♭", bestName(m, 1, 3, 3, 3, 1, notation = Notation.Flats))
        assertEquals("A♯", bestName(m, 1, 3, 3, 3, 1))
        assertEquals("G/D", bestName(0, 0, 0, 0, 0, 0, tuning = Tuning.OpenG))
        assertEquals("G", bestName(m, 0, 0, 0, 0, 0, tuning = Tuning.OpenG))
    }

    @Test fun emptyAndNonChords() {
        assertEquals(ChordReading.Empty, read(m, m, m, m, m, m))
        assertTrue(read(m, m, m, m, m, 0) is ChordReading.NoChord)
        assertTrue(read(m, m, m, 4, 5, 6) is ChordReading.NoChord) // B, E, A♯: no match
    }

    @Test fun highGUsesSoundingBass() {
        assertEquals("C", bestName(0, 0, 0, 3, tuning = Tuning.HighG))
        assertEquals("G/D", bestName(0, 2, 3, 2, tuning = Tuning.HighG))
        assertEquals("C6", bestName(0, 0, 0, 0, tuning = Tuning.HighG))
        assertEquals("C/E", bestName(0, m, 0, 3, tuning = Tuning.HighG))
    }

    @Test fun ukuleleTuningsChangeTheSameShape() {
        assertEquals("C/G", bestName(0, 0, 0, 3, tuning = Tuning.LowG))
        assertEquals("G/D", bestName(0, 0, 0, 3, tuning = Tuning.Baritone))
        assertEquals("D", bestName(0, 0, 0, 3, tuning = Tuning.HighA))
    }

    @Test fun tuningChoicesAreIndependent() {
        val uke = FretwiseSettings().withTuning(Tuning.DropD).copy(instrument = Instrument.Ukulele)
        assertEquals(Tuning.HighG, uke.tuning)
        val baritone = uke.withTuning(Tuning.Baritone)
        assertEquals(Tuning.Baritone, baritone.tuning)
        assertEquals(Tuning.DropD, baritone.copy(instrument = Instrument.Guitar).tuning)
    }

    @Test fun instrumentShapesMatchTunings() {
        for (tuning in Tuning.entries) {
            val instrument = tuning.instrument
            assertEquals(instrument.stringCount, tuning.openStrings.size)
            assertEquals(instrument.stringCount, Fingering.initial(instrument).frets.size)
            assertEquals(List(instrument.stringCount) { 0 }, Fingering.cleared(instrument).frets)
            assertTrue(m !in Fingering.initial(instrument).frets)
        }
    }
}
