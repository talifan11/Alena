package com.talifan11.sovenok.data

import com.talifan11.sovenok.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class AgentLimitException(message: String) : IOException(message)

class AgentClient(
    private val baseUrl: String = BuildConfig.AGENT_BASE_URL,
    var token: String = BuildConfig.AGENT_TOKEN
) {
    data class HelperSession(val id: String, val welcome: String?)
    data class Registration(
        val token: String,
        val studentId: String,
        val displayName: String
    )

    suspend fun register(
        installId: String,
        name: String,
        grade: Int,
        inviteCode: String
    ): Registration = withContext(Dispatchers.IO) {
        val json = post(
            "/auth/register",
            JSONObject()
                .put("install_id", installId)
                .put("name", name)
                .put("grade", grade)
                .put("invite_code", inviteCode)
        )
        Registration(
            token = json.getString("token"),
            studentId = json.getString("student_id"),
            displayName = json.getString("display_name")
        )
    }

    suspend fun openHelper(task: TaskContext): HelperSession = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("title", task.title)
            .put("subject", task.subject)
            .put("prompt", task.prompt)
            .put("grade", task.grade)
        val json = post("/sessions/helper", body)
        val messages = json.optJSONArray("messages")
        val welcome = if (messages != null && messages.length() > 0) {
            messages.getJSONObject(0).optString("content")
        } else {
            null
        }
        HelperSession(json.getString("id"), welcome)
    }

    suspend fun openChat(grade: Int): String = withContext(Dispatchers.IO) {
        val json = post("/sessions/chat", JSONObject().put("grade", grade))
        json.getString("id")
    }

    suspend fun send(sessionId: String, text: String): String =
        withContext(Dispatchers.IO) {
            val json = post(
                "/sessions/$sessionId/messages",
                JSONObject().put("text", text)
            )
            json.getJSONObject("message").getString("content")
        }

    private fun post(path: String, body: JSONObject): JSONObject {
        val connection = (URL(baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10_000
            readTimeout = 60_000
            doOutput = true
            if (token.isNotBlank()) {
                setRequestProperty("Authorization", "Bearer $token")
            }
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
        }

        try {
            connection.outputStream.use { stream ->
                stream.write(body.toString().toByteArray(Charsets.UTF_8))
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code == 429) {
                throw AgentLimitException(raw.ifBlank { "limit" })
            }
            if (code !in 200..299) {
                throw IOException("Agent API HTTP $code: $raw")
            }
            return JSONObject(raw)
        } finally {
            connection.disconnect()
        }
    }
}
