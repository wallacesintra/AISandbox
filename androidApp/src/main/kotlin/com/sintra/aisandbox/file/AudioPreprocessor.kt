package com.sintra.aisandbox.file

interface AudioPreprocessor : AutoCloseable {
    /**
     * Processes raw speech (float array) into model input features. Model input features would be
     * dependent on the model.
     *
     * @param rawSpeech Raw speech data in float array.
     * @return Model input features in float array.
     */
    fun process(rawSpeech: FloatArray): FloatArray
}