package com.sintra.aisandbox.file

import kotlin.time.Duration

interface AudioSource : AutoCloseable {
    val samplingRate: Int
    val interval: Duration
    val overlap: Duration

    /**
     * Outputs chunks of audio data of size intervalMs overlapping by overlapMs with previous chunk.
     *
     * @return Sequence of audio data chunks in float array.
     */
    fun getAudioData(): Sequence<FloatArray>
}