package com.example.voice

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import io.livekit.android.ConnectOptions
import io.livekit.android.LiveKit
import io.livekit.android.RoomOptions
import io.livekit.android.events.RoomEvent
import io.livekit.android.events.collect
import io.livekit.android.room.Room
import io.livekit.android.room.track.LocalAudioTrackOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class LiveKitVoiceManager(
    context: Context,
    private val tokenClient: LiveKitTokenClient = LiveKitTokenClient()
) : VoiceEngineController {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mutex = Mutex()

    private val _connectionState = MutableStateFlow<VoiceConnectionState>(VoiceConnectionState.Idle)
    override val connectionState: StateFlow<VoiceConnectionState> = _connectionState.asStateFlow()

    private val _activeSpeakers = MutableStateFlow<Set<String>>(emptySet())
    override val activeSpeakers: StateFlow<Set<String>> = _activeSpeakers.asStateFlow()

    private val _serverConfig = MutableStateFlow(loadInitialServerConfig())
    override val serverConfig: StateFlow<VoiceServerConfig> = _serverConfig.asStateFlow()

    private var activeRoom: Room? = null
    private var eventJob: Job? = null
    private var currentRoomId: String? = null
    private var desiredSeated: Boolean = false
    private var desiredMuted: Boolean = true

    private var savedAudioMode: Int? = null
    private var savedSpeakerphone: Boolean? = null
    private var audioFocusRequest: AudioFocusRequest? = null

    private fun loadInitialServerConfig(): VoiceServerConfig {
        val buildUrl = BuildConfig.LIVEKIT_URL.trim()
        val buildEndpoint = BuildConfig.LIVEKIT_TOKEN_ENDPOINT.trim()
        val storedUrl = prefs.getString(KEY_LIVEKIT_URL, "")?.trim().orEmpty()
        val storedEndpoint = prefs.getString(KEY_TOKEN_ENDPOINT, "")?.trim().orEmpty()
        return VoiceServerConfig(
            liveKitUrl = storedUrl.ifEmpty { buildUrl },
            tokenEndpoint = storedEndpoint.ifEmpty { buildEndpoint }
        )
    }

    override fun updateServerConfig(liveKitUrl: String, tokenEndpoint: String) {
        val cleanUrl = liveKitUrl.trim()
        val cleanEndpoint = tokenEndpoint.trim()
        prefs.edit()
            .putString(KEY_LIVEKIT_URL, cleanUrl)
            .putString(KEY_TOKEN_ENDPOINT, cleanEndpoint)
            .apply()
        _serverConfig.value = VoiceServerConfig(
            liveKitUrl = cleanUrl.ifEmpty { BuildConfig.LIVEKIT_URL.trim() },
            tokenEndpoint = cleanEndpoint.ifEmpty { BuildConfig.LIVEKIT_TOKEN_ENDPOINT.trim() }
        )
    }

    override suspend fun connectRoom(
        roomId: String,
        userId: String,
        displayName: String,
        canPublish: Boolean
    ) {
        mutex.withLock {
            if (currentRoomId == roomId && activeRoom != null &&
                (_connectionState.value is VoiceConnectionState.Connected ||
                    _connectionState.value is VoiceConnectionState.Connecting)
            ) {
                return
            }

            disconnectInternal()
            currentRoomId = roomId

            val config = _serverConfig.value
            if (!config.isConfigured) {
                _connectionState.value = VoiceConnectionState.Unconfigured(
                    "Voice audio ready for LiveKit token server (set LIVEKIT_TOKEN_ENDPOINT in Secrets or Room Settings)."
                )
                return
            }

            _connectionState.value = VoiceConnectionState.Connecting(roomId)

            val creds = tokenClient.fetchJoinCredentials(
                config = config,
                roomId = roomId,
                userId = userId,
                displayName = displayName,
                canPublish = canPublish
            ).getOrElse { err ->
                if (err is CancellationException) throw err
                _connectionState.value = if (err is MissingVoiceEndpointException) {
                    VoiceConnectionState.Unconfigured(err.message ?: "LiveKit endpoint not configured")
                } else {
                    VoiceConnectionState.Error(err.message ?: "Unable to fetch LiveKit room token")
                }
                return
            }

            try {
                acquireVoiceAudioFocus()
                val room = LiveKit.create(
                    appContext = appContext,
                    options = RoomOptions(
                        adaptiveStream = true,
                        dynacast = true,
                        audioTrackCaptureDefaults = LocalAudioTrackOptions(
                            noiseSuppression = true,
                            echoCancellation = true,
                            autoGainControl = true
                        )
                    )
                )
                activeRoom = room
                observeRoomEvents(room, roomId, creds.serverUrl)

                room.connect(
                    url = creds.serverUrl,
                    token = creds.token,
                    options = ConnectOptions(autoSubscribe = true)
                )

                val shouldPublish = desiredSeated && !desiredMuted && hasMicPermission()
                runCatching { room.localParticipant.setMicrophoneEnabled(shouldPublish) }
                updateConnectedSnapshot(room, roomId, creds.serverUrl, shouldPublish)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "LiveKit connect failed for room=$roomId", e)
                disconnectInternal()
                _connectionState.value = VoiceConnectionState.Error(
                    e.message ?: "Voice server connection failed"
                )
            }
        }
    }

    override suspend fun syncMicrophone(isSeated: Boolean, isMuted: Boolean) {
        desiredSeated = isSeated
        desiredMuted = isMuted
        mutex.withLock {
            val room = activeRoom ?: return
            val roomId = currentRoomId ?: return
            val shouldPublish = isSeated && !isMuted && hasMicPermission()
            try {
                room.localParticipant.setMicrophoneEnabled(shouldPublish)
                val current = _connectionState.value
                if (current is VoiceConnectionState.Connected && current.roomId == roomId) {
                    _connectionState.value = current.copy(
                        participantCount = 1 + room.remoteParticipants.size,
                        isMicPublishing = shouldPublish
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Failed to update LiveKit mic publish=$shouldPublish", e)
            }
        }
    }

    override suspend fun disconnect() {
        mutex.withLock {
            disconnectInternal()
            _connectionState.value = VoiceConnectionState.Idle
        }
    }

    override fun release() {
        scope.launch {
            disconnect()
            scope.cancel()
        }
    }

    private fun observeRoomEvents(room: Room, roomId: String, serverUrl: String) {
        eventJob?.cancel()
        eventJob = scope.launch {
            room.events.collect { event ->
                when (event) {
                    is RoomEvent.Connected -> {
                        val publishing = desiredSeated && !desiredMuted && hasMicPermission()
                        updateConnectedSnapshot(room, roomId, serverUrl, publishing)
                    }
                    is RoomEvent.Reconnecting -> {
                        _connectionState.value = VoiceConnectionState.Reconnecting(roomId)
                    }
                    is RoomEvent.Reconnected -> {
                        val publishing = desiredSeated && !desiredMuted && hasMicPermission()
                        updateConnectedSnapshot(room, roomId, serverUrl, publishing)
                    }
                    is RoomEvent.Disconnected -> {
                        _activeSpeakers.value = emptySet()
                        if (currentRoomId == roomId) {
                            _connectionState.value = if (event.error != null) {
                                VoiceConnectionState.Error(event.error?.message ?: "Disconnected from voice server")
                            } else {
                                VoiceConnectionState.Idle
                            }
                        }
                    }
                    is RoomEvent.ParticipantConnected,
                    is RoomEvent.ParticipantDisconnected,
                    is RoomEvent.TrackMuted,
                    is RoomEvent.TrackUnmuted -> {
                        val cur = _connectionState.value
                        if (cur is VoiceConnectionState.Connected) {
                            _connectionState.value = cur.copy(
                                participantCount = 1 + room.remoteParticipants.size
                            )
                        }
                    }
                    is RoomEvent.ActiveSpeakersChanged -> {
                        _activeSpeakers.value = event.speakers
                            .mapNotNull { it.identity?.value }
                            .toSet()
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun updateConnectedSnapshot(
        room: Room,
        roomId: String,
        serverUrl: String,
        isMicPublishing: Boolean
    ) {
        _connectionState.value = VoiceConnectionState.Connected(
            roomId = roomId,
            serverUrl = serverUrl,
            participantCount = 1 + room.remoteParticipants.size,
            isMicPublishing = isMicPublishing
        )
    }

    private fun disconnectInternal() {
        eventJob?.cancel()
        eventJob = null
        currentRoomId = null
        _activeSpeakers.value = emptySet()
        runCatching { activeRoom?.disconnect() }
        runCatching { activeRoom?.release() }
        activeRoom = null
        releaseVoiceAudioFocus()
    }

    private fun hasMicPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

    private fun acquireVoiceAudioFocus() {
        val manager = audioManager ?: return
        if (savedAudioMode == null) savedAudioMode = manager.mode
        if (savedSpeakerphone == null) savedSpeakerphone = manager.isSpeakerphoneOn
        runCatching {
            manager.mode = AudioManager.MODE_IN_COMMUNICATION
            manager.isSpeakerphoneOn = true
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .build()
                audioFocusRequest = req
                manager.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                manager.requestAudioFocus(null, AudioManager.STREAM_VOICE_CALL, AudioManager.AUDIOFOCUS_GAIN)
            }
        }
    }

    private fun releaseVoiceAudioFocus() {
        val manager = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { manager.abandonAudioFocusRequest(it) }
                audioFocusRequest = null
            } else {
                @Suppress("DEPRECATION")
                manager.abandonAudioFocus(null)
            }
            savedAudioMode?.let { manager.mode = it }
            savedSpeakerphone?.let { manager.isSpeakerphoneOn = it }
        }
        savedAudioMode = null
        savedSpeakerphone = null
    }

    companion object {
        private const val TAG = "LiveKitVoiceManager"
        private const val PREFS_NAME = "ziku_voice_engine_prefs"
        private const val KEY_LIVEKIT_URL = "livekit_url"
        private const val KEY_TOKEN_ENDPOINT = "livekit_token_endpoint"
    }
}
