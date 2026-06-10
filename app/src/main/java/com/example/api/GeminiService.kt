package com.example.api

import android.os.Build
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun solveMath(expression: String, contextQuery: String = ""): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "API Key not configured. Please add GEMINI_API_KEY to the Secrets panel in AI Studio."
        }

        val prompt = if (contextQuery.isNotEmpty()) {
            "Solve the following mathematical concept/query: '$contextQuery'. " +
            "If appropriate, use this formula/numerical expression: '$expression'. " +
            "Please provide a highly polished, step-by-step clear explanation with bold main headings, formulas enclosed in [formula] ... [/formula] or beautifully formatted, and finalize with the clear and highlighted answer!"
        } else {
            "Solve this math equation/expression step-by-step: '$expression'. " +
            "Break down the operations, show which mathematical rules apply, explain each transition, and show the exact final result clearly highlighted at the bottom."
        }

        try {
            // Build raw JSON payload
            val root = JSONObject()
            val contents = JSONArray()
            val contentObj = JSONObject()
            val parts = JSONArray()
            val partObj = JSONObject()
            partObj.put("text", prompt)
            parts.put(partObj)
            contentObj.put("parts", parts)
            contents.put(contentObj)
            root.put("contents", contents)

            // System instructions to act as a dynamic professional mathematical assistant
            val systemInstruction = JSONObject()
            val sysParts = JSONArray()
            val sysPart = JSONObject()
            sysPart.put("text", "You are CalcX Pro AI, an advanced elite mathematician AI assistant inside the premium CalcX Pro app. You provide super clear, elegant, formatted, step-by-step solutions with bold headings, clean bullet points, and exact results.")
            sysParts.put(sysPart)
            systemInstruction.put("parts", sysParts)
            root.put("systemInstruction", systemInstruction)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = root.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    Log.e(TAG, "Error: ${response.code} - ${response.message}\nBody: $bodyStr")
                    return@withContext "Error from AI Service: Code ${response.code}. Please verify your API key in AI Studio Secrets."
                }

                val jsonResponse = JSONObject(bodyStr)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val outContent = firstCandidate.optJSONObject("content")
                    if (outContent != null) {
                        val outParts = outContent.optJSONArray("parts")
                        if (outParts != null && outParts.length() > 0) {
                            return@withContext outParts.getJSONObject(0).optString("text", "No solution text found.")
                        }
                    }
                }
                "Empty response from AI engine."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during call", e)
            "Connection failed: ${e.localizedMessage}. Check your internet connection."
        }
    }
}
