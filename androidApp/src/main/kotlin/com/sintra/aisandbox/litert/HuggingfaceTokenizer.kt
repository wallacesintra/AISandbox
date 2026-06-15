package com.sintra.aisandbox.litert

import android.content.Context
import com.sintra.aisandbox.file.readOrDownloadFile

/** Tokenizer implementation with native Huggingface tokenizer. */
class HuggingfaceTokenizer(context: Context, modelConfig: ModelConfig) : Tokenizer {
    private val nativeHandle: Long
    override val vocabSize: Int

    init {
        val jsonString =
            readOrDownloadFile(context, modelConfig.tokenizerPath, modelConfig.tokenizerRemoteUrl)
        nativeHandle = nativeInit(jsonString)
        if (nativeHandle == 0L) {
            throw IllegalStateException("Failed to initialize native Tokenizer.")
        }

        vocabSize = nativeGetVocabSize(nativeHandle)
    }

    override fun close() {
        nativeFree(nativeHandle)
    }

    override fun decode(tokenIds: IntArray): String =
        nativeDecode(nativeHandle, tokenIds, skipSpecialTokens = true).trim()

    private companion object {
        init {
            System.loadLibrary("tokenizer_jni")
        }

        external fun nativeInit(jsonPayload: String): Long

        external fun nativeFree(handle: Long)

        external fun nativeDecode(handle: Long, ids: IntArray, skipSpecialTokens: Boolean): String

        external fun nativeGetVocabSize(handle: Long): Int
    }
}