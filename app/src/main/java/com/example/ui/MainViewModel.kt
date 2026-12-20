package com.example.ui

import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DirectChat
import com.example.data.DirectMessage
import com.example.data.FamilyGroup
import com.example.data.GiftItem
import com.example.data.GreedySlot
import com.example.data.MedalSpec
import com.example.data.PublicProfile
import com.example.data.RocketTierSpec
import com.example.data.RoomMessage
import com.example.data.RoomSeat
import com.example.data.StoreItemSpec
import com.example.data.SupportTicket
import com.example.data.UserNotification
import com.example.data.UserPrivate
import com.example.data.VipTierSpec
import com.example.data.VoiceRoom
import com.example.data.WalletPackage
import com.example.data.WalletTransaction
import com.example.data.ZikuCatalog
import com.example.data.ZikuRepository
import com.example.data.ZikuRoomGameId
import com.example.data.formatIndianCoins
import com.example.voice.NoOpVoiceEngineController
import com.example.voice.VoiceConnectionState
import com.example.voice.VoiceEngineController
import com.example.voice.VoiceServerConfig
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.exp
import kotlin.random.Random

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class RocketLaunchEvent(
    val id: Long = System.currentTimeMillis(),
    val senderName: String,
    val giftName: String,
    val giftEmoji: String,
    val coins: Long,
    val recipientName: String,
    val tierLevel: Int = 0
)

data class GiftCelebrationEvent(
    val id: Long = System.nanoTime(),
    val gift: GiftItem,
    val senderName: String,
    val recipientName: String,
    val comboCount: Int
)

data class ActiveLuckyComboState(
    val gift: GiftItem,
    val recipientName: String,
    val comboCount: Int,
    val remainingMillis: Long
)

data class RoomEffectsSettings(
    val giftBannerStripEnabled: Boolean = true,
    val giftAnimationsEnabled: Boolean = true,
    val rocketEffectsEnabled: Boolean = true,
    val roomSoundsEnabled: Boolean = true
) {
    val anyVisualEffectEnabled: Boolean
        get() = giftBannerStripEnabled || giftAnimationsEnabled || rocketEffectsEnabled
}

data class GiftBannerStripEvent(
    val id: Long = System.nanoTime(),
    val senderName: String,
    val recipientName: String,
    val giftName: String,
    val giftEmoji: String,
    val coins: Long,
    val comboCount: Int = 1,
    val isRocket: Boolean = false
)

enum class RoomGameMode {
    LUCKY_FRUIT,
    GREEDY,
    ROCKET_CRASH
}

enum class GreedyPhase {
    BETTING,
    SPINNING,
    RESULT
}

data class GreedyGameState(
    val roundNumber: Int = 1,
    val remainingSeconds: Int = 30,
    val phase: GreedyPhase = GreedyPhase.BETTING,
    val bets: Map<String, Long> = emptyMap(),
    val selectedChip: Long = ZikuCatalog.greedyChipOptions.first(),
    val isAllInSelected: Boolean = false,
    val highlightedSlotIndex: Int = -1,
    val winningSlot: GreedySlot? = null,
    val lastWonCoins: Long = 0L,
    val lastLostCoins: Long = 0L,
    val todayWinCoins: Long = 0L,
    val totalWageredCoins: Long = 0L,
    val winStreak: Int = 0,
    val displayCoinsOverride: Long? = null,
    val recentHistory: List<GreedySlot> = listOf(
        ZikuCatalog.greedySlots[4],
        ZikuCatalog.greedySlots[4],
        ZikuCatalog.greedySlots[7],
        ZikuCatalog.greedySlots[5],
        ZikuCatalog.greedySlots[3],
        ZikuCatalog.greedySlots[0],
        ZikuCatalog.greedySlots[5],
        ZikuCatalog.greedySlots[1]
    )
) {
    fun effectiveAvailableCoins(firestoreCoins: Long): Long =
        displayCoinsOverride ?: (firestoreCoins - bets.values.sum()).coerceAtLeast(0L)
}

data class LuckyFruitGameState(
    val roundNumber: Int = 1,
    val remainingSeconds: Int = 30,
    val phase: GreedyPhase = GreedyPhase.BETTING,
    val bets: Map<String, Long> = emptyMap(),
    val selectedChip: Long = ZikuCatalog.greedyChipOptions.first(),
    val isAllInSelected: Boolean = false,
    val highlightedBoardKey: String = "",
    val winningSlot: GreedySlot? = null,
    val winningBonusLabel: String? = null,
    val lastWonCoins: Long = 0L,
    val lastLostCoins: Long = 0L,
    val todayWinCoins: Long = 0L,
    val totalWageredCoins: Long = 0L,
    val winStreak: Int = 0,
    val displayCoinsOverride: Long? = null,
    val recentHistory: List<GreedySlot> = listOf(
        ZikuCatalog.luckyFruitSlots[3],
        ZikuCatalog.luckyFruitSlots[4],
        ZikuCatalog.luckyFruitSlots[2],
        ZikuCatalog.luckyFruitSlots[2],
        ZikuCatalog.luckyFruitSlots[2],
        ZikuCatalog.luckyFruitSlots[6],
        ZikuCatalog.luckyFruitSlots[4],
        ZikuCatalog.luckyFruitSlots[1]
    )
) {
    fun effectiveAvailableCoins(firestoreCoins: Long): Long =
        displayCoinsOverride ?: (firestoreCoins - bets.values.sum()).coerceAtLeast(0L)
}

enum class CrashPhase {
    BETTING,
    FLYING,
    CRASHED
}

enum class CrashFlightMode(
    val label: String,
    val tag: String,
    val climbRate: Double,
    val minCrash: Double,
    val maxCap: Double
) {
    TURBO_BURST("Turbo Burst", "⚡ Fast 18x", 1.12, 1.03, 18.0),
    CLASSIC_ORBIT("Classic Orbit", "🚀 Orbit 50x", 0.88, 1.05, 50.0),
    HYPER_RISK("Hyper Risk", "🔥 Max 75x", 1.24, 1.02, 75.0)
}

data class RocketCrashState(
    val roundNumber: Int = 1,
    val remainingSeconds: Int = 10,
    val phase: CrashPhase = CrashPhase.BETTING,
    val betCoins: Long = 0L,
    val remainingBetCoins: Long = 0L,
    val selectedChip: Long = ZikuCatalog.greedyChipOptions.first(),
    val isAllInSelected: Boolean = false,
    val flightMode: CrashFlightMode = CrashFlightMode.CLASSIC_ORBIT,
    val autoCashout: Double? = null,
    val currentMultiplier: Double = 1.00,
    val crashTargetMultiplier: Double = 2.40,
    val cashedOutMultiplier: Double? = null,
    val halfCashedOutMultiplier: Double? = null,
    val halfWonCoins: Long = 0L,
    val wonCoins: Long = 0L,
    val lostCoins: Long = 0L,
    val lastRoundStake: Long = 0L,
    val winStreak: Int = 0,
    val bestMultiplier: Double = 1.00,
    val totalProfitCoins: Long = 0L,
    val displayCoinsOverride: Long? = null,
    val recentCrashes: List<Double> = listOf(1.42, 3.85, 1.18, 12.60, 2.34)
) {
    fun effectiveAvailableCoins(firestoreCoins: Long): Long =
        displayCoinsOverride ?: (firestoreCoins - betCoins).coerceAtLeast(0L)
}

internal fun generateRealisticCrashTarget(
    maxMultiplier: Double,
    roll: Double = Random.nextDouble(),
    jitter: Double = Random.nextDouble()
): Double = generateCrashTargetForMode(
    mode = if (maxMultiplier >= 70.0) CrashFlightMode.HYPER_RISK else CrashFlightMode.CLASSIC_ORBIT,
    maxMultiplier = maxMultiplier,
    roll = roll,
    jitter = jitter
)

