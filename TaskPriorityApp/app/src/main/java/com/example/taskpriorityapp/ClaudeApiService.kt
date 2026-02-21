package com.example.taskpriorityapp

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class ClaudeApiService(private val apiKey: String) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(300, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    private val API_URL = "https://api.anthropic.com/v1/messages"

    suspend fun getPrioritizedPlan(tasks: List<Task>): Result<String> {
        return try {
            val taskList = tasks.mapIndexed { index, task ->
                """
Task ${index + 1}:
  - Title: ${task.title}
  - Description: ${task.description.ifEmpty { "Not specified" }}
  - Deadline: ${task.deadline.ifEmpty { "No deadline" }}
  - Estimated Hours: ${task.estimatedHours}h
  - Category: ${task.category}
  - Priority hint: ${task.priority}
""".trimIndent()
            }.joinToString("\n\n")

            val prompt = """
You are a productivity expert. Analyze the following tasks and create a comprehensive work plan.

TASKS:
$taskList

Please provide:

1. **PRIORITIZED TASK LIST** - Rank all tasks from highest to lowest priority, with brief reasoning for each.

2. **RECOMMENDED WORK PLAN** - A day-by-day or session-by-session schedule showing when to tackle each task.

3. **TIME ALLOCATION** - How to distribute working hours across tasks efficiently.

4. **DEPENDENCIES & RISKS** - Any tasks that depend on others or potential blockers.

5. **PRODUCTIVITY TIPS** - Specific advice for completing these tasks efficiently.

Be practical, specific, and actionable. Format with clear headings and bullet points.
""".trimIndent()

            val messages = JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            }

            val requestBody = JSONObject().apply {
                put("model", "claude-opus-4-6")
                put("max_tokens", 4096)
                put("thinking", JSONObject().apply {
                    put("type", "adaptive")
                })
                put("messages", messages)
            }

            val request = Request.Builder()
                .url(API_URL)
                .addHeader("x-api-key", apiKey)
                .addHeader("anthropic-version", "2023-06-01")
                .addHeader("content-type", "application/json")
                .post(requestBody.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            if (response.isSuccessful) {
                val json = JSONObject(responseBody)
                val content = json.getJSONArray("content")
                val text = StringBuilder()
                for (i in 0 until content.length()) {
                    val block = content.getJSONObject(i)
                    if (block.getString("type") == "text") {
                        text.append(block.getString("text"))
                    }
                }
                if (text.isEmpty()) {
                    Result.failure(IOException("No text response received from Claude"))
                } else {
                    Result.success(text.toString())
                }
            } else {
                val errorMsg = try {
                    val errorJson = JSONObject(responseBody)
                    errorJson.optJSONObject("error")?.optString("message")
                        ?: "API error: HTTP ${response.code}"
                } catch (e: Exception) {
                    "API error: HTTP ${response.code}"
                }
                Result.failure(IOException(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
