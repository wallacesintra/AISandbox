package com.sintra.aisandbox.litert

import kotlinx.serialization.Serializable

/** Represents the configuration for a specific model. */
data class ModelConfig(
    val modelPath: String,
    val modelRemoteUrl: String,
    val npuModelPath: String,
    val npuModelRemoteUrlPattern: String,
    val tokenizerPath: String,
    val tokenizerRemoteUrl: String,
    val inputMilliseconds: Int,
    val logMelSpectro: LogMelSpectroConfig?,
    val hasDecoder: Boolean,
    val decodeStartTokenId: Int,
    val decodeStopTokenId: Int,
    val decodeSkipUntilTokenId: Int,
    val gpuEnforceFloat32: Boolean,
    val gpuShareConstantTensors: Boolean,
    val npuHighPerformance: Boolean,
)

/** Represents the configuration for Log-Mel Spectrogram. */
@Serializable
data class LogMelSpectroConfig(
    val nFFT: Int,
    val nMels: Int = 80,
    val hopLength: Int = 160,
    val nFrames: Int = 0,
    val transpose: Boolean = false,
    val preemphasis: Float = 0.0f,
    val normType: String = "standard",
)


@Serializable
data class ModelConfigJson(
    val modelRemoteUrl: String = "",
    val npuModelRemoteUrlPattern: String = "",
    val tokenizerUrl: String = "",
    val inputMilliseconds: Int = -1,
    val logMelSpectro: LogMelSpectroConfig? = null,
    val decodeStartTokenId: Int = -1,
    val decodeStopTokenId: Int = -1,
    val decodeSkipUntilTokenId: Int = -1,
    val gpuEnforceFloat32: Boolean = true,
    val gpuShareConstantTensors: Boolean = true,
    val npuHighPerformance: Boolean = true,
)