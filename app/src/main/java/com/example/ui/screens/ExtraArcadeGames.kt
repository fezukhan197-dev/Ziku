package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GreedySlot
import com.example.data.ZikuCatalog
import com.example.data.ZikuRoomGameId
import com.example.data.formatGameChip
import com.example.data.formatIndianCoins
import com.example.ui.ArcadeAction
import com.example.ui.CrashFlightMode
import com.example.ui.CrashPhase
import com.example.ui.DragonVaultState
import com.example.ui.GreedyGameState
import com.example.ui.GreedyPhase
import com.example.ui.RocketCrashState
import com.example.ui.Royal777SlotState
import com.example.ui.components.ZikuStyledRocketIcon
import com.example.ui.components.ZikuUniqueGameIcon
import com.example.ui.theme.ZikuCardSurface
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta
import com.example.ui.theme.ZikuObsidian
import com.example.ui.theme.ZikuRuby
import com.example.ui.theme.ZikuViolet
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin

// ─────────────────────────────────────────────────────────────────────────────
// SOLID / SLOT GAME #2 — Royal 777 Triple-Reel Slots (Purple & Gold Vegas Rig)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun Royal777SlotGameContent(
    availableCoins: Long,
    state: Royal777SlotState,
    onAction: (ArcadeAction) -> Unit
) {
    val stake = if (state.isAllInSelected) availableCoins else state.selectedChip
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF321262), Color(0xFF1D0A3E), Color(0xFF12062B))
                )
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ZikuUniqueGameIcon(gameId = ZikuRoomGameId.SOLID_ROYAL_777, size = 32.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Royal 777 Slots",
                        style = MaterialTheme.typography.titleLarge,
                        color = ZikuGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Spin #${state.spinNumber} • Triple Match up to 50x",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE9D5FF)
                    )
                }
            }
            CompactCoinPill(availableCoins)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Turbo Toggle + Fever Multiplier Meter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (state.isTurboMode) ZikuCyan.copy(alpha = 0.22f) else Color(0xFF2B1358),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (state.isTurboMode) ZikuCyan else Color.White.copy(alpha = 0.2f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = !state.isSpinning) { onAction(ArcadeAction.ToggleRoyal777Turbo) }
                    .testTag("royal_777_turbo_toggle")
            ) {
                Text(
                    text = if (state.isTurboMode) "⚡ Turbo ON" else "⚡ Turbo OFF",
                    color = if (state.isTurboMode) ZikuCyan else Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            Surface(
                color = if (state.feverStreak >= 3) ZikuGold.copy(alpha = 0.24f) else Color(0xFF2B1358),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (state.feverStreak >= 3) ZikuGold else ZikuGold.copy(alpha = 0.35f)),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (state.feverStreak >= 3) {
                        "🔥 Fever 3/3 • +50% BOOST READY!"
                    } else {
                        "🔥 Fever ${state.feverStreak}/3 • Win 3x for +50%"
                    },
                    color = if (state.feverStreak >= 3) ZikuGold else Color(0xFFE9D5FF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Paytable Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            listOf("7️⃣x50", "👑x25", "💎x15", "🔔x10", "Pair x2").forEach { item ->
                Surface(
                    color = Color(0xFF4C1D95).copy(alpha = 0.65f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.45f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ZikuGold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.padding(vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Triple Metallic Slot Reels
        Surface(
            color = Color(0xFF120726),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.5.dp, if (state.lastWonCoins > 0L) ZikuEmerald else ZikuGold),
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    state.reels.forEachIndexed { idx, sym ->
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                2.dp,
                                if (state.isSpinning) ZikuCyan else ZikuGold.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(92.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xFF3E1878), Color(0xFF230C4C), Color(0xFF3E1878))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = sym,
                                    fontSize = 42.sp,
                                    modifier = Modifier.testTag("royal_777_reel_$idx")
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    color = when {
                        state.lastWonCoins > 0L -> ZikuEmerald.copy(alpha = 0.2f)
                        state.lastLostCoins > 0L -> ZikuRuby.copy(alpha = 0.18f)
                        else -> Color(0xFF2B1059)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.lastResultLabel,
                        color = when {
                            state.lastWonCoins > 0L -> ZikuEmerald
                            state.lastLostCoins > 0L -> Color(0xFFFFB4C2)
                            else -> ZikuGold
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Chip Selector Row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(ZikuCatalog.greedyChipOptions) { chip ->
                val selected = !state.isAllInSelected && state.selectedChip == chip
                FilterChip(
                    selected = selected,
                    onClick = { onAction(ArcadeAction.SelectRoyal777Chip(chip, false)) },
                    label = { Text(formatGameChip(chip), fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ZikuGold,
                        selectedLabelColor = ZikuObsidian,
                        containerColor = Color(0xFF2B1358),
                        labelColor = Color.White
                    )
                )
            }
            item {
                FilterChip(
                    selected = state.isAllInSelected,
                    onClick = { onAction(ArcadeAction.SelectRoyal777Chip(availableCoins, true)) },
                    label = { Text("ALL-IN", fontWeight = FontWeight.ExtraBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ZikuMagenta,
                        selectedLabelColor = Color.White,
                        containerColor = Color(0xFF2B1358),
                        labelColor = ZikuMagenta
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { onAction(ArcadeAction.SpinRoyal777) },
            enabled = !state.isSpinning && availableCoins > 0L && stake > 0L,
            colors = ButtonDefaults.buttonColors(containerColor = ZikuGold, contentColor = ZikuObsidian),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("royal_777_spin_button")
        ) {
            Text(
                text = if (state.isSpinning) {
                    "SPINNING REELS..."
                } else {
                    "🎰 SPIN ROYAL 777 (${formatGameChip(stake)})"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            items(state.recentResults) { badge ->
                Surface(
                    color = Color(0xFF291152),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = badge,
                        fontSize = 11.sp,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SOLID / SLOT GAME #3 — Dragon Vault 3x3 Solid Block Grid (Emerald & Amber)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun DragonVaultGameContent(
    availableCoins: Long,
    state: DragonVaultState,
    onAction: (ArcadeAction) -> Unit
) {
    val stake = if (state.isAllInSelected) availableCoins else state.selectedChip
    val selectedTarget = ZikuCatalog.dragonVaultTargets.firstOrNull { it.id == state.selectedTargetId }
        ?: ZikuCatalog.dragonVaultTargets.first()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0E3B2B), Color(0xFF09251D), Color(0xFF061613))
                )
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ZikuUniqueGameIcon(gameId = ZikuRoomGameId.SOLID_DRAGON_VAULT, size = 32.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Dragon Vault Solid",
                        style = MaterialTheme.typography.titleLarge,
                        color = ZikuGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Vault #${state.roundNumber} • Match 3 Solid Blocks on 3x3 Grid",
                        style = MaterialTheme.typography.labelSmall,
                        color = ZikuEmerald
                    )
                }
            }
            CompactCoinPill(availableCoins)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (state.isTurboMode) ZikuCyan.copy(alpha = 0.22f) else Color(0xFF0E2F26),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (state.isTurboMode) ZikuCyan else Color.White.copy(alpha = 0.2f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = !state.isUnlocking) { onAction(ArcadeAction.ToggleDragonVaultTurbo) }
                    .testTag("dragon_vault_turbo_toggle")
            ) {
                Text(
                    text = if (state.isTurboMode) "⚡ Turbo ON" else "⚡ Turbo OFF",
                    color = if (state.isTurboMode) ZikuCyan else Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            Surface(
                color = if (state.feverStreak >= 3) ZikuGold.copy(alpha = 0.24f) else Color(0xFF0E2F26),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (state.feverStreak >= 3) ZikuGold else ZikuEmerald.copy(alpha = 0.45f)),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (state.feverStreak >= 3) {
                        "🔥 Dragon Fever 3/3 • +50% BOOST READY!"
                    } else {
                        "🔥 Dragon Fever ${state.feverStreak}/3 • +50% on 3 Wins"
                    },
                    color = if (state.feverStreak >= 3) ZikuGold else ZikuEmerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Choose Solid Block Seal Target
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ZikuCatalog.dragonVaultTargets.forEach { target ->
                val isSelected = state.selectedTargetId == target.id
                Surface(
                    color = if (isSelected) target.accentColor.copy(alpha = 0.24f) else Color(0xFF0E2F26),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) ZikuGold else target.accentColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = !state.isUnlocking) {
                            onAction(ArcadeAction.SelectDragonVaultTarget(target.id))
                        }
                        .testTag("dragon_target_${target.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(target.emoji, fontSize = 22.sp)
                        Text(
                            text = target.name,
                            fontSize = 11.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "x${target.multiplier}",
                            fontSize = 13.sp,
                            color = ZikuGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 3x3 Solid Gold & Jade Vault Blocks
        Surface(
            color = Color(0xFF061B15),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, ZikuGold.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (row in 0 until 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (col in 0 until 3) {
                            val tile = state.tiles[row * 3 + col]
                            val tileBg = when {
                                tile.isMatched -> ZikuGold.copy(alpha = 0.30f)
                                tile.revealed -> Color(0xFF103F31)
                                else -> Color(0xFF1A2824)
                            }
                            val tileBorder = when {
                                tile.isMatched -> ZikuGold
                                tile.revealed -> ZikuEmerald.copy(alpha = 0.55f)
                                else -> Color.White.copy(alpha = 0.16f)
                            }
                            Surface(
                                color = tileBg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(if (tile.isMatched) 2.5.dp else 1.2.dp, tileBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(tile.emoji, fontSize = 28.sp)
                                }
                            }
                        }
                    }
                }

                if (state.lastWonCoins > 0L || state.lastLostCoins > 0L) {
                    Text(
                        text = if (state.lastWonCoins > 0L) {
                            "🎉 VAULT CRACKED x${state.lastMultiplier} -> +${formatIndianCoins(state.lastWonCoins)} Coins!"
                        } else {
                            "Vault sealed this turn — Try ${selectedTarget.emoji} again!"
                        },
                        color = if (state.lastWonCoins > 0L) ZikuEmerald else Color(0xFFFFB4C2),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(ZikuCatalog.greedyChipOptions) { chip ->
                val selected = !state.isAllInSelected && state.selectedChip == chip
                FilterChip(
                    selected = selected,
                    onClick = { onAction(ArcadeAction.SelectDragonVaultChip(chip, false)) },
                    label = { Text(formatGameChip(chip), fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ZikuGold,
                        selectedLabelColor = ZikuObsidian,
                        containerColor = Color(0xFF0E2F26),
                        labelColor = Color.White
                    )
                )
            }
            item {
                FilterChip(
                    selected = state.isAllInSelected,
                    onClick = { onAction(ArcadeAction.SelectDragonVaultChip(availableCoins, true)) },
                    label = { Text("ALL-IN", fontWeight = FontWeight.ExtraBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ZikuMagenta,
                        selectedLabelColor = Color.White,
                        containerColor = Color(0xFF0E2F26),
                        labelColor = ZikuMagenta
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { onAction(ArcadeAction.UnlockDragonVault) },
            enabled = !state.isUnlocking && availableCoins > 0L && stake > 0L,
            colors = ButtonDefaults.buttonColors(containerColor = ZikuEmerald, contentColor = ZikuObsidian),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("dragon_vault_unlock_button")
        ) {
            Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (state.isUnlocking) {
                    "OPENING SOLID VAULT..."
                } else {
                    "UNLOCK ${selectedTarget.emoji} x${selectedTarget.multiplier} (${formatGameChip(stake)})"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// ROCKET CRASH GAME #2 — HyperNova Jet Radar Cockpit (Circular Speedometer UI)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun HyperNovaJetCrashContent(
    availableCoins: Long,
    jetState: RocketCrashState,
    onAction: (ArcadeAction) -> Unit
) {
    val canBet = jetState.phase == CrashPhase.BETTING && jetState.remainingSeconds > 0
    val maxScale = jetState.flightMode.maxCap
    val betProgress by animateFloatAsState(
        targetValue = (jetState.remainingSeconds / 8f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 750, easing = LinearEasing),
        label = "hyperJetTimer"
    )
    val gaugeSweep = when (jetState.phase) {
        CrashPhase.BETTING -> betProgress * 240f
        CrashPhase.FLYING, CrashPhase.CRASHED -> {
            val linear = (ln(jetState.currentMultiplier.coerceIn(1.0, maxScale)) / ln(maxScale)).toFloat().coerceIn(0f, 1f)
            kotlin.math.sqrt(linear).coerceIn(0.06f, 1f) * 270f
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF141848), Color(0xFF1D1042), Color(0xFF0E0922))
                )
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ZikuUniqueGameIcon(gameId = ZikuRoomGameId.CRASH_HYPER_JET, size = 32.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "HyperNova Jet",
                        style = MaterialTheme.typography.titleLarge,
                        color = ZikuCyan,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Flight #${jetState.roundNumber} • ${jetState.flightMode.label} • 1.02x–${maxScale.toInt()}x",
                        style = MaterialTheme.typography.labelSmall,
                        color = ZikuGold
                    )
                }
            }
            CompactCoinPill(availableCoins)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Flight Telemetry Strip (Best Multiplier • Win Streak • Session Profit)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HyperJetStatPill(
                label = "Best",
                value = "${String.format(Locale.US, "%.2f", jetState.bestMultiplier)}x",
                tint = ZikuGold,
                modifier = Modifier.weight(1f)
            )
            HyperJetStatPill(
                label = "Streak",
                value = "${jetState.winStreak} Wins",
                tint = ZikuCyan,
                modifier = Modifier.weight(1f)
            )
            HyperJetStatPill(
                label = "Session",
                value = if (jetState.totalProfitCoins >= 0L) "+${formatGameChip(jetState.totalProfitCoins)}"
                else "-${formatGameChip(-jetState.totalProfitCoins)}",
                tint = if (jetState.totalProfitCoins >= 0L) ZikuEmerald else ZikuRuby,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Flight Volatility Mode Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CrashFlightMode.entries.forEach { mode ->
                val selected = jetState.flightMode == mode
                Surface(
                    color = if (selected) ZikuCyan.copy(alpha = 0.22f) else Color(0xFF141848),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        if (selected) 1.5.dp else 1.dp,
                        if (selected) ZikuCyan else Color.White.copy(alpha = 0.16f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = jetState.phase == CrashPhase.BETTING) {
                            onAction(ArcadeAction.SelectCrashFlightMode(isHyperJet = true, mode = mode))
                        }
                        .testTag("hyper_jet_mode_${mode.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 5.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = mode.label,
                            color = if (selected) ZikuCyan else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                        Text(
                            text = mode.tag,
                            color = if (selected) ZikuGold else Color.White.copy(alpha = 0.65f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(jetState.recentCrashes) { mult ->
                val tint = when {
                    mult >= 15.0 -> ZikuGold
                    mult >= 2.0 -> ZikuCyan
                    else -> ZikuRuby
                }
                Surface(
                    color = tint.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, tint.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "${String.format(Locale.US, "%.2f", mult)}x",
                        color = tint,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Circular Supersonic Radar & G-Force Arc Gauge
        val ringTint = when (jetState.phase) {
            CrashPhase.BETTING -> ZikuCyan
            CrashPhase.FLYING -> if (jetState.cashedOutMultiplier != null) ZikuEmerald else ZikuGold
            CrashPhase.CRASHED -> ZikuRuby
        }
        Surface(
            color = Color(0xFF0A0D2E),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.dp, ringTint.copy(alpha = 0.85f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(186.dp)) {
                    val diameter = size.minDimension
                    val radius = diameter / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    drawCircle(
                        color = ZikuCyan.copy(alpha = 0.14f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawCircle(
                        color = ZikuViolet.copy(alpha = 0.25f),
                        radius = radius * 0.72f,
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawArc(
                        color = Color.White.copy(alpha = 0.10f),
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        topLeft = Offset(10.dp.toPx(), 10.dp.toPx()),
                        size = Size(diameter - 20.dp.toPx(), diameter - 20.dp.toPx()),
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                    // Auto-Cashout Target Marker Arc
                    val autoTarget = jetState.autoCashout
                    if (autoTarget != null && autoTarget > 1.0 && autoTarget <= maxScale) {
                        val tLog = (ln(autoTarget.coerceIn(1.0, maxScale)) / ln(maxScale)).toFloat().coerceIn(0f, 1f)
                        val tSweep = kotlin.math.sqrt(tLog).coerceIn(0.06f, 1f) * 270f
                        drawArc(
                            color = ZikuCyan.copy(alpha = 0.55f),
                            startAngle = 135f + tSweep - 2f,
                            sweepAngle = 4f,
                            useCenter = false,
                            topLeft = Offset(6.dp.toPx(), 6.dp.toPx()),
                            size = Size(diameter - 12.dp.toPx(), diameter - 12.dp.toPx()),
                            style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Butt)
                        )
                    }
                    drawArc(
                        brush = Brush.sweepGradient(listOf(ZikuCyan, ZikuMagenta, ZikuGold, ringTint)),
                        startAngle = 135f,
                        sweepAngle = gaugeSweep,
                        useCenter = false,
                        topLeft = Offset(10.dp.toPx(), 10.dp.toPx()),
                        size = Size(diameter - 20.dp.toPx(), diameter - 20.dp.toPx()),
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    when (jetState.phase) {
                        CrashPhase.BETTING -> {
                            ZikuStyledRocketIcon(size = 28.dp)
                            Text(
                                text = "${jetState.remainingSeconds}s",
                                fontSize = 38.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ZikuCyan
                            )
                            Text(
                                text = if (jetState.betCoins > 0L) {
                                    "Launching: ${formatIndianCoins(jetState.betCoins)}"
                                } else {
                                    "BET COINS FOR INSTANT LAUNCH"
                                },
                                fontSize = 11.sp,
                                color = ZikuGold,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                        CrashPhase.FLYING -> {
                            ZikuStyledRocketIcon(size = 26.dp)
                            Text(
                                text = "${String.format(Locale.US, "%.2f", jetState.currentMultiplier)}x",
                                fontSize = 38.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (jetState.cashedOutMultiplier != null) ZikuEmerald else Color.White
                            )
                            val activeRem = if (jetState.halfCashedOutMultiplier != null) {
                                jetState.remainingBetCoins
                            } else jetState.betCoins
                            Text(
                                text = when {
                                    jetState.cashedOutMultiplier != null ->
                                        "✅ Ejected +${formatIndianCoins(jetState.wonCoins)}"
                                    jetState.halfCashedOutMultiplier != null ->
                                        "⚡ 50% Saved (+${formatIndianCoins(jetState.halfWonCoins)}) • Rest: ${formatIndianCoins((activeRem * jetState.currentMultiplier).toLong())}"
                                    activeRem > 0L ->
                                        "Now: ${formatIndianCoins((activeRem * jetState.currentMultiplier).toLong())}"
                                    else -> "${jetState.flightMode.label} • 1.02x–${maxScale.toInt()}x"
                                },
                                fontSize = 11.sp,
                                color = if (jetState.cashedOutMultiplier != null || jetState.halfCashedOutMultiplier != null) ZikuEmerald else ZikuGold,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                        CrashPhase.CRASHED -> {
                            Text("💥 SONIC BOOM", fontSize = 13.sp, color = ZikuRuby, fontWeight = FontWeight.ExtraBold)
                            Text(
                                text = "${String.format(Locale.US, "%.2f", jetState.currentMultiplier)}x",
                                fontSize = 36.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ZikuRuby
                            )
                            Text(
                                text = when {
                                    jetState.wonCoins > 0L && jetState.lostCoins > 0L ->
                                        "⚡ 50% Won +${formatIndianCoins(jetState.wonCoins)} • Rest Lost"
                                    jetState.wonCoins > 0L -> "Won +${formatIndianCoins(jetState.wonCoins)}"
                                    jetState.lostCoins > 0L -> "Lost ${formatIndianCoins(jetState.lostCoins)}"
                                    else -> "Re-arming in 1s..."
                                },
                                fontSize = 11.sp,
                                color = if (jetState.wonCoins > 0L) ZikuEmerald else Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (jetState.phase == CrashPhase.BETTING) {
            val canDouble = canBet && (
                (jetState.betCoins > 0L && availableCoins >= jetState.betCoins) ||
                    (jetState.betCoins == 0L && !jetState.isAllInSelected && availableCoins >= jetState.selectedChip * 2L)
                )
            val canClear = canBet && (
                jetState.betCoins > 0L ||
                    jetState.isAllInSelected ||
                    jetState.selectedChip > ZikuCatalog.greedyChipOptions.first()
                )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (jetState.betCoins > 0L) {
                        "Jet Fuel Bet: ${formatIndianCoins(jetState.betCoins)}"
                    } else if (jetState.isAllInSelected) {
                        "Stake: ALL-IN (${formatIndianCoins(availableCoins)})"
                    } else {
                        "Stake: ${formatGameChip(jetState.selectedChip)} Coins"
                    },
                    color = ZikuGold,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onAction(ArcadeAction.DoubleHyperJetBet) },
                        enabled = canDouble,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("2x", color = ZikuGold, fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedButton(
                        onClick = { onAction(ArcadeAction.ClearHyperJetBet) },
                        enabled = canClear,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Clear", tint = ZikuRuby, modifier = Modifier.size(16.dp))
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                items(ZikuCatalog.greedyChipOptions) { chip ->
                    val sel = !jetState.isAllInSelected && jetState.selectedChip == chip
                    FilterChip(
                        selected = sel,
                        onClick = { onAction(ArcadeAction.SelectHyperJetChip(chip, false)) },
                        label = { Text(formatGameChip(chip), fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ZikuCyan,
                            selectedLabelColor = ZikuObsidian,
                            containerColor = Color(0xFF1E2257),
                            labelColor = Color.White
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = jetState.isAllInSelected,
                        onClick = { onAction(ArcadeAction.SelectHyperJetChip(availableCoins, true)) },
                        label = { Text("ALL-IN", fontWeight = FontWeight.ExtraBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ZikuMagenta,
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFF1E2257),
                            labelColor = ZikuMagenta
                        )
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                items(ZikuCatalog.crashAutoCashoutOptions) { target ->
                    FilterChip(
                        selected = jetState.autoCashout == target,
                        onClick = { onAction(ArcadeAction.SelectHyperJetAutoCashout(target)) },
                        label = {
                            Text(
                                text = if (target == null) "Manual"
                                else if (target % 1.0 == 0.0) "${target.toInt()}x"
                                else "${target}x",
                                fontSize = 11.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ZikuGold,
                            selectedLabelColor = ZikuObsidian,
                            containerColor = Color(0xFF1E2257),
                            labelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = { onAction(ArcadeAction.PlaceHyperJetBet) },
                enabled = canBet && availableCoins > 0L,
                colors = ButtonDefaults.buttonColors(containerColor = ZikuCyan, contentColor = ZikuObsidian),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("hyper_jet_bet_button")
            ) {
                Icon(Icons.Default.FlightTakeoff, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (jetState.isAllInSelected) {
                        "ALL-IN & LAUNCH 🚀 (${formatIndianCoins(availableCoins)})"
                    } else {
                        "BET & LAUNCH 🚀 (${formatGameChip(jetState.selectedChip)})"
                    },
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        } else if (jetState.phase == CrashPhase.FLYING && jetState.betCoins > 0L && jetState.cashedOutMultiplier == null) {
            val activeStake = if (jetState.halfCashedOutMultiplier != null) {
                jetState.remainingBetCoins
            } else jetState.betCoins
            val canHalf = jetState.halfCashedOutMultiplier == null && activeStake >= 2L
            val fullPayout = (activeStake * jetState.currentMultiplier).toLong()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (canHalf) {
                    val halfPayout = ((activeStake / 2L) * jetState.currentMultiplier).toLong()
                    OutlinedButton(
                        onClick = { onAction(ArcadeAction.CashOutCrashHalf(isHyperJet = true)) },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.8.dp, ZikuCyan),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("hyper_jet_half_eject_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("LOCK 50%", color = ZikuCyan, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                            Text("🪙 ${formatGameChip(halfPayout)}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
                Button(
                    onClick = { onAction(ArcadeAction.CashOutHyperJet) },
                    colors = ButtonDefaults.buttonColors(containerColor = ZikuEmerald, contentColor = ZikuObsidian),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(if (canHalf) 1.35f else 1f)
                        .height(54.dp)
                        .testTag("hyper_jet_eject_button")
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (jetState.halfCashedOutMultiplier != null) {
                            "EJECT REST • 🪙 ${formatIndianCoins(fullPayout)}"
                        } else {
                            "EJECT NOW • 🪙 ${formatIndianCoins(fullPayout)}"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        } else if (jetState.phase == CrashPhase.CRASHED && jetState.lastRoundStake > 0L && availableCoins >= jetState.lastRoundStake) {
            Button(
                onClick = { onAction(ArcadeAction.InstantRebetCrash(isHyperJet = true)) },
                colors = ButtonDefaults.buttonColors(containerColor = ZikuCyan, contentColor = ZikuObsidian),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("hyper_jet_rebet_button")
            ) {
                Icon(Icons.Default.FlightTakeoff, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Re-Bet & Launch (${formatGameChip(jetState.lastRoundStake)})",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
        } else {
            LinearProgressIndicator(
                progress = { if (jetState.phase == CrashPhase.CRASHED) 1f else 0.5f },
                color = ringTint,
                trackColor = Color(0xFF1E2257),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }
    }
}

@Composable
private fun HyperJetStatPill(
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFF0A0D2E),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, color = Color.White.copy(alpha = 0.65f), fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
            Text(value, color = tint, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// GREEDY GAME #2 — Royal Banquet Diamond Feast Table (Crimson Velvet & Gold)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun RoyalBanquetGreedyContent(
    availableCoins: Long,
    state: GreedyGameState,
    onAction: (ArcadeAction) -> Unit
) {
    val slots = ZikuCatalog.banquetGreedySlots
    val canBet = state.phase == GreedyPhase.BETTING && state.remainingSeconds > 0
    val totalBet = state.bets.values.sum()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF5A0A2C), Color(0xFF36051B), Color(0xFF1E0312))
                )
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ZikuUniqueGameIcon(gameId = ZikuRoomGameId.GREEDY_BANQUET, size = 30.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Royal Banquet",
                        style = MaterialTheme.typography.titleLarge,
                        color = ZikuGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Round #${state.roundNumber} • Crimson Diamond Table",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFB3C6)
                    )
                }
            }
            CompactCoinPill(availableCoins)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Unique 3-Row Diamond Feast Board (Top 3 • Mid Flanks + Golden Chalice Timer • Bottom 3)
        Surface(
            color = Color(0xFF280415),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.5.dp, ZikuGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0, 1, 2).forEach { idx ->
                        BanquetCardTile(
                            slot = slots[idx],
                            myBet = state.bets[slots[idx].id] ?: 0L,
                            isLit = state.highlightedSlotIndex == idx,
                            isWinner = state.phase == GreedyPhase.RESULT && state.winningSlot?.id == slots[idx].id,
                            enabled = canBet,
                            onClick = { onAction(ArcadeAction.PlaceVariantGreedyBet(ZikuRoomGameId.GREEDY_BANQUET, slots[idx])) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BanquetCardTile(
                        slot = slots[7],
                        myBet = state.bets[slots[7].id] ?: 0L,
                        isLit = state.highlightedSlotIndex == 7,
                        isWinner = state.phase == GreedyPhase.RESULT && state.winningSlot?.id == slots[7].id,
                        enabled = canBet,
                        onClick = { onAction(ArcadeAction.PlaceVariantGreedyBet(ZikuRoomGameId.GREEDY_BANQUET, slots[7])) },
                        modifier = Modifier.weight(1f)
                    )

                    // Center Golden Chalice Hub
                    Surface(
                        color = Color(0xFF7F1D1D),
                        shape = CircleShape,
                        border = BorderStroke(3.dp, ZikuGold),
                        modifier = Modifier.size(96.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            when (state.phase) {
                                GreedyPhase.BETTING -> {
                                    Text("🍷", fontSize = 20.sp)
                                    Text("${state.remainingSeconds}s", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("ORDER", color = ZikuGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                                GreedyPhase.SPINNING -> {
                                    Text("👑", fontSize = 24.sp)
                                    Text("SERVING", color = ZikuGold, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                GreedyPhase.RESULT -> {
                                    Text(state.winningSlot?.emoji ?: "🎉", fontSize = 24.sp)
                                    Text("x${state.winningSlot?.multiplier ?: 0}", color = ZikuEmerald, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }

                    BanquetCardTile(
                        slot = slots[3],
                        myBet = state.bets[slots[3].id] ?: 0L,
                        isLit = state.highlightedSlotIndex == 3,
                        isWinner = state.phase == GreedyPhase.RESULT && state.winningSlot?.id == slots[3].id,
                        enabled = canBet,
                        onClick = { onAction(ArcadeAction.PlaceVariantGreedyBet(ZikuRoomGameId.GREEDY_BANQUET, slots[3])) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(6, 5, 4).forEach { idx ->
                        BanquetCardTile(
                            slot = slots[idx],
                            myBet = state.bets[slots[idx].id] ?: 0L,
                            isLit = state.highlightedSlotIndex == idx,
                            isWinner = state.phase == GreedyPhase.RESULT && state.winningSlot?.id == slots[idx].id,
                            enabled = canBet,
                            onClick = { onAction(ArcadeAction.PlaceVariantGreedyBet(ZikuRoomGameId.GREEDY_BANQUET, slots[idx])) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onAction(ArcadeAction.PlaceVariantGreedyCombo(ZikuRoomGameId.GREEDY_BANQUET)) },
                enabled = canBet,
                border = BorderStroke(1.5.dp, ZikuGold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
            ) {
                Text("🍽️ Feast x4 Combo", color = ZikuGold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }
            OutlinedButton(
                onClick = { onAction(ArcadeAction.PlaceVariantGreedyBet(ZikuRoomGameId.GREEDY_BANQUET, slots[7])) },
                enabled = canBet,
                border = BorderStroke(1.5.dp, ZikuGold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
            ) {
                Text("👑 Royal x45 Quick", color = ZikuGold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        GreedyVariantFooter(
            gameId = ZikuRoomGameId.GREEDY_BANQUET,
            availableCoins = availableCoins,
            state = state,
            canBet = canBet,
            totalBet = totalBet,
            onAction = onAction
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// GREEDY GAME #3 — Cyber Neon Octagon Holo-Radar (Electric Cyan & Orchid)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun CyberNeonGreedyContent(
    availableCoins: Long,
    state: GreedyGameState,
    onAction: (ArcadeAction) -> Unit
) {
    val slots = ZikuCatalog.cyberGreedySlots
    val canBet = state.phase == GreedyPhase.BETTING && state.remainingSeconds > 0
    val totalBet = state.bets.values.sum()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A1D4D), Color(0xFF130E44), Color(0xFF080A26))
                )
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ZikuUniqueGameIcon(gameId = ZikuRoomGameId.GREEDY_CYBER, size = 30.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Cyber Spin",
                        style = MaterialTheme.typography.titleLarge,
                        color = ZikuCyan,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Node #${state.roundNumber} • Neon Holo-Octagon Matrix",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE879F9)
                    )
                }
            }
            CompactCoinPill(availableCoins)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Top 4 Neon Holo Pods
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            slots.take(4).forEachIndexed { idx, slot ->
                CyberHexTile(
                    slot = slot,
                    myBet = state.bets[slot.id] ?: 0L,
                    isLit = state.highlightedSlotIndex == idx,
                    isWinner = state.phase == GreedyPhase.RESULT && state.winningSlot?.id == slot.id,
                    enabled = canBet,
                    onClick = { onAction(ArcadeAction.PlaceVariantGreedyBet(ZikuRoomGameId.GREEDY_CYBER, slot)) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Neon Holo-Radar Sweep Center Strip
        Surface(
            color = Color(0xFF0A1336),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, ZikuCyan.copy(alpha = 0.75f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(94.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(color = ZikuCyan.copy(alpha = 0.16f), radius = 38.dp.toPx(), center = c, style = Stroke(2.dp.toPx()))
                    if (state.highlightedSlotIndex in 0 until 8) {
                        val a = ((-90.0 + state.highlightedSlotIndex * 45.0) * PI / 180.0)
                        drawLine(
                            color = ZikuCyan,
                            start = c,
                            end = Offset(c.x + (75.dp.toPx() * cos(a)).toFloat(), c.y + (38.dp.toPx() * sin(a)).toFloat()),
                            strokeWidth = 3.dp.toPx()
                        )
                    }
                }
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = when (state.phase) {
                            GreedyPhase.BETTING -> "⚡"
                            GreedyPhase.SPINNING -> "🛸"
                            GreedyPhase.RESULT -> state.winningSlot?.emoji ?: "💎"
                        },
                        fontSize = 30.sp
                    )
                    Column {
                        Text(
                            text = when (state.phase) {
                                GreedyPhase.BETTING -> "SCANNING • ${state.remainingSeconds}s"
                                GreedyPhase.SPINNING -> "NEON LOCKING..."
                                GreedyPhase.RESULT -> "${state.winningSlot?.name ?: ""} x${state.winningSlot?.multiplier ?: 0}"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = if (state.lastWonCoins > 0L && state.phase == GreedyPhase.RESULT) {
                                "WON +${formatIndianCoins(state.lastWonCoins)} Coins!"
                            } else {
                                "Tap any Holo Pod or Cyber Combo"
                            },
                            color = if (state.lastWonCoins > 0L) ZikuEmerald else ZikuCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Bottom 4 High-Multiplier Cyber Pods
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            slots.drop(4).forEachIndexed { offsetIdx, slot ->
                val idx = offsetIdx + 4
                CyberHexTile(
                    slot = slot,
                    myBet = state.bets[slot.id] ?: 0L,
                    isLit = state.highlightedSlotIndex == idx,
                    isWinner = state.phase == GreedyPhase.RESULT && state.winningSlot?.id == slot.id,
                    enabled = canBet,
                    onClick = { onAction(ArcadeAction.PlaceVariantGreedyBet(ZikuRoomGameId.GREEDY_CYBER, slot)) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = { onAction(ArcadeAction.PlaceVariantGreedyCombo(ZikuRoomGameId.GREEDY_CYBER)) },
            enabled = canBet,
            border = BorderStroke(1.5.dp, ZikuCyan),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
        ) {
            Text("⚡ Bet All Top 4 Cyber Nodes", color = ZikuCyan, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(6.dp))
        GreedyVariantFooter(
            gameId = ZikuRoomGameId.GREEDY_CYBER,
            availableCoins = availableCoins,
            state = state,
            canBet = canBet,
            totalBet = totalBet,
            onAction = onAction
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// GREEDY GAME #4 — Jungle Totem Twin-Pillar Safari Arch (Emerald & Amber)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SafariTotemGreedyContent(
    availableCoins: Long,
    state: GreedyGameState,
    onAction: (ArcadeAction) -> Unit
) {
    val slots = ZikuCatalog.safariGreedySlots
    val canBet = state.phase == GreedyPhase.BETTING && state.remainingSeconds > 0
    val totalBet = state.bets.values.sum()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF144225), Color(0xFF28200A), Color(0xFF12180D))
                )
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ZikuUniqueGameIcon(gameId = ZikuRoomGameId.GREEDY_SAFARI, size = 30.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Jungle Totem",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFFBBF24),
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Safari #${state.roundNumber} • Twin-Pillar Golden Temple",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF86EFAC)
                    )
                }
            }
            CompactCoinPill(availableCoins)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Twin Vertical Stone Pillars + Central Jungle Drum Hub
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Safari Fruit Pillar (x5 items)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                slots.take(4).forEachIndexed { idx, slot ->
                    SafariTotemRowTile(
                        slot = slot,
                        myBet = state.bets[slot.id] ?: 0L,
                        isLit = state.highlightedSlotIndex == idx,
                        isWinner = state.phase == GreedyPhase.RESULT && state.winningSlot?.id == slot.id,
                        enabled = canBet,
                        onClick = { onAction(ArcadeAction.PlaceVariantGreedyBet(ZikuRoomGameId.GREEDY_SAFARI, slot)) }
                    )
                }
            }

            // Central Temple Drum Plaque
            Surface(
                color = Color(0xFF3E2408),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(2.5.dp, ZikuGold),
                modifier = Modifier
                    .width(96.dp)
                    .height(236.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("🌴", fontSize = 22.sp)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        when (state.phase) {
                            GreedyPhase.BETTING -> {
                                Text("DRUM", color = ZikuGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text("${state.remainingSeconds}s", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            GreedyPhase.SPINNING -> {
                                Text("🥁", fontSize = 28.sp)
                                Text("ROAR!", color = ZikuGold, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            GreedyPhase.RESULT -> {
                                Text(state.winningSlot?.emoji ?: "🦁", fontSize = 30.sp)
                                Text("x${state.winningSlot?.multiplier ?: 0}", color = ZikuEmerald, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                    Surface(
                        color = Color(0xFF14532D),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ZikuGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = canBet) {
                                onAction(ArcadeAction.PlaceVariantGreedyCombo(ZikuRoomGameId.GREEDY_SAFARI))
                            }
                    ) {
                        Text(
                            text = "🍍 x4 ALL",
                            color = ZikuGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }
            }

            // Right Wildlife Pillar (x10..x45 items)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                slots.drop(4).forEachIndexed { offset, slot ->
                    val idx = offset + 4
                    SafariTotemRowTile(
                        slot = slot,
                        myBet = state.bets[slot.id] ?: 0L,
                        isLit = state.highlightedSlotIndex == idx,
                        isWinner = state.phase == GreedyPhase.RESULT && state.winningSlot?.id == slot.id,
                        enabled = canBet,
                        onClick = { onAction(ArcadeAction.PlaceVariantGreedyBet(ZikuRoomGameId.GREEDY_SAFARI, slot)) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        GreedyVariantFooter(
            gameId = ZikuRoomGameId.GREEDY_SAFARI,
            availableCoins = availableCoins,
            state = state,
            canBet = canBet,
            totalBet = totalBet,
            onAction = onAction
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Shared Helpers for Variant Greedy Layouts
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun CompactCoinPill(availableCoins: Long) {
    Surface(
        color = Color(0xFF1F1240),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.6f))
    ) {
        Text(
            text = "🪙 ${formatIndianCoins(availableCoins)}",
            color = ZikuGold,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun BanquetCardTile(
    slot: GreedySlot,
    myBet: Long,
    isLit: Boolean,
    isWinner: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = when {
            isWinner -> ZikuEmerald.copy(alpha = 0.28f)
            isLit -> ZikuGold.copy(alpha = 0.30f)
            myBet > 0L -> Color(0xFF6B1037)
            else -> Color(0xFF470B25)
        },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            if (isLit || isWinner) 2.5.dp else 1.2.dp,
            if (isWinner) ZikuEmerald else if (isLit) Color.White else ZikuGold.copy(alpha = 0.65f)
        ),
        modifier = modifier
            .height(66.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(slot.emoji, fontSize = 22.sp)
                Text("x${slot.multiplier}", color = ZikuGold, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            }
            if (myBet > 0L) {
                Surface(color = ZikuGold, shape = RoundedCornerShape(6.dp), modifier = Modifier.align(Alignment.TopEnd).padding(3.dp)) {
                    Text(formatGameChip(myBet), color = ZikuObsidian, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun CyberHexTile(
    slot: GreedySlot,
    myBet: Long,
    isLit: Boolean,
    isWinner: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = when {
            isWinner -> ZikuEmerald.copy(alpha = 0.28f)
            isLit -> ZikuCyan.copy(alpha = 0.32f)
            myBet > 0L -> Color(0xFF1F2B6B)
            else -> Color(0xFF121A4A)
        },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            if (isLit || isWinner) 2.5.dp else 1.2.dp,
            if (isWinner) ZikuEmerald else if (isLit) Color.White else slot.accentColor.copy(alpha = 0.75f)
        ),
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(slot.emoji, fontSize = 23.sp)
                Text("x${slot.multiplier}", color = ZikuCyan, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            }
            if (myBet > 0L) {
                Surface(color = ZikuMagenta, shape = RoundedCornerShape(6.dp), modifier = Modifier.align(Alignment.TopEnd).padding(3.dp)) {
                    Text(formatGameChip(myBet), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun SafariTotemRowTile(
    slot: GreedySlot,
    myBet: Long,
    isLit: Boolean,
    isWinner: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = when {
            isWinner -> ZikuEmerald.copy(alpha = 0.30f)
            isLit -> ZikuGold.copy(alpha = 0.30f)
            myBet > 0L -> Color(0xFF4D3212)
            else -> Color(0xFF282411)
        },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            if (isLit || isWinner) 2.2.dp else 1.2.dp,
            if (isWinner) ZikuEmerald else if (isLit) Color.White else slot.accentColor.copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(slot.emoji, fontSize = 21.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(slot.name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text("x${slot.multiplier}", color = ZikuGold, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            if (myBet > 0L) {
                Surface(color = ZikuGold, shape = RoundedCornerShape(6.dp)) {
                    Text(formatGameChip(myBet), color = ZikuObsidian, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                }
            }
        }
    }
}

@Composable
private fun GreedyVariantFooter(
    gameId: ZikuRoomGameId,
    availableCoins: Long,
    state: GreedyGameState,
    canBet: Boolean,
    totalBet: Long,
    onAction: (ArcadeAction) -> Unit
) {
    if (state.winStreak > 0) {
        Surface(
            color = if (state.winStreak >= 2) ZikuGold.copy(alpha = 0.22f) else ZikuCardSurface,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, if (state.winStreak >= 2) ZikuGold else ZikuEmerald.copy(alpha = 0.6f))
        ) {
            Text(
                text = if (state.winStreak >= 2) {
                    "🔥 Streak x${state.winStreak} • +20% FEVER ACTIVE!"
                } else {
                    "🔥 Win Streak x${state.winStreak} (1 more for +20% Fever)"
                },
                color = if (state.winStreak >= 2) ZikuGold else ZikuEmerald,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
    }

    ArcadeChipsAndControlsRow(
        availableCoins = availableCoins,
        selectedChip = state.selectedChip,
        isAllInSelected = state.isAllInSelected,
        canBet = canBet,
        totalBet = totalBet,
        onSelectChip = { amt, allIn -> onAction(ArcadeAction.SelectVariantGreedyChip(gameId, amt, allIn)) },
        onDoubleBets = { onAction(ArcadeAction.DoubleVariantGreedyBets(gameId)) },
        onClearBets = { onAction(ArcadeAction.ClearVariantGreedyBets(gameId)) },
        tagPrefix = gameId.name.lowercase()
    )

    if (canBet && totalBet > 0L) {
        Spacer(modifier = Modifier.height(6.dp))
        Button(
            onClick = { onAction(ArcadeAction.SpinGreedyNow(gameId)) },
            colors = ButtonDefaults.buttonColors(
                containerColor = ZikuGold,
                contentColor = ZikuObsidian
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("${gameId.name.lowercase()}_spin_now_button")
        ) {
            Text(
                text = "⚡ Spin Now (${formatIndianCoins(totalBet)})",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            )
        }
    }

    Spacer(modifier = Modifier.height(4.dp))
    Surface(
        color = Color(0xFF120B24).copy(alpha = 0.7f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
        ) {
            itemsIndexed(state.recentHistory) { idx, item ->
                Surface(
                    color = if (idx == 0) ZikuGold.copy(alpha = 0.25f) else ZikuCardSurface,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (idx == 0) ZikuGold else Color.White.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = "${item.emoji} x${item.multiplier}",
                        fontSize = 11.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}
