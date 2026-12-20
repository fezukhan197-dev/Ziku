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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GameZoneCategory
import com.example.data.GreedySlot
import com.example.data.RoomGameSpec
import com.example.data.ZikuCatalog
import com.example.data.ZikuRoomGameId
import com.example.data.formatGameChip
import com.example.data.formatIndianCoins
import androidx.compose.ui.graphics.PathEffect
import com.example.ui.ArcadeAction
import com.example.ui.ArcadeHubState
import com.example.ui.CrashFlightMode
import com.example.ui.CrashPhase
import com.example.ui.GreedyGameState
import com.example.ui.GreedyPhase
import com.example.ui.LuckyFruitGameState
import com.example.ui.RocketCrashState
import com.example.ui.RoomGameMode
import com.example.ui.components.ZikuStyledGamePadIcon
import com.example.ui.components.ZikuStyledRocketIcon
import com.example.ui.components.ZikuUniqueGameIcon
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
import kotlin.math.ln

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomGamesBottomSheet(
    userCoins: Long,
    selectedGameModeFlow: StateFlow<RoomGameMode>,
    luckyFruitStateFlow: StateFlow<LuckyFruitGameState>,
    greedyStateFlow: StateFlow<GreedyGameState>,
    crashStateFlow: StateFlow<RocketCrashState>,
    arcadeHubStateFlow: StateFlow<ArcadeHubState> = MutableStateFlow(ArcadeHubState()),
    onSelectGameMode: (RoomGameMode) -> Unit,
    onArcadeAction: (ArcadeAction) -> Unit = {},
    onDismiss: () -> Unit,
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
    onCashOutCrash: () -> Unit
) {
    val selectedMode by selectedGameModeFlow.collectAsStateWithLifecycle()
    val luckyFruitState by luckyFruitStateFlow.collectAsStateWithLifecycle()
    val greedyState by greedyStateFlow.collectAsStateWithLifecycle()
    val crashState by crashStateFlow.collectAsStateWithLifecycle()
    val arcadeHub by arcadeHubStateFlow.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Always start on the Icon-First Game Lobby when opening the sheet (null = show icons first!)
    var activeRoomGame by remember { mutableStateOf<ZikuRoomGameId?>(null) }

    val luckyPending = if (luckyFruitState.phase == GreedyPhase.BETTING || luckyFruitState.phase == GreedyPhase.SPINNING) {
        luckyFruitState.bets.values.sum()
    } else 0L
    val greedyPending = if (greedyState.phase == GreedyPhase.BETTING || greedyState.phase == GreedyPhase.SPINNING) {
        greedyState.bets.values.sum()
    } else 0L
    val crashPending = when {
        crashState.phase == CrashPhase.BETTING -> crashState.betCoins
        crashState.phase == CrashPhase.FLYING && crashState.cashedOutMultiplier == null ->
            crashState.remainingBetCoins.takeIf { it > 0L || crashState.halfCashedOutMultiplier != null }
                ?: crashState.betCoins
        else -> 0L
    }
    val extraPending = arcadeHub.pendingHoldCoins()

    val availableCoins = remember(
        userCoins,
        luckyFruitState.displayCoinsOverride,
        greedyState.displayCoinsOverride,
        crashState.displayCoinsOverride,
        arcadeHub,
        luckyPending,
        greedyPending,
        crashPending,
        extraPending,
        activeRoomGame,
        selectedMode
    ) {
        when (activeRoomGame) {
            ZikuRoomGameId.SOLID_LUCKY_FRUIT ->
                (luckyFruitState.effectiveAvailableCoins(userCoins) - greedyPending - crashPending - extraPending).coerceAtLeast(0L)
            ZikuRoomGameId.GREEDY_FERRIS ->
                (greedyState.effectiveAvailableCoins(userCoins) - luckyPending - crashPending - extraPending).coerceAtLeast(0L)
            ZikuRoomGameId.CRASH_ZIKU_ORBIT ->
                (crashState.effectiveAvailableCoins(userCoins) - luckyPending - greedyPending - extraPending).coerceAtLeast(0L)
            ZikuRoomGameId.SOLID_ROYAL_777 ->
                (arcadeHub.royal777.effectiveAvailableCoins(userCoins) - luckyPending - greedyPending - crashPending - extraPending).coerceAtLeast(0L)
            ZikuRoomGameId.SOLID_DRAGON_VAULT ->
                (arcadeHub.dragonVault.effectiveAvailableCoins(userCoins) - luckyPending - greedyPending - crashPending - extraPending).coerceAtLeast(0L)
            ZikuRoomGameId.CRASH_HYPER_JET -> {
                val jetSelf = when {
                    arcadeHub.hyperJet.phase == CrashPhase.BETTING -> arcadeHub.hyperJet.betCoins
                    arcadeHub.hyperJet.phase == CrashPhase.FLYING && arcadeHub.hyperJet.cashedOutMultiplier == null ->
                        arcadeHub.hyperJet.remainingBetCoins.takeIf { it > 0L || arcadeHub.hyperJet.halfCashedOutMultiplier != null }
                            ?: arcadeHub.hyperJet.betCoins
                    else -> 0L
                }
                (arcadeHub.hyperJet.effectiveAvailableCoins(userCoins) - luckyPending - greedyPending - crashPending - (extraPending - jetSelf)).coerceAtLeast(0L)
            }
            ZikuRoomGameId.GREEDY_BANQUET, ZikuRoomGameId.GREEDY_CYBER, ZikuRoomGameId.GREEDY_SAFARI -> {
                val st = arcadeHub.greedyStateFor(activeRoomGame!!) ?: GreedyGameState()
                val selfHold = if (st.phase == GreedyPhase.BETTING || st.phase == GreedyPhase.SPINNING) st.bets.values.sum() else 0L
                (st.effectiveAvailableCoins(userCoins) - luckyPending - greedyPending - crashPending - (extraPending - selfHold)).coerceAtLeast(0L)
            }
            null -> (userCoins - luckyPending - greedyPending - crashPending - extraPending).coerceAtLeast(0L)
        }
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
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val openGame = activeRoomGame
            if (openGame == null) {
                GameHubIconLobby(
                    availableCoins = availableCoins,
                    luckyFruitState = luckyFruitState,
                    greedyState = greedyState,
                    crashState = crashState,
                    arcadeHub = arcadeHub,
                    onOpenWallet = onOpenWallet,
                    onDismiss = onDismiss,
                    onPickGame = { pickedId ->
                        when (pickedId) {
                            ZikuRoomGameId.SOLID_LUCKY_FRUIT -> onSelectGameMode(RoomGameMode.LUCKY_FRUIT)
                            ZikuRoomGameId.GREEDY_FERRIS -> onSelectGameMode(RoomGameMode.GREEDY)
                            ZikuRoomGameId.CRASH_ZIKU_ORBIT -> onSelectGameMode(RoomGameMode.ROCKET_CRASH)
                            else -> Unit
                        }
                        activeRoomGame = pickedId
                    }
                )
            } else {
                val spec = ZikuCatalog.roomGames.first { it.id == openGame }
                // Game Switcher / Back-to-Icons Navigation Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = ZikuCardSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .clickable { activeRoomGame = null }
                            .minimumInteractiveComponentSize()
                            .testTag("back_to_game_hub_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Games",
                                tint = ZikuGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Games (9)",
                                color = ZikuGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ZikuUniqueGameIcon(gameId = spec.id, size = 26.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = spec.title,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("game_sheet_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close games",
                            tint = Color.White
                        )
                    }
                }

                when (openGame) {
                    ZikuRoomGameId.SOLID_LUCKY_FRUIT -> LuckyFruitGameContent(
                        availableCoins = availableCoins,
                        luckyState = luckyFruitState,
                        onSelectChip = onSelectLuckyFruitChip,
                        onPlaceBet = onPlaceLuckyFruitBet,
                        onDoubleBets = onDoubleLuckyFruitBets,
                        onClearBets = onClearLuckyFruitBets,
                        onSpinNow = { onArcadeAction(ArcadeAction.SpinLuckyFruitNow) },
                        onOpenWallet = onOpenWallet,
                        onDismiss = { activeRoomGame = null }
                    )
                    ZikuRoomGameId.SOLID_ROYAL_777 -> Royal777SlotGameContent(
                        availableCoins = availableCoins,
                        state = arcadeHub.royal777,
                        onAction = onArcadeAction
                    )
                    ZikuRoomGameId.SOLID_DRAGON_VAULT -> DragonVaultGameContent(
                        availableCoins = availableCoins,
                        state = arcadeHub.dragonVault,
                        onAction = onArcadeAction
                    )
                    ZikuRoomGameId.CRASH_ZIKU_ORBIT -> RocketCrashGameContent(
                        availableCoins = availableCoins,
                        crashState = crashState,
                        onSelectChip = onSelectCrashChip,
                        onSelectAutoCashout = onSelectCrashAutoCashout,
                        onPlaceBet = onPlaceCrashBet,
                        onDoubleBet = onDoubleCrashBet,
                        onClearBet = onClearCrashBet,
                        onCashOut = onCashOutCrash,
                        onAction = onArcadeAction
                    )
                    ZikuRoomGameId.CRASH_HYPER_JET -> HyperNovaJetCrashContent(
                        availableCoins = availableCoins,
                        jetState = arcadeHub.hyperJet,
                        onAction = onArcadeAction
                    )
                    ZikuRoomGameId.GREEDY_FERRIS -> GreedyWheelGameContent(
                        availableCoins = availableCoins,
                        greedyState = greedyState,
                        onSelectChip = onSelectGreedyChip,
                        onPlaceBet = onPlaceGreedyBet,
                        onPlaceFruitBasket = onPlaceGreedyFruitBasket,
                        onDoubleBets = onDoubleGreedyBets,
                        onClearBets = onClearGreedyBets,
                        onSpinNow = { onArcadeAction(ArcadeAction.SpinGreedyNow(ZikuRoomGameId.GREEDY_FERRIS)) },
                        onOpenWallet = onOpenWallet,
                        onDismiss = { activeRoomGame = null }
                    )
                    ZikuRoomGameId.GREEDY_BANQUET -> RoyalBanquetGreedyContent(
                        availableCoins = availableCoins,
                        state = arcadeHub.banquetGreedy,
                        onAction = onArcadeAction
                    )
                    ZikuRoomGameId.GREEDY_CYBER -> CyberNeonGreedyContent(
                        availableCoins = availableCoins,
                        state = arcadeHub.cyberGreedy,
                        onAction = onArcadeAction
                    )
                    ZikuRoomGameId.GREEDY_SAFARI -> SafariTotemGreedyContent(
                        availableCoins = availableCoins,
                        state = arcadeHub.safariGreedy,
                        onAction = onArcadeAction
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun GameHubIconLobby(
    availableCoins: Long,
    luckyFruitState: LuckyFruitGameState,
    greedyState: GreedyGameState,
    crashState: RocketCrashState,
    arcadeHub: ArcadeHubState,
    onOpenWallet: () -> Unit,
    onDismiss: () -> Unit,
    onPickGame: (ZikuRoomGameId) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("game_hub_icon_lobby"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Lobby Header + Wallet Balance
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ZikuStyledGamePadIcon(size = 28.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Ziku Party Games",
                        style = MaterialTheme.typography.titleLarge,
                        color = ZikuGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Tap any unique game emblem to play (9 Games)",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD8B4FE)
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = ZikuCardSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, ZikuGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .clickable(onClick = onOpenWallet)
                        .testTag("game_hub_wallet_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🪙 ${formatIndianCoins(availableCoins)}", color = ZikuGold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(ZikuGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Coins", tint = ZikuObsidian, modifier = Modifier.size(13.dp))
                        }
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }

        // Section 1: 3 Solid / Slot Games
        GameHubSectionHeader(
            title = "Solid & Slot Games (3)",
            emoji = "🎰",
            accentColor = ZikuGold
        )
        val solidGames = remember { ZikuCatalog.roomGames.filter { it.category == GameZoneCategory.SOLID_SLOT } }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            solidGames.forEach { game ->
                val liveStatus = when (game.id) {
                    ZikuRoomGameId.SOLID_LUCKY_FRUIT -> when (luckyFruitState.phase) {
                        GreedyPhase.BETTING -> "${luckyFruitState.remainingSeconds}s"
                        GreedyPhase.SPINNING -> "SPIN"
                        GreedyPhase.RESULT -> "WIN"
                    }
                    ZikuRoomGameId.SOLID_ROYAL_777 -> if (arcadeHub.royal777.isSpinning) "SPIN" else "3-REEL"
                    else -> if (arcadeHub.dragonVault.isUnlocking) "OPEN" else "3x3"
                }
                CompactGameIconCard(
                    spec = game,
                    liveTag = liveStatus,
                    onClick = { onPickGame(game.id) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Section 2: 2 Rocket Crash Games
        GameHubSectionHeader(
            title = "Rocket Crash Zone (2)",
            emoji = "🚀",
            accentColor = ZikuCyan
        )
        val crashGames = remember { ZikuCatalog.roomGames.filter { it.category == GameZoneCategory.ROCKET_CRASH } }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            crashGames.forEach { game ->
                val st = if (game.id == ZikuRoomGameId.CRASH_ZIKU_ORBIT) crashState else arcadeHub.hyperJet
                val liveStatus = when (st.phase) {
                    CrashPhase.BETTING -> "${st.remainingSeconds}s"
                    CrashPhase.FLYING -> String.format(Locale.US, "%.1fx", st.currentMultiplier)
                    CrashPhase.CRASHED -> "BOOM"
                }
                CompactGameIconCard(
                    spec = game,
                    liveTag = liveStatus,
                    onClick = { onPickGame(game.id) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Section 3: 4 Unique Greedy Games
        GameHubSectionHeader(
            title = "Greedy Arena (4 Unique Styles)",
            emoji = "🎡",
            accentColor = ZikuMagenta
        )
        val greedyGames = remember { ZikuCatalog.roomGames.filter { it.category == GameZoneCategory.GREEDY } }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            greedyGames.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { game ->
                        val gState = if (game.id == ZikuRoomGameId.GREEDY_FERRIS) {
                            greedyState
                        } else {
                            arcadeHub.greedyStateFor(game.id) ?: GreedyGameState()
                        }
                        val liveStatus = when (gState.phase) {
                            GreedyPhase.BETTING -> "${gState.remainingSeconds}s"
                            GreedyPhase.SPINNING -> "SPIN"
                            GreedyPhase.RESULT -> "WIN"
                        }
                        CompactGameIconCard(
                            spec = game,
                            liveTag = liveStatus,
                            onClick = { onPickGame(game.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameHubSectionHeader(
    title: String,
    emoji: String,
    accentColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (emoji == "🚀") {
            ZikuStyledRocketIcon(size = 18.dp)
        } else {
            ZikuStyledGamePadIcon(size = 18.dp)
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            color = accentColor,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(accentColor.copy(alpha = 0.25f))
        )
    }
}

@Composable
private fun CompactGameIconCard(
    spec: RoomGameSpec,
    liveTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, spec.primaryColor.copy(alpha = 0.72f)),
        shadowElevation = 4.dp,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("game_hub_icon_${spec.id.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(spec.secondaryColor.copy(alpha = 0.92f), Color(0xFF140B2D))
                    )
                )
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Top-left live timer / status badge
                Surface(
                    color = Color.Black.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = liveTag,
                        color = spec.accentColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }

                // Top-right multiplier pill
                Surface(
                    color = spec.primaryColor.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = spec.badgeText,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Custom Vector Game Icon Medallion
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(spec.primaryColor.copy(alpha = 0.42f), spec.secondaryColor)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                ZikuUniqueGameIcon(gameId = spec.id, size = 44.dp)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = spec.title,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = spec.subtitle,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RocketCrashGameContent(
    availableCoins: Long,
    crashState: RocketCrashState,
    onSelectChip: (amount: Long, isAllIn: Boolean) -> Unit,
    onSelectAutoCashout: (Double?) -> Unit,
    onPlaceBet: () -> Unit,
    onDoubleBet: () -> Unit,
    onClearBet: () -> Unit,
    onCashOut: () -> Unit,
    onAction: (ArcadeAction) -> Unit = {}
) {
    val canBet = crashState.phase == CrashPhase.BETTING && crashState.remainingSeconds > 0
    val betEndProgress by animateFloatAsState(
        targetValue = (crashState.remainingSeconds / 10f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 850, easing = LinearEasing),
        label = "crashCountdownProgress"
    )
    val maxScale = crashState.flightMode.maxCap

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ZikuUniqueGameIcon(gameId = ZikuRoomGameId.CRASH_ZIKU_ORBIT, size = 32.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Ziku Rocket Crash",
                        style = MaterialTheme.typography.titleLarge,
                        color = ZikuGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Round #${crashState.roundNumber} • ${crashState.flightMode.label} • Instant Launch",
                        style = MaterialTheme.typography.labelSmall,
                        color = ZikuCyan
                    )
                }
            }
            WalletBalanceChip(availableCoins = availableCoins)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Flight Telemetry Strip (Best Multiplier • Win Streak • Net Session Profit)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CrashTelemetryBadge(
                label = "Best",
                value = "${String.format(Locale.US, "%.2f", crashState.bestMultiplier)}x",
                tint = ZikuGold,
                modifier = Modifier.weight(1f)
            )
            CrashTelemetryBadge(
                label = "Streak",
                value = "${crashState.winStreak} Wins",
                tint = ZikuCyan,
                modifier = Modifier.weight(1f)
            )
            CrashTelemetryBadge(
                label = "Session",
                value = if (crashState.totalProfitCoins >= 0L) "+${formatGameChip(crashState.totalProfitCoins)}"
                else "-${formatGameChip(-crashState.totalProfitCoins)}",
                tint = if (crashState.totalProfitCoins >= 0L) ZikuEmerald else ZikuRuby,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Flight Volatility Mode Selector (Turbo Burst / Classic Orbit / Hyper Risk)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CrashFlightMode.entries.forEach { mode ->
                val selected = crashState.flightMode == mode
                Surface(
                    color = if (selected) ZikuCyan.copy(alpha = 0.22f) else ZikuCardSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) ZikuCyan else Color.White.copy(alpha = 0.16f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = crashState.phase == CrashPhase.BETTING) {
                            onAction(ArcadeAction.SelectCrashFlightMode(isHyperJet = false, mode = mode))
                        }
                        .testTag("crash_mode_${mode.name.lowercase()}")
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

        Surface(
            color = ZikuCardSurface.copy(alpha = 0.85f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Crashes:",
                    style = MaterialTheme.typography.labelMedium,
                    color = ZikuCyan,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(crashState.recentCrashes) { mult ->
                        val pillColor = when {
                            mult >= 10.0 -> ZikuGold
                            mult >= 2.0 -> ZikuCyan
                            else -> ZikuRuby
                        }
                        Surface(
                            color = pillColor.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, pillColor.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "${String.format(Locale.US, "%.2f", mult)}x",
                                fontSize = 11.sp,
                                color = pillColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val arenaBorder = when (crashState.phase) {
            CrashPhase.BETTING -> if (crashState.remainingSeconds <= 3) ZikuRuby else ZikuCyan
            CrashPhase.FLYING -> if (crashState.cashedOutMultiplier != null) ZikuEmerald else ZikuGold
            CrashPhase.CRASHED -> ZikuRuby
        }

        Surface(
            color = ZikuObsidian,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.dp, arenaBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(196.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val curvePath = remember { Path() }
                val fillPath = remember { Path() }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    val gridColor = Color.White.copy(alpha = 0.08f)
                    for (i in 1..3) {
                        val yLine = h * (i / 4f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, yLine),
                            end = Offset(w, yLine),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Dashed Auto-Cashout Target Line
                    val targetAuto = crashState.autoCashout
                    if (targetAuto != null && targetAuto > 1.0 && targetAuto <= maxScale) {
                        val targetLog = (ln(targetAuto.coerceIn(1.0, maxScale)) / ln(maxScale)).toFloat().coerceIn(0f, 1f)
                        val targetNorm = kotlin.math.sqrt(targetLog).coerceIn(0.06f, 0.96f)
                        val targetY = h * 0.88f - (h * 0.72f * (targetNorm * targetNorm * 0.65f + targetNorm * 0.35f))
                        drawLine(
                            color = ZikuCyan.copy(alpha = 0.6f),
                            start = Offset(0f, targetY),
                            end = Offset(w, targetY),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                        )
                    }

                    if (crashState.phase == CrashPhase.FLYING || crashState.phase == CrashPhase.CRASHED) {
                        val linearLog = (ln(crashState.currentMultiplier.coerceIn(1.0, maxScale)) / ln(maxScale))
                            .toFloat()
                            .coerceIn(0f, 1f)
                        val normalized = kotlin.math.sqrt(linearLog).coerceIn(0.06f, 0.95f)

                        val startX = w * 0.06f
                        val startY = h * 0.88f
                        val endX = startX + (w * 0.84f * normalized)
                        val endY = startY - (h * 0.72f * (normalized * normalized * 0.65f + normalized * 0.35f))

                        val ctrlX = startX + (endX - startX) * 0.55f
                        val ctrlY = startY - (startY - endY) * 0.12f

                        curvePath.reset()
                        curvePath.moveTo(startX, startY)
                        curvePath.quadraticTo(ctrlX, ctrlY, endX, endY)

                        fillPath.reset()
                        fillPath.moveTo(startX, startY)
                        fillPath.quadraticTo(ctrlX, ctrlY, endX, endY)
                        fillPath.lineTo(endX, startY)
                        fillPath.close()

                        val lineColor = if (crashState.phase == CrashPhase.CRASHED) ZikuRuby else ZikuGold
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                listOf(lineColor.copy(alpha = 0.34f), Color.Transparent),
                                startY = endY,
                                endY = startY
                            )
                        )
                        drawPath(
                            path = curvePath,
                            color = lineColor,
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )

                        if (crashState.phase == CrashPhase.CRASHED) {
                            drawCircle(
                                color = ZikuRuby.copy(alpha = 0.25f),
                                radius = 26.dp.toPx(),
                                center = Offset(endX, endY),
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                            drawCircle(
                                color = ZikuGold.copy(alpha = 0.45f),
                                radius = 14.dp.toPx(),
                                center = Offset(endX, endY)
                            )
                        } else {
                            // Drawn sleek vector rocket dart at curve tip
                            val craft = Path().apply {
                                moveTo(endX + 12.dp.toPx(), endY - 8.dp.toPx())
                                lineTo(endX - 6.dp.toPx(), endY - 2.dp.toPx())
                                lineTo(endX + 2.dp.toPx(), endY + 8.dp.toPx())
                                close()
                            }
                            drawCircle(
                                color = ZikuCyan.copy(alpha = 0.32f),
                                radius = 15.dp.toPx(),
                                center = Offset(endX, endY)
                            )
                            drawPath(craft, color = Color.White)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    when (crashState.phase) {
                        CrashPhase.BETTING -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = "10s Rocket Timer",
                                    tint = arenaBorder,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "NEXT LAUNCH IN",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = arenaBorder,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${crashState.remainingSeconds}s",
                                fontSize = 44.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (crashState.remainingSeconds <= 3) ZikuRuby else Color.White,
                                modifier = Modifier.testTag("crash_timer_text")
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { betEndProgress },
                                color = arenaBorder,
                                trackColor = ZikuCardSurface,
                                modifier = Modifier
                                    .fillMaxWidth(0.7f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (crashState.betCoins > 0L) {
                                    "Launching Bet: ${formatIndianCoins(crashState.betCoins)} Coins"
                                } else {
                                    "Place coins for Instant Launch! Max ${crashState.flightMode.maxCap.toInt()}x"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = ZikuGold,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        CrashPhase.FLYING -> {
                            ZikuStyledRocketIcon(size = 34.dp)
                            Text(
                                text = "${String.format(Locale.US, "%.2f", crashState.currentMultiplier)}x",
                                fontSize = 44.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (crashState.cashedOutMultiplier != null) ZikuEmerald else Color.White,
                                modifier = Modifier.testTag("crash_multiplier_text")
                            )
                            val activeRem = if (crashState.halfCashedOutMultiplier != null) {
                                crashState.remainingBetCoins
                            } else crashState.betCoins
                            val liveSub = when {
                                crashState.cashedOutMultiplier != null ->
                                    "✅ Cashed Out @ ${String.format(Locale.US, "%.2f", crashState.cashedOutMultiplier)}x (+${formatIndianCoins(crashState.wonCoins)})"
                                crashState.halfCashedOutMultiplier != null ->
                                    "⚡ 50% Locked (+${formatIndianCoins(crashState.halfWonCoins)}) • Riding: 🪙 ${formatIndianCoins((activeRem * crashState.currentMultiplier).toLong())}"
                                activeRem > 0L ->
                                    "Win Now: 🪙 ${formatIndianCoins((activeRem * crashState.currentMultiplier).toLong())}"
                                else ->
                                    "${crashState.flightMode.label} Climbing (Up to ${crashState.flightMode.maxCap.toInt()}x)"
                            }
                            Text(
                                text = liveSub,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (crashState.cashedOutMultiplier != null || crashState.halfCashedOutMultiplier != null) ZikuEmerald else ZikuGold,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                        CrashPhase.CRASHED -> {
                            Text(
                                text = "CRASHED @ ${String.format(Locale.US, "%.2f", crashState.currentMultiplier)}x",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ZikuRuby,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("crash_crashed_text")
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val outcome = when {
                                crashState.wonCoins > 0L && crashState.lostCoins > 0L ->
                                    "⚡ 50% Saved +${formatIndianCoins(crashState.wonCoins)} • Rest Lost ${formatIndianCoins(crashState.lostCoins)}"
                                crashState.wonCoins > 0L ->
                                    "🎉 You Won ${formatIndianCoins(crashState.wonCoins)} Coins!"
                                crashState.lostCoins > 0L ->
                                    "💔 Lost ${formatIndianCoins(crashState.lostCoins)} Coins"
                                else ->
                                    "Ready for next instant launch..."
                            }
                            Text(
                                text = outcome,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (crashState.wonCoins > 0L) ZikuEmerald else Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (crashState.phase == CrashPhase.BETTING) {
            val canDouble = canBet && (
                (crashState.betCoins > 0L && availableCoins >= crashState.betCoins) ||
                    (crashState.betCoins == 0L && !crashState.isAllInSelected && availableCoins >= crashState.selectedChip * 2L)
                )
            val canClear = canBet && (
                crashState.betCoins > 0L ||
                    crashState.isAllInSelected ||
                    crashState.selectedChip > ZikuCatalog.greedyChipOptions.first()
                )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (crashState.betCoins > 0L) {
                        "Bet: ${formatIndianCoins(crashState.betCoins)} Coins"
                    } else if (crashState.isAllInSelected) {
                        "Stake: ALL-IN (${formatIndianCoins(availableCoins)})"
                    } else {
                        "Stake: ${formatGameChip(crashState.selectedChip)} Coins"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = ZikuGold,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onDoubleBet,
                        enabled = canDouble,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            ZikuGold.copy(alpha = if (canDouble) 0.85f else 0.25f)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("crash_double_button")
                    ) {
                        Text(
                            text = "2x",
                            color = ZikuGold,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    OutlinedButton(
                        onClick = onClearBet,
                        enabled = canClear,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            ZikuRuby.copy(alpha = if (canClear) 0.85f else 0.25f)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("crash_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Clear crash bet",
                            tint = ZikuRuby,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Clear",
                            color = ZikuRuby,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(ZikuCatalog.greedyChipOptions) { chip ->
                    val selected = !crashState.isAllInSelected && crashState.selectedChip == chip
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectChip(chip, false) },
                        label = { Text(formatGameChip(chip), fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ZikuGold,
                            selectedLabelColor = ZikuObsidian,
                            containerColor = ZikuCardSurface,
                            labelColor = Color.White
                        ),
                        modifier = Modifier.testTag("crash_chip_$chip")
                    )
                }
                item {
                    FilterChip(
                        selected = crashState.isAllInSelected,
                        onClick = { onSelectChip(availableCoins, true) },
                        label = { Text("ALL-IN", fontWeight = FontWeight.ExtraBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ZikuMagenta,
                            selectedLabelColor = Color.White,
                            containerColor = ZikuCardSurface,
                            labelColor = ZikuMagenta
                        ),
                        modifier = Modifier.testTag("crash_chip_all_in")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Auto:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ZikuCatalog.crashAutoCashoutOptions) { target ->
                        val isSel = crashState.autoCashout == target
                        FilterChip(
                            selected = isSel,
                            onClick = { onSelectAutoCashout(target) },
                            label = {
                                Text(
                                    text = if (target == null) "Manual"
                                    else if (target % 1.0 == 0.0) "${target.toInt()}x"
                                    else "${target}x",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ZikuCyan,
                                selectedLabelColor = ZikuObsidian,
                                containerColor = ZikuCardSurface,
                                labelColor = Color.White
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val stakeLabel = if (crashState.isAllInSelected) {
                "ALL-IN & Launch (${formatIndianCoins(availableCoins)})"
            } else {
                "Bet & Launch (${formatGameChip(crashState.selectedChip)})"
            }
            Button(
                onClick = onPlaceBet,
                enabled = canBet && availableCoins > 0L,
                colors = ButtonDefaults.buttonColors(containerColor = ZikuMagenta, contentColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("crash_place_bet_button")
            ) {
                ZikuStyledRocketIcon(size = 20.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stakeLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        } else if (crashState.phase == CrashPhase.FLYING) {
            val activeStake = if (crashState.halfCashedOutMultiplier != null) crashState.remainingBetCoins else crashState.betCoins
            if (activeStake > 0L && crashState.cashedOutMultiplier == null) {
                val livePayout = (activeStake * crashState.currentMultiplier).toLong() + crashState.halfWonCoins
                val canLockHalf = crashState.halfCashedOutMultiplier == null && activeStake >= 2L
                val halfPreview = ((activeStake / 2L) * crashState.currentMultiplier).toLong()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (canLockHalf) {
                        OutlinedButton(
                            onClick = { onAction(ArcadeAction.CashOutCrashHalf(isHyperJet = false)) },
                            border = BorderStroke(1.5.dp, ZikuCyan),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .testTag("crash_half_cashout_button")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("LOCK 50%", color = ZikuCyan, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                Text("+${formatGameChip(halfPreview)}", color = ZikuGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                    Button(
                        onClick = onCashOut,
                        colors = ButtonDefaults.buttonColors(containerColor = ZikuEmerald, contentColor = ZikuObsidian),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(58.dp)
                            .testTag("crash_cashout_button")
                    ) {
                        Text(
                            text = if (crashState.halfCashedOutMultiplier != null) {
                                "CASH REST • 🪙 ${formatIndianCoins((activeStake * crashState.currentMultiplier).toLong())}"
                            } else {
                                "CASH OUT • 🪙 ${formatIndianCoins(livePayout)}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            } else if (crashState.cashedOutMultiplier != null) {
                Button(
                    onClick = {},
                    enabled = false,
                    colors = ButtonDefaults.buttonColors(
                        disabledContainerColor = ZikuEmerald.copy(alpha = 0.25f),
                        disabledContentColor = ZikuEmerald
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = "✅ Cashed Out @ ${String.format(Locale.US, "%.2f", crashState.cashedOutMultiplier)}x (+${formatIndianCoins(crashState.wonCoins)})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Button(
                    onClick = {},
                    enabled = false,
                    colors = ButtonDefaults.buttonColors(
                        disabledContainerColor = ZikuCardSurface,
                        disabledContentColor = ZikuCyan
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = "Flying (${String.format(Locale.US, "%.2f", crashState.currentMultiplier)}x) — Next round soon",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            val rebetStake = crashState.lastRoundStake.takeIf { it > 0L } ?: crashState.selectedChip
            Button(
                onClick = { onAction(ArcadeAction.InstantRebetCrash(isHyperJet = false)) },
                enabled = availableCoins >= rebetStake && rebetStake > 0L,
                colors = ButtonDefaults.buttonColors(containerColor = ZikuGold, contentColor = ZikuObsidian),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("crash_rebet_button")
            ) {
                ZikuStyledRocketIcon(size = 18.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Re-Bet & Launch (${formatGameChip(rebetStake)})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun CrashTelemetryBadge(
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ZikuCardSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, color = Color.White.copy(alpha = 0.65f), fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
            Text(text = value, color = tint, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
    }
}

@Composable
private fun WalletBalanceChip(availableCoins: Long) {
    Surface(
        color = ZikuCardSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "Available Coins",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "🪙 ${formatIndianCoins(availableCoins)}",
                style = MaterialTheme.typography.titleSmall,
                color = ZikuGold,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
