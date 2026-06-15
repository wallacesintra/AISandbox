package com.sintra.aisandbox.litert

interface Tokenizer : AutoCloseable {
    /** Vocabulary size of the tokenizer. */
    val vocabSize: Int

    /**
     * Decodes the token IDs into a readable string.
     *
     * @param tokenIds Token IDs to decode.
     * @return Decoded string.
     */
    fun decode(tokenIds: IntArray): String
}