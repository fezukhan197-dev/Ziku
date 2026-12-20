package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GreedySlot
import com.example.data.ZikuCatalog
import com.example.data.formatGameChip
import com.example.data.formatIndianCoins
import com.example.ui.GreedyGameState
import com.example.ui.GreedyPhase
import com.example.ui.LuckyFruitGameState
import com.example.ui.theme.ZikuAmber
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta
import com.example.ui.theme.ZikuObsidian
import com.example.ui.theme.ZikuRuby
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ─────────────────────────────────────────────────────────────────────────────
// Shared Arcade Header, Chips, Treasure Chests, and Results Bar
// ─────────────────────────────────────────────────────────────────────────────

@Composable
internal fun ArcadeTopBar(
    availableCoins: Long,
    titleHelp: String,
    historySlots: List<GreedySlot>,
    onOpenWallet: () -> Unit,
    onDismiss: () -> Unit
) {
    var soundEnabled by remember { mutableStateOf(true) }
    var dialogTitle by remember { mutableStateOf<String?>(null) }
    var dialogText by remember { mutableStateOf<String?>(null) }
    var showHistoryDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Coin Balance Pill + '+' Recharge Button + 'i' Info Button
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = Color(0xFF0A2E2A),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.5.dp, ZikuGold),
                modifier = Modifier
                    .clickable(onClick = onOpenWallet)
                    .testTag("game_coin_pill")
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🪙", fontSize = 15.sp)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = formatIndianCoins(availableCoins),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(ZikuGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Recharge Coins",
                            tint = Color(0xFF1A1200),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable {
                        dialogTitle = "Game Payouts & Rules"
                        dialogText = titleHelp
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Rules info",
                    tint = ZikuGold,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        // Right Icons: Clock History | Sound | Help (?) | Close (X)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            ArcadeCircleIconButton(
                onClick = { showHistoryDialog = true },
                tag = "game_history_button"
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = "Round History",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            ArcadeCircleIconButton(
                onClick = { soundEnabled = !soundEnabled },
                tag = "game_sound_button"
            ) {
                Icon(
                    imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    contentDescription = if (soundEnabled) "Mute sound" else "Unmute sound",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            ArcadeCircleIconButton(
                onClick = {
                    dialogTitle = "How to Play"
                    dialogText = "1. Pick a casino chip (1K to 500K or ALL-IN).\n2. Tap items before the 30-second countdown reaches 0.\n3. Win up to 45x your stake instantly!"
                },
                tag = "game_help_button"
            ) {
                Text("?", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            }
            ArcadeCircleIconButton(
                onClick = onDismiss,
                tag = "game_close_button"
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close game",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }

    if (dialogTitle != null && dialogText != null) {
        AlertDialog(
            onDismissRequest = {
                dialogTitle = null
                dialogText = null
            },
            containerColor = Color(0xFF0E2926),
            title = { Text(dialogTitle!!, color = ZikuGold, fontWeight = FontWeight.Bold) },
            text = { Text(dialogText!!, color = Color.White) },
            confirmButton = {
                Button(
                    onClick = {
                        dialogTitle = null
                        dialogText = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ZikuGold, contentColor = ZikuObsidian)
                ) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            containerColor = Color(0xFF0E2926),
            title = { Text("Recent Winning Results", color = ZikuGold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (historySlots.isEmpty()) {
                        Text("No rounds settled yet.", color = Color.White)
                    } else {
                        historySlots.take(10).forEachIndexed { i, item ->
                            Text(
                                text = "${i + 1}. ${item.emoji} ${item.name} (${item.multiplier}x)",
                                color = if (i == 0) ZikuGold else Color.White,
                                fontWeight = if (i == 0) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showHistoryDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ZikuGold, contentColor = ZikuObsidian)
                ) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun ArcadeCircleIconButton(
    onClick: () -> Unit,
    tag: String,
    content: @Composable () -> Unit
) {
    Surface(
        color = Color(0xFF143C38),
        shape = CircleShape,
        border = BorderStroke(1.2.dp, ZikuGold.copy(alpha = 0.7f)),
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun CasinoChipButton(
    amount: Long,
    selected: Boolean,
    primaryColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    val chipSize = if (selected) 52.dp else 44.dp
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, ZikuGold, CircleShape)
            )
        }
        Surface(
            color = primaryColor,
            shape = CircleShape,
            border = BorderStroke(3.dp, Color.White),
            shadowElevation = if (selected) 6.dp else 2.dp,
            modifier = Modifier.size(chipSize)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.5.dp, primaryColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatGameChip(amount),
                    color = primaryColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (amount >= 100_000L) 10.sp else 12.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ChestMilestonesStrip(totalWageredCoins: Long) {
    val maxMilestone = ZikuCatalog.chestMilestones.last().first.toFloat()
    val progress = (totalWageredCoins.toFloat() / maxMilestone).coerceIn(0.04f, 1f)
    val chestColors = listOf(
        Color(0xFFD7CCC8),
        Color(0xFF00E676),
        Color(0xFF00B0FF),
        Color(0xFFFF5252),
        Color(0xFFE040FB)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            LinearProgressIndicator(
                progress = { progress },
                color = ZikuGold,
                trackColor = Color.Black.copy(alpha = 0.45f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.9f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ZikuCatalog.chestMilestones.forEachIndexed { index, (threshold, label) ->
                    val unlocked = totalWageredCoins >= threshold
                    val chestTint = chestColors[index % chestColors.size]
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            color = if (unlocked) ZikuGold else Color(0xFF1E293B),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.2.dp, chestTint),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🧰", fontSize = 16.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            color = if (unlocked) ZikuGold else Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ArcadeChipsAndControlsRow(
    availableCoins: Long,
    selectedChip: Long,
    isAllInSelected: Boolean,
    canBet: Boolean,
    totalBet: Long,
    onSelectChip: (Long, Boolean) -> Unit,
    onDoubleBets: () -> Unit,
    onClearBets: () -> Unit,
    tagPrefix: String
) {
    val chipColors = listOf(
        Color(0xFF00C853), // 1K Green
        Color(0xFF0091EA), // 5K Blue
        Color(0xFFFF6D00), // 10K Orange
        Color(0xFFD50000), // 50K Red
        Color(0xFFAA00FF), // 100K Purple
        Color(0xFFFFAB00)  // 500K Gold
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        itemsIndexed(ZikuCatalog.greedyChipOptions) { idx, chip ->
            val selected = !isAllInSelected && selectedChip == chip
            CasinoChipButton(
                amount = chip,
                selected = selected,
                primaryColor = chipColors[idx % chipColors.size],
                tag = "${tagPrefix}_chip_$chip",
                onClick = { onSelectChip(chip, false) }
            )
        }
        item {
            Surface(
                color = if (isAllInSelected) ZikuMagenta else Color(0xFF2B1055),
                shape = CircleShape,
                border = BorderStroke(2.dp, if (isAllInSelected) ZikuGold else ZikuMagenta),
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onSelectChip(availableCoins, true) }
                    .testTag("${tagPrefix}_chip_all_in")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "ALL\nIN",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        lineHeight = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        item {
            OutlinedButton(
                onClick = onDoubleBets,
                enabled = canBet && totalBet > 0L && availableCoins >= totalBet,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, ZikuGold.copy(alpha = if (canBet && totalBet > 0L) 0.9f else 0.3f)),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("${tagPrefix}_double_button")
            ) {
                Text("2x", color = ZikuGold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }
        }
        item {
            OutlinedButton(
                onClick = onClearBets,
                enabled = canBet && totalBet > 0L,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, ZikuRuby.copy(alpha = if (canBet && totalBet > 0L) 0.9f else 0.3f)),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("${tagPrefix}_clear_button")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = "Clear bets",
                    tint = ZikuRuby,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SCREENSHOT 1: LUCKY FRUIT ARCADE CABINET (30s TIMER)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun LuckyFruitGameContent(
    availableCoins: Long,
    luckyState: LuckyFruitGameState,
    onSelectChip: (amount: Long, isAllIn: Boolean) -> Unit,
    onPlaceBet: (GreedySlot) -> Unit,
    onDoubleBets: () -> Unit,
    onClearBets: () -> Unit,
    onOpenWallet: () -> Unit,
    onDismiss: () -> Unit,
    onSpinNow: () -> Unit = {}
) {
    val slots = ZikuCatalog.luckyFruitSlots
    // 0:Orange x5, 1:Lemon x5, 2:Grapes x5, 3:Cherry x5, 4:Apple x10, 5:Watermelon x15, 6:Mango x25, 7:Strawberry x45
    val canBet = luckyState.phase == GreedyPhase.BETTING && luckyState.remainingSeconds > 0
    val totalBet = remember(luckyState.bets) { luckyState.bets.values.sum() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A2E2B), Color(0xFF064439), Color(0xFF062E28))
                )
            )
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ArcadeTopBar(
            availableCoins = availableCoins,
            titleHelp = "Lucky Fruit (30s): Bet on 8 fruits (x5 to x45). Land on Lucky for a bonus payout, or Super Lucky for 2x multiplier!",
            historySlots = luckyState.recentHistory,
            onOpenWallet = onOpenWallet,
            onDismiss = onDismiss
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Cabinet Header + Trophy 99+
        Box(modifier = Modifier.fillMaxWidth()) {
            // Gold Cabinet Header Ribbon
            Surface(
                color = Color(0xFF0A4D41),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(2.5.dp, ZikuGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = "Lucky Fruit",
                    color = ZikuGold,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }

            Surface(
                color = Color(0xFF3E2723),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, ZikuGold),
                modifier = Modifier
                    .align(Alignment.CenterStart)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🏆", fontSize = 15.sp)
                    Text("99+", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Gold-Trimmed Emerald Arcade Board with Side Marquee Bulbs
        Surface(
            color = Color(0xFF053B32),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(3.5.dp, Brush.verticalGradient(listOf(ZikuGold, ZikuAmber, ZikuGold))),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MarqueeBulbColumn()

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Row 1: Orange x5, Lemon x5, Grapes x5, Cherry x5
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        listOf(slots[0], slots[1], slots[2], slots[3]).forEach { fruit ->
                            LuckyFruitTile(
                                slot = fruit,
                                myBet = luckyState.bets[fruit.id] ?: 0L,
                                isHighlighted = luckyState.highlightedBoardKey == fruit.id,
                                isWinner = luckyState.phase == GreedyPhase.RESULT && luckyState.winningSlot?.id == fruit.id,
                                enabled = canBet,
                                onClick = { onPlaceBet(fruit) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Row 2: Lucky | 2-Wide LED Timer Display | Super Lucky
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LuckySpecialTile(
                            label = "Lucky",
                            gradientColors = listOf(Color(0xFF7B61FF), Color(0xFF56CCF2)),
                            isHighlighted = luckyState.highlightedBoardKey == "lucky",
                            modifier = Modifier.weight(1f)
                        )

                        // Center 2-Wide Marquee LED Countdown Display
                        Surface(
                            color = Color(0xFF062520),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                2.5.dp,
                                when {
                                    luckyState.phase == GreedyPhase.BETTING && luckyState.remainingSeconds <= 5 -> ZikuRuby
                                    luckyState.phase == GreedyPhase.SPINNING -> ZikuGold
                                    else -> Color(0xFF76FF03)
                                }
                            ),
                            modifier = Modifier
                                .weight(2f)
                                .height(86.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                when (luckyState.phase) {
                                    GreedyPhase.BETTING -> {
                                        Text(
                                            text = String.format(Locale.US, "%02d", luckyState.remainingSeconds),
                                            color = if (luckyState.remainingSeconds <= 5) ZikuRuby else Color(0xFFFFD600),
                                            fontSize = 44.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier.testTag("lucky_fruit_timer_text")
                                        )
                                    }
                                    GreedyPhase.SPINNING -> {
                                        Text(
                                            text = "SPIN",
                                            color = ZikuGold,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                    GreedyPhase.RESULT -> {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = luckyState.winningSlot?.emoji ?: "🎉",
                                                fontSize = 28.sp
                                            )
                                            Text(
                                                text = luckyState.winningBonusLabel
                                                    ?: "${luckyState.winningSlot?.multiplier ?: 0}x WIN",
                                                color = if (luckyState.lastWonCoins > 0L) ZikuEmerald else ZikuGold,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        LuckySpecialTile(
                            label = "Super\nLucky",
                            gradientColors = listOf(Color(0xFFFF9F1C), Color(0xFF00E676), Color(0xFF7B61FF)),
                            isHighlighted = luckyState.highlightedBoardKey == "super_lucky",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 3 (bottom): Strawberry x45, Mango x25, Watermelon x15, Apple x10
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        listOf(slots[7], slots[6], slots[5], slots[4]).forEach { fruit ->
                            LuckyFruitTile(
                                slot = fruit,
                                myBet = luckyState.bets[fruit.id] ?: 0L,
                                isHighlighted = luckyState.highlightedBoardKey == fruit.id,
                                isWinner = luckyState.phase == GreedyPhase.RESULT && luckyState.winningSlot?.id == fruit.id,
                                enabled = canBet,
                                onClick = { onPlaceBet(fruit) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                MarqueeBulbColumn()
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // TODAY'S WIN Counter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "TODAY'S WIN",
                color = ZikuGold,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp
            )
            Surface(
                color = Color(0xFF041D19),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.45f)),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (luckyState.lastWonCoins > 0L && luckyState.phase == GreedyPhase.RESULT) {
                        "+${formatIndianCoins(luckyState.lastWonCoins)} (Total: ${formatIndianCoins(luckyState.todayWinCoins)})"
                    } else {
                        luckyState.todayWinCoins.toString()
                    },
                    color = if (luckyState.lastWonCoins > 0L && luckyState.phase == GreedyPhase.RESULT) ZikuEmerald else ZikuGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (luckyState.winStreak > 0) {
            Surface(
                color = if (luckyState.winStreak >= 2) ZikuGold.copy(alpha = 0.22f) else Color(0xFF0A4D41),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (luckyState.winStreak >= 2) ZikuGold else ZikuEmerald.copy(alpha = 0.6f))
            ) {
                Text(
                    text = if (luckyState.winStreak >= 2) {
                        "🔥 Streak x${luckyState.winStreak} • +20% FEVER ACTIVE!"
                    } else {
                        "🔥 Win Streak x${luckyState.winStreak} (1 more for +20% Fever)"
                    },
                    color = if (luckyState.winStreak >= 2) ZikuGold else ZikuEmerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        Text(
            text = if (totalBet > 0L) {
                "Staked: ${formatIndianCoins(totalBet)} • Tap Fruit to Add More"
            } else {
                "Select Amount -> Choose Fruit"
            },
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )

        ArcadeChipsAndControlsRow(
            availableCoins = availableCoins,
            selectedChip = luckyState.selectedChip,
            isAllInSelected = luckyState.isAllInSelected,
            canBet = canBet,
            totalBet = totalBet,
            onSelectChip = onSelectChip,
            onDoubleBets = onDoubleBets,
            onClearBets = onClearBets,
            tagPrefix = "lucky_fruit"
        )

        if (canBet && totalBet > 0L) {
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onSpinNow,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ZikuGold,
                    contentColor = ZikuObsidian
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("lucky_fruit_spin_now_button")
            ) {
                Text(
                    text = "⚡ Spin Now (${formatIndianCoins(totalBet)})",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        ChestMilestonesStrip(totalWageredCoins = luckyState.totalWageredCoins)
        Spacer(modifier = Modifier.height(6.dp))

        // Bottom "Result:" Fruit Strip with "New" Badge
        Surface(
            color = Color(0xFF042620),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Result:", color = ZikuGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.width(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    itemsIndexed(luckyState.recentHistory) { idx, item ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(item.emoji, fontSize = 18.sp)
                            if (idx == 0) {
                                Surface(color = ZikuGold, shape = RoundedCornerShape(4.dp)) {
                                    Text(
                                        text = "New",
                                        color = Color(0xFF281800),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 0.5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarqueeBulbColumn() {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 2.dp)
    ) {
        repeat(8) { idx ->
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (idx % 2 == 0) Color(0xFFFFF59D) else ZikuGold)
            )
        }
    }
}

@Composable
private fun LuckyFruitTile(
    slot: GreedySlot,
    myBet: Long,
    isHighlighted: Boolean,
    isWinner: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val border = when {
        isWinner -> ZikuEmerald
        isHighlighted -> ZikuGold
        myBet > 0L -> slot.accentColor
        else -> Color(0xFF1C6E60)
    }
    val bg = when {
        isWinner -> ZikuEmerald.copy(alpha = 0.28f)
        isHighlighted -> ZikuGold.copy(alpha = 0.28f)
        myBet > 0L -> Color(0xFF104F45)
        else -> Color(0xFF0B4138)
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (isHighlighted || isWinner) 2.5.dp else 1.2.dp, border),
        modifier = modifier
            .height(86.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag("lucky_fruit_slot_${slot.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 6.dp, horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = slot.emoji, fontSize = 30.sp)
                Text(
                    text = "x${slot.multiplier}",
                    color = Color(0xFFD4FF66),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
            if (myBet > 0L) {
                Surface(
                    color = ZikuGold,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                ) {
                    Text(
                        text = formatGameChip(myBet),
                        color = Color(0xFF281800),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LuckySpecialTile(
    label: String,
    gradientColors: List<Color>,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (isHighlighted) 2.5.dp else 1.5.dp, if (isHighlighted) ZikuGold else Color.White.copy(alpha = 0.55f)),
        modifier = modifier.height(86.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradientColors)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                lineHeight = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SCREENSHOT 2: GREEDY FERRIS WHEEL (30s TIMER)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun GreedyWheelGameContent(
    availableCoins: Long,
    greedyState: GreedyGameState,
    onSelectChip: (amount: Long, isAllIn: Boolean) -> Unit,
    onPlaceBet: (GreedySlot) -> Unit,
    onPlaceFruitBasket: () -> Unit,
    onDoubleBets: () -> Unit,
    onClearBets: () -> Unit,
    onOpenWallet: () -> Unit,
    onDismiss: () -> Unit,
    onSpinNow: () -> Unit = {}
) {
    val slots = ZikuCatalog.greedySlots
    val pizzaSlot = slots.firstOrNull { it.id == "pizza" } ?: slots[6]
    val totalBet = remember(greedyState.bets) { greedyState.bets.values.sum() }
    val canBet = greedyState.phase == GreedyPhase.BETTING && greedyState.remainingSeconds > 0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1F1654), Color(0xFF332078), Color(0xFF1D134B))
                )
            )
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ArcadeTopBar(
            availableCoins = availableCoins,
            titleHelp = "Greedy Wheel (30s): Tap any food pod (x5 to x45) or tap Fruit to bet all 4 x5 fruits at once!",
            historySlots = greedyState.recentHistory,
            onOpenWallet = onOpenWallet,
            onDismiss = onDismiss
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Ferris Wheel + Trophy 99+ + Side Fruit/Pizza Quick Combos
        Box(modifier = Modifier.fillMaxWidth()) {
            // Trophy 99+ top-left
            Surface(
                color = Color(0xFF3E2723),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, ZikuGold),
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🏆", fontSize = 15.sp)
                    Text("99+", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            // Ferris Wheel Arena
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(292.dp),
                contentAlignment = Alignment.Center
            ) {
                val wheelRadiusDp = 104.dp
                val podSizeDp = 64.dp
                val hubSizeDp = 98.dp

                // Spokes & Rim Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val rPx = wheelRadiusDp.toPx()

                    drawCircle(
                        color = ZikuGold.copy(alpha = 0.25f),
                        radius = rPx + 4.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 8.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFFFFD54F).copy(alpha = 0.7f),
                        radius = rPx,
                        center = Offset(cx, cy),
                        style = Stroke(width = 3.dp.toPx())
                    )

                    for (i in 0 until 8) {
                        val angleRad = ((-90.0 + i * 45.0) * PI / 180.0)
                        val ex = cx + (rPx * cos(angleRad)).toFloat()
                        val ey = cy + (rPx * sin(angleRad)).toFloat()
                        val isLit = greedyState.highlightedSlotIndex == i
                        drawLine(
                            color = if (isLit) ZikuGold else Color(0xFFFFB74D).copy(alpha = 0.5f),
                            start = Offset(cx, cy),
                            end = Offset(ex, ey),
                            strokeWidth = if (isLit) 4.dp.toPx() else 2.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // 8 Circular Food Pods Clockwise from 12 O'Clock
                slots.forEachIndexed { idx, slot ->
                    val angleRad = ((-90.0 + idx * 45.0) * PI / 180.0)
                    val offsetX = (wheelRadiusDp.value * cos(angleRad)).dp
                    val offsetY = (wheelRadiusDp.value * sin(angleRad)).dp
                    val myBet = greedyState.bets[slot.id] ?: 0L
                    val isLit = greedyState.highlightedSlotIndex == idx
                    val isWinner = greedyState.phase == GreedyPhase.RESULT && greedyState.winningSlot?.id == slot.id

                    GreedyWheelPod(
                        slot = slot,
                        myBet = myBet,
                        isLit = isLit,
                        isWinner = isWinner,
                        enabled = canBet,
                        onClick = { onPlaceBet(slot) },
                        modifier = Modifier
                            .offset(x = offsetX, y = offsetY)
                            .size(podSizeDp)
                    )
                }

                // Center Mascot + Red "Bet Time 30s" Hub
                Surface(
                    color = Color(0xFFD50000),
                    shape = CircleShape,
                    border = BorderStroke(
                        3.5.dp,
                        when {
                            greedyState.phase == GreedyPhase.RESULT && greedyState.lastWonCoins > 0L -> ZikuEmerald
                            greedyState.phase == GreedyPhase.SPINNING -> ZikuGold
                            else -> Color(0xFFFFE082)
                        }
                    ),
                    shadowElevation = 8.dp,
                    modifier = Modifier.size(hubSizeDp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        when (greedyState.phase) {
                            GreedyPhase.BETTING -> {
                                Text("🐘", fontSize = 20.sp)
                                Text(
                                    text = "Bet Time",
                                    color = Color(0xFFFFEB3B),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${greedyState.remainingSeconds}s",
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.testTag("greedy_timer_text")
                                )
                            }
                            GreedyPhase.SPINNING -> {
                                Text("🎡", fontSize = 26.sp)
                                Text(
                                    text = "SPIN",
                                    color = ZikuGold,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            GreedyPhase.RESULT -> {
                                Text(greedyState.winningSlot?.emoji ?: "🎉", fontSize = 26.sp)
                                Text(
                                    text = "${greedyState.winningSlot?.multiplier ?: 0}x",
                                    color = ZikuGold,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            // Bottom-left Quick Fruit Combo (bets all 4 x5 fruits!)
            Surface(
                color = Color(0xFF4527A0),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, ZikuGold),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .clickable(enabled = canBet, onClick = onPlaceFruitBasket)
                    .testTag("greedy_fruit_basket_button")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🥗", fontSize = 18.sp)
                    Text(
                        text = "Fruit",
                        color = ZikuGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                }
            }

            // Bottom-right Quick Pizza Combo
            Surface(
                color = Color(0xFF4527A0),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, ZikuGold),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .clickable(enabled = canBet) { onPlaceBet(pizzaSlot) }
                    .testTag("greedy_pizza_quick_button")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🍕", fontSize = 18.sp)
                    Text(
                        text = "Pizza",
                        color = ZikuGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // TODAY'S WIN Center Pill
        Surface(
            color = Color(0xFF1A0F40),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.5f))
        ) {
            Text(
                text = if (greedyState.lastWonCoins > 0L && greedyState.phase == GreedyPhase.RESULT) {
                    "WON +${formatIndianCoins(greedyState.lastWonCoins)} • TODAY'S WIN ${formatIndianCoins(greedyState.todayWinCoins)}"
                } else {
                    "TODAY'S WIN  ${greedyState.todayWinCoins}"
                },
                color = if (greedyState.lastWonCoins > 0L && greedyState.phase == GreedyPhase.RESULT) ZikuEmerald else ZikuGold,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (greedyState.winStreak > 0) {
            Surface(
                color = if (greedyState.winStreak >= 2) ZikuGold.copy(alpha = 0.22f) else Color(0xFF28185F),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (greedyState.winStreak >= 2) ZikuGold else ZikuEmerald.copy(alpha = 0.6f))
            ) {
                Text(
                    text = if (greedyState.winStreak >= 2) {
                        "🔥 Streak x${greedyState.winStreak} • +20% FEVER ACTIVE!"
                    } else {
                        "🔥 Win Streak x${greedyState.winStreak} (1 more for +20% Fever)"
                    },
                    color = if (greedyState.winStreak >= 2) ZikuGold else ZikuEmerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        // Framed Wager Chips Box
        Surface(
            color = Color(0xFF231559),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (totalBet > 0L) {
                        "Staked: ${formatIndianCoins(totalBet)} • Tap any pod on wheel"
                    } else {
                        "Choose the amount wager -> Choose food"
                    },
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                ArcadeChipsAndControlsRow(
                    availableCoins = availableCoins,
                    selectedChip = greedyState.selectedChip,
                    isAllInSelected = greedyState.isAllInSelected,
                    canBet = canBet,
                    totalBet = totalBet,
                    onSelectChip = onSelectChip,
                    onDoubleBets = onDoubleBets,
                    onClearBets = onClearBets,
                    tagPrefix = "greedy"
                )
            }
        }

        if (canBet && totalBet > 0L) {
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onSpinNow,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ZikuGold,
                    contentColor = ZikuObsidian
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("greedy_spin_now_button")
            ) {
                Text(
                    text = "⚡ Spin Now (${formatIndianCoins(totalBet)})",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        ChestMilestonesStrip(totalWageredCoins = greedyState.totalWageredCoins)
        Spacer(modifier = Modifier.height(6.dp))

        // Bottom Framed Result Cards Row with "New" Ribbon
        Surface(
            color = Color(0xFF28185F),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
            ) {
                itemsIndexed(greedyState.recentHistory) { idx, item ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (idx == 0) {
                            Surface(color = ZikuGold, shape = RoundedCornerShape(4.dp)) {
                                Text(
                                    text = "New",
                                    color = Color(0xFF2B1B00),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 5.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(11.dp))
                        }
                        Surface(
                            color = Color(0xFFFFD1B3),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (idx == 0) ZikuGold else Color.White.copy(alpha = 0.4f)),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(item.emoji, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GreedyWheelPod(
    slot: GreedySlot,
    myBet: Long,
    isLit: Boolean,
    isWinner: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgBrush = when {
        isWinner -> Brush.radialGradient(listOf(Color(0xFFB9F6CA), ZikuEmerald))
        isLit -> Brush.radialGradient(listOf(Color.White, ZikuGold))
        myBet > 0L -> Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300)))
        else -> Brush.radialGradient(listOf(Color(0xFFFFF8E1), Color(0xFFFFCA28)))
    }
    val ringColor = when {
        isWinner -> ZikuEmerald
        isLit -> Color.White
        myBet > 0L -> ZikuMagenta
        else -> Color(0xFFFF8F00)
    }

    Box(modifier = modifier) {
        Surface(
            color = Color.Transparent,
            shape = CircleShape,
            border = BorderStroke(if (isLit || isWinner) 3.dp else 2.dp, ringColor),
            shadowElevation = if (isLit || isWinner) 8.dp else 3.dp,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .clickable(enabled = enabled, onClick = onClick)
                .testTag("greedy_slot_${slot.id}")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgBrush),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(slot.emoji, fontSize = 23.sp)
                    Text(
                        text = "x${slot.multiplier}",
                        color = Color(0xFF4A1800),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
            }
        }

        if (myBet > 0L) {
            Surface(
                color = ZikuMagenta,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, ZikuGold),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text(
                    text = formatGameChip(myBet),
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}