internal fun generateCrashTargetForMode(
    mode: CrashFlightMode,
    maxMultiplier: Double = mode.maxCap,
    roll: Double = Random.nextDouble(),
    jitter: Double = Random.nextDouble()
): Double {
    val safeMax = maxMultiplier.coerceAtLeast(15.0)
    val clampedRoll = roll.coerceIn(0.0, 0.999999)
    val clampedJitter = jitter.coerceIn(0.0, 0.999999)
    val raw = when (mode) {
        CrashFlightMode.TURBO_BURST -> when {
            clampedRoll < 0.44 -> 1.03 + (clampedJitter * 1.12)
            clampedRoll < 0.82 -> 2.15 + (clampedJitter * 3.85)
            clampedRoll < 0.95 -> 6.00 + (clampedJitter * 6.00)
            else -> 12.01 + (clampedJitter * (safeMax - 12.01).coerceAtLeast(1.0))
        }
        CrashFlightMode.CLASSIC_ORBIT -> when {
            clampedRoll < 0.52 -> 1.05 + (clampedJitter * 1.30)
            clampedRoll < 0.80 -> 2.36 + (clampedJitter * 5.14)
            clampedRoll < 0.94 -> 7.51 + (clampedJitter * 12.49)
            else -> 20.01 + (clampedJitter * (safeMax - 20.01).coerceAtLeast(1.0))
        }
        CrashFlightMode.HYPER_RISK -> when {
            clampedRoll < 0.56 -> 1.02 + (clampedJitter * 1.48)
            clampedRoll < 0.78 -> 2.51 + (clampedJitter * 6.49)
            clampedRoll < 0.91 -> 9.01 + (clampedJitter * 16.00)
            else -> 25.01 + (clampedJitter * (safeMax - 25.01).coerceAtLeast(1.0))
        }
    }
    val minBound = if (mode == CrashFlightMode.CLASSIC_ORBIT) 1.05 else mode.minCrash
    return (kotlin.math.round(raw * 100.0) / 100.0).coerceIn(minBound, safeMax)
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: ZikuRepository,
    private val currentUserId: String,
    private val voiceEngine: VoiceEngineController = NoOpVoiceEngineController()
) : ViewModel() {

    val voiceConnectionState: StateFlow<VoiceConnectionState> = voiceEngine.connectionState
    val voiceActiveSpeakers: StateFlow<Set<String>> = voiceEngine.activeSpeakers
    val voiceServerConfig: StateFlow<VoiceServerConfig> = voiceEngine.serverConfig

    private val _selectedRoomId = MutableStateFlow<String?>(null)
    val selectedRoomId: StateFlow<String?> = _selectedRoomId.asStateFlow()

    private val _isRoomMinimized = MutableStateFlow(false)
    val isRoomMinimized: StateFlow<Boolean> = _isRoomMinimized.asStateFlow()

    private val _selectedChatId = MutableStateFlow<String?>(null)
    val selectedChatId: StateFlow<String?> = _selectedChatId.asStateFlow()

    private val _rocketEvent = MutableStateFlow<RocketLaunchEvent?>(null)
    val rocketEvent: StateFlow<RocketLaunchEvent?> = _rocketEvent.asStateFlow()

    private val _giftCelebration = MutableStateFlow<GiftCelebrationEvent?>(null)
    val giftCelebration: StateFlow<GiftCelebrationEvent?> = _giftCelebration.asStateFlow()

    private val _activeLuckyCombo = MutableStateFlow<ActiveLuckyComboState?>(null)
    val activeLuckyCombo: StateFlow<ActiveLuckyComboState?> = _activeLuckyCombo.asStateFlow()

    private val _roomEffectsSettings = MutableStateFlow(RoomEffectsSettings())
    val roomEffectsSettings: StateFlow<RoomEffectsSettings> = _roomEffectsSettings.asStateFlow()

    private val _giftBannerStripEvent = MutableStateFlow<GiftBannerStripEvent?>(null)
    val giftBannerStripEvent: StateFlow<GiftBannerStripEvent?> = _giftBannerStripEvent.asStateFlow()

    private val _selectedGameMode = MutableStateFlow(RoomGameMode.LUCKY_FRUIT)
    val selectedGameMode: StateFlow<RoomGameMode> = _selectedGameMode.asStateFlow()

    private val _luckyFruitState = MutableStateFlow(LuckyFruitGameState())
    val luckyFruitState: StateFlow<LuckyFruitGameState> = _luckyFruitState.asStateFlow()

    private val _greedyState = MutableStateFlow(GreedyGameState())
    val greedyState: StateFlow<GreedyGameState> = _greedyState.asStateFlow()

    private val _crashState = MutableStateFlow(RocketCrashState())
    val crashState: StateFlow<RocketCrashState> = _crashState.asStateFlow()

    private val _arcadeHubState = MutableStateFlow(ArcadeHubState())
    val arcadeHubState: StateFlow<ArcadeHubState> = _arcadeHubState.asStateFlow()

    private val _userSyncError = MutableStateFlow<String?>(null)
    val userSyncError: StateFlow<String?> = _userSyncError.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents = _toastEvents.asSharedFlow()

    private var luckyFruitLoopJob: Job? = null
    private var greedyLoopJob: Job? = null
    private var crashLoopJob: Job? = null
    private var hyperJetLoopJob: Job? = null
    private var banquetLoopJob: Job? = null
    private var cyberLoopJob: Job? = null
    private var safariLoopJob: Job? = null
    private var activeCrashSettlementJob: Job? = null
    private var activeJetSettlementJob: Job? = null
    private var comboExpiryJob: Job? = null
    @Volatile
    private var crashLaunchTrigger: CompletableDeferred<Unit>? = null
    @Volatile
    private var jetLaunchTrigger: CompletableDeferred<Unit>? = null
    @Volatile
    private var crashCrashedSkipTrigger: CompletableDeferred<Unit>? = null
    @Volatile
    private var jetCrashedSkipTrigger: CompletableDeferred<Unit>? = null
    @Volatile
    private var pendingAutoRebetCrashStake: Long = 0L
    @Volatile
    private var pendingAutoRebetJetStake: Long = 0L
    @Volatile
    private var luckyFruitSpinTrigger: CompletableDeferred<Unit>? = null
    @Volatile
    private var greedySpinTrigger: CompletableDeferred<Unit>? = null
    private val variantGreedySpinTriggers = java.util.concurrent.ConcurrentHashMap<ZikuRoomGameId, CompletableDeferred<Unit>>()
    private var crashCoinsAtFlightStart: Long = 0L
    private var jetCoinsAtFlightStart: Long = 0L
    private val inFlightGiftCoins = AtomicLong(0L)

    private fun <T> Flow<T>.toUiStateFlow(tag: String, fallbackMsg: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w("MainVM:$tag", fallbackMsg, root)
                emit(UiState.Error(root.message ?: fallbackMsg))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val userState: StateFlow<UiState<UserPrivate?>> =
        repository.observeUserPrivate().toUiStateFlow("User", "Failed to load profile")

    val roomsState: StateFlow<UiState<List<VoiceRoom>>> =
        repository.observeActiveRooms().toUiStateFlow("Rooms", "Failed to load rooms")

    val searchableProfilesState: StateFlow<UiState<List<PublicProfile>>> =
        repository.observeSearchableProfiles().toUiStateFlow("Profiles", "Failed to load directory")

    val directChatsState: StateFlow<UiState<List<DirectChat>>> =
        repository.observeDirectChats().toUiStateFlow("Chats", "Failed to load chats")

    val notificationsState: StateFlow<UiState<List<UserNotification>>> =
        repository.observeNotifications().toUiStateFlow("Notifs", "Failed to load notifications")

    val supportTicketsState: StateFlow<UiState<List<SupportTicket>>> =
        repository.observeSupportTickets().toUiStateFlow("Support", "Failed to load tickets")

    val transactionsState: StateFlow<UiState<List<WalletTransaction>>> =
        repository.observeTransactions().toUiStateFlow("Tx", "Failed to load transactions")

    val familiesState: StateFlow<UiState<List<FamilyGroup>>> =
        repository.observeFamilies().toUiStateFlow("Families", "Failed to load families")

    val activeRoomState: StateFlow<UiState<VoiceRoom?>> =
        _selectedRoomId.flatMapLatest { roomId ->
            if (roomId == null) flowOf(null) else repository.observeRoom(roomId)
        }.toUiStateFlow("ActiveRoom", "Failed to observe room")

    val activeRoomSeatsState: StateFlow<UiState<List<RoomSeat>>> =
        _selectedRoomId.flatMapLatest { roomId ->
            if (roomId == null) flowOf(emptyList()) else repository.observeRoomSeats(roomId)
        }.toUiStateFlow("RoomSeats", "Failed to observe seats")

    val activeRoomMessagesState: StateFlow<UiState<List<RoomMessage>>> =
        _selectedRoomId.flatMapLatest { roomId ->
            if (roomId == null) flowOf(emptyList()) else repository.observeRoomMessages(roomId)
        }.toUiStateFlow("RoomMsgs", "Failed to observe chat")

    val activeDirectMessagesState: StateFlow<UiState<List<DirectMessage>>> =
        _selectedChatId.flatMapLatest { chatId ->
            if (chatId == null) flowOf(emptyList()) else repository.observeDirectMessages(chatId)
        }.toUiStateFlow("DirectMsgs", "Failed to observe messages")

    init {
        viewModelScope.launch {
            combine(
                _selectedRoomId,
                activeRoomSeatsState
            ) { roomId, seatsUi ->
                if (roomId == null) {
                    false to true
                } else {
                    val seats = (seatsUi as? UiState.Success)?.data
                    val mySeat = seats?.firstOrNull { it.occupantUid == currentUserId }
                    (mySeat != null) to (mySeat?.muted ?: true)
                }
            }
                .distinctUntilChanged()
                .collect { (isSeated, isMuted) ->
                    voiceEngine.syncMicrophone(isSeated = isSeated, isMuted = isMuted)
                }
        }
    }

    fun ensureUserInitialized(firebaseUser: FirebaseUser) {
        if (firebaseUser.uid != currentUserId) return
        viewModelScope.launch {
            _userSyncError.value = null
            var lastError: Throwable? = null
            repeat(3) { attempt ->
                val result = repository.ensureUserInitialized(firebaseUser)
                if (result.isSuccess) {
                    _userSyncError.value = null
                    return@launch
                }
                lastError = result.exceptionOrNull()
                if (attempt < 2) delay(700L * (attempt + 1))
            }
            val msg = lastError?.message ?: "Account sync failed"
            _userSyncError.value = msg
            _toastEvents.tryEmit(msg)
        }
    }

    fun selectGameMode(mode: RoomGameMode) {
        _selectedGameMode.value = mode
    }

    fun enterRoom(roomId: String) {
        _isRoomMinimized.value = false
        if (_selectedRoomId.value == roomId &&
            luckyFruitLoopJob?.isActive == true &&
            greedyLoopJob?.isActive == true &&
            crashLoopJob?.isActive == true
        ) return
        _selectedRoomId.value = roomId
        viewModelScope.launch {
            repository.ensureTwelveSeatsIfHost(roomId)
        }
        viewModelScope.launch {
            val loadedUser = (userState.value as? UiState.Success)?.data
                ?: userState.map { (it as? UiState.Success)?.data }.firstOrNull { it != null }
            if (_selectedRoomId.value == roomId) {
                val displayName = loadedUser?.displayName?.ifBlank { null }
                    ?: "Ziku ${loadedUser?.zikuId ?: currentUserId.take(6)}"
                voiceEngine.connectRoom(
                    roomId = roomId,
                    userId = currentUserId,
                    displayName = displayName,
                    canPublish = true
                )
            }
        }
        startLuckyFruitLoop(roomId)
        startGreedyLoop(roomId)
        startCrashLoop(roomId)
        startHyperJetLoop(roomId)
        banquetLoopJob?.cancel()
        banquetLoopJob = startVariantGreedyLoop(roomId, ZikuRoomGameId.GREEDY_BANQUET, ZikuCatalog.banquetGreedySlots, 24)
        cyberLoopJob?.cancel()
        cyberLoopJob = startVariantGreedyLoop(roomId, ZikuRoomGameId.GREEDY_CYBER, ZikuCatalog.cyberGreedySlots, 18)
        safariLoopJob?.cancel()
        safariLoopJob = startVariantGreedyLoop(roomId, ZikuRoomGameId.GREEDY_SAFARI, ZikuCatalog.safariGreedySlots, 12)
    }

    fun minimizeRoom() {
        if (_selectedRoomId.value != null) {
            _isRoomMinimized.value = true
        }
    }

    fun maximizeRoom() {
        if (_selectedRoomId.value != null) {
            _isRoomMinimized.value = false
        }
    }

    fun leaveRoom() {
        val leavingRoomId = _selectedRoomId.value
        _isRoomMinimized.value = false
        comboExpiryJob?.cancel()
        comboExpiryJob = null
        _activeLuckyCombo.value = null
        _giftCelebration.value = null
        _giftBannerStripEvent.value = null
        luckyFruitLoopJob?.cancel()
        luckyFruitLoopJob = null
        greedyLoopJob?.cancel()
        greedyLoopJob = null
        crashLoopJob?.cancel()
        crashLoopJob = null
        hyperJetLoopJob?.cancel()
        hyperJetLoopJob = null
        banquetLoopJob?.cancel()
        banquetLoopJob = null
        cyberLoopJob?.cancel()
        cyberLoopJob = null
        safariLoopJob?.cancel()
        safariLoopJob = null
        _arcadeHubState.value = ArcadeHubState()
        _luckyFruitState.update {
            it.copy(
                bets = emptyMap(),
                phase = GreedyPhase.BETTING,
                remainingSeconds = 30,
                highlightedBoardKey = "",
                winningSlot = null,
                winningBonusLabel = null,
                lastWonCoins = 0L,
                lastLostCoins = 0L,
                displayCoinsOverride = null
            )
        }
        _greedyState.update {
            it.copy(
                bets = emptyMap(),
                phase = GreedyPhase.BETTING,
                remainingSeconds = 30,
                highlightedSlotIndex = -1,
                winningSlot = null,
                lastWonCoins = 0L,
                lastLostCoins = 0L,
                displayCoinsOverride = null
            )
        }
        _crashState.update {
            it.copy(
                betCoins = 0L,
                phase = CrashPhase.BETTING,
                remainingSeconds = 10,
                currentMultiplier = 1.00,
                cashedOutMultiplier = null,
                wonCoins = 0L,
                lostCoins = 0L,
                displayCoinsOverride = null
            )
        }
        _selectedRoomId.value = null
        viewModelScope.launch {
            if (leavingRoomId != null) {
                repository.vacateMySeats(leavingRoomId)
            }
            voiceEngine.disconnect()
        }
    }

    fun openDirectChatScreen(chatId: String?) {
        _selectedChatId.value = chatId
    }

    fun createRoom(user: UserPrivate, title: String, country: String, category: String) {
        viewModelScope.launch {
            repository.createRoom(user, title, country, category)
                .onSuccess { roomId ->
                    _toastEvents.tryEmit("Room created! Entering party...")
                    enterRoom(roomId)
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Failed to create room") }
        }
    }

    fun toggleSeat(roomId: String, seat: RoomSeat, user: UserPrivate) {
        viewModelScope.launch {
            repository.toggleSeatOccupancy(roomId, seat, user)
                .onFailure { _toastEvents.tryEmit(it.message ?: "Seat update failed") }
        }
    }

    fun toggleMicMute(roomId: String, seat: RoomSeat) {
        viewModelScope.launch {
            repository.toggleSeatMute(roomId, seat)
                .onFailure { _toastEvents.tryEmit(it.message ?: "Mic toggle failed") }
        }
    }

    fun toggleSeatLock(roomId: String, seatIndex: Int) {
        viewModelScope.launch {
            repository.toggleSeatLock(roomId, seatIndex)
                .onSuccess { locked ->
                    _toastEvents.tryEmit(
                        if (locked) "Seat #${seatIndex + 1} locked by host."
                        else "Seat #${seatIndex + 1} unlocked."
                    )
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Seat lock failed") }
        }
    }

    fun hostSetSeatMuted(roomId: String, seatIndex: Int, muted: Boolean) {
        viewModelScope.launch {
            repository.hostSetSeatMuted(roomId, seatIndex, muted)
                .onSuccess {
                    _toastEvents.tryEmit(
                        if (muted) "Muted Seat #${seatIndex + 1}."
                        else "Unmuted Seat #${seatIndex + 1}."
                    )
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Seat mute update failed") }
        }
    }

    fun kickSeatOccupant(roomId: String, seatIndex: Int) {
        viewModelScope.launch {
            repository.kickSeatOccupant(roomId, seatIndex)
                .onSuccess { _toastEvents.tryEmit("Removed participant from Seat #${seatIndex + 1}.") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not remove participant") }
        }
    }

    fun updateVoiceServerConfig(liveKitUrl: String, tokenEndpoint: String, user: UserPrivate) {
        voiceEngine.updateServerConfig(liveKitUrl, tokenEndpoint)
        val roomId = _selectedRoomId.value
        if (roomId != null) {
            viewModelScope.launch {
                voiceEngine.disconnect()
                voiceEngine.connectRoom(
                    roomId = roomId,
                    userId = currentUserId,
                    displayName = user.displayName.ifBlank { "Ziku ${user.zikuId}" },
                    canPublish = true
                )
            }
        }
        _toastEvents.tryEmit(
            if (tokenEndpoint.trim().isNotEmpty()) "Voice server saved & reconnecting..."
            else "Custom voice endpoint cleared."
        )
    }

    fun retryVoiceConnection(user: UserPrivate) {
        val roomId = _selectedRoomId.value ?: return
        viewModelScope.launch {
            voiceEngine.disconnect()
            voiceEngine.connectRoom(
                roomId = roomId,
                userId = currentUserId,
                displayName = user.displayName.ifBlank { "Ziku ${user.zikuId}" },
                canPublish = true
            )
        }
    }

    fun sendRoomChat(roomId: String, user: UserPrivate, text: String) {
        viewModelScope.launch {
            repository.sendRoomChatMessage(roomId, user, text)
                .onFailure { _toastEvents.tryEmit(it.message ?: "Failed to send message") }
        }
    }

    private fun activeLuckyFruitHold(): Long = _luckyFruitState.value.let {
        if (it.phase == GreedyPhase.BETTING || it.phase == GreedyPhase.SPINNING) it.bets.values.sum() else 0L
    }

    private fun activeGreedyHold(): Long = _greedyState.value.let {
        if (it.phase == GreedyPhase.BETTING || it.phase == GreedyPhase.SPINNING) it.bets.values.sum() else 0L
    }

    private fun activeCrashHold(): Long = _crashState.value.let {
        when {
            it.phase == CrashPhase.BETTING -> it.betCoins
            it.phase == CrashPhase.FLYING && it.cashedOutMultiplier == null ->
                it.remainingBetCoins.takeIf { rem -> rem > 0L || it.halfCashedOutMultiplier != null }
                    ?: it.betCoins
            else -> 0L
        }
    }

    private fun activeArcadeHold(): Long = _arcadeHubState.value.pendingHoldCoins()

    fun sendGift(
        roomId: String,
        room: VoiceRoom,
        user: UserPrivate,
        gift: GiftItem,
        recipientName: String
    ) {
        val totalHold = activeLuckyFruitHold() + activeGreedyHold() + activeCrashHold() + activeArcadeHold() + inFlightGiftCoins.get()
        if ((user.coins - totalHold) < gift.coins) {
            comboExpiryJob?.cancel()
            _activeLuckyCombo.value = null
            _toastEvents.tryEmit("Coins finished! Recharge in Wallet or claim Daily Task.")
            return
        }

        val nextCombo = if (gift.isCombo) {
            val prev = _activeLuckyCombo.value
            if (prev != null && prev.gift.id == gift.id && prev.recipientName == recipientName) {
                prev.comboCount + 1
            } else 1
        } else 1

        if (gift.isCombo) {
            startOrRefreshComboTimer(gift, recipientName, nextCombo)
        }

        inFlightGiftCoins.addAndGet(gift.coins)
        viewModelScope.launch {
            try {
                repository.sendRoomGift(roomId, room, user, gift, recipientName, nextCombo)
                    .onSuccess { launchedRocket ->
                        val effects = _roomEffectsSettings.value
                        if (effects.giftBannerStripEnabled) {
                            _giftBannerStripEvent.value = GiftBannerStripEvent(
                                senderName = user.displayName,
                                recipientName = recipientName,
                                giftName = gift.name,
                                giftEmoji = gift.emoji,
                                coins = gift.coins,
                                comboCount = nextCombo,
                                isRocket = launchedRocket || gift.triggersRocket
                            )
                        }
                        if (launchedRocket || gift.triggersRocket) {
                            if (effects.rocketEffectsEnabled) {
                                _rocketEvent.value = RocketLaunchEvent(
                                    senderName = user.displayName,
                                    giftName = gift.name,
                                    giftEmoji = gift.emoji,
                                    coins = gift.coins,
                                    recipientName = recipientName,
                                    tierLevel = room.rocketTier
                                )
                            } else {
                                _toastEvents.tryEmit("🚀 ${gift.name} sent to $recipientName!")
                            }
                        } else if (effects.giftAnimationsEnabled) {
                            _giftCelebration.value = GiftCelebrationEvent(
                                gift = gift,
                                senderName = user.displayName,
                                recipientName = recipientName,
                                comboCount = nextCombo
                            )
                        } else if (!effects.giftBannerStripEnabled) {
                            _toastEvents.tryEmit("${gift.emoji} Sent ${gift.name} to $recipientName")
                        }
                    }
                    .onFailure {
                        if (gift.isCombo) _activeLuckyCombo.value = null
                        _toastEvents.tryEmit(it.message ?: "Could not send gift")
                    }
            } finally {
                inFlightGiftCoins.addAndGet(-gift.coins)
            }
        }
    }

    private fun startOrRefreshComboTimer(gift: GiftItem, recipientName: String, comboCount: Int) {
        comboExpiryJob?.cancel()
        val durationMs = 5_000L
        val endElapsed = SystemClock.elapsedRealtime() + durationMs
        _activeLuckyCombo.value = ActiveLuckyComboState(gift, recipientName, comboCount, durationMs)
        comboExpiryJob = viewModelScope.launch {
            while (isActive) {
                val left = endElapsed - SystemClock.elapsedRealtime()
                if (left <= 0L) {
                    _activeLuckyCombo.value = null
                    break
                }
                _activeLuckyCombo.update { cur ->
                    cur?.copy(remainingMillis = left)
                }
                delay(minOf(left, 80L))
            }
        }
    }

    fun clearGiftCelebration() {
        _giftCelebration.value = null
    }

    fun clearGiftBannerStrip() {
        _giftBannerStripEvent.value = null
    }

    fun toggleGiftBannerStrip() {
        _roomEffectsSettings.update { cur ->
            val next = !cur.giftBannerStripEnabled
            if (!next) _giftBannerStripEvent.value = null
            cur.copy(giftBannerStripEnabled = next)
        }
    }

    fun toggleGiftAnimations() {
        _roomEffectsSettings.update { cur ->
            val next = !cur.giftAnimationsEnabled
            if (!next) _giftCelebration.value = null
            cur.copy(giftAnimationsEnabled = next)
        }
    }

    fun toggleRocketEffects() {
        _roomEffectsSettings.update { cur ->
            val next = !cur.rocketEffectsEnabled
            if (!next) _rocketEvent.value = null
            cur.copy(rocketEffectsEnabled = next)
        }
    }

    fun toggleRoomSounds() {
        _roomEffectsSettings.update { cur ->
            cur.copy(roomSoundsEnabled = !cur.roomSoundsEnabled)
        }
    }

    fun setAllEffectsEnabled(enabled: Boolean) {
        if (!enabled) {
            _giftBannerStripEvent.value = null
            _giftCelebration.value = null
            _rocketEvent.value = null
        }
        _roomEffectsSettings.update {
            it.copy(
                giftBannerStripEnabled = enabled,
                giftAnimationsEnabled = enabled,
                rocketEffectsEnabled = enabled
            )
        }
    }

    fun triggerManualRocketLaunch(roomId: String, room: VoiceRoom, user: UserPrivate) {
        val rocketGift = ZikuCatalog.gifts.firstOrNull { it.id == "rocket" }
            ?: GiftItem("rocket", "Ziku Rocket", "🚀", 500_000L, 100L, true)
        sendGift(roomId, room, user, rocketGift, room.hostName)
    }

    fun clearRocketEvent() {
        _rocketEvent.value = null
    }

    fun selectLuckyFruitChip(amount: Long, isAllIn: Boolean = false) {
        _luckyFruitState.update {
            it.copy(
                selectedChip = if (isAllIn) it.selectedChip else amount,
                isAllInSelected = isAllIn
            )
        }
    }

    fun placeLuckyFruitBet(slot: GreedySlot, user: UserPrivate) {
        val state = _luckyFruitState.value
        if (state.phase != GreedyPhase.BETTING || state.remainingSeconds <= 0) {
            _toastEvents.tryEmit("Betting closed! Spinning now...")
            return
        }
        val otherHold = activeGreedyHold() + activeCrashHold() + activeArcadeHold()
        val available = (state.effectiveAvailableCoins(user.coins) - otherHold).coerceAtLeast(0L)
        val stake = if (state.isAllInSelected) available else state.selectedChip
        if (stake <= 0L || available < stake) {
            _toastEvents.tryEmit("Insufficient coins (${formatIndianCoins(available)})! Recharge in Wallet.")
            return
        }
        _luckyFruitState.update { current ->
            if (current.phase != GreedyPhase.BETTING || current.remainingSeconds <= 0) {
                current
            } else {
                val curAvailable = (current.effectiveAvailableCoins(user.coins) - activeGreedyHold() - activeCrashHold() - activeArcadeHold()).coerceAtLeast(0L)
                val curStake = if (current.isAllInSelected) curAvailable else current.selectedChip
                if (curStake <= 0L || curAvailable < curStake) {
                    current
                } else {
                    val updatedBets = current.bets.toMutableMap()
                    updatedBets[slot.id] = (updatedBets[slot.id] ?: 0L) + curStake
                    current.copy(bets = updatedBets)
                }
            }
        }
    }

    fun doubleLuckyFruitBets(user: UserPrivate) {
        val state = _luckyFruitState.value
        if (state.phase != GreedyPhase.BETTING || state.remainingSeconds <= 0) return
        val totalCurrent = state.bets.values.sum()
        if (totalCurrent <= 0L) return
        val available = (state.effectiveAvailableCoins(user.coins) - activeGreedyHold() - activeCrashHold() - activeArcadeHold()).coerceAtLeast(0L)
        if (available < totalCurrent) {
            _toastEvents.tryEmit("Need ${formatIndianCoins(totalCurrent)} more coins to 2x!")
            return
        }
        _luckyFruitState.update { current ->
            if (current.phase != GreedyPhase.BETTING) current
            else current.copy(bets = current.bets.mapValues { (_, v) -> v * 2L })
        }
    }

    fun clearLuckyFruitBets() {
        _luckyFruitState.update { current ->
            if (current.phase != GreedyPhase.BETTING || current.bets.isEmpty()) current
            else current.copy(bets = emptyMap())
        }
    }

    fun selectGreedyChip(amount: Long, isAllIn: Boolean = false) {
        _greedyState.update {
            it.copy(
                selectedChip = if (isAllIn) it.selectedChip else amount,
                isAllInSelected = isAllIn
            )
        }
    }

    fun placeGreedyBet(slot: GreedySlot, user: UserPrivate) {
        val state = _greedyState.value
        if (state.phase != GreedyPhase.BETTING || state.remainingSeconds <= 0) {
            _toastEvents.tryEmit("Betting closed! Spinning now...")
            return
        }
        val otherHold = activeLuckyFruitHold() + activeCrashHold() + activeArcadeHold()
        val available = (state.effectiveAvailableCoins(user.coins) - otherHold).coerceAtLeast(0L)
        val stake = if (state.isAllInSelected) available else state.selectedChip
        if (stake <= 0L || available < stake) {
            _toastEvents.tryEmit("Insufficient coins (${formatIndianCoins(available)})! Recharge in Wallet.")
            return
        }
        _greedyState.update { current ->
            if (current.phase != GreedyPhase.BETTING || current.remainingSeconds <= 0) {
                current
            } else {
                val curAvailable = (current.effectiveAvailableCoins(user.coins) - activeLuckyFruitHold() - activeCrashHold() - activeArcadeHold()).coerceAtLeast(0L)
                val curStake = if (current.isAllInSelected) curAvailable else current.selectedChip
                if (curStake <= 0L || curAvailable < curStake) {
                    current
                } else {
                    val updatedBets = current.bets.toMutableMap()
                    updatedBets[slot.id] = (updatedBets[slot.id] ?: 0L) + curStake
                    current.copy(bets = updatedBets)
                }
            }
        }
    }

    fun placeGreedyFruitBasketBet(user: UserPrivate) {
        val state = _greedyState.value
        if (state.phase != GreedyPhase.BETTING || state.remainingSeconds <= 0) return
        val x5Fruits = ZikuCatalog.greedySlots.filter { it.multiplier == 5 }
        val otherHold = activeLuckyFruitHold() + activeCrashHold() + activeArcadeHold()
        val available = (state.effectiveAvailableCoins(user.coins) - otherHold).coerceAtLeast(0L)
        val perSlot = if (state.isAllInSelected) (available / x5Fruits.size) else state.selectedChip
        val totalNeeded = perSlot * x5Fruits.size
        if (perSlot <= 0L || available < totalNeeded) {
            _toastEvents.tryEmit("Need ${formatIndianCoins(totalNeeded)} coins to bet all 4 Fruits!")
            return
        }
        _greedyState.update { current ->
            if (current.phase != GreedyPhase.BETTING || current.remainingSeconds <= 0) current
            else {
                val updated = current.bets.toMutableMap()
                x5Fruits.forEach { slot -> updated[slot.id] = (updated[slot.id] ?: 0L) + perSlot }
                current.copy(bets = updated)
            }
        }
    }

    fun doubleGreedyBets(user: UserPrivate) {
        val state = _greedyState.value
        if (state.phase != GreedyPhase.BETTING || state.remainingSeconds <= 0) return
        val totalCurrent = state.bets.values.sum()
        if (totalCurrent <= 0L) return
        val available = (state.effectiveAvailableCoins(user.coins) - activeLuckyFruitHold() - activeCrashHold() - activeArcadeHold()).coerceAtLeast(0L)
        if (available < totalCurrent) {
            _toastEvents.tryEmit("Need ${formatIndianCoins(totalCurrent)} more coins to 2x!")
            return
        }
        _greedyState.update { current ->
            if (current.phase != GreedyPhase.BETTING) current
            else current.copy(bets = current.bets.mapValues { (_, v) -> v * 2L })
        }
    }

    fun clearGreedyBets() {
        _greedyState.update { current ->
            if (current.phase != GreedyPhase.BETTING || current.bets.isEmpty()) current
            else current.copy(bets = emptyMap())
        }
    }

    fun selectCrashChip(amount: Long, isAllIn: Boolean = false) {
        _crashState.update {
            it.copy(
                selectedChip = if (isAllIn) it.selectedChip else amount,
                isAllInSelected = isAllIn
            )
        }
    }

    fun selectCrashAutoCashout(targetMultiplier: Double?) {
        _crashState.update { it.copy(autoCashout = targetMultiplier) }
    }

    fun placeCrashBet(user: UserPrivate) {
        val state = _crashState.value
        if (state.phase != CrashPhase.BETTING || state.remainingSeconds <= 0) {
            _toastEvents.tryEmit("Flight in progress! Wait for crash reset.")
            return
        }
        val otherHold = activeLuckyFruitHold() + activeGreedyHold() + activeArcadeHold()
        val available = (state.effectiveAvailableCoins(user.coins) - otherHold).coerceAtLeast(0L)
        val stake = if (state.isAllInSelected) available else state.selectedChip
        if (stake <= 0L || available < stake) {
            _toastEvents.tryEmit("Insufficient coins (${formatIndianCoins(available)})! Recharge in Wallet.")
            return
        }
        var betAccepted = false
        _crashState.update { current ->
            if (current.phase != CrashPhase.BETTING || current.remainingSeconds <= 0) {
                current
            } else {
                val curAvailable = (current.effectiveAvailableCoins(user.coins) - activeLuckyFruitHold() - activeGreedyHold() - activeArcadeHold()).coerceAtLeast(0L)
                val curStake = if (current.isAllInSelected) curAvailable else current.selectedChip
                if (curStake <= 0L || curAvailable < curStake) {
                    current
                } else {
                    betAccepted = true
                    val updatedTotal = current.betCoins + curStake
                    current.copy(betCoins = updatedTotal, remainingBetCoins = updatedTotal)
                }
            }
        }
        if (betAccepted) {
            crashLaunchTrigger?.complete(Unit)
        }
    }

    fun doubleCrashBet(user: UserPrivate) {
        val state = _crashState.value
        if (state.phase != CrashPhase.BETTING || state.remainingSeconds <= 0) return
        val available = (state.effectiveAvailableCoins(user.coins) - activeLuckyFruitHold() - activeGreedyHold() - activeArcadeHold()).coerceAtLeast(0L)
        if (state.betCoins > 0L) {
            if (available < state.betCoins) {
                _toastEvents.tryEmit("Need ${formatIndianCoins(state.betCoins)} more coins to 2x!")
                return
            }
            _crashState.update { current ->
                if (current.phase != CrashPhase.BETTING) current
                else current.copy(betCoins = current.betCoins * 2L, remainingBetCoins = current.betCoins * 2L)
            }
        } else {
            val doubledChip = (state.selectedChip * 2L).coerceAtMost(available)
            if (doubledChip <= state.selectedChip) {
                _toastEvents.tryEmit("Insufficient coins (${formatIndianCoins(available)}) to double!")
                return
            }
            _crashState.update { current ->
                if (current.phase != CrashPhase.BETTING) current
                else current.copy(selectedChip = doubledChip, isAllInSelected = false)
            }
        }
    }

    fun clearCrashBet() {
        _crashState.update { current ->
            if (current.phase != CrashPhase.BETTING) current
            else if (current.betCoins > 0L) current.copy(betCoins = 0L, remainingBetCoins = 0L)
            else current.copy(
                selectedChip = ZikuCatalog.greedyChipOptions.first(),
                isAllInSelected = false
            )
        }
    }

    fun cashOutCrash() {
        val roomId = _selectedRoomId.value ?: return
        val state = _crashState.value
        if (state.phase != CrashPhase.FLYING || state.betCoins <= 0L || state.cashedOutMultiplier != null) return
        performCrashCashOut(roomId, state.currentMultiplier)
    }

    private fun performCrashHalfCashOut(roomId: String) {
        val locked = _crashState.value
        val activeStake = locked.remainingBetCoins.takeIf { it > 0L } ?: locked.betCoins
        if (locked.phase != CrashPhase.FLYING ||
            activeStake < 2L ||
            locked.halfCashedOutMultiplier != null ||
            locked.cashedOutMultiplier != null
        ) return

        val safeMult = locked.currentMultiplier.coerceAtLeast(1.00)
        val halfStake = activeStake / 2L
        val restStake = activeStake - halfStake
        val halfPayout = (halfStake * safeMult).toLong().coerceAtLeast(halfStake)
        val player = (userState.value as? UiState.Success)?.data
        val newDisplay = (crashCoinsAtFlightStart - locked.betCoins + halfPayout).coerceAtLeast(0L)

        _crashState.update { cur ->
            if (cur.phase != CrashPhase.FLYING || cur.halfCashedOutMultiplier != null || cur.cashedOutMultiplier != null) cur
            else cur.copy(
                remainingBetCoins = restStake,
                halfCashedOutMultiplier = safeMult,
                halfWonCoins = halfPayout,
                wonCoins = halfPayout,
                bestMultiplier = maxOf(cur.bestMultiplier, safeMult),
                displayCoinsOverride = newDisplay
            )
        }

        val prevJob = activeCrashSettlementJob
        activeCrashSettlementJob = viewModelScope.launch {
            prevJob?.join()
            repository.settleCrashRound(
                roomId = roomId,
                betCoins = halfStake,
                wonCoins = halfPayout,
                cashoutMultiplier = safeMult,
                crashMultiplier = locked.crashTargetMultiplier,
                userName = player?.displayName ?: "Ziku Player",
                zikuId = player?.zikuId ?: "",
                vipLevel = player?.vipLevel ?: 0,
                svipLevel = player?.svipLevel ?: 0
            )
        }

        _toastEvents.tryEmit(
            "⚡ Locked 50% @ ${String.format(java.util.Locale.US, "%.2f", safeMult)}x (+${formatIndianCoins(halfPayout)}) • 50% still flying!"
        )
    }

    private fun performCrashCashOut(roomId: String, multiplier: Double) {
        val lockedState = _crashState.value
        val remainingStake = if (lockedState.halfCashedOutMultiplier != null) {
            lockedState.remainingBetCoins
        } else {
            lockedState.betCoins
        }
        if (lockedState.phase != CrashPhase.FLYING || remainingStake <= 0L || lockedState.cashedOutMultiplier != null) {
            return
        }
        val safeMult = multiplier.coerceAtLeast(1.00)
        val payoutForRemaining = (remainingStake * safeMult).toLong().coerceAtLeast(remainingStake)
        val totalWon = lockedState.halfWonCoins + payoutForRemaining
        val netProfit = totalWon - lockedState.betCoins
        val player = (userState.value as? UiState.Success)?.data
        val newDisplayCoins = (crashCoinsAtFlightStart - lockedState.betCoins + totalWon).coerceAtLeast(0L)

        _crashState.update { current ->
            if (current.phase != CrashPhase.FLYING || current.cashedOutMultiplier != null) current
            else current.copy(
                remainingBetCoins = 0L,
                cashedOutMultiplier = safeMult,
                wonCoins = totalWon,
                winStreak = current.winStreak + 1,
                bestMultiplier = maxOf(current.bestMultiplier, safeMult),
                totalProfitCoins = current.totalProfitCoins + netProfit,
                displayCoinsOverride = newDisplayCoins
            )
        }

        val prevJob = activeCrashSettlementJob
        activeCrashSettlementJob = viewModelScope.launch {
            prevJob?.join()
            repository.settleCrashRound(
                roomId = roomId,
                betCoins = remainingStake,
                wonCoins = payoutForRemaining,
                cashoutMultiplier = safeMult,
                crashMultiplier = lockedState.crashTargetMultiplier,
                userName = player?.displayName ?: "Ziku Player",
                zikuId = player?.zikuId ?: "",
                vipLevel = player?.vipLevel ?: 0,
                svipLevel = player?.svipLevel ?: 0
            )
        }

        _toastEvents.tryEmit(
            "🚀 Cashed out at ${String.format(java.util.Locale.US, "%.2f", safeMult)}x -> +${formatIndianCoins(totalWon)} Coins!"
        )
    }

    private fun requestInstantRebetCrash(isHyperJet: Boolean, user: UserPrivate) {
        if (isHyperJet) {
            val st = _arcadeHubState.value.hyperJet
            val stake = st.lastRoundStake.takeIf { it > 0L } ?: st.selectedChip
            val avail = (user.coins - activeLuckyFruitHold() - activeGreedyHold() - activeCrashHold() - (_arcadeHubState.value.pendingHoldCoins())).coerceAtLeast(0L)
            if (stake <= 0L || avail < stake) {
                _toastEvents.tryEmit("Insufficient coins (${formatIndianCoins(avail)}) for Re-Bet!")
                return
            }
            pendingAutoRebetJetStake = stake
            jetCrashedSkipTrigger?.complete(Unit)
        } else {
            val st = _crashState.value
            val stake = st.lastRoundStake.takeIf { it > 0L } ?: st.selectedChip
            val avail = (user.coins - activeLuckyFruitHold() - activeGreedyHold() - activeArcadeHold()).coerceAtLeast(0L)
            if (stake <= 0L || avail < stake) {
                _toastEvents.tryEmit("Insufficient coins (${formatIndianCoins(avail)}) for Re-Bet!")
                return
            }
            pendingAutoRebetCrashStake = stake
            crashCrashedSkipTrigger?.complete(Unit)
        }
    }

    private fun startLuckyFruitLoop(roomId: String) {
        luckyFruitLoopJob?.cancel()
        luckyFruitLoopJob = viewModelScope.launch {
            val boardCycle = listOf("orange", "lemon", "grapes", "cherry", "super_lucky", "apple", "watermelon", "mango", "strawberry", "lucky")
            while (isActive && _selectedRoomId.value == roomId) {
                val spinTrigger = CompletableDeferred<Unit>()
                luckyFruitSpinTrigger = spinTrigger

                _luckyFruitState.update {
                    it.copy(
                        remainingSeconds = 30,
                        phase = GreedyPhase.BETTING,
                        bets = emptyMap(),
                        highlightedBoardKey = "",
                        winningSlot = null,
                        winningBonusLabel = null,
                        lastWonCoins = 0L,
                        lastLostCoins = 0L,
                        displayCoinsOverride = null
                    )
                }

                val roundEndMs = SystemClock.elapsedRealtime() + 30_000L
                while (isActive && _selectedRoomId.value == roomId) {
                    if (spinTrigger.isCompleted) break
                    val remainingMs = roundEndMs - SystemClock.elapsedRealtime()
                    if (remainingMs <= 0L) break
                    val sec = ((remainingMs + 999L) / 1000L).toInt().coerceIn(1, 30)
                    if (_luckyFruitState.value.remainingSeconds != sec) {
                        _luckyFruitState.update { it.copy(remainingSeconds = sec) }
                    }
                    withTimeoutOrNull(minOf(remainingMs, 100L)) {
                        spinTrigger.await()
                    }
                }
                luckyFruitSpinTrigger = null

                if (!isActive || _selectedRoomId.value != roomId) return@launch

                val player = (userState.value as? UiState.Success)?.data
                val coinsBeforeRound = player?.coins ?: 0L
                val curLucky = _luckyFruitState.value
                val roundBets = curLucky.bets
                val totalStaked = roundBets.values.sum().coerceAtMost(coinsBeforeRound)

                val slots = ZikuCatalog.luckyFruitSlots
                val winnerIndex = pickWeightedSlotIndex(slots)
                val winningSlot = slots[winnerIndex]
                val luckyRoll = Random.nextInt(100)
                val isSuperLucky = luckyRoll < 7
                val isLucky = luckyRoll in 7..17
                val targetKey = when {
                    isSuperLucky -> "super_lucky"
                    isLucky -> "lucky"
                    else -> winningSlot.id
                }
                val streakBonus = curLucky.winStreak >= 2
                val bonusLabel = when {
                    isSuperLucky && streakBonus -> "SUPER LUCKY 2x + STREAK!"
                    isSuperLucky -> "SUPER LUCKY 2x"
                    isLucky -> "LUCKY BONUS"
                    streakBonus -> "FEVER +20%"
                    else -> null
                }
                val baseWon = if (totalStaked > 0L) {
                    when {
                        isSuperLucky -> (roundBets[winningSlot.id] ?: 0L) * winningSlot.multiplier.toLong() * 2L
                        isLucky -> {
                            val hitWin = (roundBets[winningSlot.id] ?: 0L) * winningSlot.multiplier.toLong()
                            if (hitWin > 0L) hitWin else totalStaked * 2L
                        }
                        else -> (roundBets[winningSlot.id] ?: 0L) * winningSlot.multiplier.toLong()
                    }
                } else 0L
                val expectedWon = if (baseWon > 0L && streakBonus) (baseWon * 12L) / 10L else baseWon

                _luckyFruitState.update {
                    it.copy(
                        remainingSeconds = 0,
                        phase = GreedyPhase.SPINNING,
                        highlightedBoardKey = boardCycle.first(),
                        displayCoinsOverride = (coinsBeforeRound - totalStaked).coerceAtLeast(0L)
                    )
                }

                val settlementDeferred = if (totalStaked > 0L) {
                    async {
                        repository.settleGreedyRound(
                            roomId = roomId,
                            winningSlot = winningSlot,
                            totalBetCoins = totalStaked,
                            wonCoins = expectedWon,
                            userName = player?.displayName ?: "Ziku Player",
                            zikuId = player?.zikuId ?: "",
                            vipLevel = player?.vipLevel ?: 0,
                            svipLevel = player?.svipLevel ?: 0
                        )
                    }
                } else null

                val targetBoardIdx = boardCycle.indexOf(targetKey).coerceAtLeast(0)
                val totalSteps = (boardCycle.size * 2) + targetBoardIdx
                for (step in 0..totalSteps) {
                    if (!isActive || _selectedRoomId.value != roomId) return@launch
                    _luckyFruitState.update { it.copy(highlightedBoardKey = boardCycle[step % boardCycle.size]) }
                    val progress = step.toFloat() / totalSteps.coerceAtLeast(1).toFloat()
                    delay(38L + (progress * progress * 65f).toLong())
                }

                val actualWon = settlementDeferred?.await()?.getOrElse { expectedWon } ?: 0L
                val lostCoins = if (totalStaked > 0L && actualWon == 0L) totalStaked else 0L
                val finalBalance = (coinsBeforeRound - totalStaked + actualWon).coerceAtLeast(0L)

                _luckyFruitState.update { current ->
                    val nextStreak = when {
                        actualWon > 0L -> current.winStreak + 1
                        totalStaked > 0L -> 0
                        else -> current.winStreak
                    }
                    current.copy(
                        phase = GreedyPhase.RESULT,
                        highlightedBoardKey = targetKey,
                        winningSlot = winningSlot,
                        winningBonusLabel = bonusLabel,
                        lastWonCoins = actualWon,
                        lastLostCoins = lostCoins,
                        todayWinCoins = current.todayWinCoins + actualWon,
                        totalWageredCoins = current.totalWageredCoins + totalStaked,
                        winStreak = nextStreak,
                        displayCoinsOverride = if (totalStaked > 0L) finalBalance else null,
                        recentHistory = (listOf(winningSlot) + current.recentHistory).take(12)
                    )
                }

                if (actualWon > 0L) {
                    _toastEvents.tryEmit(
                        "🍓 Lucky Fruit Win! ${winningSlot.emoji} ${winningSlot.name} (${winningSlot.multiplier}x) -> +${formatIndianCoins(actualWon)} Coins!"
                    )
                } else if (totalStaked > 0L) {
                    _toastEvents.tryEmit(
                        "${winningSlot.emoji} ${winningSlot.name} (${winningSlot.multiplier}x) landed! Lost ${formatIndianCoins(totalStaked)} Coins."
                    )
                }

                delay(2000L)
                _luckyFruitState.update { it.copy(roundNumber = it.roundNumber + 1) }
            }
        }
    }

    private fun startGreedyLoop(roomId: String) {
        greedyLoopJob?.cancel()
        greedyLoopJob = viewModelScope.launch {
            while (isActive && _selectedRoomId.value == roomId) {
                val spinTrigger = CompletableDeferred<Unit>()
                greedySpinTrigger = spinTrigger

                // Phase 1: Drift-free 30-second countdown (can be fast-spun via "Spin Now ⚡")
                _greedyState.update {
                    it.copy(
                        remainingSeconds = 30,
                        phase = GreedyPhase.BETTING,
                        bets = emptyMap(),
                        highlightedSlotIndex = -1,
                        winningSlot = null,
                        lastWonCoins = 0L,
                        lastLostCoins = 0L,
                        displayCoinsOverride = null
                    )
                }

                val roundEndMs = SystemClock.elapsedRealtime() + 30_000L
                while (isActive && _selectedRoomId.value == roomId) {
                    if (spinTrigger.isCompleted) break
                    val remainingMs = roundEndMs - SystemClock.elapsedRealtime()
                    if (remainingMs <= 0L) break
                    val sec = ((remainingMs + 999L) / 1000L).toInt().coerceIn(1, 30)
                    if (_greedyState.value.remainingSeconds != sec) {
                        _greedyState.update { it.copy(remainingSeconds = sec) }
                    }
                    withTimeoutOrNull(minOf(remainingMs, 100L)) {
                        spinTrigger.await()
                    }
                }
                greedySpinTrigger = null

                if (!isActive || _selectedRoomId.value != roomId) return@launch

                val player = (userState.value as? UiState.Success)?.data
                val coinsBeforeRound = player?.coins ?: 0L
                val curGreedy = _greedyState.value
                val roundBets = curGreedy.bets
                val totalStaked = roundBets.values.sum().coerceAtMost(coinsBeforeRound)

                val slots = ZikuCatalog.greedySlots
                val winnerIndex = pickWeightedSlotIndex(slots)
                val winningSlot = slots[winnerIndex]
                val betOnWinner = roundBets[winningSlot.id] ?: 0L
                val baseWon = if (totalStaked > 0L) betOnWinner * winningSlot.multiplier.toLong() else 0L
                val expectedWon = if (baseWon > 0L && curGreedy.winStreak >= 2) (baseWon * 12L) / 10L else baseWon

                _greedyState.update {
                    it.copy(
                        remainingSeconds = 0,
                        phase = GreedyPhase.SPINNING,
                        highlightedSlotIndex = 0,
                        displayCoinsOverride = (coinsBeforeRound - totalStaked).coerceAtLeast(0L)
                    )
                }

                val settlementDeferred = if (totalStaked > 0L) {
                    async {
                        repository.settleGreedyRound(
                            roomId = roomId,
                            winningSlot = winningSlot,
                            totalBetCoins = totalStaked,
                            wonCoins = expectedWon,
                            userName = player?.displayName ?: "Ziku Player",
                            zikuId = player?.zikuId ?: "",
                            vipLevel = player?.vipLevel ?: 0,
                            svipLevel = player?.svipLevel ?: 0
                        )
                    }
                } else null

                val totalSteps = (slots.size * 2) + winnerIndex
                for (step in 0..totalSteps) {
                    if (!isActive || _selectedRoomId.value != roomId) return@launch
                    _greedyState.update { it.copy(highlightedSlotIndex = step % slots.size) }
                    val progress = step.toFloat() / totalSteps.coerceAtLeast(1).toFloat()
                    delay(40L + (progress * progress * 70f).toLong())
                }

                val actualWon = settlementDeferred?.await()?.getOrElse { expectedWon } ?: 0L
                val lostCoins = if (totalStaked > 0L && actualWon == 0L) totalStaked else 0L
                val finalBalance = (coinsBeforeRound - totalStaked + actualWon).coerceAtLeast(0L)

                _greedyState.update { current ->
                    val nextStreak = when {
                        actualWon > 0L -> current.winStreak + 1
                        totalStaked > 0L -> 0
                        else -> current.winStreak
                    }
                    current.copy(
                        phase = GreedyPhase.RESULT,
                        highlightedSlotIndex = winnerIndex,
                        winningSlot = winningSlot,
                        lastWonCoins = actualWon,
                        lastLostCoins = lostCoins,
                        todayWinCoins = current.todayWinCoins + actualWon,
                        totalWageredCoins = current.totalWageredCoins + totalStaked,
                        winStreak = nextStreak,
                        displayCoinsOverride = if (totalStaked > 0L) finalBalance else null,
                        recentHistory = (listOf(winningSlot) + current.recentHistory).take(10)
                    )
                }

                if (actualWon > 0L) {
                    _toastEvents.tryEmit(
                        "🎉 Greedy Win! ${winningSlot.emoji} ${winningSlot.name} (${winningSlot.multiplier}x) -> +${formatIndianCoins(actualWon)} Coins!"
                    )
                } else if (totalStaked > 0L) {
                    _toastEvents.tryEmit(
                        "${winningSlot.emoji} ${winningSlot.name} (${winningSlot.multiplier}x) landed! Lost ${formatIndianCoins(totalStaked)} Coins."
                    )
                }

                delay(2000L)
                _greedyState.update { it.copy(roundNumber = it.roundNumber + 1) }
            }
        }
    }

    private fun pickWeightedSlotIndex(slots: List<GreedySlot>): Int {
        val totalWeight = slots.sumOf { it.weight.coerceAtLeast(1) }
        var roll = Random.nextInt(totalWeight)
        slots.forEachIndexed { index, slot ->
            roll -= slot.weight.coerceAtLeast(1)
            if (roll < 0) return index
        }
        return 0
    }

    private fun startCrashLoop(roomId: String) {
        crashLoopJob?.cancel()
        crashLoopJob = viewModelScope.launch {
            while (isActive && _selectedRoomId.value == roomId) {
                val launchTrigger = CompletableDeferred<Unit>()
                crashLaunchTrigger = launchTrigger

                val pendingRebet = pendingAutoRebetCrashStake
                pendingAutoRebetCrashStake = 0L
                val playerPre = (userState.value as? UiState.Success)?.data
                val preAvail = ((playerPre?.coins ?: 0L) - activeLuckyFruitHold() - activeGreedyHold() - activeArcadeHold()).coerceAtLeast(0L)
                val initialBet = if (pendingRebet in 1L..preAvail) pendingRebet else 0L

                // Phase 1: Betting window (launches immediately as soon as player bets or re-bets)
                _crashState.update {
                    it.copy(
                        remainingSeconds = 10,
                        phase = CrashPhase.BETTING,
                        betCoins = initialBet,
                        remainingBetCoins = initialBet,
                        currentMultiplier = 1.00,
                        cashedOutMultiplier = null,
                        halfCashedOutMultiplier = null,
                        halfWonCoins = 0L,
                        wonCoins = 0L,
                        lostCoins = 0L,
                        displayCoinsOverride = null
                    )
                }
                if (initialBet > 0L) launchTrigger.complete(Unit)

                val betEndMs = SystemClock.elapsedRealtime() + 10_000L
                while (isActive && _selectedRoomId.value == roomId) {
                    if (launchTrigger.isCompleted || _crashState.value.betCoins > 0L) break
                    val remainingMs = betEndMs - SystemClock.elapsedRealtime()
                    if (remainingMs <= 0L) break
                    val sec = ((remainingMs + 999L) / 1000L).toInt().coerceIn(1, 10)
                    if (_crashState.value.remainingSeconds != sec) {
                        _crashState.update { it.copy(remainingSeconds = sec) }
                    }
                    withTimeoutOrNull(minOf(remainingMs, 100L)) {
                        launchTrigger.await()
                    }
                }
                crashLaunchTrigger = null

                if (!isActive || _selectedRoomId.value != roomId) return@launch

                // Snapshot bet & generate crash target using active Flight Mode physics
                val player = (userState.value as? UiState.Success)?.data
                crashCoinsAtFlightStart = player?.coins ?: 0L
                val preFlight = _crashState.value
                val betCoins = preFlight.betCoins.coerceAtMost(crashCoinsAtFlightStart)
                val mode = preFlight.flightMode
                val crashTarget = generateCrashTargetForMode(mode = mode, maxMultiplier = mode.maxCap)

                _crashState.update {
                    it.copy(
                        remainingSeconds = 0,
                        phase = CrashPhase.FLYING,
                        betCoins = betCoins,
                        remainingBetCoins = betCoins,
                        lastRoundStake = if (betCoins > 0L) betCoins else it.lastRoundStake,
                        currentMultiplier = 1.00,
                        crashTargetMultiplier = crashTarget,
                        cashedOutMultiplier = null,
                        halfCashedOutMultiplier = null,
                        halfWonCoins = 0L,
                        wonCoins = 0L,
                        lostCoins = 0L,
                        displayCoinsOverride = if (betCoins > 0L) {
                            (crashCoinsAtFlightStart - betCoins).coerceAtLeast(0L)
                        } else {
                            null
                        }
                    )
                }

                // Phase 2: Rocket Climb Flight (1.00x -> crashTarget at mode's climbRate)
                val flightStartMs = SystemClock.elapsedRealtime()
                while (isActive && _selectedRoomId.value == roomId) {
                    val elapsedSec = (SystemClock.elapsedRealtime() - flightStartMs) / 1000.0
                    val nextMult = (kotlin.math.round(exp(mode.climbRate * elapsedSec) * 100.0) / 100.0)
                        .coerceAtLeast(1.00)

                    val curState = _crashState.value
                    val autoTarget = curState.autoCashout
                    if (autoTarget != null &&
                        curState.remainingBetCoins > 0L &&
                        curState.cashedOutMultiplier == null &&
                        nextMult >= autoTarget &&
                        autoTarget < crashTarget
                    ) {
                        _crashState.update { it.copy(currentMultiplier = autoTarget) }
                        performCrashCashOut(roomId, autoTarget)
                    }

                    if (nextMult >= crashTarget) break
                    _crashState.update { it.copy(currentMultiplier = nextMult) }
                    delay(40L)
                }

                if (!isActive || _selectedRoomId.value != roomId) return@launch

                // Phase 3: CRASHED (settle only uncashed remaining stake)
                val endState = _crashState.value
                val uncashedStake = if (endState.cashedOutMultiplier == null) {
                    endState.remainingBetCoins.takeIf { it > 0L || endState.halfCashedOutMultiplier != null }
                        ?: endState.betCoins
                } else 0L
                val lostRemaining = uncashedStake > 0L
                if (lostRemaining) {
                    val prevJob = activeCrashSettlementJob
                    activeCrashSettlementJob = viewModelScope.launch {
                        prevJob?.join()
                        repository.settleCrashRound(
                            roomId = roomId,
                            betCoins = uncashedStake,
                            wonCoins = 0L,
                            cashoutMultiplier = null,
                            crashMultiplier = crashTarget,
                            userName = player?.displayName ?: "Ziku Player",
                            zikuId = player?.zikuId ?: "",
                            vipLevel = player?.vipLevel ?: 0,
                            svipLevel = player?.svipLevel ?: 0
                        )
                    }
                }

                _crashState.update { current ->
                    val netAfterCrash = current.halfWonCoins - current.betCoins
                    current.copy(
                        phase = CrashPhase.CRASHED,
                        remainingBetCoins = 0L,
                        currentMultiplier = crashTarget,
                        lostCoins = if (lostRemaining) uncashedStake else 0L,
                        winStreak = if (lostRemaining && current.halfCashedOutMultiplier == null) 0 else current.winStreak,
                        totalProfitCoins = if (lostRemaining) current.totalProfitCoins + netAfterCrash else current.totalProfitCoins,
                        displayCoinsOverride = if (lostRemaining) {
                            (crashCoinsAtFlightStart - current.betCoins + current.halfWonCoins).coerceAtLeast(0L)
                        } else current.displayCoinsOverride,
                        recentCrashes = (listOf(crashTarget) + current.recentCrashes).take(10)
                    )
                }

                if (lostRemaining) {
                    val prefix = if (endState.halfWonCoins > 0L) "Safe 50% saved (+${formatIndianCoins(endState.halfWonCoins)}) • " else ""
                    _toastEvents.tryEmit(
                        "💥 ${prefix}Crashed @ ${String.format(java.util.Locale.US, "%.2f", crashTarget)}x! Lost ${formatIndianCoins(uncashedStake)} Coins."
                    )
                }

                val skipTrigger = CompletableDeferred<Unit>()
                crashCrashedSkipTrigger = skipTrigger
                withTimeoutOrNull(1400L) {
                    skipTrigger.await()
                }
                crashCrashedSkipTrigger = null

                activeCrashSettlementJob?.join()
                activeCrashSettlementJob = null
                _crashState.update { it.copy(roundNumber = it.roundNumber + 1) }
            }
        }
    }

    override fun onCleared() {
        luckyFruitLoopJob?.cancel()
        greedyLoopJob?.cancel()
        crashLoopJob?.cancel()
        hyperJetLoopJob?.cancel()
        banquetLoopJob?.cancel()
        cyberLoopJob?.cancel()
        safariLoopJob?.cancel()
        voiceEngine.release()
        super.onCleared()
    }

    fun startChatWithProfile(user: UserPrivate, target: PublicProfile) {
        viewModelScope.launch {
            repository.openOrCreateDirectChat(user, target)
                .onSuccess { chatId -> _selectedChatId.value = chatId }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Unable to open chat") }
        }
    }

    fun sendDirectMessage(chat: DirectChat, user: UserPrivate, text: String) {
        viewModelScope.launch {
            repository.sendDirectMessage(chat, user, text)
                .onFailure { _toastEvents.tryEmit(it.message ?: "Message failed") }
        }
    }

    fun rechargeWallet(user: UserPrivate, pkg: WalletPackage) {
        viewModelScope.launch {
            repository.rechargeWalletPackage(user, pkg)
                .onSuccess { _toastEvents.tryEmit("Added ${pkg.label} to Wallet!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Recharge failed") }
        }
    }

    fun unlockOrEquipVip(user: UserPrivate, spec: VipTierSpec) {
        viewModelScope.launch {
            repository.unlockAndEquipTier(user, spec)
                .onSuccess { _toastEvents.tryEmit("${spec.badgeText} (${spec.title}) equipped!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Unlock failed") }
        }
    }

    fun gainActivityXp(user: UserPrivate) {
        viewModelScope.launch {
            repository.gainActivityXp(user, 1500L)
                .onSuccess { lvl -> _toastEvents.tryEmit("Party XP Boosted! Current Level: $lvl") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "XP update failed") }
        }
    }

    fun claimLevelMilestone(user: UserPrivate, milestoneLevel: Int) {
        viewModelScope.launch {
            repository.claimLevelMilestoneReward(user, milestoneLevel)
                .onSuccess { _toastEvents.tryEmit("🎉 Level $milestoneLevel Milestone: +1 Crore Coins!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Cannot claim yet") }
        }
    }

    fun updateSecurity(user: UserPrivate, pinEnabled: Boolean, twoFactorEnabled: Boolean) {
        viewModelScope.launch {
            repository.updateSecuritySettings(user, pinEnabled, twoFactorEnabled)
                .onSuccess { _toastEvents.tryEmit("Security preferences saved") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Failed to save security settings") }
        }
    }

    fun recordInvite(user: UserPrivate) {
        viewModelScope.launch {
            repository.recordInviteShare(user)
                .onSuccess { _toastEvents.tryEmit("Invite link shared! +1 Lakh bonus coins") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Invite failed") }
        }
    }

    fun submitSupportOrGlitch(user: UserPrivate, subject: String, description: String, isGlitchAlert: Boolean) {
        viewModelScope.launch {
            repository.submitGlitchOrSupportTicket(user, subject, description, isGlitchAlert)
                .onSuccess {
                    _toastEvents.tryEmit(
                        if (isGlitchAlert) "Glitch alert logged & notification sent!"
                        else "Support ticket submitted to Customer Care!"
                    )
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Failed to submit") }
        }
    }

    fun markNotificationRead(notifId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notifId)
        }
    }

    fun buyStoreItem(user: UserPrivate, item: StoreItemSpec) {
        viewModelScope.launch {
            repository.buyStoreItem(user, item)
                .onSuccess { _toastEvents.tryEmit("${item.name} unlocked & equipped in your Bag!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Purchase failed") }
        }
    }

    fun sendStoreGift(user: UserPrivate, item: StoreItemSpec, target: PublicProfile) {
        viewModelScope.launch {
            repository.sendStoreGift(user, item, target)
                .onSuccess { _toastEvents.tryEmit("Sent ${item.name} ${item.emoji} to ${target.displayName}!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not send item") }
        }
    }

    fun equipStoreItem(user: UserPrivate, item: StoreItemSpec, equip: Boolean) {
        viewModelScope.launch {
            repository.equipStoreItem(user, item, equip)
                .onSuccess {
                    _toastEvents.tryEmit(if (equip) "Equipped ${item.name}!" else "Unequipped ${item.name}")
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Equip failed") }
        }
    }

    fun toggleMedal(user: UserPrivate, medal: MedalSpec) {
        viewModelScope.launch {
            repository.toggleOrClaimMedal(user, medal)
                .onSuccess { equipped ->
                    _toastEvents.tryEmit(
                        if (equipped) "🏅 ${medal.title} equipped on Medal Shelf!"
                        else "Removed ${medal.title} from showcase"
                    )
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Medal update failed") }
        }
    }

    fun bindCpPartner(user: UserPrivate, partner: PublicProfile) {
        viewModelScope.launch {
            repository.bindCpPartner(user, partner)
                .onSuccess { _toastEvents.tryEmit("💞 CP Space bound with ${partner.displayName}!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not bind CP partner") }
        }
    }

    fun upgradeCpLevel(user: UserPrivate) {
        viewModelScope.launch {
            repository.upgradeCpLevel(user)
                .onSuccess { lvl -> _toastEvents.tryEmit("💖 CP Heart upgraded to Lv.$lvl!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Upgrade failed") }
        }
    }

    fun unbindCpPartner(user: UserPrivate) {
        viewModelScope.launch {
            repository.unbindCpPartner(user)
                .onSuccess { _toastEvents.tryEmit("CP Space partner unbound.") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Unbind failed") }
        }
    }

    fun createFamily(user: UserPrivate, name: String, motto: String) {
        viewModelScope.launch {
            repository.createFamily(user, name, motto)
                .onSuccess { _toastEvents.tryEmit("👑 Family '$name' created!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not create family") }
        }
    }

    fun joinFamily(user: UserPrivate, family: FamilyGroup) {
        viewModelScope.launch {
            repository.joinFamily(user, family)
                .onSuccess { _toastEvents.tryEmit("🛡️ Joined Family: ${family.name}!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not join family") }
        }
    }

    fun redeemCdKey(user: UserPrivate, code: String) {
        viewModelScope.launch {
            repository.redeemCdKey(user, code)
                .onSuccess { promo ->
                    _toastEvents.tryEmit("🎟️ ${promo.code} redeemed! +${formatIndianCoins(promo.bonusCoins)} Coins!")
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "CD-KEY redemption failed") }
        }
    }

    fun fuelRoomRocket(roomId: String, room: VoiceRoom, user: UserPrivate, tierSpec: RocketTierSpec, fuelBoostPercent: Int, coinCost: Long) {
        val totalHold = activeLuckyFruitHold() + activeGreedyHold() + activeCrashHold() + activeArcadeHold() + inFlightGiftCoins.get()
        if ((user.coins - totalHold) < coinCost) {
            _toastEvents.tryEmit("Insufficient available coins (need ${formatIndianCoins(coinCost)})!")
            return
        }
        inFlightGiftCoins.addAndGet(coinCost)
        viewModelScope.launch {
            try {
                repository.fuelRoomRocketEvent(roomId, room, user, tierSpec, fuelBoostPercent, coinCost)
                    .onSuccess { launched ->
                        val effects = _roomEffectsSettings.value
                        if (launched) {
                            if (effects.giftBannerStripEnabled) {
                                _giftBannerStripEvent.value = GiftBannerStripEvent(
                                    senderName = user.displayName,
                                    recipientName = room.title,
                                    giftName = tierSpec.title,
                                    giftEmoji = "🚀",
                                    coins = coinCost,
                                    comboCount = 1,
                                    isRocket = true
                                )
                            }
                            if (effects.rocketEffectsEnabled) {
                                _rocketEvent.value = RocketLaunchEvent(
                                    senderName = user.displayName,
                                    giftName = tierSpec.title,
                                    giftEmoji = "🚀",
                                    coins = coinCost,
                                    recipientName = room.title,
                                    tierLevel = tierSpec.tierLevel
                                )
                            } else {
                                _toastEvents.tryEmit("🚀 Lv.${tierSpec.tierLevel} Rocket Launched!")
                            }
                        } else {
                            _toastEvents.tryEmit("⛽ Fueled Lv.${tierSpec.tierLevel} Rocket (+$fuelBoostPercent%)!")
                        }
                    }
                    .onFailure { _toastEvents.tryEmit(it.message ?: "Fuel failed") }
            } finally {
                inFlightGiftCoins.addAndGet(-coinCost)
            }
        }
    }

    fun claimDailyTask(user: UserPrivate) {
        val todayEpochDay = System.currentTimeMillis() / 86_400_000L
        viewModelScope.launch {
            repository.claimDailyTaskDay(user, todayEpochDay)
                .onSuccess { daySpec ->
                    _toastEvents.tryEmit("🎁 Day ${daySpec.day}: +${daySpec.label} Coins claimed!")
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Daily Task claim failed") }
        }
    }

    fun updateUserProfile(
        displayName: String,
        country: String,
        photoUrl: String,
        gender: String
    ) {
        val roomId = _selectedRoomId.value
        val mySeatIdx = (activeRoomSeatsState.value as? UiState.Success)?.data
            ?.firstOrNull { it.occupantUid == currentUserId }
            ?.seatIndex
        viewModelScope.launch {
            repository.updateUserProfile(
                displayName = displayName,
                country = country,
                photoUrl = photoUrl,
                gender = gender,
                activeRoomId = roomId,
                mySeatIndex = mySeatIdx
            )
                .onSuccess { _toastEvents.tryEmit("Profile updated successfully!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Profile update failed") }
        }
    }

    fun updateRoomHostSettings(
        roomId: String,
        title: String,
        country: String,
        category: String
    ) {
        viewModelScope.launch {
            repository.updateRoomHostSettings(roomId, title, country, category)
                .onSuccess { _toastEvents.tryEmit("Room settings updated!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not update room settings") }
        }
    }

    fun handleArcadeAction(action: ArcadeAction, user: UserPrivate) {
        val roomId = _selectedRoomId.value ?: return
        when (action) {
            is ArcadeAction.SelectRoyal777Chip -> {
                _arcadeHubState.update { st ->
                    st.copy(
                        royal777 = st.royal777.copy(
                            selectedChip = if (action.isAllIn) st.royal777.selectedChip else action.amount,
                            isAllInSelected = action.isAllIn
                        )
                    )
                }
            }
            ArcadeAction.ToggleRoyal777Turbo -> {
                _arcadeHubState.update { st ->
                    st.copy(royal777 = st.royal777.copy(isTurboMode = !st.royal777.isTurboMode))
                }
            }
            ArcadeAction.SpinRoyal777 -> spinRoyal777(roomId, user)
            is ArcadeAction.SelectDragonVaultChip -> {
                _arcadeHubState.update { st ->
                    st.copy(
                        dragonVault = st.dragonVault.copy(
                            selectedChip = if (action.isAllIn) st.dragonVault.selectedChip else action.amount,
                            isAllInSelected = action.isAllIn
                        )
                    )
                }
            }
            is ArcadeAction.SelectDragonVaultTarget -> {
                _arcadeHubState.update { st ->
                    if (st.dragonVault.isUnlocking) st
                    else st.copy(dragonVault = st.dragonVault.copy(selectedTargetId = action.targetId))
                }
            }
            ArcadeAction.ToggleDragonVaultTurbo -> {
                _arcadeHubState.update { st ->
                    st.copy(dragonVault = st.dragonVault.copy(isTurboMode = !st.dragonVault.isTurboMode))
                }
            }
            ArcadeAction.UnlockDragonVault -> unlockDragonVault(roomId, user)
            is ArcadeAction.SelectCrashFlightMode -> {
                if (action.isHyperJet) {
                    _arcadeHubState.update { st ->
                        if (st.hyperJet.phase != CrashPhase.BETTING) st
                        else st.copy(hyperJet = st.hyperJet.copy(flightMode = action.mode))
                    }
                } else {
                    _crashState.update { st ->
                        if (st.phase != CrashPhase.BETTING) st else st.copy(flightMode = action.mode)
                    }
                }
            }
            is ArcadeAction.CashOutCrashHalf -> {
                if (action.isHyperJet) cashOutHyperJetHalf(roomId)
                else performCrashHalfCashOut(roomId)
            }
            is ArcadeAction.InstantRebetCrash -> requestInstantRebetCrash(action.isHyperJet, user)
            is ArcadeAction.SelectHyperJetChip -> {
                _arcadeHubState.update { st ->
                    st.copy(
                        hyperJet = st.hyperJet.copy(
                            selectedChip = if (action.isAllIn) st.hyperJet.selectedChip else action.amount,
                            isAllInSelected = action.isAllIn
                        )
                    )
                }
            }
            is ArcadeAction.SelectHyperJetAutoCashout -> {
                _arcadeHubState.update { st ->
                    st.copy(hyperJet = st.hyperJet.copy(autoCashout = action.target))
                }
            }
            ArcadeAction.PlaceHyperJetBet -> placeHyperJetBet(user)
            ArcadeAction.DoubleHyperJetBet -> doubleHyperJetBet(user)
            ArcadeAction.ClearHyperJetBet -> {
                _arcadeHubState.update { st ->
                    if (st.hyperJet.phase != CrashPhase.BETTING) st
                    else if (st.hyperJet.betCoins > 0L) st.copy(hyperJet = st.hyperJet.copy(betCoins = 0L, remainingBetCoins = 0L))
                    else st.copy(
                        hyperJet = st.hyperJet.copy(
                            selectedChip = ZikuCatalog.greedyChipOptions.first(),
                            isAllInSelected = false
                        )
                    )
                }
            }
            ArcadeAction.CashOutHyperJet -> cashOutHyperJet(roomId)
            ArcadeAction.SpinLuckyFruitNow -> {
                if (_luckyFruitState.value.phase == GreedyPhase.BETTING && _luckyFruitState.value.bets.values.sum() > 0L) {
                    luckyFruitSpinTrigger?.complete(Unit)
                }
            }
            is ArcadeAction.SpinGreedyNow -> {
                when (action.gameId) {
                    ZikuRoomGameId.GREEDY_FERRIS -> {
                        if (_greedyState.value.phase == GreedyPhase.BETTING && _greedyState.value.bets.values.sum() > 0L) {
                            greedySpinTrigger?.complete(Unit)
                        }
                    }
                    ZikuRoomGameId.GREEDY_BANQUET, ZikuRoomGameId.GREEDY_CYBER, ZikuRoomGameId.GREEDY_SAFARI -> {
                        val st = _arcadeHubState.value.greedyStateFor(action.gameId)
                        if (st != null && st.phase == GreedyPhase.BETTING && st.bets.values.sum() > 0L) {
                            variantGreedySpinTriggers[action.gameId]?.complete(Unit)
                        }
                    }
                    else -> Unit
                }
            }
            is ArcadeAction.SelectVariantGreedyChip -> {
                updateGreedyVariant(action.gameId) { g ->
                    g.copy(
                        selectedChip = if (action.isAllIn) g.selectedChip else action.amount,
                        isAllInSelected = action.isAllIn
                    )
                }
            }
            is ArcadeAction.PlaceVariantGreedyBet -> placeVariantGreedyBet(action.gameId, action.slot, user)
            is ArcadeAction.PlaceVariantGreedyCombo -> placeVariantGreedyCombo(action.gameId, user)
            is ArcadeAction.DoubleVariantGreedyBets -> doubleVariantGreedyBets(action.gameId, user)
            is ArcadeAction.ClearVariantGreedyBets -> {
                updateGreedyVariant(action.gameId) { g ->
                    if (g.phase != GreedyPhase.BETTING || g.bets.isEmpty()) g else g.copy(bets = emptyMap())
                }
            }
        }
    }

    private fun availableForInstantArcade(userCoins: Long): Long {
        val holds = activeLuckyFruitHold() + activeGreedyHold() + activeCrashHold() + activeArcadeHold() + inFlightGiftCoins.get()
        return (userCoins - holds).coerceAtLeast(0L)
    }

    private fun spinRoyal777(roomId: String, user: UserPrivate) {
        val cur = _arcadeHubState.value.royal777
        if (cur.isSpinning) return
        val available = availableForInstantArcade(user.coins)
        val stake = if (cur.isAllInSelected) available else cur.selectedChip
        if (stake <= 0L || available < stake) {
            _toastEvents.tryEmit("Insufficient coins (${formatIndianCoins(available)})! Recharge in Wallet.")
            return
        }

        viewModelScope.launch {
            val symbols = ZikuCatalog.slot777Symbols
            val isFeverReady = cur.feverStreak >= 3
            val tickDelay = if (cur.isTurboMode) 42L else 95L
            val tickCount = if (cur.isTurboMode) 5 else 7

            _arcadeHubState.update { st ->
                st.copy(
                    royal777 = st.royal777.copy(
                        isSpinning = true,
                        lastWonCoins = 0L,
                        lastLostCoins = 0L,
                        lastResultLabel = if (isFeverReady) "🔥 FEVER REELS SPINNING..." else "Spinning Royal Reels...",
                        displayCoinsOverride = (user.coins - stake).coerceAtLeast(0L)
                    )
                )
            }

            repeat(tickCount) { tick ->
                if (!isActive || _selectedRoomId.value != roomId) return@launch
                _arcadeHubState.update { st ->
                    st.copy(
                        royal777 = st.royal777.copy(
                            reels = listOf(
                                symbols[(tick + Random.nextInt(symbols.size)) % symbols.size].first,
                                symbols[(tick * 2 + Random.nextInt(symbols.size)) % symbols.size].first,
                                symbols[(tick * 3 + Random.nextInt(symbols.size)) % symbols.size].first
                            )
                        )
                    )
                }
                delay(tickDelay)
            }

            // Fever spin guarantees stronger odds and boosts wins by +50%
            val roll = if (isFeverReady) Random.nextInt(55) else Random.nextInt(100)
            val finalReels: List<String>
            val mult: Int
            when {
                roll < 2 -> {
                    finalReels = listOf("7️⃣", "7️⃣", "7️⃣")
                    mult = 50
                }
                roll < 5 -> {
                    finalReels = listOf("👑", "👑", "👑")
                    mult = 25
                }
                roll < 10 -> {
                    finalReels = listOf("💎", "💎", "💎")
                    mult = 15
                }
                roll < 18 -> {
                    val sym = symbols[3 + Random.nextInt(3)]
                    finalReels = listOf(sym.first, sym.first, sym.first)
                    mult = sym.second
                }
                roll < 44 -> {
                    val a = symbols[Random.nextInt(symbols.size)].first
                    var b = symbols[Random.nextInt(symbols.size)].first
                    if (b == a) b = symbols[(symbols.indexOfFirst { it.first == a } + 1) % symbols.size].first
                    finalReels = listOf(a, a, b).shuffled()
                    mult = 2
                }
                else -> {
                    finalReels = symbols.shuffled().take(3).map { it.first }
                    mult = 0
                }
            }

            val baseWon = stake * mult.toLong()
            val expectedWon = if (baseWon > 0L && isFeverReady) (baseWon * 3L) / 2L else baseWon
            val summary = "${finalReels.joinToString("")} ${if (mult > 0) "x$mult" else "No Match"}"
            val actualWon = repository.settleArcadeInstantRound(
                roomId = roomId,
                gameTitle = "Royal 777 Slots",
                winSummary = summary,
                betCoins = stake,
                wonCoins = expectedWon,
                userName = user.displayName,
                zikuId = user.zikuId,
                vipLevel = user.vipLevel,
                svipLevel = user.svipLevel
            ).getOrElse { expectedWon }

            val lost = if (actualWon == 0L) stake else 0L
            val newBal = (user.coins - stake + actualWon).coerceAtLeast(0L)
            val nextFever = if (isFeverReady) 0 else (cur.feverStreak + 1).coerceAtMost(3)
            _arcadeHubState.update { st ->
                st.copy(
                    royal777 = st.royal777.copy(
                        spinNumber = st.royal777.spinNumber + 1,
                        isSpinning = false,
                        feverStreak = nextFever,
                        reels = finalReels,
                        lastMultiplier = mult,
                        lastResultLabel = if (actualWon > 0L) {
                            "${if (isFeverReady) "🔥 FEVER " else ""}JACKPOT x$mult • +${formatIndianCoins(actualWon)}!"
                        } else {
                            "No combo — Fever ${nextFever}/3!"
                        },
                        lastWonCoins = actualWon,
                        lastLostCoins = lost,
                        todayWinCoins = st.royal777.todayWinCoins + actualWon,
                        totalWageredCoins = st.royal777.totalWageredCoins + stake,
                        displayCoinsOverride = newBal,
                        recentResults = (listOf(summary) + st.royal777.recentResults).take(8)
                    )
                )
            }
            delay(1400L)
            _arcadeHubState.update { st -> st.copy(royal777 = st.royal777.copy(displayCoinsOverride = null)) }
        }
    }

    private fun unlockDragonVault(roomId: String, user: UserPrivate) {
        val cur = _arcadeHubState.value.dragonVault
        if (cur.isUnlocking) return
        val available = availableForInstantArcade(user.coins)
        val stake = if (cur.isAllInSelected) available else cur.selectedChip
        if (stake <= 0L || available < stake) {
            _toastEvents.tryEmit("Insufficient coins (${formatIndianCoins(available)})! Recharge in Wallet.")
            return
        }
        val targetSpec = ZikuCatalog.dragonVaultTargets.firstOrNull { it.id == cur.selectedTargetId }
            ?: ZikuCatalog.dragonVaultTargets.first()

        viewModelScope.launch {
            val isFeverReady = cur.feverStreak >= 3
            val revealDelay = if (cur.isTurboMode) 35L else 70L

            _arcadeHubState.update { st ->
                st.copy(
                    dragonVault = st.dragonVault.copy(
                        isUnlocking = true,
                        lastWonCoins = 0L,
                        lastLostCoins = 0L,
                        tiles = List(9) { DragonVaultTile(index = it, emoji = "🔐", revealed = false, isMatched = false) },
                        displayCoinsOverride = (user.coins - stake).coerceAtLeast(0L)
                    )
                )
            }

            val allEmojis = ZikuCatalog.dragonVaultTargets.map { it.emoji }
            val baseProb = when (targetSpec.id) {
                "jade_lotus" -> 36
                "gold_ingot" -> 18
                else -> 8
            }
            val winProbability = if (isFeverReady) (baseProb * 2).coerceAtMost(75) else baseProb
            val didHitTarget = Random.nextInt(100) < winProbability
            val luckyLine = listOf(listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), listOf(0, 4, 8), listOf(2, 4, 6)).random()
            val generatedEmojis = MutableList(9) { idx ->
                if (didHitTarget && idx in luckyLine) targetSpec.emoji
                else {
                    val others = allEmojis.filter { it != targetSpec.emoji }
                    if (idx in luckyLine) others[idx % others.size] else allEmojis.random()
                }
            }

            for (i in 0 until 9) {
                if (!isActive || _selectedRoomId.value != roomId) return@launch
                delay(revealDelay)
                _arcadeHubState.update { st ->
                    val updated = st.dragonVault.tiles.toMutableList()
                    updated[i] = DragonVaultTile(
                        index = i,
                        emoji = generatedEmojis[i],
                        revealed = true,
                        isMatched = didHitTarget && i in luckyLine
                    )
                    st.copy(dragonVault = st.dragonVault.copy(tiles = updated))
                }
            }

            val mult = if (didHitTarget) targetSpec.multiplier else 0
            val baseWon = stake * mult.toLong()
            val expectedWon = if (baseWon > 0L && isFeverReady) (baseWon * 3L) / 2L else baseWon
            val actualWon = repository.settleArcadeInstantRound(
                roomId = roomId,
                gameTitle = "Dragon Vault Solid",
                winSummary = "${targetSpec.emoji} ${targetSpec.name} ${if (mult > 0) "x$mult" else "Locked"}",
                betCoins = stake,
                wonCoins = expectedWon,
                userName = user.displayName,
                zikuId = user.zikuId,
                vipLevel = user.vipLevel,
                svipLevel = user.svipLevel
            ).getOrElse { expectedWon }

            val lost = if (actualWon == 0L) stake else 0L
            val newBal = (user.coins - stake + actualWon).coerceAtLeast(0L)
            val nextFever = if (isFeverReady) 0 else (cur.feverStreak + 1).coerceAtMost(3)
            _arcadeHubState.update { st ->
                st.copy(
                    dragonVault = st.dragonVault.copy(
                        roundNumber = st.dragonVault.roundNumber + 1,
                        isUnlocking = false,
                        feverStreak = nextFever,
                        lastMultiplier = mult,
                        lastWonCoins = actualWon,
                        lastLostCoins = lost,
                        todayWinCoins = st.dragonVault.todayWinCoins + actualWon,
                        totalWageredCoins = st.dragonVault.totalWageredCoins + stake,
                        displayCoinsOverride = newBal,
                        recentMultipliers = (listOf(mult) + st.dragonVault.recentMultipliers).take(10)
                    )
                )
            }
            if (actualWon > 0L) {
                _toastEvents.tryEmit("🐉 Dragon Vault Unlocked ${targetSpec.emoji} x$mult -> +${formatIndianCoins(actualWon)} Coins!")
            }
            delay(1400L)
            _arcadeHubState.update { st -> st.copy(dragonVault = st.dragonVault.copy(displayCoinsOverride = null)) }
        }
    }

    private fun placeHyperJetBet(user: UserPrivate) {
        val state = _arcadeHubState.value.hyperJet
        if (state.phase != CrashPhase.BETTING || state.remainingSeconds <= 0) {
            _toastEvents.tryEmit("Jet supersonic flight active! Wait for crash reset.")
            return
        }
        val otherHold = activeLuckyFruitHold() + activeGreedyHold() + activeCrashHold() +
            (_arcadeHubState.value.pendingHoldCoins() - state.betCoins)
        val available = (state.effectiveAvailableCoins(user.coins) - otherHold).coerceAtLeast(0L)
        val stake = if (state.isAllInSelected) available else state.selectedChip
        if (stake <= 0L || available < stake) {
            _toastEvents.tryEmit("Insufficient coins (${formatIndianCoins(available)})!")
            return
        }
        var betAccepted = false
        _arcadeHubState.update { st ->
            val jet = st.hyperJet
            if (jet.phase != CrashPhase.BETTING || jet.remainingSeconds <= 0) {
                st
            } else {
                betAccepted = true
                val newTotal = jet.betCoins + stake
                st.copy(hyperJet = jet.copy(betCoins = newTotal, remainingBetCoins = newTotal))
            }
        }
        if (betAccepted) {
            jetLaunchTrigger?.complete(Unit)
        }
    }

    private fun doubleHyperJetBet(user: UserPrivate) {
        val jet = _arcadeHubState.value.hyperJet
        if (jet.phase != CrashPhase.BETTING || jet.remainingSeconds <= 0) return
        val otherHold = activeLuckyFruitHold() + activeGreedyHold() + activeCrashHold() +
            (_arcadeHubState.value.pendingHoldCoins() - jet.betCoins)
        val available = (jet.effectiveAvailableCoins(user.coins) - otherHold).coerceAtLeast(0L)
        if (jet.betCoins > 0L) {
            if (available < jet.betCoins) {
                _toastEvents.tryEmit("Need ${formatIndianCoins(jet.betCoins)} more coins to 2x!")
                return
            }
            _arcadeHubState.update { st ->
                st.copy(hyperJet = st.hyperJet.copy(betCoins = st.hyperJet.betCoins * 2L, remainingBetCoins = st.hyperJet.betCoins * 2L))
            }
        } else {
            val doubledChip = (jet.selectedChip * 2L).coerceAtMost(available)
            if (doubledChip <= jet.selectedChip) {
                _toastEvents.tryEmit("Insufficient coins (${formatIndianCoins(available)}) to double!")
                return
            }
            _arcadeHubState.update { st ->
                st.copy(hyperJet = st.hyperJet.copy(selectedChip = doubledChip, isAllInSelected = false))
            }
        }
    }

    private fun cashOutHyperJetHalf(roomId: String) {
        val jet = _arcadeHubState.value.hyperJet
        val activeStake = jet.remainingBetCoins.takeIf { it > 0L } ?: jet.betCoins
        if (jet.phase != CrashPhase.FLYING ||
            activeStake < 2L ||
            jet.halfCashedOutMultiplier != null ||
            jet.cashedOutMultiplier != null
        ) return

        val mult = jet.currentMultiplier.coerceAtLeast(1.00)
        val halfStake = activeStake / 2L
        val restStake = activeStake - halfStake
        val halfPayout = (halfStake * mult).toLong().coerceAtLeast(halfStake)
        val player = (userState.value as? UiState.Success)?.data
        val newDisplay = (jetCoinsAtFlightStart - jet.betCoins + halfPayout).coerceAtLeast(0L)

        _arcadeHubState.update { st ->
            if (st.hyperJet.phase != CrashPhase.FLYING || st.hyperJet.halfCashedOutMultiplier != null || st.hyperJet.cashedOutMultiplier != null) st
            else st.copy(
                hyperJet = st.hyperJet.copy(
                    remainingBetCoins = restStake,
                    halfCashedOutMultiplier = mult,
                    halfWonCoins = halfPayout,
                    wonCoins = halfPayout,
                    bestMultiplier = maxOf(st.hyperJet.bestMultiplier, mult),
                    displayCoinsOverride = newDisplay
                )
            )
        }
        val prevJob = activeJetSettlementJob
        activeJetSettlementJob = viewModelScope.launch {
            prevJob?.join()
            repository.settleCrashRound(
                roomId = roomId,
                betCoins = halfStake,
                wonCoins = halfPayout,
                cashoutMultiplier = mult,
                crashMultiplier = jet.crashTargetMultiplier,
                userName = player?.displayName ?: "Ziku Player",
                zikuId = player?.zikuId ?: "",
                vipLevel = player?.vipLevel ?: 0,
                svipLevel = player?.svipLevel ?: 0
            )
        }
        _toastEvents.tryEmit("⚡ HyperNova 50% Ejected @ ${String.format(java.util.Locale.US, "%.2f", mult)}x (+${formatIndianCoins(halfPayout)})!")
    }

    private fun cashOutHyperJet(roomId: String, overrideMult: Double? = null) {
        val jet = _arcadeHubState.value.hyperJet
        val remainingStake = if (jet.halfCashedOutMultiplier != null) jet.remainingBetCoins else jet.betCoins
        if (jet.phase != CrashPhase.FLYING || remainingStake <= 0L || jet.cashedOutMultiplier != null) return
        val mult = (overrideMult ?: jet.currentMultiplier).coerceAtLeast(1.00)
        val payoutForRemaining = (remainingStake * mult).toLong().coerceAtLeast(remainingStake)
        val totalWon = jet.halfWonCoins + payoutForRemaining
        val netProfit = totalWon - jet.betCoins
        val player = (userState.value as? UiState.Success)?.data
        val newDisplay = (jetCoinsAtFlightStart - jet.betCoins + totalWon).coerceAtLeast(0L)

        _arcadeHubState.update { st ->
            if (st.hyperJet.phase != CrashPhase.FLYING || st.hyperJet.cashedOutMultiplier != null) st
            else st.copy(
                hyperJet = st.hyperJet.copy(
                    remainingBetCoins = 0L,
                    cashedOutMultiplier = mult,
                    wonCoins = totalWon,
                    winStreak = st.hyperJet.winStreak + 1,
                    bestMultiplier = maxOf(st.hyperJet.bestMultiplier, mult),
                    totalProfitCoins = st.hyperJet.totalProfitCoins + netProfit,
                    displayCoinsOverride = newDisplay
                )
            )
        }
        val prevJob = activeJetSettlementJob
        activeJetSettlementJob = viewModelScope.launch {
            prevJob?.join()
            repository.settleCrashRound(
                roomId = roomId,
                betCoins = remainingStake,
                wonCoins = payoutForRemaining,
                cashoutMultiplier = mult,
                crashMultiplier = jet.crashTargetMultiplier,
                userName = player?.displayName ?: "Ziku Player",
                zikuId = player?.zikuId ?: "",
                vipLevel = player?.vipLevel ?: 0,
                svipLevel = player?.svipLevel ?: 0
            )
        }
        _toastEvents.tryEmit("🛩️ HyperNova Eject @ ${String.format(java.util.Locale.US, "%.2f", mult)}x -> +${formatIndianCoins(totalWon)} Coins!")
    }

    private fun startHyperJetLoop(roomId: String) {
        hyperJetLoopJob?.cancel()
        hyperJetLoopJob = viewModelScope.launch {
            while (isActive && _selectedRoomId.value == roomId) {
                val launchTrigger = CompletableDeferred<Unit>()
                jetLaunchTrigger = launchTrigger

                val pendingRebet = pendingAutoRebetJetStake
                pendingAutoRebetJetStake = 0L
                val playerPre = (userState.value as? UiState.Success)?.data
                val preAvail = ((playerPre?.coins ?: 0L) - activeLuckyFruitHold() - activeGreedyHold() - activeCrashHold() - _arcadeHubState.value.pendingHoldCoins()).coerceAtLeast(0L)
                val initialBet = if (pendingRebet in 1L..preAvail) pendingRebet else 0L

                _arcadeHubState.update { st ->
                    st.copy(
                        hyperJet = st.hyperJet.copy(
                            remainingSeconds = 8,
                            phase = CrashPhase.BETTING,
                            betCoins = initialBet,
                            remainingBetCoins = initialBet,
                            currentMultiplier = 1.00,
                            cashedOutMultiplier = null,
                            halfCashedOutMultiplier = null,
                            halfWonCoins = 0L,
                            wonCoins = 0L,
                            lostCoins = 0L,
                            displayCoinsOverride = null
                        )
                    )
                }
                if (initialBet > 0L) launchTrigger.complete(Unit)

                val betEndMs = SystemClock.elapsedRealtime() + 8_000L
                while (isActive && _selectedRoomId.value == roomId) {
                    if (launchTrigger.isCompleted || _arcadeHubState.value.hyperJet.betCoins > 0L) break
                    val rem = betEndMs - SystemClock.elapsedRealtime()
                    if (rem <= 0L) break
                    val sec = ((rem + 999L) / 1000L).toInt().coerceIn(1, 8)
                    if (_arcadeHubState.value.hyperJet.remainingSeconds != sec) {
                        _arcadeHubState.update { st -> st.copy(hyperJet = st.hyperJet.copy(remainingSeconds = sec)) }
                    }
                    withTimeoutOrNull(minOf(rem, 100L)) {
                        launchTrigger.await()
                    }
                }
                jetLaunchTrigger = null
                if (!isActive || _selectedRoomId.value != roomId) return@launch

                val player = (userState.value as? UiState.Success)?.data
                jetCoinsAtFlightStart = player?.coins ?: 0L
                val preJet = _arcadeHubState.value.hyperJet
                val betCoins = preJet.betCoins.coerceAtMost(jetCoinsAtFlightStart)
                val mode = preJet.flightMode
                val target = generateCrashTargetForMode(mode = mode, maxMultiplier = maxOf(75.0, mode.maxCap))

                _arcadeHubState.update { st ->
                    st.copy(
                        hyperJet = st.hyperJet.copy(
                            remainingSeconds = 0,
                            phase = CrashPhase.FLYING,
                            betCoins = betCoins,
                            remainingBetCoins = betCoins,
                            lastRoundStake = if (betCoins > 0L) betCoins else st.hyperJet.lastRoundStake,
                            currentMultiplier = 1.00,
                            crashTargetMultiplier = target,
                            cashedOutMultiplier = null,
                            halfCashedOutMultiplier = null,
                            halfWonCoins = 0L,
                            wonCoins = 0L,
                            lostCoins = 0L,
                            displayCoinsOverride = if (betCoins > 0L) (jetCoinsAtFlightStart - betCoins).coerceAtLeast(0L) else null
                        )
                    )
                }

                val flightStartMs = SystemClock.elapsedRealtime()
                while (isActive && _selectedRoomId.value == roomId) {
                    val elapsedSec = (SystemClock.elapsedRealtime() - flightStartMs) / 1000.0
                    val nextMult = (kotlin.math.round(exp((mode.climbRate + 0.08) * elapsedSec) * 100.0) / 100.0).coerceAtLeast(1.00)
                    val cur = _arcadeHubState.value.hyperJet
                    val autoTarget = cur.autoCashout
                    if (autoTarget != null && cur.remainingBetCoins > 0L && cur.cashedOutMultiplier == null &&
                        nextMult >= autoTarget && autoTarget < target
                    ) {
                        cashOutHyperJet(roomId, autoTarget)
                    }
                    if (nextMult >= target) break
                    _arcadeHubState.update { st -> st.copy(hyperJet = st.hyperJet.copy(currentMultiplier = nextMult)) }
                    delay(40L)
                }
                if (!isActive || _selectedRoomId.value != roomId) return@launch

                val endJet = _arcadeHubState.value.hyperJet
                val uncashedJet = if (endJet.cashedOutMultiplier == null) {
                    endJet.remainingBetCoins.takeIf { it > 0L || endJet.halfCashedOutMultiplier != null }
                        ?: endJet.betCoins
                } else 0L
                val lostRound = uncashedJet > 0L
                if (lostRound) {
                    val prevJob = activeJetSettlementJob
                    activeJetSettlementJob = viewModelScope.launch {
                        prevJob?.join()
                        repository.settleCrashRound(
                            roomId = roomId,
                            betCoins = uncashedJet,
                            wonCoins = 0L,
                            cashoutMultiplier = null,
                            crashMultiplier = target,
                            userName = player?.displayName ?: "Ziku Player",
                            zikuId = player?.zikuId ?: "",
                            vipLevel = player?.vipLevel ?: 0,
                            svipLevel = player?.svipLevel ?: 0
                        )
                    }
                }
                _arcadeHubState.update { st ->
                    val netAfterCrash = endJet.halfWonCoins - endJet.betCoins
                    st.copy(
                        hyperJet = st.hyperJet.copy(
                            phase = CrashPhase.CRASHED,
                            remainingBetCoins = 0L,
                            currentMultiplier = target,
                            lostCoins = if (lostRound) uncashedJet else 0L,
                            winStreak = if (lostRound && endJet.halfCashedOutMultiplier == null) 0 else st.hyperJet.winStreak,
                            totalProfitCoins = if (lostRound) st.hyperJet.totalProfitCoins + netAfterCrash else st.hyperJet.totalProfitCoins,
                            displayCoinsOverride = if (lostRound) (jetCoinsAtFlightStart - endJet.betCoins + endJet.halfWonCoins).coerceAtLeast(0L) else st.hyperJet.displayCoinsOverride,
                            recentCrashes = (listOf(target) + st.hyperJet.recentCrashes).take(10)
                        )
                    )
                }
                if (lostRound) {
                    _toastEvents.tryEmit(
                        "💥 HyperNova Crashed at ${String.format(java.util.Locale.US, "%.2f", target)}x! Lost ${formatIndianCoins(uncashedJet)} Coins."
                    )
                }

                val skipTrigger = CompletableDeferred<Unit>()
                jetCrashedSkipTrigger = skipTrigger
                withTimeoutOrNull(1400L) {
                    skipTrigger.await()
                }
                jetCrashedSkipTrigger = null

                activeJetSettlementJob?.join()
                activeJetSettlementJob = null
                _arcadeHubState.update { st -> st.copy(hyperJet = st.hyperJet.copy(roundNumber = st.hyperJet.roundNumber + 1)) }
            }
        }
    }

    private fun updateGreedyVariant(gameId: ZikuRoomGameId, transform: (GreedyGameState) -> GreedyGameState) {
        _arcadeHubState.update { st ->
            when (gameId) {
                ZikuRoomGameId.GREEDY_BANQUET -> st.copy(banquetGreedy = transform(st.banquetGreedy))
                ZikuRoomGameId.GREEDY_CYBER -> st.copy(cyberGreedy = transform(st.cyberGreedy))
                ZikuRoomGameId.GREEDY_SAFARI -> st.copy(safariGreedy = transform(st.safariGreedy))
                else -> st
            }
        }
    }

    private fun catalogForVariant(gameId: ZikuRoomGameId): List<GreedySlot> = when (gameId) {
        ZikuRoomGameId.GREEDY_BANQUET -> ZikuCatalog.banquetGreedySlots
        ZikuRoomGameId.GREEDY_CYBER -> ZikuCatalog.cyberGreedySlots
        ZikuRoomGameId.GREEDY_SAFARI -> ZikuCatalog.safariGreedySlots
        else -> ZikuCatalog.greedySlots
    }

    private fun placeVariantGreedyBet(gameId: ZikuRoomGameId, slot: GreedySlot, user: UserPrivate) {
        val state = _arcadeHubState.value.greedyStateFor(gameId) ?: return
        if (state.phase != GreedyPhase.BETTING || state.remainingSeconds <= 0) {
            _toastEvents.tryEmit("Betting closed! Spinning now...")
            return
        }
        val selfHold = state.bets.values.sum()
        val otherHold = activeLuckyFruitHold() + activeGreedyHold() + activeCrashHold() +
            (_arcadeHubState.value.pendingHoldCoins() - selfHold)
        val available = (state.effectiveAvailableCoins(user.coins) - otherHold).coerceAtLeast(0L)
        val stake = if (state.isAllInSelected) available else state.selectedChip
        if (stake <= 0L || available < stake) {
            _toastEvents.tryEmit("Insufficient coins (${formatIndianCoins(available)})!")
            return
        }
        updateGreedyVariant(gameId) { current ->
            if (current.phase != GreedyPhase.BETTING || current.remainingSeconds <= 0) current
            else {
                val updated = current.bets.toMutableMap()
                updated[slot.id] = (updated[slot.id] ?: 0L) + stake
                current.copy(bets = updated)
            }
        }
    }

    private fun placeVariantGreedyCombo(gameId: ZikuRoomGameId, user: UserPrivate) {
        val state = _arcadeHubState.value.greedyStateFor(gameId) ?: return
        if (state.phase != GreedyPhase.BETTING || state.remainingSeconds <= 0) return
        val x5Slots = catalogForVariant(gameId).filter { it.multiplier == 5 }
        val selfHold = state.bets.values.sum()
        val otherHold = activeLuckyFruitHold() + activeGreedyHold() + activeCrashHold() +
            (_arcadeHubState.value.pendingHoldCoins() - selfHold)
        val available = (state.effectiveAvailableCoins(user.coins) - otherHold).coerceAtLeast(0L)
        val perSlot = if (state.isAllInSelected) (available / x5Slots.size) else state.selectedChip
        val needed = perSlot * x5Slots.size
        if (perSlot <= 0L || available < needed) {
            _toastEvents.tryEmit("Need ${formatIndianCoins(needed)} coins for 4x Combo!")
            return
        }
        updateGreedyVariant(gameId) { current ->
            val updated = current.bets.toMutableMap()
            x5Slots.forEach { s -> updated[s.id] = (updated[s.id] ?: 0L) + perSlot }
            current.copy(bets = updated)
        }
    }

    private fun doubleVariantGreedyBets(gameId: ZikuRoomGameId, user: UserPrivate) {
        val state = _arcadeHubState.value.greedyStateFor(gameId) ?: return
        if (state.phase != GreedyPhase.BETTING || state.remainingSeconds <= 0) return
        val total = state.bets.values.sum()
        if (total <= 0L) return
        val otherHold = activeLuckyFruitHold() + activeGreedyHold() + activeCrashHold() +
            (_arcadeHubState.value.pendingHoldCoins() - total)
        val available = (state.effectiveAvailableCoins(user.coins) - otherHold).coerceAtLeast(0L)
        if (available < total) {
            _toastEvents.tryEmit("Need ${formatIndianCoins(total)} more coins to 2x!")
            return
        }
        updateGreedyVariant(gameId) { cur ->
            if (cur.phase != GreedyPhase.BETTING) cur
            else cur.copy(bets = cur.bets.mapValues { (_, v) -> v * 2L })
        }
    }

    private fun startVariantGreedyLoop(
        roomId: String,
        variant: ZikuRoomGameId,
        slots: List<GreedySlot>,
        initialTimerSec: Int
    ): Job = viewModelScope.launch {
        var firstCycle = true
        while (isActive && _selectedRoomId.value == roomId) {
            val timerSec = if (firstCycle) initialTimerSec.coerceIn(10, 30) else 30
            firstCycle = false
            val spinTrigger = CompletableDeferred<Unit>()
            variantGreedySpinTriggers[variant] = spinTrigger

            updateGreedyVariant(variant) {
                it.copy(
                    remainingSeconds = timerSec,
                    phase = GreedyPhase.BETTING,
                    bets = emptyMap(),
                    highlightedSlotIndex = -1,
                    winningSlot = null,
                    lastWonCoins = 0L,
                    lastLostCoins = 0L,
                    displayCoinsOverride = null
                )
            }
            val roundEndMs = SystemClock.elapsedRealtime() + (timerSec * 1000L)
            while (isActive && _selectedRoomId.value == roomId) {
                if (spinTrigger.isCompleted) break
                val rem = roundEndMs - SystemClock.elapsedRealtime()
                if (rem <= 0L) break
                val sec = ((rem + 999L) / 1000L).toInt().coerceIn(1, timerSec)
                val cur = _arcadeHubState.value.greedyStateFor(variant)?.remainingSeconds
                if (cur != sec) {
                    updateGreedyVariant(variant) { it.copy(remainingSeconds = sec) }
                }
                withTimeoutOrNull(minOf(rem, 120L)) {
                    spinTrigger.await()
                }
            }
            variantGreedySpinTriggers.remove(variant)
            if (!isActive || _selectedRoomId.value != roomId) return@launch

            val player = (userState.value as? UiState.Success)?.data
            val coinsBeforeRound = player?.coins ?: 0L
            val curState = _arcadeHubState.value.greedyStateFor(variant) ?: GreedyGameState()
            val roundBets = curState.bets
            val totalStaked = roundBets.values.sum().coerceAtMost(coinsBeforeRound)

            val winnerIndex = pickWeightedSlotIndex(slots)
            val winningSlot = slots[winnerIndex]
            val betOnWinner = roundBets[winningSlot.id] ?: 0L
            val baseWon = if (totalStaked > 0L) betOnWinner * winningSlot.multiplier.toLong() else 0L
            val expectedWon = if (baseWon > 0L && curState.winStreak >= 2) (baseWon * 12L) / 10L else baseWon

            updateGreedyVariant(variant) {
                it.copy(
                    remainingSeconds = 0,
                    phase = GreedyPhase.SPINNING,
                    highlightedSlotIndex = 0,
                    displayCoinsOverride = if (totalStaked > 0L) (coinsBeforeRound - totalStaked).coerceAtLeast(0L) else null
                )
            }

            val gameTitle = ZikuCatalog.roomGames.firstOrNull { it.id == variant }?.title ?: "Greedy"
            val settlementDeferred = if (totalStaked > 0L) {
                async {
                    repository.settleArcadeInstantRound(
                        roomId = roomId,
                        gameTitle = gameTitle,
                        winSummary = "${winningSlot.emoji} ${winningSlot.name} (${winningSlot.multiplier}x)",
                        betCoins = totalStaked,
                        wonCoins = expectedWon,
                        userName = player?.displayName ?: "Ziku Player",
                        zikuId = player?.zikuId ?: "",
                        vipLevel = player?.vipLevel ?: 0,
                        svipLevel = player?.svipLevel ?: 0
                    )
                }
            } else null

            val totalSteps = (slots.size * 2) + winnerIndex
            for (step in 0..totalSteps) {
                if (!isActive || _selectedRoomId.value != roomId) return@launch
                updateGreedyVariant(variant) { it.copy(highlightedSlotIndex = step % slots.size) }
                val progress = step.toFloat() / totalSteps.coerceAtLeast(1).toFloat()
                delay(38L + (progress * progress * 65f).toLong())
            }

            val actualWon = settlementDeferred?.await()?.getOrElse { expectedWon } ?: 0L
            val lostCoins = if (totalStaked > 0L && actualWon == 0L) totalStaked else 0L
            val finalBalance = (coinsBeforeRound - totalStaked + actualWon).coerceAtLeast(0L)

            updateGreedyVariant(variant) { current ->
                val nextStreak = when {
                    actualWon > 0L -> current.winStreak + 1
                    totalStaked > 0L -> 0
                    else -> current.winStreak
                }
                current.copy(
                    phase = GreedyPhase.RESULT,
                    highlightedSlotIndex = winnerIndex,
                    winningSlot = winningSlot,
                    lastWonCoins = actualWon,
                    lastLostCoins = lostCoins,
                    todayWinCoins = current.todayWinCoins + actualWon,
                    totalWageredCoins = current.totalWageredCoins + totalStaked,
                    winStreak = nextStreak,
                    displayCoinsOverride = if (totalStaked > 0L) finalBalance else null,
                    recentHistory = (listOf(winningSlot) + current.recentHistory).take(10)
                )
            }

            if (actualWon > 0L) {
                _toastEvents.tryEmit("🎉 $gameTitle Win! ${winningSlot.emoji} ${winningSlot.multiplier}x -> +${formatIndianCoins(actualWon)} Coins!")
            }
            delay(2000L)
            updateGreedyVariant(variant) { it.copy(roundNumber = it.roundNumber + 1) }
        }
    }
}
