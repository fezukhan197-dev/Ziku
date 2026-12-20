package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RoomSeat
import com.example.data.UserPrivate
import com.example.data.VoiceRoom
import com.example.data.ZikuCatalog
import com.example.data.formatIndianCoins
import com.example.ui.GiftBannerStripEvent
import com.example.ui.RoomEffectsSettings
import com.example.ui.components.ZikuStyledGamePadIcon
import com.example.ui.components.ZikuStyledGiftBoxIcon
import com.example.ui.components.ZikuStyledRocketIcon
import com.example.ui.components.ZikuStyledWalletIcon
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

@Composable
fun GiftScrollingBannerStrip(
    event: GiftBannerStripEvent?,
    enabled: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = enabled && event != null,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(180)),
        modifier = modifier
    ) {
        if (event != null) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("room_gift_banner_strip")
            ) {
                val widthPx = with(LocalDensity.current) { maxWidth.toPx() }.coerceAtLeast(300f)
                val offsetX = remember(event.id) { Animatable(widthPx * 0.95f) }

                LaunchedEffect(event.id) {
                    offsetX.snapTo(widthPx * 0.95f)
                    offsetX.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 550, easing = LinearEasing)
                    )
                    kotlinx.coroutines.delay(2200L)
                    offsetX.animateTo(
                        targetValue = -widthPx * 1.15f,
                        animationSpec = tween(durationMillis = 750, easing = LinearEasing)
                    )
                    onFinished()
                }

                val stripBrush = if (event.isRocket) {
                    Brush.horizontalGradient(
                        listOf(Color(0xFF7F1D1D), Color(0xFFD97706), Color(0xFF701A75))
                    )
                } else {
                    Brush.horizontalGradient(
                        listOf(Color(0xFF4C1D95), Color(0xFFBE185D), Color(0xFF0E7490))
                    )
                }

                Surface(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, ZikuGold),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                        .graphicsLayer { translationX = offsetX.value }
                        .clip(RoundedCornerShape(50))
                        .background(stripBrush)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = event.giftEmoji, fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${event.senderName} sent ${event.giftName} to ${event.recipientName}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        if (event.comboCount > 1) {
                            Surface(
                                color = ZikuGold,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "x${event.comboCount}",
                                    color = ZikuObsidian,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = formatIndianCoins(event.coins),
                            color = ZikuGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RoomSettingsBottomSheet(
    room: VoiceRoom,
    user: UserPrivate,
    effectsSettings: RoomEffectsSettings,
    voiceConnectionState: VoiceConnectionState = VoiceConnectionState.Idle,
    voiceServerConfig: VoiceServerConfig = VoiceServerConfig(),
    onSaveVoiceServerConfig: (liveKitUrl: String, tokenEndpoint: String) -> Unit = { _, _ -> },
    onRetryVoiceConnection: () -> Unit = {},
    onToggleGiftBannerStrip: () -> Unit,
    onToggleGiftAnimations: () -> Unit,
    onToggleRocketEffects: () -> Unit,
    onToggleRoomSounds: () -> Unit,
    onSetAllEffects: (Boolean) -> Unit,
    onSaveHostRoomInfo: (title: String, country: String, category: String) -> Unit,
    onMinimizeRoom: () -> Unit,
    onExitRoom: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isHost = room.hostId == user.userId

    var editedTitle by remember(room.id, room.title) { mutableStateOf(room.title) }
    var editedCountry by remember(room.id, room.country) { mutableStateOf(room.country) }
    var editedCategory by remember(room.id, room.category) { mutableStateOf(room.category) }
    var editedLiveKitUrl by remember(voiceServerConfig.liveKitUrl) {
        mutableStateOf(voiceServerConfig.liveKitUrl)
    }
    var editedTokenEndpoint by remember(voiceServerConfig.tokenEndpoint) {
        mutableStateOf(voiceServerConfig.tokenEndpoint)
    }

    val countryChoices = remember {
        ZikuCatalog.countries.filter { !it.name.equals("All", ignoreCase = true) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ZikuMidnight,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp)
                .testTag("room_settings_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Voice Room Settings ⚙️",
                        style = MaterialTheme.typography.titleLarge,
                        color = ZikuGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${room.title} • ID: ${room.roomCode}",
                        color = ZikuCyan,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("room_settings_close_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close Settings", tint = Color.White)
                }
            }

            // Master Effects ON / OFF Header
            Surface(
                color = ZikuCardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    if (effectsSettings.anyVisualEffectEnabled) ZikuEmerald.copy(alpha = 0.55f)
                    else ZikuRuby.copy(alpha = 0.55f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "All Gift & Banner Effects",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (effectsSettings.anyVisualEffectEnabled) {
                                "Effects are currently active"
                            } else {
                                "All visual gift banners & animations muted"
                            },
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 11.sp
                        )
                    }
                    Surface(
                        color = if (effectsSettings.anyVisualEffectEnabled) ZikuRuby.copy(alpha = 0.25f)
                        else ZikuEmerald.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (effectsSettings.anyVisualEffectEnabled) ZikuRuby else ZikuEmerald
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSetAllEffects(!effectsSettings.anyVisualEffectEnabled) }
                            .testTag("room_toggle_all_effects")
                    ) {
                        Text(
                            text = if (effectsSettings.anyVisualEffectEnabled) "Turn All OFF" else "Turn All ON",
                            color = if (effectsSettings.anyVisualEffectEnabled) ZikuRuby else ZikuEmerald,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Individual Effect Toggles
            Surface(
                color = ZikuCardSurface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingsSwitchRow(
                        icon = Icons.Default.ViewCarousel,
                        iconTint = ZikuGold,
                        title = "Gift Banner Strip (पट्टी)",
                        subtitle = "Long sliding gift ribbon across the room",
                        checked = effectsSettings.giftBannerStripEnabled,
                        testTag = "room_toggle_gift_banner",
                        onToggle = onToggleGiftBannerStrip
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(horizontal = 14.dp))
                    SettingsSwitchRow(
                        icon = Icons.Default.AutoAwesome,
                        iconTint = ZikuMagenta,
                        title = "Gift Animations & Combos",
                        subtitle = "Full-screen couple, family & lucky gift bursts",
                        checked = effectsSettings.giftAnimationsEnabled,
                        testTag = "room_toggle_gift_effects",
                        onToggle = onToggleGiftAnimations
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(horizontal = 14.dp))
                    SettingsSwitchRow(
                        icon = Icons.Default.RocketLaunch,
                        iconTint = ZikuCyan,
                        title = "Giant Rocket Effects",
                        subtitle = "2 Cr / 6 Cr / 10 Cr rocket launch celebration",
                        checked = effectsSettings.rocketEffectsEnabled,
                        testTag = "room_toggle_rocket_effects",
                        onToggle = onToggleRocketEffects
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(horizontal = 14.dp))
                    SettingsSwitchRow(
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        iconTint = ZikuEmerald,
                        title = "Room & Gift Audio Cues",
                        subtitle = "Sound effects for gifts and seat events",
                        checked = effectsSettings.roomSoundsEnabled,
                        testTag = "room_toggle_room_sounds",
                        onToggle = onToggleRoomSounds
                    )
                }
            }

            // Host Room Configuration (Only if user created/owns the room)
            if (isHost) {
                Surface(
                    color = ZikuCardSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, ZikuCyan.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Host Room Info",
                            color = ZikuCyan,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        OutlinedTextField(
                            value = editedTitle,
                            onValueChange = { if (it.length <= 45) editedTitle = it },
                            label = { Text("Room Name") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ZikuCyan,
                                unfocusedBorderColor = ZikuCardElevated,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("room_settings_title_input")
                        )
                        Text("Country Tag:", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            countryChoices.take(6).forEach { c ->
                                val selected = editedCountry.equals(c.name, ignoreCase = true)
                                Surface(
                                    color = if (selected) ZikuGold.copy(alpha = 0.22f) else ZikuCardElevated,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (selected) ZikuGold else Color.Transparent),
                                    modifier = Modifier.clickable { editedCountry = c.name }
                                ) {
                                    Text(
                                        text = "${c.flag} ${c.name}",
                                        color = if (selected) ZikuGold else Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = {
                                if (editedTitle.trim().length >= 2) {
                                    onSaveHostRoomInfo(editedTitle.trim(), editedCountry, editedCategory)
                                }
                            },
                            enabled = editedTitle.trim().length >= 2,
                            colors = ButtonDefaults.buttonColors(containerColor = ZikuCyan, contentColor = ZikuObsidian),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("room_settings_save_host_button")
                        ) {
                            Text("Save Room Info", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            // Real-Time Voice Server (LiveKit)
            Surface(
                color = ZikuCardSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    1.dp,
                    when (voiceConnectionState) {
                        is VoiceConnectionState.Connected -> ZikuEmerald.copy(alpha = 0.55f)
                        is VoiceConnectionState.Error -> ZikuRuby.copy(alpha = 0.55f)
                        else -> ZikuCyan.copy(alpha = 0.35f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Real-Time Voice (LiveKit)",
                            color = ZikuGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        val (statusText, statusColor) = when (voiceConnectionState) {
                            is VoiceConnectionState.Connected ->
                                (if (voiceConnectionState.isMicPublishing) "LIVE • MIC ON" else "CONNECTED") to ZikuEmerald
                            is VoiceConnectionState.Connecting -> "CONNECTING..." to ZikuCyan
                            is VoiceConnectionState.Reconnecting -> "RECONNECTING..." to ZikuAmber
                            is VoiceConnectionState.Unconfigured -> "SETUP NEEDED" to ZikuAmber
                            is VoiceConnectionState.Error -> "ERROR" to ZikuRuby
                            VoiceConnectionState.Idle -> "IDLE" to Color.White.copy(alpha = 0.7f)
                        }
                        Surface(
                            color = statusColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, statusColor)
                        ) {
                            Text(
                                text = statusText,
                                color = statusColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    val statusHint = when (voiceConnectionState) {
                        is VoiceConnectionState.Connected ->
                            "${voiceConnectionState.participantCount} participant(s) on audio • ${voiceConnectionState.serverUrl}"
                        is VoiceConnectionState.Unconfigured -> voiceConnectionState.reason
                        is VoiceConnectionState.Error -> voiceConnectionState.message
                        is VoiceConnectionState.Connecting -> "Negotiating room audio token..."
                        is VoiceConnectionState.Reconnecting -> "Reconnecting WebRTC audio..."
                        VoiceConnectionState.Idle -> "Configure your HTTPS token endpoint for cross-device voice."
                    }
                    Text(
                        text = statusHint,
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 11.sp
                    )

                    OutlinedTextField(
                        value = editedTokenEndpoint,
                        onValueChange = { if (it.length <= 250) editedTokenEndpoint = it },
                        label = { Text("Token Endpoint (HTTPS)") },
                        placeholder = { Text("https://.../createLiveKitToken") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ZikuCyan,
                            unfocusedBorderColor = ZikuCardElevated,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("room_voice_token_endpoint_input")
                    )

                    OutlinedTextField(
                        value = editedLiveKitUrl,
                        onValueChange = { if (it.length <= 200) editedLiveKitUrl = it },
                        label = { Text("LiveKit Server URL (Optional if returned by token)") },
                        placeholder = { Text("wss://your-project.livekit.cloud") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ZikuCyan,
                            unfocusedBorderColor = ZikuCardElevated,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("room_voice_url_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onSaveVoiceServerConfig(editedLiveKitUrl, editedTokenEndpoint) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ZikuEmerald,
                                contentColor = ZikuObsidian
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("room_save_voice_config_button")
                        ) {
                            Text("Save & Connect Voice", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                        if (voiceServerConfig.isConfigured) {
                            OutlinedButton(
                                onClick = onRetryVoiceConnection,
                                border = BorderStroke(1.dp, ZikuCyan),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(46.dp)
                                    .testTag("room_retry_voice_button")
                            ) {
                                Text("Reconnect", color = ZikuCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Room Actions Row (Copy ID / Minimize / Exit)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Ziku Room ID", room.roomCode))
                    },
                    border = BorderStroke(1.dp, ZikuCyan.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = ZikuCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy ID", color = ZikuCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onMinimizeRoom()
                    },
                    border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("room_settings_minimize_button")
                ) {
                    Icon(Icons.Default.ExpandMore, contentDescription = null, tint = ZikuGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Minimize", color = ZikuGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        onDismiss()
                        onExitRoom()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ZikuRuby, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("room_settings_exit_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Exit", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.68f),
                fontSize = 11.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = ZikuObsidian,
                checkedTrackColor = ZikuEmerald,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = ZikuCardElevated
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomFourDotMenuSheet(
    room: VoiceRoom,
    mySeat: RoomSeat?,
    effectsSettings: RoomEffectsSettings,
    onOpenGiftBox: () -> Unit,
    onOpenLuckyGifts: () -> Unit,
    onOpenRocketSheet: () -> Unit,
    onOpenGames: () -> Unit,
    onToggleBannerStrip: () -> Unit,
    onToggleGiftAndRocketEffects: () -> Unit,
    onToggleSeat: () -> Unit,
    onOpenRoomSettings: () -> Unit,
    onOpenWallet: () -> Unit,
    onMinimizeRoom: () -> Unit,
    onOpenExitDialog: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ZikuMidnight,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp)
                .testTag("room_four_dot_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Room All-in-One Toolbox",
                        style = MaterialTheme.typography.titleLarge,
                        color = ZikuGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Quick access to gifts, effects, games, rocket & settings",
                        color = ZikuCyan,
                        fontSize = 12.sp
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("four_dot_close_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close Toolbox", tint = Color.White)
                }
            }

            // Row 1: Gifts, Lucky, Rocket, Games
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ToolboxTile(
                    icon = Icons.Default.AutoAwesome,
                    label = "Gift Box",
                    badge = "2M-6M",
                    tint = ZikuMagenta,
                    testTag = "four_dot_gift_box",
                    modifier = Modifier.weight(1f),
                    customIconContent = { ZikuStyledGiftBoxIcon(size = 22.dp) },
                    onClick = { onDismiss(); onOpenGiftBox() }
                )
                ToolboxTile(
                    icon = Icons.Default.AutoAwesome,
                    label = "Lucky Combo",
                    badge = "🔥 xN",
                    tint = ZikuAmber,
                    testTag = "four_dot_lucky_gift",
                    modifier = Modifier.weight(1f),
                    onClick = { onDismiss(); onOpenLuckyGifts() }
                )
                ToolboxTile(
                    icon = Icons.Default.RocketLaunch,
                    label = "Rocket",
                    badge = "2-10 Cr",
                    tint = ZikuGold,
                    testTag = "four_dot_rocket",
                    modifier = Modifier.weight(1f),
                    customIconContent = { ZikuStyledRocketIcon(size = 22.dp) },
                    onClick = { onDismiss(); onOpenRocketSheet() }
                )
                ToolboxTile(
                    icon = Icons.Default.AutoAwesome,
                    label = "Games",
                    badge = "9 Games",
                    tint = ZikuCyan,
                    testTag = "four_dot_games",
                    modifier = Modifier.weight(1f),
                    customIconContent = { ZikuStyledGamePadIcon(size = 22.dp) },
                    onClick = { onDismiss(); onOpenGames() }
                )
            }

            // Row 2: Banner Strip ON/OFF, Gift Effects ON/OFF, Mic Seat, Room Settings
            val giftFxOn = effectsSettings.giftAnimationsEnabled || effectsSettings.rocketEffectsEnabled
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ToolboxTile(
                    icon = Icons.Default.ViewCarousel,
                    label = "Banner Strip",
                    badge = if (effectsSettings.giftBannerStripEnabled) "ON" else "OFF",
                    tint = if (effectsSettings.giftBannerStripEnabled) ZikuEmerald else ZikuRuby,
                    testTag = "four_dot_toggle_banner",
                    modifier = Modifier.weight(1f),
                    onClick = onToggleBannerStrip
                )
                ToolboxTile(
                    icon = Icons.Default.AutoAwesome,
                    label = "Effects",
                    badge = if (giftFxOn) "ON" else "OFF",
                    tint = if (giftFxOn) ZikuEmerald else ZikuRuby,
                    testTag = "four_dot_toggle_effects",
                    modifier = Modifier.weight(1f),
                    onClick = onToggleGiftAndRocketEffects
                )
                ToolboxTile(
                    icon = Icons.Default.Mic,
                    label = if (mySeat != null) "Leave Seat" else "Take Seat",
                    badge = if (mySeat != null) "#${mySeat.seatIndex + 1}" else "Join",
                    tint = ZikuCyan,
                    testTag = "four_dot_seat_action",
                    modifier = Modifier.weight(1f),
                    onClick = { onDismiss(); onToggleSeat() }
                )
                ToolboxTile(
                    icon = Icons.Default.Settings,
                    label = "Settings",
                    badge = "Controls",
                    tint = ZikuGold,
                    testTag = "four_dot_settings",
                    modifier = Modifier.weight(1f),
                    onClick = { onDismiss(); onOpenRoomSettings() }
                )
            }

            // Row 3: Wallet, Minimize, Copy ID, Exit
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ToolboxTile(
                    icon = Icons.Default.AccountBalanceWallet,
                    label = "Wallet",
                    badge = "Coins",
                    tint = ZikuGold,
                    testTag = "four_dot_wallet",
                    modifier = Modifier.weight(1f),
                    customIconContent = { ZikuStyledWalletIcon(size = 22.dp) },
                    onClick = { onDismiss(); onOpenWallet() }
                )
                ToolboxTile(
                    icon = Icons.Default.ExpandMore,
                    label = "Minimize",
                    badge = "Keep Mic",
                    tint = ZikuCyan,
                    testTag = "four_dot_minimize",
                    modifier = Modifier.weight(1f),
                    onClick = { onDismiss(); onMinimizeRoom() }
                )
                ToolboxTile(
                    icon = Icons.Default.ContentCopy,
                    label = "Room ID",
                    badge = room.roomCode,
                    tint = ZikuAmber,
                    testTag = "four_dot_copy_id",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Ziku Room ID", room.roomCode))
                        onDismiss()
                    }
                )
                ToolboxTile(
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    label = "Exit Room",
                    badge = "Leave",
                    tint = ZikuRuby,
                    testTag = "four_dot_exit",
                    modifier = Modifier.weight(1f),
                    onClick = { onDismiss(); onOpenExitDialog() }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun ToolboxTile(
    icon: ImageVector,
    label: String,
    badge: String,
    tint: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    customIconContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Surface(
        color = ZikuCardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.4f)),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                if (customIconContent != null) {
                    customIconContent()
                } else {
                    Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = badge,
                color = tint,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}
