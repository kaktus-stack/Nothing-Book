package com.kaktus.nothingbook.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.net.HttpURLConnection
import java.net.URL

object AiClient {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun testConnection(settings: AppSettings): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = settings.activeAiApiKey
        if (apiKey.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("API key is empty"))
        }
        val systemPrompt = "Reply with OK only."
        val userPrompt = "Ping"
        executePrompt(settings, systemPrompt, userPrompt)
    }

    suspend fun processNote(
        settings: AppSettings,
        noteTitle: String,
        noteContent: String,
        instruction: String,
        language: AppLanguage
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = settings.activeAiApiKey
        if (apiKey.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("API key is empty"))
        }
        val langHint = if (language == AppLanguage.RU) {
            "Отвечай на языке заметки (обычно русский). Верни только готовый текст без лишних вводных комментариев и markdown-обёрток ```."
        } else {
            "Respond in the same language as the note. Return only the resulting text without extra commentary or markdown code fences."
        }
        val systemPrompt = "You are a concise, fast writing assistant inside the Nothing Book notes app. $langHint"
        val userPrompt = buildString {
            appendLine("Instruction: $instruction")
            if (noteTitle.isNotBlank()) {
                appendLine()
                appendLine("Title: $noteTitle")
            }
            if (noteContent.isNotBlank()) {
                appendLine()
                appendLine("Note content:")
                append(noteContent)
            }
        }
        executePrompt(settings, systemPrompt, userPrompt)
    }

    private fun executePrompt(
        settings: AppSettings,
        systemPrompt: String,
        userPrompt: String
    ): Result<String> = runCatching {
        val provider = settings.aiProvider
        val endpoint = settings.activeAiEndpoint
        val model = settings.activeAiModel
        val apiKey = settings.activeAiApiKey

        val payload = if (provider == AiProvider.GEMINI) {
            buildJsonObject {
                put("model", model)
                put("system_instruction", systemPrompt)
                put("input", userPrompt)
            }.toString()
        } else {
            buildJsonObject {
                put("model", model)
                put(
                    "messages",
                    buildJsonArray {
                        add(
                            buildJsonObject {
                                put("role", "system")
                                put("content", systemPrompt)
                            }
                        )
                        add(
                            buildJsonObject {
                                put("role", "user")
                                put("content", userPrompt)
                            }
                        )
                    }
                )
                put("temperature", 0.4)
            }.toString()
        }

        val url = URL(endpoint)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 45_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            if (provider == AiProvider.GEMINI) {
                setRequestProperty("x-goog-api-key", apiKey)
            } else {
                setRequestProperty("Authorization", "Bearer $apiKey")
                if (provider == AiProvider.OPENROUTER) {
                    setRequestProperty("X-Title", "Nothing Book")
                }
            }
        }

        try {
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.readText().orEmpty()

            if (code !in 200..299) {
                val parsedError = extractErrorMessage(body) ?: "HTTP $code"
                throw IllegalStateException(parsedError)
            }

            val text = if (provider == AiProvider.GEMINI) {
                parseGeminiInteractionResponse(body)
            } else {
                parseOpenAiChatResponse(body)
            }

            text?.trim()?.takeIf { it.isNotEmpty() }
                ?: throw IllegalStateException("Empty response from ${provider.displayName}")
        } finally {
            conn.disconnect()
        }
    }

    internal fun parseGeminiInteractionResponse(rawJson: String): String? {
        val root = json.parseToJsonElement(rawJson).jsonObject

        // Current Gemini Interactions schema: steps[{ type: "model_output", content: [{ type: "text", text: "..." }] }]
        val steps = root["steps"] as? JsonArray
        if (steps != null) {
            val collected = buildString {
                for (stepEl in steps) {
                    val stepObj = stepEl as? JsonObject ?: continue
                    val stepType = stepObj["type"]?.jsonPrimitive?.contentOrNull
                    if (stepType == null || stepType == "model_output") {
                        val contents = stepObj["content"] as? JsonArray ?: continue
                        for (cEl in contents) {
                            val cObj = cEl as? JsonObject ?: continue
                            val cType = cObj["type"]?.jsonPrimitive?.contentOrNull
                            if (cType == null || cType == "text") {
                                val t = cObj["text"]?.jsonPrimitive?.contentOrNull
                                if (!t.isNullOrEmpty()) append(t)
                            }
                        }
                    }
                }
            }.trim()
            if (collected.isNotEmpty()) return collected
        }

        // Legacy fallback: outputs[{ type: "text", text: "..." }]
        val outputs = root["outputs"] as? JsonArray
        if (outputs != null) {
            val collected = buildString {
                for (outEl in outputs) {
                    val outObj = outEl as? JsonObject ?: continue
                    val t = outObj["text"]?.jsonPrimitive?.contentOrNull
                    if (!t.isNullOrEmpty()) append(t)
                }
            }.trim()
            if (collected.isNotEmpty()) return collected
        }

        // Fallback if generateContent format is returned by a custom/older endpoint
        val candidates = root["candidates"] as? JsonArray
        val firstParts = candidates?.firstOrNull()?.jsonObject
            ?.get("content")?.jsonObject
            ?.get("parts")?.jsonArray
        val partText = firstParts?.mapNotNull { it.jsonObject["text"]?.jsonPrimitive?.contentOrNull }
            ?.joinToString("")
            ?.trim()
        return partText?.takeIf { it.isNotEmpty() }
    }

    internal fun parseOpenAiChatResponse(rawJson: String): String? {
        val root = json.parseToJsonElement(rawJson).jsonObject
        val choices = root["choices"] as? JsonArray ?: return null
        val first = choices.firstOrNull() as? JsonObject ?: return null
        val message = first["message"] as? JsonObject ?: return null
        return message["content"]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }
    }

    internal fun extractErrorMessage(rawJson: String): String? {
        if (rawJson.isBlank()) return null
        return runCatching {
            val root = json.parseToJsonElement(rawJson).jsonObject
            val errObj = root["error"] as? JsonObject
            errObj?.get("message")?.jsonPrimitive?.contentOrNull
                ?: root["message"]?.jsonPrimitive?.contentOrNull
                ?: rawJson.take(180)
        }.getOrNull()
    }
}
