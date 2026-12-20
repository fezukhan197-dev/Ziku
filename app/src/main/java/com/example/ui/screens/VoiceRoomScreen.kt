package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.GiftCategory
import com.example.data.GiftItem
import com.example.data.GreedySlot
import com.example.data.RocketTierSpec
import com.example.data.RoomMessage
import com.example.data.RoomSeat
import com.example.data.UserPrivate
import com.example.data.VOICE_ROOM_SEAT_COUNT
import com.example.data.VoiceRoom
import com.example.data.ZikuCatalog
import com.example.data.countryFlagFor
import com.example.data.formatIndianCoins
import androidx.compose.ui.graphics.SolidColor
import com.example.ui.ActiveLuckyComboState
import com.example.ui.ArcadeAction
import com.example.ui.ArcadeHubState
import com.example.ui.CrashPhase
import com.example.ui.GiftBannerStripEvent
import com.example.ui.GreedyGameState
import com.example.ui.GreedyPhase
import com.example.ui.LuckyFruitGameState
import com.example.ui.RocketCrashState
import com.example.ui.RoomEffectsSettings
import com.example.ui.RoomGameMode
import com.example.ui.UiState
import com.example.ui.components.MaharajaThroneSeat
import com.example.ui.components.VipSvipBadgePill
import com.example.ui.components.ZikuCustomGiftEmblem
import com.example.ui.components.ZikuStyledGamePadIcon
import com.example.ui.components.ZikuStyledGiftBoxIcon
import com.example.ui.components.ZikuStyledRocketIcon
import com.example.voice.VoiceConnectionState
import com.example.voice.VoiceServerConfig
import com.example.ui.theme.ZikuAmber
import com.example.ui.theme.ZikuCardElevated
import com.example.ui.theme.ZikuCardSurface
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta
import com.example.ui.theme.ZikuMidnight
import com.example.ui.theme.ZikuObsidian
import com.example.ui.theme.ZikuRuby
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceRoomScreen(
    roomState: UiState<VoiceRoom?>,
    seatsState: UiState<List<RoomSeat>>,
    messagesState: UiState<List<RoomMessage>>,
    user: UserPrivate,
    selectedGameModeFlow: StateFlow<RoomGameMode>,
    luckyFruitStateFlow: StateFlow<LuckyFruitGameState>,
    greedyStateFlow: StateFlow<GreedyGameState>,
    crashStateFlow: StateFlow<RocketCrashState>,
    arcadeHubStateFlow: StateFlow<ArcadeHubState> = MutableStateFlow(ArcadeHubState()),
    activeLuckyComboFlow: StateFlow<ActiveLuckyComboState?>,
    roomEffectsSettingsFlow: StateFlow<RoomEffectsSettings>,
    giftBannerStripEventFlow: StateFlow<GiftBannerStripEvent?>,
    voiceConnectionStateFlow: StateFlow<VoiceConnectionState> = MutableStateFlow(VoiceConnectionState.Idle),
    voiceActiveSpeakersFlow: StateFlow<Set<String>> = MutableStateFlow(emptySet()),
    voiceServerConfigFlow: StateFlow<VoiceServerConfig> = MutableStateFlow(VoiceServerConfig()),
    onClearGiftBannerStrip: () -> Unit,
    onToggleGiftBannerStrip: () -> Unit,
    onToggleGiftAnimations: () -> Unit,
    onToggleRocketEffects: () -> Unit,
    onToggleRoomSounds: () -> Unit,
    onSetAllEffects: (Boolean) -> Unit,
    onUpdateRoomHostSettings: (title: String, country: String, category: String) -> Unit,
    onToggleSeatLock: (Int) -> Unit = {},
    onHostSetSeatMuted: (Int, Boolean) -> Unit = { _, _ -> },
    onKickSeatOccupant: (Int) -> Unit = {},
    onSaveVoiceServerConfig: (String, String) -> Unit = { _, _ -> },
    onRetryVoiceConnection: () -> Unit = {},
    onMinimizeRoom: () -> Unit,
    onLeaveRoom: () -> Unit,
    onToggleSeat: (RoomSeat) -> Unit,
    onToggleMicMute: (RoomSeat) -> Unit,
    onSendChat: (String) -> Unit,
    onSendGift: (VoiceRoom, GiftItem, String) -> Unit,
    onTriggerRocketBooster: (VoiceRoom) -> Unit,
    onFuelRocketEvent: (VoiceRoom, RocketTierSpec, Int, Long) -> Unit,
    onSelectGameMode: (RoomGameMode) -> Unit,
    onOpenWallet: () -> Unit,
    onSelectLuckyFruitChip: (amount: Long, isAllIn: Boolean) -> Unit,
    onPlaceLuckyFruitBet: (GreedySlot) -> Unit,
    onDoubleLuckyFruitBets: () -> Unit,
    onClearLuckyFruitBets: () -> Unit,
    onSelectGreedyChip: (amount: Long, isAllIn: Boolean) -> Unit,
    onPlaceGreedyBet: (GreedySlot) -> Unit,
    onPlaceGreedyFruitBasket: () -> Unit,
    onDoubleGreedyBets: () -> Unit,
    onClearGreedyBets: () -> Unit,
    onSelectCrashChip: (amount: Long, isAllIn: Boolean) -> Unit,
    onSelectCrashAutoCashout: (Double?) -> Unit,
    onPlaceCrashBet: () -> Unit,
    onDoubleCrashBet: () -> Unit,
    onClearCrashBet: () -> Unit,
    onCashOutCrash: () -> Unit,
    onArcadeAction: (ArcadeAction) -> Unit = {}
) {
    var showExitOrMinimizeDialog by remember { mutableStateOf(false) }
    BackHandler { showExitOrMinimizeDialog = true }

    val context = LocalContext.current
    var chatInput by remember { mutableStateOf("") }
    var showGiftSheet by remember { mutableStateOf(false) }
    var giftSheetInitialCategory by remember { mutableStateOf(GiftCategory.RELATIONSHIP) }
    var showGameSheet by remember { mutableStateOf(false) }
    var showRocketEventSheet by remember { mutableStateOf(false) }
    var showRoomSettingsSheet by remember { mutableStateOf(false) }
    var showFourDotSheet by remember { mutableStateOf(false) }
    var selectedSeatForAction by remember { mutableStateOf<RoomSeat?>(null) }
    var pendingSeatToClaim by remember { mutableStateOf<RoomSeat?>(null) }
    var micNotice by remember { mutableStateOf<String?>(null) }

    val room = (roomState as? UiState.Success)?.data
    val seats = (seatsState as? UiState.Success)?.data ?: emptyList()
    val messages = (messagesState as? UiState.Success)?.data ?: emptyList()
    val activeLuckyCombo by activeLuckyComboFlow.collectAsStateWithLifecycle()
    val effectsSettings by roomEffectsSettingsFlow.collectAsStateWithLifecycle()
    val giftBannerStripEvent by giftBannerStripEventFlow.collectAsStateWithLifecycle()
    val voiceConnectionState by voiceConnectionStateFlow.collectAsStateWithLifecycle()
    val voiceActiveSpeakers by voiceActiveSpeakersFlow.collectAsStateWithLifecycle()
    val voiceServerConfig by voiceServerConfigFlow.collectAsStateWithLifecycle()

    val isHost = room?.hostId == user.userId
    val mySeat = seats.firstOrNull { it.occupantUid == user.userId }
    val isMyMicUnmuted = mySeat != null && !mySeat.muted

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pendingJoin = pendingSeatToClaim
        pendingSeatToClaim = null
        if (granted) {
            micNotice = null
            if (pendingJoin != null) {
                onToggleSeat(pendingJoin)
            } else if (mySeat != null && mySeat.muted) {
                onToggleMicMute(mySeat)
            }
        } else {
            micNotice = "Microphone permission is needed to speak in live voice seats."
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val roomBackdropColors = remember(user.equippedTheme) {
        when (user.equippedTheme) {
            "THEME_BEACH_FEAST" -> listOf(Color(0xFF0C4A6E), Color(0xFF1E293B), Color(0xFF451A03))
            "THEME_STARRY_NIGHT" -> listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF090D1F))
            else -> listOf(Color(0xFF3A0F73), Color(0xFF210A44), Color(0xFF14062A))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(roomBackdropColors))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Room Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = Color(0xFF0A336E),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ZikuGold),
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("room_header_logo")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ziku_party_official_logo),
                            contentDescription = "ZIKU PARTY Logo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = countryFlagFor(room?.country ?: "India"),
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = room?.title ?: "Ziku Voice Room",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "ID: ${room?.roomCode ?: "..."} • ${room?.country ?: ""} • $VOICE_ROOM_SEAT_COUNT Seats",
                            style = MaterialTheme.typography.labelSmall,
                            color = ZikuCyan
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = { showRoomSettingsSheet = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ZikuCardSurface)
                            .testTag("room_settings_button")
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Room Settings",
                            tint = ZikuGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onMinimizeRoom,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ZikuCardSurface)
                            .testTag("room_minimize_quick_button")
                    ) {
                        Icon(
                            Icons.Default.ExpandMore,
                            contentDescription = "Minimize room",
                            tint = ZikuCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = { showExitOrMinimizeDialog = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ZikuCardSurface)
                            .testTag("room_leave_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Exit or Minimize room",
                            tint = ZikuRuby,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Equipped Vehicle / CP Pill (if any)
            val equippedVehicleSpec = remember(user.equippedVehicle) {
                ZikuCatalog.findStoreItem(user.equippedVehicle)
            }
            if (equippedVehicleSpec != null || user.cpPartnerName.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (equippedVehicleSpec != null) {
                        Surface(
                            color = equippedVehicleSpec.primaryColor.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, equippedVehicleSpec.primaryColor.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "${equippedVehicleSpec.emoji} ${equippedVehicleSpec.name}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (user.cpPartnerName.isNotBlank()) {
                        Surface(
                            color = Color(0xFFEC4899).copy(alpha = 0.22f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, Color(0xFFF472B6))
                        ) {
                            Text(
                                text = "💞 CP Lv.${maxOf(1, user.cpLevel)} • ${user.cpPartnerName}",
                                color = Color(0xFFFCE7F3),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Rocket Heat Progress Bar -> Tap to open 3-Tier Rocket Event Sheet!
            val heat = ((room?.rocketHeat ?: 0L).coerceIn(0L, 100L)).toFloat() / 100f
            val tierLevel = (room?.rocketTier ?: 1).coerceIn(1, 3)
            Surface(
                color = ZikuCardSurface.copy(alpha = 0.85f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ZikuCyan.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clickable { if (room != null) showRocketEventSheet = true }
                    .testTag("room_rocket_event_trigger")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ZikuStyledRocketIcon(size = 22.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Lv.$tierLevel Rocket Event • Tap Rewards",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${((heat * 100).toInt())}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = ZikuGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { heat },
                            color = ZikuMagenta,
                            trackColor = ZikuCardElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }

            // Compact Real-Time Voice Engine Status Pill (LiveKit)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val (voiceLabel, voiceColor) = when (val vs = voiceConnectionState) {
                    is VoiceConnectionState.Connected -> {
                        val micTxt = if (vs.isMicPublishing) "Mic Live" else "Listening"
                        "🔊 LiveKit Voice • ${vs.participantCount} online ($micTxt)" to ZikuEmerald
                    }
                    is VoiceConnectionState.Connecting -> "🔄 Connecting LiveKit audio..." to ZikuCyan
                    is VoiceConnectionState.Reconnecting -> "🔄 Reconnecting audio..." to ZikuAmber
                    is VoiceConnectionState.Unconfigured -> "⚙️ Voice Server Setup (Tap)" to ZikuAmber
                    is VoiceConnectionState.Error -> "⚠️ Voice Error (Tap to Retry)" to ZikuRuby
                    VoiceConnectionState.Idle -> "🎙️ $VOICE_ROOM_SEAT_COUNT-Seat Voice Stage" to ZikuCyan
                }
                Surface(
                    color = voiceColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, voiceColor.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .clickable {
                            when (voiceConnectionState) {
                                is VoiceConnectionState.Error -> onRetryVoiceConnection()
                                else -> showRoomSettingsSheet = true
                            }
                        }
                        .testTag("room_voice_status_pill")
                ) {
                    Text(
                        text = voiceLabel,
                        color = voiceColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = "${seats.count { it.seatIndex in 0 until VOICE_ROOM_SEAT_COUNT && it.occupantUid.isNotEmpty() }}/$VOICE_ROOM_SEAT_COUNT Seated",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Long Sliding Gift Banner Strip ("पट्टी") — Controlled ON/OFF from Room Settings & 4-Dot Menu
            GiftScrollingBannerStrip(
                event = giftBannerStripEvent,
                enabled = effectsSettings.giftBannerStripEnabled,
                onFinished = onClearGiftBannerStrip
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 9-Seat Stage:
            // Top Center = Host Seat (0)
            // Row 1 = Seats 1..4
            // Row 2 = Seats 5..8
            val seatByIdx = seats.filter { it.seatIndex in 0 until VOICE_ROOM_SEAT_COUNT }.associateBy { it.seatIndex }
            val onSeatClick: (RoomSeat) -> Unit = { seat ->
                when {
                    seat.occupantUid == user.userId -> {
                        selectedSeatForAction = seat
                    }
                    isHost && seat.seatIndex > 0 -> {
                        selectedSeatForAction = seat
                    }
                    seat.locked -> {
                        micNotice = "Seat #${seat.seatIndex + 1} is locked by the host."
                    }
                    seat.occupantUid.isEmpty() -> {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            onToggleSeat(seat)
                        } else {
                            pendingSeatToClaim = seat
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                    else -> {
                        micNotice = "Seat #${seat.seatIndex + 1} is occupied by ${seat.occupantName}."
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Center Host Seat (Seat 0)
                MaharajaThroneSeat(
                    seat = seatByIdx[0] ?: RoomSeat(seatIndex = 0),
                    isHostThrone = true,
                    currentUid = user.userId,
                    activeSpeakers = voiceActiveSpeakers,
                    onClick = onSeatClick
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Row 1: Seats 1..4
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (idx in 1..4) {
                        MaharajaThroneSeat(
                            seat = seatByIdx[idx] ?: RoomSeat(seatIndex = idx),
                            isHostThrone = false,
                            currentUid = user.userId,
                            activeSpeakers = voiceActiveSpeakers,
                            onClick = onSeatClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Row 2: Seats 5..8
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (idx in 5..8) {
                        MaharajaThroneSeat(
                            seat = seatByIdx[idx] ?: RoomSeat(seatIndex = idx),
                            isHostThrone = false,
                            currentUid = user.userId,
                            activeSpeakers = voiceActiveSpeakers,
                            onClick = onSeatClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (!micNotice.isNullOrBlank()) {
                Text(
                    text = micNotice!!,
                    color = ZikuAmber,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Live Room Chat Stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                itemsIndexed(
                    items = messages,
                    key = { idx, msg -> msg.id.ifEmpty { "room_msg_${idx}_${msg.senderId}_${msg.text.hashCode()}" } }
                ) { _, msg ->
                    RoomChatBubble(msg = msg)
                }
            }

            // Rocket System Positioned Directly Above Gift Box + Quick Lucky Combo Pill
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 12.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val combo = activeLuckyCombo
                    if (room != null && combo != null) {
                        val secsLeft = ((combo.remainingMillis + 999L) / 1000L).coerceAtLeast(1L)
                        Surface(
                            color = Color(0xFF701A75),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, ZikuGold),
                            modifier = Modifier
                                .clickable { onSendGift(room, combo.gift, combo.recipientName) }
                                .testTag("room_quick_combo_button")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${combo.gift.emoji} x${combo.comboCount} 🔥",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = ZikuGold
                                )
                                Text(
                                    text = "COMBO ${secsLeft}s",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Floating Rocket Launcher directly above the Gift Box on the right!
                    if (room != null) {
                        Surface(
                            color = Color(0xFF2D1259),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .border(
                                    1.5.dp,
                                    Brush.linearGradient(listOf(ZikuGold, ZikuMagenta)),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { showRocketEventSheet = true }
                                .testTag("room_rocket_booster")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ZikuStyledRocketIcon(size = 24.dp)
                                Text(
                                    text = "ROCKET",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ZikuGold
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Control Dock: Chat Input + Mic + 4-Dot Menu + Game + Quick Gift + Gift Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ZikuMidnight.copy(alpha = 0.95f))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Sleek Compact Chat Input Pill
                Surface(
                    color = ZikuCardSurface,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, if (chatInput.isNotEmpty()) ZikuCyan else ZikuCardElevated),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (chatInput.isEmpty()) {
                                Text(
                                    text = "Chat...",
                                    color = Color.White.copy(alpha = 0.55f),
                                    fontSize = 13.sp,
                                    maxLines = 1
                                )
                            }
                            BasicTextField(
                                value = chatInput,
                                onValueChange = { if (it.length <= 250) chatInput = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.White,
                                    fontSize = 13.sp
                                ),
                                cursorBrush = SolidColor(ZikuCyan),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("room_chat_input")
                            )
                        }
                        IconButton(
                            onClick = {
                                if (chatInput.isNotBlank()) {
                                    onSendChat(chatInput)
                                    chatInput = ""
                                }
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("room_send_chat_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send room chat",
                                tint = ZikuCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Mute / Unmute Mic Button
                IconButton(
                    onClick = {
                        if (mySeat == null) {
                            val empty = seats.firstOrNull { it.occupantUid.isEmpty() }
                            if (empty != null) {
                                onToggleSeat(empty)
                            }
                        } else if (mySeat.muted) {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                onToggleMicMute(mySeat)
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        } else {
                            onToggleMicMute(mySeat)
                        }
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isMyMicUnmuted) ZikuEmerald else ZikuCardElevated)
                        .testTag("room_mic_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isMyMicUnmuted) Icons.Default.Mic else Icons.Default.MicOff,
                        contentDescription = if (isMyMicUnmuted) "Mute mic" else "Unmute mic",
                        tint = if (isMyMicUnmuted) ZikuObsidian else Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // 4-Dot All-in-One Toolbox Button
                IconButton(
                    onClick = { showFourDotSheet = true },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ZikuCardElevated)
                        .border(1.dp, ZikuGold.copy(alpha = 0.55f), CircleShape)
                        .testTag("room_four_dot_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Apps,
                        contentDescription = "Open Room Toolbox Menu",
                        tint = ZikuGold,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Isolated Room Games Dock Button (Lucky Fruit 30s + Greedy Wheel 30s + Rocket Crash 10s)
                GreedyDockButton(
                    selectedGameModeFlow = selectedGameModeFlow,
                    luckyFruitStateFlow = luckyFruitStateFlow,
                    greedyStateFlow = greedyStateFlow,
                    crashStateFlow = crashStateFlow,
                    onClick = { showGameSheet = true }
                )

                // Extra Quick Lucky / Combo Gift Button
                IconButton(
                    onClick = {
                        giftSheetInitialCategory = GiftCategory.LUCKY_COMBO
                        showGiftSheet = true
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFF7C3AED), Color(0xFFEC4899))))
                        .border(1.dp, ZikuGold, CircleShape)
                        .testTag("room_quick_gift_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Open Lucky Combo Gifts",
                        tint = ZikuGold,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // Main Gift Box Button (custom jeweled Gift Chest style!)
                IconButton(
                    onClick = {
                        giftSheetInitialCategory = GiftCategory.RELATIONSHIP
                        showGiftSheet = true
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFF4C1D95), ZikuMagenta, ZikuAmber)))
                        .border(1.2.dp, ZikuGold.copy(alpha = 0.85f), CircleShape)
                        .testTag("room_gift_box_button")
                ) {
                    ZikuStyledGiftBoxIcon(size = 22.dp)
                }
            }
        }
    }

    if (showGiftSheet && room != null) {
        GiftBoxBottomSheet(
            user = user,
            room = room,
            seats = seats,
            activeLuckyCombo = activeLuckyCombo,
            initialCategory = giftSheetInitialCategory,
            onDismiss = { showGiftSheet = false },
            onSendGift = { gift, recipient ->
                if (!gift.isCombo) {
                    showGiftSheet = false
                }
                onSendGift(room, gift, recipient)
            }
        )
    }

    if (showFourDotSheet && room != null) {
        RoomFourDotMenuSheet(
            room = room,
            mySeat = mySeat,
            effectsSettings = effectsSettings,
            onOpenGiftBox = {
                giftSheetInitialCategory = GiftCategory.RELATIONSHIP
                showGiftSheet = true
            },
            onOpenLuckyGifts = {
                giftSheetInitialCategory = GiftCategory.LUCKY_COMBO
                showGiftSheet = true
            },
            onOpenRocketSheet = { showRocketEventSheet = true },
            onOpenGames = { showGameSheet = true },
            onToggleBannerStrip = onToggleGiftBannerStrip,
            onToggleGiftAndRocketEffects = {
                val currentlyOn = effectsSettings.giftAnimationsEnabled || effectsSettings.rocketEffectsEnabled
                if (currentlyOn) {
                    if (effectsSettings.giftAnimationsEnabled) onToggleGiftAnimations()
                    if (effectsSettings.rocketEffectsEnabled) onToggleRocketEffects()
                } else {
                    if (!effectsSettings.giftAnimationsEnabled) onToggleGiftAnimations()
                    if (!effectsSettings.rocketEffectsEnabled) onToggleRocketEffects()
                }
            },
            onToggleSeat = {
                if (mySeat != null) {
                    onToggleSeat(mySeat)
                } else {
                    val empty = seats.firstOrNull { it.occupantUid.isEmpty() }
                    if (empty != null) onToggleSeat(empty)
                }
            },
            onOpenRoomSettings = { showRoomSettingsSheet = true },
            onOpenWallet = onOpenWallet,
            onMinimizeRoom = onMinimizeRoom,
            onOpenExitDialog = { showExitOrMinimizeDialog = true },
            onDismiss = { showFourDotSheet = false }
        )
    }

    if (showRoomSettingsSheet && room != null) {
        RoomSettingsBottomSheet(
            room = room,
            user = user,
            effectsSettings = effectsSettings,
            voiceConnectionState = voiceConnectionState,
            voiceServerConfig = voiceServerConfig,
            onSaveVoiceServerConfig = onSaveVoiceServerConfig,
            onRetryVoiceConnection = onRetryVoiceConnection,
            onToggleGiftBannerStrip = onToggleGiftBannerStrip,
            onToggleGiftAnimations = onToggleGiftAnimations,
            onToggleRocketEffects = onToggleRocketEffects,
            onToggleRoomSounds = onToggleRoomSounds,
            onSetAllEffects = onSetAllEffects,
            onSaveHostRoomInfo = { title, country, category ->
                onUpdateRoomHostSettings(title, country, category)
            },
            onMinimizeRoom = onMinimizeRoom,
            onExitRoom = onLeaveRoom,
            onDismiss = { showRoomSettingsSheet = false }
        )
    }

    selectedSeatForAction?.let { targetSeat ->
        SeatActionDialog(
            seat = targetSeat,
            isMine = targetSeat.occupantUid == user.userId,
            isHost = isHost,
            onDismiss = { selectedSeatForAction = null },
            onToggleSelfMic = {
                selectedSeatForAction = null
                if (targetSeat.muted) {
                    val hasPerm = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasPerm) {
                        onToggleMicMute(targetSeat)
                    } else {
                        pendingSeatToClaim = null
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                } else {
                    onToggleMicMute(targetSeat)
                }
            },
            onLeaveOrTakeSeat = {
                selectedSeatForAction = null
                if (targetSeat.occupantUid == user.userId) {
                    onToggleSeat(targetSeat)
                } else {
                    val hasPerm = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasPerm) {
                        onToggleSeat(targetSeat)
                    } else {
                        pendingSeatToClaim = targetSeat
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            },
            onHostSetMuted = { muted ->
                selectedSeatForAction = null
                onHostSetSeatMuted(targetSeat.seatIndex, muted)
            },
            onKickParticipant = {
                selectedSeatForAction = null
                onKickSeatOccupant(targetSeat.seatIndex)
            },
            onToggleLock = {
                selectedSeatForAction = null
                onToggleSeatLock(targetSeat.seatIndex)
            }
        )
    }

    if (showExitOrMinimizeDialog) {
        RoomExitOrMinimizeDialog(
            roomTitle = room?.title ?: "Ziku Voice Room",
            onDismiss = { showExitOrMinimizeDialog = false },
            onMinimize = {
                showExitOrMinimizeDialog = false
                onMinimizeRoom()
            },
            onExit = {
                showExitOrMinimizeDialog = false
                onLeaveRoom()
            }
        )
    }

    if (showGameSheet) {
        RoomGamesBottomSheet(
            userCoins = user.coins,
            selectedGameModeFlow = selectedGameModeFlow,
            luckyFruitStateFlow = luckyFruitStateFlow,
            greedyStateFlow = greedyStateFlow,
            crashStateFlow = crashStateFlow,
            arcadeHubStateFlow = arcadeHubStateFlow,
            onSelectGameMode = onSelectGameMode,
            onArcadeAction = onArcadeAction,
            onDismiss = { showGameSheet = false },
            onOpenWallet = {
                showGameSheet = false
                onOpenWallet()
            },
            onSelectLuckyFruitChip = onSelectLuckyFruitChip,
            onPlaceLuckyFruitBet = onPlaceLuckyFruitBet,
            onDoubleLuckyFruitBets = onDoubleLuckyFruitBets,
            onClearLuckyFruitBets = onClearLuckyFruitBets,
            onSelectGreedyChip = onSelectGreedyChip,
            onPlaceGreedyBet = onPlaceGreedyBet,
            onPlaceGreedyFruitBasket = onPlaceGreedyFruitBasket,
            onDoubleGreedyBets = onDoubleGreedyBets,
            onClearGreedyBets = onClearGreedyBets,
            onSelectCrashChip = onSelectCrashChip,
            onSelectCrashAutoCashout = onSelectCrashAutoCashout,
            onPlaceCrashBet = onPlaceCrashBet,
            onDoubleCrashBet = onDoubleCrashBet,
            onClearCrashBet = onClearCrashBet,
            onCashOutCrash = onCashOutCrash
        )
    }

    if (showRocketEventSheet && room != null) {
        RocketEventBottomSheet(
            user = user,
            room = room,
            onDismiss = { showRocketEventSheet = false },
            onFuelRocket = { tierSpec, boostPct, cost ->
                onFuelRocketEvent(room, tierSpec, boostPct, cost)
            }
        )
    }
}

@Composable
private fun GreedyDockButton(
    selectedGameModeFlow: StateFlow<RoomGameMode>,
    luckyFruitStateFlow: StateFlow<LuckyFruitGameState>,
    greedyStateFlow: StateFlow<GreedyGameState>,
    crashStateFlow: StateFlow<RocketCrashState>,
    onClick: () -> Unit
) {
    val mode by selectedGameModeFlow.collectAsStateWithLifecycle()
    val luckyState by luckyFruitStateFlow.collectAsStateWithLifecycle()
    val greedyState by greedyStateFlow.collectAsStateWithLifecycle()
    val crashState by crashStateFlow.collectAsStateWithLifecycle()

    val urgent = when (mode) {
        RoomGameMode.LUCKY_FRUIT -> luckyState.phase == GreedyPhase.BETTING && luckyState.remainingSeconds <= 5
        RoomGameMode.GREEDY -> greedyState.phase == GreedyPhase.BETTING && greedyState.remainingSeconds <= 5
        RoomGameMode.ROCKET_CRASH -> crashState.phase == CrashPhase.BETTING && crashState.remainingSeconds <= 3
    }
    val labelText = when (mode) {
        RoomGameMode.LUCKY_FRUIT -> when (luckyState.phase) {
            GreedyPhase.BETTING -> "${luckyState.remainingSeconds}s"
            GreedyPhase.SPINNING -> "SPIN"
            GreedyPhase.RESULT -> "WIN"
        }
        RoomGameMode.GREEDY -> when (greedyState.phase) {
            GreedyPhase.BETTING -> "${greedyState.remainingSeconds}s"
            GreedyPhase.SPINNING -> "SPIN"
            GreedyPhase.RESULT -> "WIN"
        }
        RoomGameMode.ROCKET_CRASH -> when (crashState.phase) {
            CrashPhase.BETTING -> "${crashState.remainingSeconds}s"
            CrashPhase.FLYING -> String.format(Locale.US, "%.1fx", crashState.currentMultiplier)
            CrashPhase.CRASHED -> "BOOM"
        }
    }

    IconButton(
        onClick = onClick,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(40.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF2E1065), Color(0xFF1D4ED8).copy(alpha = 0.45f))
                )
            )
            .border(1.2.dp, if (urgent) ZikuRuby else ZikuGold.copy(alpha = 0.85f), CircleShape)
            .testTag("room_game_button")
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ZikuStyledGamePadIcon(size = 18.dp)
            Text(
                text = labelText,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (urgent) ZikuRuby else ZikuCyan,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SeatActionDialog(
    seat: RoomSeat,
    isMine: Boolean,
    isHost: Boolean,
    onDismiss: () -> Unit,
    onToggleSelfMic: () -> Unit,
    onLeaveOrTakeSeat: () -> Unit,
    onHostSetMuted: (Boolean) -> Unit,
    onKickParticipant: () -> Unit,
    onToggleLock: () -> Unit
) {
    val isOccupied = seat.occupantUid.isNotEmpty()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZikuMidnight,
        title = {
            Text(
                text = when {
                    isMine -> "Seat #${seat.seatIndex + 1} (You)"
                    isOccupied -> "Host Controls • ${seat.occupantName}"
                    else -> "Host Seat #${seat.seatIndex + 1}"
                },
                color = ZikuGold,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (isMine) {
                    Button(
                        onClick = onToggleSelfMic,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (seat.muted) ZikuEmerald else ZikuAmber,
                            contentColor = ZikuObsidian
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("seat_dialog_toggle_mic")
                    ) {
                        Icon(
                            imageVector = if (seat.muted) Icons.Default.Mic else Icons.Default.MicOff,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (seat.muted) "Unmute Microphone" else "Mute Microphone",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    OutlinedButton(
                        onClick = onLeaveOrTakeSeat,
                        border = BorderStroke(1.dp, ZikuRuby),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("seat_dialog_leave_seat")
                    ) {
                        Text("Step Down From Seat", color = ZikuRuby, fontWeight = FontWeight.Bold)
                    }
                } else if (isHost && seat.seatIndex > 0) {
                    if (isOccupied) {
                        Button(
                            onClick = { onHostSetMuted(!seat.muted) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (seat.muted) ZikuEmerald else ZikuAmber,
                                contentColor = ZikuObsidian
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("host_seat_mute_button")
                        ) {
                            Icon(
                                imageVector = if (seat.muted) Icons.Default.Mic else Icons.Default.MicOff,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (seat.muted) "Unmute Participant" else "Mute Participant",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Button(
                            onClick = onKickParticipant,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ZikuRuby,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("host_seat_kick_button")
                        ) {
                            Icon(Icons.Default.PersonRemove, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Remove From Seat", fontWeight = FontWeight.ExtraBold)
                        }
                    } else if (!seat.locked) {
                        Button(
                            onClick = onLeaveOrTakeSeat,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ZikuCyan,
                                contentColor = ZikuObsidian
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("host_seat_move_button")
                        ) {
                            Text("Move to Seat #${seat.seatIndex + 1}", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    OutlinedButton(
                        onClick = onToggleLock,
                        border = BorderStroke(1.dp, if (seat.locked) ZikuEmerald else ZikuRuby),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("host_seat_lock_button")
                    ) {
                        Icon(
                            imageVector = if (seat.locked) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (seat.locked) ZikuEmerald else ZikuRuby,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (seat.locked) "Unlock Seat" else "Lock Seat",
                            color = if (seat.locked) ZikuEmerald else ZikuRuby,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White)
            }
        }
    )
}

@Composable
private fun RoomChatBubble(msg: RoomMessage) {
    val bgColor = when (msg.msgType) {
        "ROCKET" -> ZikuMagenta.copy(alpha = 0.26f)
        "GIFT" -> ZikuAmber.copy(alpha = 0.22f)
        "GAME" -> ZikuCyan.copy(alpha = 0.18f)
        "SYSTEM" -> Color(0xFF312E81).copy(alpha = 0.55f)
        else -> ZikuCardSurface.copy(alpha = 0.78f)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (msg.vipLevel > 0 || msg.svipLevel > 0) {
                VipSvipBadgePill(vipLevel = msg.vipLevel, svipLevel = msg.svipLevel)
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = if (msg.msgType == "SYSTEM") msg.text else "${msg.senderName}: ${msg.text}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (msg.msgType == "ROCKET") ZikuGold else Color.White
            )
        }
    }
}

@Composable
private fun RoomExitOrMinimizeDialog(
    roomTitle: String,
    onDismiss: () -> Unit,
    onMinimize: () -> Unit,
    onExit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZikuMidnight,
        title = {
            Text(
                text = "Leave or Minimize Room?",
                color = ZikuGold,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Minimize '$roomTitle' to keep talking on mic while using Home, Messages, or Profile — or exit completely.",
                    color = Color.White.copy(alpha = 0.86f),
                    fontSize = 13.sp
                )
                Button(
                    onClick = onMinimize,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ZikuCyan,
                        contentColor = ZikuObsidian
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("room_dialog_minimize_button")
                ) {
                    Icon(Icons.Default.ExpandMore, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Minimize Room (Keep Talking)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
                Button(
                    onClick = onExit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ZikuRuby,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("room_dialog_exit_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Exit Room",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Stay in Room", color = Color.White)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GiftBoxBottomSheet(
    user: UserPrivate,
    room: VoiceRoom,
    seats: List<RoomSeat>,
    activeLuckyCombo: ActiveLuckyComboState?,
    initialCategory: GiftCategory = GiftCategory.LUCKY_COMBO,
    onDismiss: () -> Unit,
    onSendGift: (GiftItem, String) -> Unit
) {
    val recipients = remember(seats, room) {
        val seatedNames = seats.filter { it.occupantUid.isNotEmpty() }.map { it.occupantName }
        (listOf(room.hostName) + seatedNames).distinct()
    }
    val categoryTabs = remember {
        listOf(
            GiftCategory.LUCKY_COMBO to "Lucky Combo",
            GiftCategory.RELATIONSHIP to "Relationship",
            GiftCategory.FAMILY to "Family",
            GiftCategory.ROCKET_CLASSIC to "Rocket & Classic"
        )
    }
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    val filteredGifts = remember(selectedCategory) {
        ZikuCatalog.gifts.filter { it.category == selectedCategory }
    }
    var selectedRecipient by remember { mutableStateOf(recipients.firstOrNull() ?: room.hostName) }
    var selectedGift by remember(initialCategory) {
        mutableStateOf(
            ZikuCatalog.gifts.firstOrNull { it.category == initialCategory } ?: ZikuCatalog.gifts.first()
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZikuMidnight,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ZikuStyledGiftBoxIcon(size = 24.dp)
                    Text(
                        text = "Luxury Gift Vault",
                        style = MaterialTheme.typography.titleLarge,
                        color = ZikuGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${formatIndianCoins(user.coins)} Coins",
                    style = MaterialTheme.typography.labelLarge,
                    color = ZikuCyan,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text("Send To:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(recipients) { name ->
                    FilterChip(
                        selected = selectedRecipient == name,
                        onClick = { selectedRecipient = name },
                        label = { Text(name) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(categoryTabs, key = { it.first.name }) { (cat, label) ->
                    val isTabSel = selectedCategory == cat
                    Surface(
                        color = if (isTabSel) ZikuMagenta else ZikuCardSurface,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            1.dp,
                            if (isTabSel) ZikuGold else Color.White.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier
                            .clickable {
                                selectedCategory = cat
                                val firstInCat = ZikuCatalog.gifts.firstOrNull { it.category == cat }
                                if (firstInCat != null) selectedGift = firstInCat
                            }
                            .testTag("gift_tab_${cat.name.lowercase()}")
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontWeight = if (isTabSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                items(filteredGifts, key = { it.id }) { gift ->
                    val isSel = selectedGift.id == gift.id
                    Surface(
                        color = if (isSel) Color(0xFF2E125E) else ZikuCardSurface,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .width(116.dp)
                            .border(
                                width = if (isSel) 2.dp else 1.dp,
                                color = if (isSel) ZikuGold else gift.accentColor.copy(alpha = 0.28f),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { selectedGift = gift }
                            .testTag("gift_item_${gift.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ZikuCustomGiftEmblem(gift = gift, size = 56.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = gift.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = formatIndianCoins(gift.coins),
                                style = MaterialTheme.typography.labelSmall,
                                color = ZikuGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            val tagText = when {
                                gift.triggersRocket -> "ROCKET"
                                gift.isCombo -> "COMBO"
                                gift.category == GiftCategory.RELATIONSHIP -> "COUPLE"
                                gift.category == GiftCategory.FAMILY -> "FAMILY"
                                else -> "LUXURY"
                            }
                            Surface(
                                color = gift.accentColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.8.dp, gift.accentColor.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = tagText,
                                    fontSize = 8.sp,
                                    color = gift.accentColor,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            val matchingCombo = activeLuckyCombo?.takeIf {
                it.gift.id == selectedGift.id && it.recipientName == selectedRecipient
            }
            if (selectedGift.isCombo) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { onSendGift(selectedGift, selectedRecipient) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (matchingCombo != null) Color(0xFFD97706) else ZikuMagenta
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("send_gift_confirm_button")
                    ) {
                        val secsLeft = matchingCombo?.let { ((it.remainingMillis + 999L) / 1000L).coerceAtLeast(1L) }
                        Text(
                            text = if (matchingCombo != null) {
                                "🔥 COMBO x${matchingCombo.comboCount} • TAP FAST (${secsLeft}s)"
                            } else {
                                "Send Lucky Combo (${formatIndianCoins(selectedGift.coins)})"
                            },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("Done", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Button(
                    onClick = { onSendGift(selectedGift, selectedRecipient) },
                    colors = ButtonDefaults.buttonColors(containerColor = ZikuMagenta),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("send_gift_confirm_button")
                ) {
                    Text(
                        text = "Send ${selectedGift.name} (${formatIndianCoins(selectedGift.coins)})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
