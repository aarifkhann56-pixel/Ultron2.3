package com.ultron.ai.network

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object GeminiEngine {
    fun ask(
        question: String, apiKey: String, system: String = "",
        history: List<Pair<String, String>> = emptyList()
    ): String {
        var connection: HttpURLConnection? = null
        return try {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent"
            connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20000
                readTimeout = 45000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
            connection.setRequestProperty("x-goog-api-key", apiKey)
            fun parts(text: String) = JSONArray().put(JSONObject().put("text", text))
            val contents = JSONArray()
            (history + ("user" to question)).forEach {
                contents.put(JSONObject().put("role", it.first).put("parts", parts(it.second)))
            }
            val payload = JSONObject().put("contents", contents)
            if (system.isNotBlank()) payload.put("systemInstruction", JSONObject().put("parts", parts(system)))
            connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) return "Gemini HTTP $code: $body"
            val json = JSONObject(body)
            val replyParts = json.getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts")
            (0 until replyParts.length()).map { replyParts.getJSONObject(it) }
                .filter { !it.optBoolean("thought") }
                .joinToString("") { it.optString("text") }
                .ifBlank { "Gemini returned no text" }
        } catch (e: Exception) {
            "Gemini connection error: ${e.message}"
        } finally {
            connection?.disconnect()
        }
    }
}
