package com.sintra.aisandbox.speechRecognition.OnDeviceSpeechRecognition

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun OnDeviceSpeechRecognitionRoot() {

    val viewModel = koinViewModel<OnDeviceSpeechRecognitionViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()

    OnDeviceSpeechRecognitionScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
fun OnDeviceSpeechRecognitionScreen(
    state: OnDeviceSpeechRecognitionState,
    onAction: (OnDeviceSpeechRecognitionAction) -> Unit,
) {

}