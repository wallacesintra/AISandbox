package com.sintra.aisandbox.presentation.speechToText

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SpeechToTextRoot() {

    val viewModel = koinViewModel<SpeechToTextViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()

    SpeechToTextScreen(
        state = state,
        onAction = viewModel::onAction
    )

}

@Composable
fun SpeechToTextScreen(
    state: SpeechToTextState,
    onAction: (SpeechToTextAction) -> Unit,
) {

}