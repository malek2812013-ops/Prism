package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

private const val TAG = "AiIconGenerator"
private const val IMAGE_GEN_TIMEOUT_MS = 60_000L

sealed interface IconGenResult {
    data class Success(val bitmap: Bitmap) : IconGenResult
    data class Error(val message: String) : IconGenResult
}

class AiIconGeneratorService {
    private val imageModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    suspend fun generateAppIcon(
        userPrompt: String,
        stylePreset: String,
        targetAppName: String?,
        moodAccentName: String,
    ): IconGenResult {
        val subjectClause = if (!targetAppName.isNullOrBlank()) {
            "symbolizing the '$targetAppName' app ($userPrompt)"
        } else {
            userPrompt
        }
        val fullPrompt = buildString {
            append("Design a single premium minimalist Android app icon $subjectClause. ")
            append("Art style: $stylePreset. Color direction inspired by $moodAccentName mood. ")
            append("Bold centered iconic silhouette filling 70% of the frame, clean solid or subtle gradient background, ")
            append("crisp rounded-safe composition, studio lighting, zero text, zero letters, no watermark.")
        }

        return try {
            val bitmap = withTimeout(IMAGE_GEN_TIMEOUT_MS) {
                val response = imageModel.generateContent(fullPrompt)
                response.candidates.firstOrNull()
                    ?.content?.parts?.filterIsInstance<ImagePart>()
                    ?.firstOrNull()?.image
            }
            if (bitmap != null) {
                IconGenResult.Success(bitmap)
            } else {
                IconGenResult.Error("The AI model returned no image. Try adjusting your icon prompt.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI icon generation timed out", e)
            IconGenResult.Error("Icon generation timed out after 60 seconds. Please try again.")
        } catch (e: QuotaExceededException) {
            Log.e(TAG, "AI icon quota exceeded", e)
            IconGenResult.Error("Image generation quota exceeded. Check Firebase Blaze plan billing or wait before retrying.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI icon generation failed", e)
            val msg = e.localizedMessage.orEmpty()
            if (msg.contains("FirebaseApp is not initialized", ignoreCase = true)) {
                IconGenResult.Error("AI Icon Generator needs Firebase (google-services.json) in this APK build. Try AI Studio Preview or include app/google-services.json when building on GitHub.")
            } else {
                IconGenResult.Error(msg.ifBlank { "Failed to generate icon with Gemini." })
            }
        }
    }
}
