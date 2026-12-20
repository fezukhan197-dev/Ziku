package com.example.ui

import com.example.data.GreedySlot
import com.example.data.ZikuCatalog
import com.example.data.ZikuRoomGameId

data class Royal777SlotState(
    val spinNumber: Int = 1,
    val selectedChip: Long = ZikuCatalog.greedyChipOptions.first(),
    val isAllInSelected: Boolean = false,
    val isTurboMode: Boolean = false,
    val feverStreak: Int = 0,
    val isSpinning: Boolean = false,
    val reels: List<String> = listOf("7️⃣", "👑", "💎"),
    val lastMultiplier: Int = 0,
    val lastResultLabel: String = "Tap SPIN to match Royal Reels!",
    val lastWonCoins: Long = 0L,
    val lastLostCoins: Long = 0L,
    val todayWinCoins: Long = 0L,
    val totalWageredCoins: Long = 0L,
    val displayCoinsOverride: Long? = null,
    val recentResults: List<String> = listOf("7️⃣7️⃣7️⃣ x50", "💎💎 x2", "👑👑👑 x25", "🔔🔔 x2")
) {
    fun effectiveAvailableCoins(firestoreCoins: Long): Long =
        displayCoinsOverride ?: firestoreCoins.coerceAtLeast(0L)
}

data class DragonVaultTile(
    val index: Int,
    val emoji: String = "🧱",
    val revealed: Boolean = false,
    val isMatched: Boolean = false
)

data class DragonVaultState(
    val roundNumber: Int = 1,
    val selectedChip: Long = ZikuCatalog.greedyChipOptions.first(),
    val isAllInSelected: Boolean = false,
    val isTurboMode: Boolean = false,
    val feverStreak: Int = 0,
    val selectedTargetId: String = ZikuCatalog.dragonVaultTargets.first().id,
    val isUnlocking: Boolean = false,
    val tiles: List<DragonVaultTile> = List(9) { idx ->
        val sample = when (idx % 3) {
            0 -> "🪷"
            1 -> "🪙"
            else -> "🐉"
        }
        DragonVaultTile(index = idx, emoji = sample, revealed = true, isMatched = idx == 4)
    },
    val lastMultiplier: Int = 0,
    val lastWonCoins: Long = 0L,
    val lastLostCoins: Long = 0L,
    val todayWinCoins: Long = 0L,
    val totalWageredCoins: Long = 0L,
    val displayCoinsOverride: Long? = null,
    val recentMultipliers: List<Int> = listOf(4, 10, 0, 25, 4)
) {
    fun effectiveAvailableCoins(firestoreCoins: Long): Long =
        displayCoinsOverride ?: firestoreCoins.coerceAtLeast(0L)
}

