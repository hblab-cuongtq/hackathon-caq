package com.hblab.crm.ingestion

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

/** Gọi ra 1 mô hình ngôn ngữ ngoài để rút phát hiện — spec cho phép thoải mái (§3). */
interface LlmClient {
    fun complete(systemPrompt: String, userPrompt: String): String
}

@JsonIgnoreProperties(ignoreUnknown = true)
data class AnthropicMessageResponse(val content: List<AnthropicContentBlock> = emptyList())

@JsonIgnoreProperties(ignoreUnknown = true)
data class AnthropicContentBlock(val type: String? = null, val text: String? = null)

@Component
class AnthropicLlmClient(
    @Value("\${app.llm.base-url}") baseUrl: String,
    @Value("\${app.llm.api-key}") private val apiKey: String,
    @Value("\${app.llm.model:claude-haiku-4-5-20251001}") private val model: String,
) : LlmClient {

    private val restClient = RestClient.create(baseUrl)

    override fun complete(systemPrompt: String, userPrompt: String): String {
        check(apiKey.isNotBlank()) { "LLM_API_KEY chưa cấu hình — không gọi được LLM để rút phát hiện" }

        val response = restClient.post()
            .uri("/v1/messages")
            .header("x-api-key", apiKey)
            .header("anthropic-version", "2023-06-01")
            .contentType(MediaType.APPLICATION_JSON)
            .body(
                mapOf(
                    "model" to model,
                    "max_tokens" to 2048,
                    "system" to systemPrompt,
                    "messages" to listOf(mapOf("role" to "user", "content" to userPrompt)),
                ),
            )
            .retrieve()
            .body(AnthropicMessageResponse::class.java)

        return response?.content?.firstOrNull { it.type == "text" }?.text
            ?: error("LLM không trả về nội dung text")
    }
}
