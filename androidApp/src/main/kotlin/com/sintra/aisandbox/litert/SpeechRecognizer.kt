package com.sintra.aisandbox.litert

/** Interface to recognize speech from preprocessed features. */
interface SpeechRecognizer : AutoCloseable {
    /**
     * Recognizes speech from preprocessed features and returns the token IDs and their relative
     * timestamps optionally.
     *
     * @param features Preprocessed features in float array.
     * @return Token IDs and their timestamps (if available) as a sequence.
     */
    fun recognize(features: FloatArray): Sequence<Pair<Int, Int>>

    companion object {
        /** Special token ID that indicates the end of the sequence. */
        const val END_OF_SEQUENCE = -1

        /** Special timestamp that indicates the timestamp is not available. */
        const val NO_TIMESTAMP = -1
    }
}