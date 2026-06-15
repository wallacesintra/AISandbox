package com.sintra.aisandbox.presentation

data class SpeechToTextState(
    val isRecording: Boolean = false,
    val recognizedText: String = "",
)