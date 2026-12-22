package com.fretwise.app.audio

import com.fretwise.app.music.Instrument
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Mono 16-bit PCM. Delay each string slightly to mimic a downstroke. */
internal object PluckedStrings {
    const val RATE = 24000
    private const val STRUM = RATE / 48

    fun render(notes: List<Int>, instrument: Instrument): ShortArray {
        if (notes.isEmpty()) return ShortArray(0)
        val uke = instrument == Instrument.Ukulele
        val length = if (uke) RATE else RATE * 3 / 2
        val mix = FloatArray(length + (notes.size - 1) * STRUM)
        notes.forEachIndexed { index, midi ->
            val frequency = 440.0 * 2.0.pow((midi - 69) / 12.0)
            // A pluck near the bridge excites more upper partials. They die away first.
            for (h in 1..12) {
                val angle = 2 * PI * frequency * h / RATE
                if (angle >= PI) break
                val decay = exp(-(if (uke) 4.8 else 3.2) * (1 + 0.12 * h * h) / RATE)
                val amplitude = sin(PI * h * (if (uke) 0.18 else 0.22)) / (h * sqrt(h.toDouble()))
                // Damped oscillator recurrence avoids trigonometry in the sample loop.
                val a = 2 * decay * cos(angle)
                val b = decay * decay
                var previous = 0.0
                var sample = amplitude * sin(angle)
                val offset = index * STRUM
                for (i in 0 until length) {
                    val envelope = minOf(1f, i / 60f, (length - 1 - i) / 480f)
                    mix[offset + i] += sample.toFloat() * envelope
                    val next = a * sample - b * previous
                    previous = sample
                    sample = next
                }
            }
        }
        val gain = 20500.0 / sqrt(notes.size.toDouble())
        return ShortArray(mix.size) { (mix[it] * gain).toInt().coerceIn(-32767, 32767).toShort() }
    }
}
