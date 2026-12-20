package com.example.voice

import com.example.FirebaseBootstrap
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

class MissingVoiceEndpointException(message: String) : IllegalStateException(message)

class LiveKitTokenClient(
    private val authProvider: () -> FirebaseAuth? = {
        if (FirebaseBootstrap.isFirebaseReady()) FirebaseAuth.getInstance() else null
    }
) {
    constructor(auth: FirebaseAuth) : this(authProvider = { auth })
    suspend fun fetchJoinCredentials(
        config: VoiceServerConfig,
        roomId: String,
        userId: String,
        displayName: String,
        canPublish: Boolean
    ): Result<LiveKitJoinCredentials> = withContext(Dispatchers.IO) {
        runCatching {
            val endpoint = config.tokenEndpoint.trim()
            if (endpoint.isEmpty()) {
                throw MissingVoiceEndpointException(
                    "LiveKit token endpoint not configured. Set LIVEKIT_TOKEN_ENDPOINT in AI Studio Secrets or Room Voice Settings."
                )
            }
            val parsedEndpoint = URI(endpoint)
            val host = (parsedEndpoint.host ?: "").lowercase()
            val isLocalHost = host == "10.0.2.2" || host == "127.0.0.1" || host == "localhost"
            val scheme = (parsedEndpoint.scheme ?: "").lowercase()
            require(scheme == "https" || (scheme == "http" && isLocalHost)) {
                "Token endpoint must use HTTPS (or HTTP on localhost/emulator)."
            }

            val auth = authProvider() ?: throw IllegalStateException(
                "Firebase is not configured. Obtain a real google-services.json before joining voice audio."
            )
            val idToken = auth.currentUser?.getIdToken(false)?.await()?.token.orEmpty()
            require(idToken.isNotBlank()) {
                "Sign in before joining real-time voice audio."
            }

            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10_000
                readTimeout = 10_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
                setRequestProperty("Authorization", "Bearer $idToken")
            }

            try {
                val payload = JSONObject().apply {
                    put("roomId", roomId)
                    put("roomName", roomId)
                    put("uid", userId)
                    put("identity", userId)
                    put("name", displayName.ifBlank { "Ziku User" }.take(60))
                    put("canPublish", canPublish)
                }
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(payload.toString())
                    writer.flush()
                }

                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val rawBody = stream?.use { input ->
                    BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readText()
                }.orEmpty()

                if (code !in 200..299) {
                    val serverMsg = runCatching {
                        JSONObject(rawBody).optString("error").ifBlank { JSONObject(rawBody).optString("message") }
                    }.getOrDefault("")
                    throw IllegalStateException(
                        serverMsg.ifBlank { "Voice token server returned HTTP $code." }
                    )
                }

                val json = JSONObject(rawBody)
                val token = json.optString("token").trim()
                val resolvedUrl = json.optString("url")
                    .ifBlank { json.optString("serverUrl") }
                    .ifBlank { config.liveKitUrl }
                    .trim()

                require(token.isNotBlank()) { "Voice token server response did not include a valid LiveKit token." }
                require(resolvedUrl.startsWith("wss://") || (resolvedUrl.startsWith("ws://") && isLocalHost)) {
                    "LiveKit server URL must be a valid wss:// WebSocket URL (configure LIVEKIT_URL)."
                }

                LiveKitJoinCredentials(serverUrl = resolvedUrl, token = token)
            } finally {
                conn.disconnect()
            }
        }
    }
}
