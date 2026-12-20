package com.example.voice

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface VoiceConnectionState {
    data object Idle : VoiceConnectionState
    data class Unconfigured(val reason: String) : VoiceConnectionState
    data class Connecting(val roomId: String) : VoiceConnectionState
    data class Connected(
        val roomId: String,
        val serverUrl: String,
        val participantCount: Int,
        val isMicPublishing: Boolean
    ) : VoiceConnectionState

    data class Reconnecting(val roomId: String) : VoiceConnectionState
    data class Error(val message: String) : VoiceConnectionState
}

data class VoiceServerConfig(
    val liveKitUrl: String = "",
    val tokenEndpoint: String = ""
) {
    val isConfigured: Boolean
        get() = tokenEndpoint.trim().isNotEmpty()
}

data class LiveKitJoinCredentials(
    val serverUrl: String,
    val token: String
)

interface VoiceEngineController {
    val connectionState: StateFlow<VoiceConnectionState>
    val activeSpeakers: StateFlow<Set<String>>
    val serverConfig: StateFlow<VoiceServerConfig>

    fun updateServerConfig(liveKitUrl: String, tokenEndpoint: String)
    suspend fun connectRoom(roomId: String, userId: String, displayName: String, canPublish: Boolean)
    suspend fun syncMicrophone(isSeated: Boolean, isMuted: Boolean)
    suspend fun disconnect()
    fun release()
}

class NoOpVoiceEngineController : VoiceEngineController {
    private val _connectionState = MutableStateFlow<VoiceConnectionState>(VoiceConnectionState.Idle)
    override val connectionState: StateFlow<VoiceConnectionState> = _connectionState.asStateFlow()

    private val _activeSpeakers = MutableStateFlow<Set<String>>(emptySet())
    override val activeSpeakers: StateFlow<Set<String>> = _activeSpeakers.asStateFlow()

    private val _serverConfig = MutableStateFlow(VoiceServerConfig())
    override val serverConfig: StateFlow<VoiceServerConfig> = _serverConfig.asStateFlow()

    override fun updateServerConfig(liveKitUrl: String, tokenEndpoint: String) {
        _serverConfig.value = VoiceServerConfig(liveKitUrl.trim(), tokenEndpoint.trim())
    }

    override suspend fun connectRoom(roomId: String, userId: String, displayName: String, canPublish: Boolean) = Unit
    override suspend fun syncMicrophone(isSeated: Boolean, isMuted: Boolean) = Unit
    override suspend fun disconnect() = Unit
    override fun release() = Unit
}
