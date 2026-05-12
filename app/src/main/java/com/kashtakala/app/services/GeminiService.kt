package com.kashtakala.app.services

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content

class GeminiService(apiKey: String) {
    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = apiKey
    )

    suspend fun getDesignSuggestions(description: String): String {
        return try {
            val response = model.generateContent(
                content {
                    text(
                        """You are an expert carpenter assistant for Indian craftsmen.
A carpenter is asking for furniture design advice.
Respond concisely in 3-5 short bullet points covering:
- Recommended design style
- Best wood type for Indian climate
- Suggested dimensions
- Estimated material quantity
- One practical tip

Carpenter's request: $description"""
                    )
                }
            )
            response.text ?: "No suggestion available."
        } catch (e: Exception) {
            "Could not fetch suggestions. Please check your internet connection."
        }
    }
}
