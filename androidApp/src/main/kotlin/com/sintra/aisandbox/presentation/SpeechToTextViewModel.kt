package com.sintra.aisandbox.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sintra.aisandbox.file.AudioPreprocessor
import com.sintra.aisandbox.file.AudioSource
import com.sintra.aisandbox.file.MicrophoneAudioSource
import com.sintra.aisandbox.litert.HuggingfaceTokenizer
import com.sintra.aisandbox.litert.LevenshteinTokenMerger
import com.sintra.aisandbox.litert.ModelMetadataManager
import com.sintra.aisandbox.litert.Postprocessor
import com.sintra.aisandbox.litert.SpeechRecognizer
import com.sintra.aisandbox.litert.Tokenizer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class SpeechToTextViewModel(
//    private val audioSource: AudioSource,
    private val tokenizer: Tokenizer,
    private val speechRecognizer: SpeechRecognizer,
    private val audioPreprocessor: AudioPreprocessor,
    private val modelMetadataManager: ModelMetadataManager

) : ViewModel() {
    private var hasLoadedInitialData = false

    val modelConfig = modelMetadataManager.getModelConfig("whisper-tiny")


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
            SpeechToTextAction.ToggleRecording -> {
                startRecording()
                _state.update { it.copy(isRecording = !it.isRecording) }
            }
        }
    }


    private fun startRecording(){

        viewModelScope.launch(Dispatchers.IO) {
            val audioInterval = LIVE_AUDIO_CHUNK_INTERVAL.coerceAtMost(modelInputInterval)
            val audioOverlap = audioInterval - LIVE_AUDIO_CHUNK_SLIDING_INTERVAL

            MicrophoneAudioSource(
                samplingRate = SAMPLING_RATE,
                interval = audioInterval,
                overlap = audioOverlap
            ).use { audioSource ->
                for (audioData in audioSource.getAudioData()) {
                    // Process audio data and update recognized text in state
                    _state.update { it.copy(recognizedText = audioData.contentToString()) }
                }


//            _state.update { it.copy(recognizedText = "${audioSource.getAudioData()}") }
            }

        }

        /**
        audioSource.getAudioData()
            .onEach { audioData ->
                // Process audio data and update recognized text in state
//                val recognizedText = processAudioData(audioData)
                _state.update { it.copy(recognizedText = audioData.contentToString()) }
            }

        */




    }


    private suspend fun transcribeAudio(
        audioSource: AudioSource,
        overlapRatio: Float,
        maxLevenshteinDistance: Int,
        tokenizer: Tokenizer,
        speechRecognizer: SpeechRecognizer,
        audioPreprocessor: AudioPreprocessor
    ) {
        val preprocessedChannel = Channel<FloatArray>(Channel.BUFFERED)
        val tokenChannel = Channel<Pair<Int, Int>>(Channel.BUFFERED)
        LevenshteinTokenMerger(
            tokenizer,
            overlapRatio,
            maxLevenshteinDistance = maxLevenshteinDistance,
        )
            .use { postprocessor ->
                coroutineScope {
                    scheduleAudioPreprocessing(audioSource, audioPreprocessor, preprocessedChannel)
                    scheduleSpeechRecognition(speechRecognizer, preprocessedChannel, tokenChannel)
                    scheduleTokenPostprocessing(postprocessor, tokenChannel)
                }
            }
    }



    private fun CoroutineScope.scheduleAudioPreprocessing(
        audioSource: AudioSource,
        audioPreprocessor: AudioPreprocessor,
        preprocessedChannel: Channel<FloatArray>,
    ) =
        launch(Dispatchers.IO) {
            try {
                for (audioChunk in audioSource.getAudioData()) {
                    val preprocessed = audioPreprocessor.process(audioChunk)
                    preprocessedChannel.send(preprocessed)
                    yield()
                }
            } finally {
                preprocessedChannel.close()
            }
        }

    private fun CoroutineScope.scheduleSpeechRecognition(
        speechRecognizer: SpeechRecognizer,
        preprocessedChannel: Channel<FloatArray>,
        tokenChannel: Channel<Pair<Int, Int>>,
    ) =
        launch(Dispatchers.IO) {
            try {
                for (preprocessed in preprocessedChannel) {
                    val tokenSequence = speechRecognizer.recognize(preprocessed)
                    for ((tokenId, timestamp) in tokenSequence) {
                        tokenChannel.send(Pair(tokenId, timestamp))
                        if (tokenId == SpeechRecognizer.END_OF_SEQUENCE) break
                    }
                    yield()
                }
            } finally {
                tokenChannel.close()
            }
        }

    private fun CoroutineScope.scheduleTokenPostprocessing(
        postprocessor: Postprocessor,
        tokenChannel: Channel<Pair<Int, Int>>,
    ) =
        launch(Dispatchers.Default) {
            var totalConfirmedText = ""
            for ((tokenId, timestamp) in tokenChannel) {
                val decodedText = postprocessor.decode(tokenId, timestamp)
                if (decodedText != null) {
                    val (confirmedText, unconfirmedText) = decodedText
                    /**
                    totalConfirmedText = merge(totalConfirmedText, confirmedText)
                    withContext(Dispatchers.Main) {
                        updateTranscriptionUI(totalConfirmedText, unconfirmedText)
                    }*/
                }
            }

            // Clear the color of unconfirmed text.
            withContext(Dispatchers.Main) {
            }
        }

    companion object {
        const val SAMPLING_RATE = 16000
        private var modelInputInterval: Duration = 0.seconds

        val FILE_AUDIO_CHUNK_OVERLAP_DURATION = 2.seconds
        val LIVE_AUDIO_CHUNK_INTERVAL = 5.seconds
        val LIVE_AUDIO_CHUNK_SLIDING_INTERVAL = 1.seconds


    }

}