package com.mahen.personalappmobile.data

import android.content.Context
import android.graphics.Rect
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class RecognizedOcrLine(
    val text: String,
    val confidence: Float?,
    val left: Int?,
    val top: Int?,
    val width: Int?,
    val height: Int?
)

data class TransactionOcrResult(
    val text: String,
    val lines: List<RecognizedOcrLine>
)

/**
 * Reads the shared content URI directly. The image is not copied into app
 * storage or uploaded; ML Kit processes it on-device and the URI is released
 * by the caller when OCR finishes.
 */
class TransactionOcrProcessor {
    suspend fun recognize(context: Context, imageUri: Uri): TransactionOcrResult {
        val image = try {
            InputImage.fromFilePath(context, imageUri)
        } catch (error: IOException) {
            throw IOException("Personal App could not read the shared image. Try sharing it again.", error)
        }

        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        return try {
            val recognized = recognizer.process(image).awaitResult()
            val lines = recognized.textBlocks.flatMap { block ->
                block.lines.map { line ->
                    val bounds: Rect? = line.boundingBox
                    RecognizedOcrLine(
                        text = line.text,
                        confidence = line.confidence.takeIf { it >= 0f },
                        left = bounds?.left,
                        top = bounds?.top,
                        width = bounds?.width(),
                        height = bounds?.height()
                    )
                }
            }
            TransactionOcrResult(
                text = recognized.text.trim(),
                lines = lines
            )
        } finally {
            recognizer.close()
        }
    }
}

private suspend fun <T> Task<T>.awaitResult(): T =
    suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { result ->
            if (continuation.isActive) continuation.resume(result)
        }
        addOnFailureListener { error ->
            if (continuation.isActive) continuation.resumeWithException(error)
        }
        addOnCanceledListener {
            if (continuation.isActive) continuation.cancel()
        }
    }
