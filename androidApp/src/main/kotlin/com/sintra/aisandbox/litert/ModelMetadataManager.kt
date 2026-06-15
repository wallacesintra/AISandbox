package com.sintra.aisandbox.litert

import kotlinx.serialization.json.Json

/** Manager for model metadata. */
class ModelMetadataManager(jsonString: String) {
    private val json = Json { ignoreUnknownKeys = false }
    private val configs: Map<String, ModelConfigJson> = json.decodeFromString(jsonString)

    /** Returns the list of available model names. */
    fun getAvailableModels(): List<String> = configs.keys.toList()

    /**
     * Returns a [ModelConfig] for the given [modelName].
     *
     * @param modelName The key corresponding to the desired model configuration in the JSON.
     * @return A [ModelConfig] instance.
     */
    fun getModelConfig(modelName: String): ModelConfig {
        val config = configs[modelName] ?: throw NoSuchElementException("Model $modelName not found")
        return ModelConfig(
            modelPath = modelName + "/" + MODEL_PATH,
            modelRemoteUrl = config.modelRemoteUrl,
            npuModelPath = modelName + "/" + NPU_MODEL_PATH,
            npuModelRemoteUrlPattern = config.npuModelRemoteUrlPattern,
            tokenizerPath = modelName + "/" + TOKENIZER_PATH,
            tokenizerRemoteUrl = config.tokenizerUrl,
            inputMilliseconds = config.inputMilliseconds,
            logMelSpectro = config.logMelSpectro,
            hasDecoder = config.decodeStartTokenId >= 0 && config.decodeStopTokenId >= 0,
            decodeStartTokenId = config.decodeStartTokenId,
            decodeStopTokenId = config.decodeStopTokenId,
            decodeSkipUntilTokenId = config.decodeSkipUntilTokenId,
            gpuEnforceFloat32 = config.gpuEnforceFloat32,
            gpuShareConstantTensors = config.gpuShareConstantTensors,
            npuHighPerformance = config.npuHighPerformance,
        )
    }

    private companion object {
        const val MODEL_PATH = "model.tflite"
        const val NPU_MODEL_PATH = "model_npu.tflite"
        const val TOKENIZER_PATH = "tokenizer.json"
    }
}