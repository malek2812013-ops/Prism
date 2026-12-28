package com.example.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "SmartSuggestionAi"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class SmartLauncherInsight(
    val headline: String,
    val suggestedWidget: String,
    val recommendedMood: String,
    val tip: String,
)

sealed interface SmartInsightResult {
    data class Success(val insight: SmartLauncherInsight) : SmartInsightResult
    data class Error(val message: String) : SmartInsightResult
}

class SmartSuggestionAiService {
    private val schema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string("Short punchy 4-6 word smart launcher insight"),
            "suggestedWidget" to Schema.string("Recommended widget combo based on time & habits"),
            "recommendedMood" to Schema.enumeration(
                values = listOf("AURORA", "ENERGETIC", "CALM", "PLAYFUL", "MINIMAL"),
                description = "Mood theme matching this time and usage"
            ),
            "tip" to Schema.string("One crisp actionable tip for Honor multitasking or layout")
        )
    )

    private fun makeConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = schema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = makeConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = makeConfig(ThinkingLevel.MINIMAL)
        )
    }

    suspend fun generateInsight(
        timeOfDayLabel: String,
        topApps: List<String>,
        currentMood: String,
        totalLaunches: Int,
    ): SmartInsightResult {
        val appsSummary = if (topApps.isEmpty()) "none launched yet" else topApps.joinToString(", ")
        val prompt = """
            You are an intelligent Android home launcher advisor for an Honor smartphone user.
            Time of day: $timeOfDayLabel
            Current mood theme: $currentMood
            Total tracked app launches: $totalLaunches
            Most-used apps right now: $appsSummary
            Give a crisp, practical widget & multitasking suggestion tailored to this exact moment.
        """.trimIndent()

        return try {
            val rawJson = runWithFallback { model ->
                val buf = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buf.append(chunk.text.orEmpty())
                }
                buf.toString()
            }
            if (rawJson.isBlank()) {
                return SmartInsightResult.Error("Model returned an empty suggestion.")
            }
            val obj = JSONObject(rawJson)
            SmartInsightResult.Success(
                SmartLauncherInsight(
                    headline = obj.getString("headline"),
                    suggestedWidget = obj.getString("suggestedWidget"),
                    recommendedMood = obj.getString("recommendedMood"),
                    tip = obj.getString("tip"),
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Smart suggestion timed out", e)
            SmartInsightResult.Error("Smart suggestion timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Smart suggestion failed", e)
            val msg = e.localizedMessage.orEmpty()
            if (msg.contains("FirebaseApp is not initialized", ignoreCase = true)) {
                SmartInsightResult.Error("AI Advisor needs Firebase (google-services.json) in this APK build. Try AI Studio Preview or include app/google-services.json when building on GitHub.")
            } else {
                SmartInsightResult.Error(msg.ifBlank { "Unable to fetch smart suggestion." })
            }
        }
    }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }
}
