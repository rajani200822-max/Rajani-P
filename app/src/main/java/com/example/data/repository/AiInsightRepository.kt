package com.example.data.repository

import android.util.Log
import com.example.data.model.AiInsightSummary
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiInsightRepository"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

class AiInsightRepository {

    private val insightSchema = Schema.obj(
        mapOf(
            "headline" to Schema.string("Short crisp insight headline under 10 words"),
            "recommendation" to Schema.string("Specific actionable 1-2 sentence money tip based strictly on the numbers provided"),
            "highlightTag" to Schema.string("Short 2-word badge such as On Track, Watch Out, or Smart Save")
        )
    )

    private val primaryJsonModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = insightSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            },
            systemInstruction = content {
                text(
                    "You are PocketPilot AI, a concise, practical personal finance coach for college students. " +
                        "Never invent numbers or transactions not present in the summary. Keep advice warm, concrete, and brief."
                )
            }
        )
    }

    private val fallbackJsonModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = insightSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
            systemInstruction = content {
                text(
                    "You are PocketPilot AI, a concise, practical personal finance coach for college students. " +
                        "Never invent numbers or transactions not present in the summary. Keep advice warm, concrete, and brief."
                )
            }
        )
    }

    private val primaryCoachModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            },
            systemInstruction = content {
                text(
                    "You are PocketPilot AI, a friendly college student money coach. " +
                        "Answer strictly using the student's supplied financial snapshot. Use bullet points when helpful, " +
                        "stay under 120 words, and avoid markdown tables."
                )
            }
        )
    }

    private val fallbackCoachModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
            systemInstruction = content {
                text(
                    "You are PocketPilot AI, a friendly college student money coach. " +
                        "Answer strictly using the student's supplied financial snapshot. Use bullet points when helpful, " +
                        "stay under 120 words, and avoid markdown tables."
                )
            }
        )
    }

    suspend fun generateSpendingInsight(financialSnapshot: String): Result<AiInsightSummary> {
        val prompt = "Analyze this student's monthly budget snapshot and give one sharp insight:\n$financialSnapshot"
        return runWithFailover(
            primary = { primaryJsonModel.generateContent(prompt).text.orEmpty() },
            fallback = { fallbackJsonModel.generateContent(prompt).text.orEmpty() }
        ).mapCatching { raw ->
            val clean = raw.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
            val obj = JSONObject(clean)
            AiInsightSummary(
                headline = obj.optString("headline", "Budget check ready").ifBlank { "Budget check ready" },
                recommendation = obj.optString("recommendation", "Review your top spending category to keep more buffer this month.")
                    .ifBlank { "Review your top spending category to keep more buffer this month." },
                highlightTag = obj.optString("highlightTag", "Insight").ifBlank { "Insight" }
            )
        }
    }

    suspend fun streamCoachAnswer(
        financialSnapshot: String,
        question: String,
        onPartial: (String) -> Unit
    ): Result<String> {
        val prompt = "Financial snapshot:\n$financialSnapshot\n\nStudent question: $question"
        return try {
            val text = withTimeout(PRIMARY_TIMEOUT_MS) {
                val sb = StringBuilder()
                primaryCoachModel.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let {
                        sb.append(it)
                        onPartial(sb.toString())
                    }
                }
                sb.toString().trim()
            }
            if (text.isBlank()) Result.failure(IllegalStateException("AI returned an empty response."))
            else Result.success(text)
        } catch (e: CancellationException) {
            if (e !is TimeoutCancellationException) throw e
            fallbackStreamCoach(prompt, onPartial)
        } catch (e: Exception) {
            if (isNonRetryable(e)) return Result.failure(e)
            Log.w(TAG, "Primary coach model failed, failing over: ${e.message}")
            fallbackStreamCoach(prompt, onPartial)
        }
    }

    private suspend fun fallbackStreamCoach(
        prompt: String,
        onPartial: (String) -> Unit
    ): Result<String> = try {
        val text = withTimeout(FALLBACK_TIMEOUT_MS) {
            val sb = StringBuilder()
            fallbackCoachModel.generateContentStream(prompt).collect { chunk ->
                chunk.text?.let {
                    sb.append(it)
                    onPartial(sb.toString())
                }
            }
            sb.toString().trim()
        }
        if (text.isBlank()) Result.failure(IllegalStateException("AI returned an empty response."))
        else Result.success(text)
    } catch (e: CancellationException) {
        if (e !is TimeoutCancellationException) throw e
        Result.failure(IllegalStateException("AI request timed out. Please try again."))
    } catch (e: Exception) {
        Result.failure(e)
    }

    private suspend fun runWithFailover(
        primary: suspend () -> String,
        fallback: suspend () -> String
    ): Result<String> = try {
        val res = withTimeout(PRIMARY_TIMEOUT_MS) { primary() }
        if (res.isBlank()) Result.failure(IllegalStateException("AI returned an empty insight."))
        else Result.success(res)
    } catch (e: CancellationException) {
        if (e !is TimeoutCancellationException) throw e
        try {
            val res = withTimeout(FALLBACK_TIMEOUT_MS) { fallback() }
            if (res.isBlank()) Result.failure(IllegalStateException("AI returned an empty insight."))
            else Result.success(res)
        } catch (fe: CancellationException) {
            if (fe !is TimeoutCancellationException) throw fe
            Result.failure(IllegalStateException("AI insight timed out. Please try again."))
        } catch (fe: Exception) {
            Result.failure(fe)
        }
    } catch (e: Exception) {
        if (isNonRetryable(e)) return Result.failure(e)
        Log.w(TAG, "Primary AI insight failed, retrying with fallback: ${e.message}")
        try {
            val res = withTimeout(FALLBACK_TIMEOUT_MS) { fallback() }
            if (res.isBlank()) Result.failure(IllegalStateException("AI returned an empty insight."))
            else Result.success(res)
        } catch (fe: CancellationException) {
            if (fe !is TimeoutCancellationException) throw fe
            Result.failure(IllegalStateException("AI insight timed out. Please try again."))
        } catch (fe: Exception) {
            Result.failure(fe)
        }
    }

    private fun isNonRetryable(e: Exception): Boolean {
        val msg = e.message.orEmpty().lowercase()
        return msg.contains("400") ||
            msg.contains("401") ||
            msg.contains("403") ||
            msg.contains("app check") ||
            msg.contains("permission") ||
            msg.contains("api key")
    }
}
