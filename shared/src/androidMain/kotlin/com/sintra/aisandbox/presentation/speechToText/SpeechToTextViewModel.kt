package com.sintra.aisandbox.presentation.speechToText

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

class SpeechToTextViewModel() : ViewModel() {

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(SpeechToTextState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                /** Load initial data here **/
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = SpeechToTextState()
        )

    fun onAction(action: SpeechToTextAction) {
        when (action) {
            else -> TODO("Handle actions")
        }
    }

}