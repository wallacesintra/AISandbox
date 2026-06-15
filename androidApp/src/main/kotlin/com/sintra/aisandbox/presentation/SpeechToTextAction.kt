package com.sintra.aisandbox.presentation

sealed interface SpeechToTextAction {
    data object ToggleRecording : SpeechToTextAction
}