data class ArcadeHubState(
    val royal777: Royal777SlotState = Royal777SlotState(),
    val dragonVault: DragonVaultState = DragonVaultState(),
    val hyperJet: RocketCrashState = RocketCrashState(
        remainingSeconds = 8,
        flightMode = CrashFlightMode.HYPER_RISK,
        crashTargetMultiplier = 2.40,
        recentCrashes = listOf(1.28, 4.90, 1.09, 18.40, 2.65)
    ),
    val banquetGreedy: GreedyGameState = GreedyGameState(
        remainingSeconds = 24,
        recentHistory = listOf(
            ZikuCatalog.banquetGreedySlots[7],
            ZikuCatalog.banquetGreedySlots[4],
            ZikuCatalog.banquetGreedySlots[0],
            ZikuCatalog.banquetGreedySlots[5],
            ZikuCatalog.banquetGreedySlots[2]
        )
    ),
    val cyberGreedy: GreedyGameState = GreedyGameState(
        remainingSeconds = 18,
        recentHistory = listOf(
            ZikuCatalog.cyberGreedySlots[6],
            ZikuCatalog.cyberGreedySlots[4],
            ZikuCatalog.cyberGreedySlots[1],
            ZikuCatalog.cyberGreedySlots[7],
            ZikuCatalog.cyberGreedySlots[3]
        )
    ),
    val safariGreedy: GreedyGameState = GreedyGameState(
        remainingSeconds = 12,
        recentHistory = listOf(
            ZikuCatalog.safariGreedySlots[7],
            ZikuCatalog.safariGreedySlots[5],
            ZikuCatalog.safariGreedySlots[0],
            ZikuCatalog.safariGreedySlots[4],
            ZikuCatalog.safariGreedySlots[2]
        )
    )
) {
    fun greedyStateFor(gameId: ZikuRoomGameId): GreedyGameState? = when (gameId) {
        ZikuRoomGameId.GREEDY_BANQUET -> banquetGreedy
        ZikuRoomGameId.GREEDY_CYBER -> cyberGreedy
        ZikuRoomGameId.GREEDY_SAFARI -> safariGreedy
        else -> null
    }

    fun pendingHoldCoins(): Long {
        val jetHold = when {
            hyperJet.phase == CrashPhase.BETTING -> hyperJet.betCoins
            hyperJet.phase == CrashPhase.FLYING && hyperJet.cashedOutMultiplier == null ->
                hyperJet.remainingBetCoins.takeIf { it > 0L || hyperJet.halfCashedOutMultiplier != null }
                    ?: hyperJet.betCoins
            else -> 0L
        }
        val banquetHold = if (banquetGreedy.phase == GreedyPhase.BETTING || banquetGreedy.phase == GreedyPhase.SPINNING) {
            banquetGreedy.bets.values.sum()
        } else 0L
        val cyberHold = if (cyberGreedy.phase == GreedyPhase.BETTING || cyberGreedy.phase == GreedyPhase.SPINNING) {
            cyberGreedy.bets.values.sum()
        } else 0L
        val safariHold = if (safariGreedy.phase == GreedyPhase.BETTING || safariGreedy.phase == GreedyPhase.SPINNING) {
            safariGreedy.bets.values.sum()
        } else 0L
        return jetHold + banquetHold + cyberHold + safariHold
    }
}

sealed interface ArcadeAction {
    // Solid Game #2: Royal 777 Slots
    data class SelectRoyal777Chip(val amount: Long, val isAllIn: Boolean) : ArcadeAction
    data object ToggleRoyal777Turbo : ArcadeAction
    data object SpinRoyal777 : ArcadeAction

    // Solid Game #3: Dragon Vault 3x3
    data class SelectDragonVaultChip(val amount: Long, val isAllIn: Boolean) : ArcadeAction
    data class SelectDragonVaultTarget(val targetId: String) : ArcadeAction
    data object ToggleDragonVaultTurbo : ArcadeAction
    data object UnlockDragonVault : ArcadeAction

    // Rocket Crash Games (Shared Advanced Controls: Orbit + HyperJet)
    data class SelectCrashFlightMode(val isHyperJet: Boolean, val mode: CrashFlightMode) : ArcadeAction
    data class CashOutCrashHalf(val isHyperJet: Boolean) : ArcadeAction
    data class InstantRebetCrash(val isHyperJet: Boolean) : ArcadeAction

    // Rocket Crash Game #2: HyperNova Jet
    data class SelectHyperJetChip(val amount: Long, val isAllIn: Boolean) : ArcadeAction
    data class SelectHyperJetAutoCashout(val target: Double?) : ArcadeAction
    data object PlaceHyperJetBet : ArcadeAction
    data object DoubleHyperJetBet : ArcadeAction
    data object ClearHyperJetBet : ArcadeAction
    data object CashOutHyperJet : ArcadeAction

    // Instant Spin / Fever Triggers across Wheel & Fruit Games
    data object SpinLuckyFruitNow : ArcadeAction
    data class SpinGreedyNow(val gameId: ZikuRoomGameId) : ArcadeAction

    // Greedy Variants (#2 Banquet, #3 Cyber, #4 Safari)
    data class SelectVariantGreedyChip(val gameId: ZikuRoomGameId, val amount: Long, val isAllIn: Boolean) : ArcadeAction
    data class PlaceVariantGreedyBet(val gameId: ZikuRoomGameId, val slot: GreedySlot) : ArcadeAction
    data class PlaceVariantGreedyCombo(val gameId: ZikuRoomGameId) : ArcadeAction
    data class DoubleVariantGreedyBets(val gameId: ZikuRoomGameId) : ArcadeAction
    data class ClearVariantGreedyBets(val gameId: ZikuRoomGameId) : ArcadeAction
}
