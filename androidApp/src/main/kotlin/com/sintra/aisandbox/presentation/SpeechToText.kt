package com.sintra.aisandbox.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (state.isRecording) {
                Text(
                    text = "Recording...",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(
                text = state.recognizedText.ifEmpty {
                    if (state.isRecording) "Listening..." else "Press the button below to start recording"
                },
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { onAction(SpeechToTextAction.ToggleRecording) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(if (state.isRecording) "Stop Recording" else "Start Recording")
            }
        }
    }
}
