package com.sintra.aisandbox.litert

import com.google.ai.edge.litert.CompiledModel
import com.google.ai.edge.litert.TensorBuffer
import com.sintra.aisandbox.litert.LiteRtRunner.Companion.DECODE_SIGNATURE
import com.sintra.aisandbox.litert.LiteRtRunner.Companion.MASKED_IN_FLOAT_VALUE
import com.sintra.aisandbox.litert.LiteRtRunner.Companion.MASKED_OUT_FLOAT_VALUE
import com.sintra.aisandbox.litert.LiteRtRunner.Companion.inputBufferName
import com.sintra.aisandbox.litert.LiteRtRunner.Companion.outputBufferName
import kotlin.math.sqrt

/** Helper class for decoding the ASR encoder output by looping over the decoder inputs. */
class DefaultDecoder(
    private val compiledModel: CompiledModel,
    private val modelConfig: ModelConfig,
) : LiteRtRunner.Decoder
{
    private val inputBuffers = compiledModel.createInputBuffers(DECODE_SIGNATURE)
    private val tokenIdsBuffer = inputBuffers[inputBuffers.size - 2]
    private val maskBuffer = inputBuffers[inputBuffers.size - 1]
    private val outputBuffers = compiledModel.createOutputBuffers(DECODE_SIGNATURE)

    private val numOfTokenIds =
        compiledModel
            .getInputTensorType(inputBufferName(inputBuffers.size - 2), DECODE_SIGNATURE)
            .numElements
    private val numOfLogitsPerToken =
        compiledModel.getOutputTensorType(outputBufferName(0), DECODE_SIGNATURE).numElements /
                numOfTokenIds

    private val causalMask: FloatArray =
        {
            var maskBufferName = inputBufferName(inputBuffers.size - 1)
            val numOfMaskEntries =
                compiledModel.getInputTensorType(maskBufferName, DECODE_SIGNATURE).numElements
            val n = sqrt(numOfMaskEntries.toDouble()).toInt()
            val mask = FloatArray(numOfMaskEntries) { MASKED_OUT_FLOAT_VALUE }
            for (r in 0 until n) {
                for (c in 0..r) {
                    mask[r * n + c] = MASKED_IN_FLOAT_VALUE
                }
            }
            mask
        }()

    override fun decode(encodeOutputBuffers: List<TensorBuffer>): Sequence<Pair<Int, Int>> =
        sequence {
            val decodeInputBuffers =
                buildList<TensorBuffer> {
                    // Avoid copy. Build a list of TensorBuffers directly from the encoder output buffers.
                    addAll(encodeOutputBuffers)
                    // Add the decoder input buffers at the end of the list.
                    add(tokenIdsBuffer)
                    add(maskBuffer)
                }
            maskBuffer.writeFloat(causalMask)

            val tokenIds = IntArray(numOfTokenIds) { 0 }
            tokenIds[0] = modelConfig.decodeStartTokenId

            var seenSkipUntilTokenId = modelConfig.decodeSkipUntilTokenId < 0
            for (i in 0 until numOfTokenIds - 1) {
                tokenIdsBuffer.writeInt(tokenIds)

                compiledModel.run(decodeInputBuffers, outputBuffers, DECODE_SIGNATURE)

                val logits = outputBuffers[0].readFloat()
                // Do argmax among the logits of the current token.
                val startIndex = i * numOfLogitsPerToken
                val endIndex = (i + 1) * numOfLogitsPerToken
                val tokenId =
                    ((startIndex until endIndex).maxByOrNull { logits[it] } ?: startIndex) - startIndex
                if (tokenId == modelConfig.decodeStopTokenId) {
                    break
                }

                if (seenSkipUntilTokenId) {
                    yield(Pair(tokenId, SpeechRecognizer.NO_TIMESTAMP))
                } else if (tokenId == modelConfig.decodeSkipUntilTokenId) {
                    seenSkipUntilTokenId = true
                }

                tokenIds[i + 1] = tokenId
            }

            yield(Pair(SpeechRecognizer.END_OF_SEQUENCE, SpeechRecognizer.NO_TIMESTAMP))
        }
}