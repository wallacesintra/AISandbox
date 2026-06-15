package com.sintra.aisandbox.litert

interface Postprocessor : AutoCloseable {
    /** Result of postprocessing containing confirmed and unconfirmed text. */
    data class DecodedText(val confirmedText: String, val unconfirmedText: String)

    /**
     * Decodes the model output, token ID (and its timestamp if available) into a readable string.
     *
     * @param tokenId Token ID to decode.
     * @param timestamp Relative timestamp of the token ID, or [SpeechRecognizer.NO_TIMESTAMP].
     * @return Result containing confirmed and unconfirmed text.
     */
    fun decode(tokenId: Int, timestamp: Int): DecodedText?
}