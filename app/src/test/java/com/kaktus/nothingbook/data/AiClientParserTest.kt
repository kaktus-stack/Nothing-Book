package com.kaktus.nothingbook.data

import org.junit.Assert.assertEquals
import org.junit.Test

class AiClientParserTest {

    @Test
    fun parsesGeminiInteractionsStepsText() {
        val raw = """
            {
              "id": "v1_abc",
              "model": "gemini-3.8-flash",
              "status": "completed",
              "steps": [
                {
                  "type": "model_output",
                  "content": [
                    { "type": "text", "text": "Привет! " },
                    { "type": "text", "text": "Готово." }
                  ]
                }
              ]
            }
        """.trimIndent()

        assertEquals("Привет! Готово.", AiClient.parseGeminiInteractionResponse(raw))
    }

    @Test
    fun parsesLegacyGeminiOutputsFallback() {
        val raw = """
            {
              "outputs": [
                { "type": "text", "text": "Fallback output text" }
              ]
            }
        """.trimIndent()

        assertEquals("Fallback output text", AiClient.parseGeminiInteractionResponse(raw))
    }

    @Test
    fun parsesOpenAiCompatibleChoices() {
        val raw = """
            {
              "choices": [
                {
                  "index": 0,
                  "message": {
                    "role": "assistant",
                    "content": "- [ ] Купить молоко\n- [ ] Позвонить"
                  }
                }
              ]
            }
        """.trimIndent()

        assertEquals("- [ ] Купить молоко\n- [ ] Позвонить", AiClient.parseOpenAiChatResponse(raw))
    }

    @Test
    fun extractsApiErrorMessage() {
        val raw = """{"error":{"code":401,"message":"API key not valid."}}"""
        assertEquals("API key not valid.", AiClient.extractErrorMessage(raw))
    }
}
