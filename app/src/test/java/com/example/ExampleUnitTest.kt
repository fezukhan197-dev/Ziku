package com.example

import com.example.audio.WelcomeVoiceLauncher
import com.example.data.ZikuCatalog
import com.example.data.countryFlagFor
import com.example.data.formatGameChip
import com.example.data.formatIndianCoins
import com.example.ui.CrashPhase
import com.example.ui.GreedyGameState
import com.example.ui.GreedyPhase
import com.example.ui.LuckyFruitGameState
import com.example.ui.RocketCrashState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `lucky fruit and greedy wheel catalogs match expected slots and multipliers`() {
        assertEquals(8, ZikuCatalog.luckyFruitSlots.size)
        assertEquals(
            listOf(5, 5, 5, 5, 10, 15, 25, 45),
            ZikuCatalog.luckyFruitSlots.map { it.multiplier }
        )

        assertEquals(8, ZikuCatalog.greedySlots.size)
        assertEquals(
            listOf("apple", "lemon", "strawberry", "mango", "fish", "burger", "pizza", "chicken"),
            ZikuCatalog.greedySlots.map { it.id }
        )
        assertEquals(
            listOf(5, 5, 5, 5, 10, 15, 25, 45),
            ZikuCatalog.greedySlots.map { it.multiplier }
        )
    }

    @Test
    fun `chip options and chest milestones match cabinet specs`() {
        assertEquals(
            listOf(1_000L, 5_000L, 10_000L, 50_000L, 100_000L, 500_000L),
            ZikuCatalog.greedyChipOptions
        )
        assertEquals(
            listOf("1K", "5K", "10K", "50K", "100K", "500K"),
            ZikuCatalog.greedyChipOptions.map { formatGameChip(it) }
        )
        assertEquals(
            listOf("5M", "50M", "250M", "500M", "2.5B"),
            ZikuCatalog.chestMilestones.map { it.second }
        )
    }

    @Test
    fun `indian coin formatting formats lakhs and crores cleanly`() {
        assertEquals("500", formatIndianCoins(500L))
        assertEquals("10K", formatIndianCoins(10_000L))
        assertEquals("30 Lakh", formatIndianCoins(3_000_000L))
        assertEquals("1 Cr", formatIndianCoins(10_000_000L))
    }

    @Test
    fun `game initial timers and available coin holds compute accurately`() {
        val lucky = LuckyFruitGameState(bets = mapOf("orange" to 5_000L, "mango" to 10_000L))
        assertEquals(30, lucky.remainingSeconds)
        assertEquals(GreedyPhase.BETTING, lucky.phase)
        assertEquals(15_000L, lucky.effectiveAvailableCoins(30_000L))

        val greedy = GreedyGameState(bets = mapOf("pizza" to 20_000L))
        assertEquals(30, greedy.remainingSeconds)
        assertEquals(10_000L, greedy.effectiveAvailableCoins(30_000L))

        val crash = RocketCrashState(betCoins = 12_000L)
        assertEquals(10, crash.remainingSeconds)
        assertEquals(CrashPhase.BETTING, crash.phase)
        assertEquals(18_000L, crash.effectiveAvailableCoins(30_000L))
    }

    @Test
    fun `room game hub exposes 3 solid slot 2 rocket crash and 4 unique greedy games`() {
        val games = ZikuCatalog.roomGames
        assertEquals(9, games.size)
        assertEquals(3, games.count { it.category == com.example.data.GameZoneCategory.SOLID_SLOT })
        assertEquals(2, games.count { it.category == com.example.data.GameZoneCategory.ROCKET_CRASH })
        assertEquals(4, games.count { it.category == com.example.data.GameZoneCategory.GREEDY })

        assertEquals(8, ZikuCatalog.banquetGreedySlots.size)
        assertEquals(8, ZikuCatalog.cyberGreedySlots.size)
        assertEquals(8, ZikuCatalog.safariGreedySlots.size)

        val hub = com.example.ui.ArcadeHubState(
            hyperJet = RocketCrashState(betCoins = 5_000L),
            banquetGreedy = GreedyGameState(bets = mapOf("steak" to 10_000L)),
            cyberGreedy = GreedyGameState(bets = mapOf("ufo" to 2_000L)),
            safariGreedy = GreedyGameState(bets = mapOf("lion" to 3_000L))
        )
        assertEquals(20_000L, hub.pendingHoldCoins())
    }

    @Test
    fun `vip svip and wallet packages cover full tiers`() {
        assertEquals(9, ZikuCatalog.vipTiers.size)
        assertEquals(9, ZikuCatalog.svipTiers.size)
        assertEquals(100, ZikuCatalog.walletPackages.first().priceInr)
        assertEquals(3_000_000L, ZikuCatalog.walletPackages.first().coins)
        assertEquals(10_000, ZikuCatalog.walletPackages.last().priceInr)
        assertTrue(ZikuCatalog.countries.any { it.name == "India" && countryFlagFor("India") == "🇮🇳" })
        assertTrue(ZikuCatalog.countries.any { it.name == "Pakistan" })
        assertTrue(ZikuCatalog.countries.any { it.name == "France" })
    }

    @Test
    fun `welcome voice dialogue matches exact requested English text`() {
        assertEquals(
            "A very warm welcome to ZIKU PARTY!",
            WelcomeVoiceLauncher.WELCOME_DIALOGUE
        )
    }

    @Test
    fun `store, medals, level privileges, family rewards, rocket tiers and cdkeys are populated`() {
        assertTrue(ZikuCatalog.storeItems.any { it.category == com.example.data.StoreCategory.VEHICLE })
        assertTrue(ZikuCatalog.storeItems.any { it.category == com.example.data.StoreCategory.AVATAR_FRAME })
        assertTrue(ZikuCatalog.storeItems.any { it.category == com.example.data.StoreCategory.THEME })
        assertTrue(ZikuCatalog.findFrameSpec("STORE_FRAME_FROST") != null)

        assertTrue(ZikuCatalog.medals.any { it.scope == com.example.data.MedalScope.PERSONAL_ACHIEVEMENT })
        assertTrue(ZikuCatalog.medals.any { it.scope == com.example.data.MedalScope.ROOM_ACTIVITY })

        val sections = ZikuCatalog.levelPrivilegeSections.map { it.section }.toSet()
        assertTrue(sections.containsAll(listOf("Level Medal", "VIP", "Coins", "Personal Badge", "Vehicle", "Avatar Frame", "Custom ID")))

        assertEquals(6, ZikuCatalog.cpPrivileges.size)
        assertEquals(3, ZikuCatalog.seededTopFamilies.size)
        assertTrue(ZikuCatalog.familyRoleRewards.containsKey("Leader"))
        assertTrue(ZikuCatalog.familyRoleRewards.containsKey("Member"))

        assertEquals(listOf(1, 2, 3), ZikuCatalog.rocketEventTiers.map { it.tierLevel })
        assertEquals(
            listOf(20_000_000L, 60_000_000L, 100_000_000L),
            ZikuCatalog.rocketEventTiers.map { it.fuelTargetCoins }
        )
        assertEquals(5_000_000L, ZikuCatalog.validCdKeys["ZIKU2026"]?.bonusCoins)
    }

    @Test
    fun `daily task schedule and categorized 2M 5M 6M gifts match specifications`() {
        assertEquals(7, ZikuCatalog.dailyTaskSchedule.size)
        assertEquals(
            listOf(
                9_000_000L,
                9_000_000L,
                12_000_000L,
                15_000_000L,
                20_000_000L,
                30_000_000L,
                70_000_000L
            ),
            ZikuCatalog.dailyTaskSchedule.map { it.coins }
        )

        val effects = com.example.ui.RoomEffectsSettings()
        assertTrue(effects.giftBannerStripEnabled)
        assertTrue(effects.giftAnimationsEnabled)
        assertTrue(effects.rocketEffectsEnabled)
        assertTrue(effects.anyVisualEffectEnabled)

        val luckyCombos = ZikuCatalog.gifts.filter { it.category == com.example.data.GiftCategory.LUCKY_COMBO }
        assertTrue(luckyCombos.isNotEmpty())
        assertTrue(luckyCombos.all { it.isCombo })

        val relationshipGifts = ZikuCatalog.gifts.filter { it.category == com.example.data.GiftCategory.RELATIONSHIP }
        assertTrue(relationshipGifts.any { it.coins == 2_000_000L })
        assertTrue(relationshipGifts.any { it.coins == 5_000_000L })
        assertTrue(relationshipGifts.any { it.coins == 6_000_000L })

        val familyGifts = ZikuCatalog.gifts.filter { it.category == com.example.data.GiftCategory.FAMILY }
        assertTrue(familyGifts.any { it.coins == 2_000_000L })
        assertTrue(familyGifts.any { it.coins == 5_000_000L })
        assertTrue(familyGifts.any { it.coins == 6_000_000L })
    }

    @Test
    fun `primary super admin check verifies exact email and emailVerified flag`() {
        assertTrue(com.example.data.isVerifiedPrimarySuperAdmin("fezuk06@gmail.com", true))
        assertTrue(com.example.data.isVerifiedPrimarySuperAdmin("FEZUK06@GMAIL.COM", true))
        org.junit.Assert.assertFalse(com.example.data.isVerifiedPrimarySuperAdmin("fezuk06@gmail.com", false))
        org.junit.Assert.assertFalse(com.example.data.isVerifiedPrimarySuperAdmin("other@gmail.com", true))
        org.junit.Assert.assertFalse(com.example.data.isVerifiedPrimarySuperAdmin(null, true))
    }

    @Test
    fun `rbac roles expose expected allowed admin sections and block normal users`() {
        val superCtx = com.example.data.AdminAccessContext(
            uid = "u1",
            isPrimarySuperAdmin = true,
            role = com.example.data.AdminRole.SUPER_ADMIN
        )
        assertTrue(superCtx.canAccessAdminPanel)
        assertEquals(10, superCtx.allowedSections().size)

        val managerCtx = com.example.data.AdminAccessContext(
            uid = "u2",
            role = com.example.data.AdminRole.MANAGER
        )
        assertTrue(managerCtx.canAccessAdminPanel)
        org.junit.Assert.assertFalse(com.example.data.AdminSection.COIN_MANAGEMENT in managerCtx.allowedSections())
        org.junit.Assert.assertFalse(com.example.data.AdminSection.ROLE_MANAGEMENT in managerCtx.allowedSections())

        val csCtx = com.example.data.AdminAccessContext(
            uid = "u3",
            role = com.example.data.AdminRole.CS_WORK
        )
        assertTrue(csCtx.canAccessAdminPanel)
        assertTrue(com.example.data.AdminSection.CS_WORK in csCtx.allowedSections())
        org.junit.Assert.assertFalse(com.example.data.AdminSection.COIN_MANAGEMENT in csCtx.allowedSections())

        val sellerCtx = com.example.data.AdminAccessContext(
            uid = "u4",
            role = com.example.data.AdminRole.COIN_SELLER
        )
        assertTrue(sellerCtx.canAccessAdminPanel)
        assertTrue(com.example.data.AdminSection.COIN_SELLERS in sellerCtx.allowedSections())
        org.junit.Assert.assertFalse(com.example.data.AdminSection.ROLE_MANAGEMENT in sellerCtx.allowedSections())

        val normalCtx = com.example.data.AdminAccessContext(
            uid = "u5",
            role = com.example.data.AdminRole.NORMAL_USER
        )
        org.junit.Assert.assertFalse(normalCtx.canAccessAdminPanel)
        assertTrue(normalCtx.allowedSections().isEmpty())

        val suspendedStaffCtx = com.example.data.AdminAccessContext(
            uid = "u6",
            role = com.example.data.AdminRole.MANAGER,
            permissionStatus = com.example.data.PermissionStatus.SUSPENDED
        )
        org.junit.Assert.assertFalse(suspendedStaffCtx.canAccessAdminPanel)
    }

    @Test
    fun `demo admin backend executes coin plus minus, seller inventory caps, and protects primary super admin`() = runBlocking {
        val demo = com.example.data.DemoAdminPanelService()
        val primaryActor = com.example.data.AdminAccessContext(
            uid = "primary_1",
            zikuId = "101168422",
            displayName = "Fezu Primary",
            email = com.example.data.PRIMARY_SUPER_ADMIN_EMAIL,
            emailVerified = true,
            isPrimarySuperAdmin = true,
            role = com.example.data.AdminRole.SUPER_ADMIN
        )
        val users = demo.observeUsers(primaryActor).first()
        val sampleUser = users.first { it.zikuId == "123456" }
        assertEquals(500_000L, sampleUser.coins)

        // +50,000 => 550,000
        val addTx = demo.adjustUserCoins(primaryActor, sampleUser, isAdd = true, amountCoins = 50_000L, note = "Bonus").getOrThrow()
        assertEquals(500_000L, addTx.previousBalance)
        assertEquals(550_000L, addTx.newBalance)

        // -10,000 => 540,000
        val updatedSample = demo.observeUsers(primaryActor).first().first { it.zikuId == "123456" }
        val deductTx = demo.adjustUserCoins(primaryActor, updatedSample, isAdd = false, amountCoins = 10_000L, note = "Correction").getOrThrow()
        assertEquals(550_000L, deductTx.previousBalance)
        assertEquals(540_000L, deductTx.newBalance)

        // Over-deduction must fail cleanly
        val afterDeduct = demo.observeUsers(primaryActor).first().first { it.zikuId == "123456" }
        assertTrue(demo.adjustUserCoins(primaryActor, afterDeduct, isAdd = false, amountCoins = 9_999_999L, note = "Fail").isFailure)

        // Seller cannot exceed inventory or credit self
        val demoSeller = users.first { it.role == com.example.data.AdminRole.COIN_SELLER }
        val sellerActor = com.example.data.AdminAccessContext(
            uid = demoSeller.uid,
            zikuId = demoSeller.zikuId,
            displayName = demoSeller.displayName,
            role = com.example.data.AdminRole.COIN_SELLER,
            sellerInventoryCoins = demoSeller.sellerInventoryCoins,
            sellerTotalDistributedCoins = demoSeller.sellerTotalDistributedCoins,
            sellerMaxLimitCoins = demoSeller.sellerMaxLimitCoins
        )
        assertTrue(demo.distributeCoinsAsSeller(sellerActor, demoSeller, 1_000L, "Self").isFailure)
        assertTrue(demo.distributeCoinsAsSeller(sellerActor, afterDeduct, 99_999_999L, "Over cap").isFailure)
        val sellerTx = demo.distributeCoinsAsSeller(sellerActor, afterDeduct, 60_000L, "Topup").getOrThrow()
        assertEquals(600_000L, sellerTx.newBalance)

        // Manager cannot adjust coins; Primary Super Admin cannot be demoted
        val managerActor = com.example.data.AdminAccessContext(
            uid = "demo_manager_01",
            zikuId = "665544",
            displayName = "Kabir Manager",
            role = com.example.data.AdminRole.MANAGER
        )
        assertTrue(demo.adjustUserCoins(managerActor, afterDeduct, true, 1_000L, "Hack").isFailure)

        val protectedPrimaryTarget = sampleUser.copy(
            uid = "primary_1",
            email = com.example.data.PRIMARY_SUPER_ADMIN_EMAIL,
            isPrimarySuperAdmin = true,
            role = com.example.data.AdminRole.SUPER_ADMIN
        )
        assertTrue(demo.assignRole(primaryActor, protectedPrimaryTarget, com.example.data.AdminRole.NORMAL_USER).isFailure)
        assertTrue(demo.updateUserAccountStatus(primaryActor, protectedPrimaryTarget, com.example.data.AccountStatus.SUSPENDED, "Block").isFailure)
    }

    @Test
    fun `9-seat room constant, livekit voice config validation, and onlineUsers metric behave accurately`() {
        assertEquals(9, com.example.data.VOICE_ROOM_SEAT_COUNT)

        val unconfigured = com.example.voice.VoiceServerConfig()
        org.junit.Assert.assertFalse(unconfigured.isConfigured)

        val partial = com.example.voice.VoiceServerConfig(
            liveKitUrl = "wss://ziku.livekit.cloud",
            tokenEndpoint = ""
        )
        org.junit.Assert.assertFalse(partial.isConfigured)

        val configured = com.example.voice.VoiceServerConfig(
            liveKitUrl = "wss://ziku.livekit.cloud",
            tokenEndpoint = "https://api.example.com/livekit/token"
        )
        assertTrue(configured.isConfigured)

        val metrics = com.example.data.AdminDashboardMetrics(
            totalRegisteredUsers = 50,
            onlineUsers = 18,
            totalVoiceRooms = 3
        )
        assertEquals(18, metrics.onlineUsers)
        assertEquals(3, metrics.totalVoiceRooms)
    }

    @Test
    fun `e164 phone normalization handles country code, leading zeros, spaces, and invalid lengths`() {
        assertEquals("+919876543210", com.example.ui.auth.normalizeE164PhoneNumber("+91", "98765 43210"))
        assertEquals("+919876543210", com.example.ui.auth.normalizeE164PhoneNumber("91", "09876543210"))
        assertEquals("+16505550101", com.example.ui.auth.normalizeE164PhoneNumber("+91", "+1 650 555 0101"))
        org.junit.Assert.assertNull(com.example.ui.auth.normalizeE164PhoneNumber("+91", "123"))
        org.junit.Assert.assertNull(com.example.ui.auth.normalizeE164PhoneNumber("+91", ""))
    }

    @Test
    fun `rocket crash generator supports immediate low crashes and respects max multiplier cap`() {
        val earlyLow = com.example.ui.generateRealisticCrashTarget(maxMultiplier = 50.0, roll = 0.10, jitter = 0.05)
        assertTrue("Expected quick crash in 1.05x..2.35x, got $earlyLow", earlyLow in 1.05..2.35)

        val mid = com.example.ui.generateRealisticCrashTarget(maxMultiplier = 50.0, roll = 0.65, jitter = 0.5)
        assertTrue("Expected mid crash in 2.36x..7.50x, got $mid", mid in 2.36..7.50)

        val rocketMoon = com.example.ui.generateRealisticCrashTarget(maxMultiplier = 50.0, roll = 0.99, jitter = 0.99)
        assertTrue("Expected Ziku Rocket moonshot <= 50.0, got $rocketMoon", rocketMoon in 20.01..50.0)

        val jetMoon = com.example.ui.generateRealisticCrashTarget(maxMultiplier = 75.0, roll = 0.99, jitter = 0.99)
        assertTrue("Expected HyperNova Jet moonshot <= 75.0, got $jetMoon", jetMoon in 20.01..75.0)
    }

    @Test
    fun `rocket crash flight modes and default telemetry fields behave as expected`() {
        val turboLow = com.example.ui.generateCrashTargetForMode(
            mode = com.example.ui.CrashFlightMode.TURBO_BURST,
            roll = 0.10,
            jitter = 0.10
        )
        assertTrue("Turbo low should be in 1.03..2.15, got $turboLow", turboLow in 1.03..2.15)

        val turboMax = com.example.ui.generateCrashTargetForMode(
            mode = com.example.ui.CrashFlightMode.TURBO_BURST,
            roll = 0.99,
            jitter = 0.99
        )
        assertTrue("Turbo max should cap <= 18.0, got $turboMax", turboMax in 12.01..18.0)

        val hyperLow = com.example.ui.generateCrashTargetForMode(
            mode = com.example.ui.CrashFlightMode.HYPER_RISK,
            roll = 0.10,
            jitter = 0.10
        )
        assertTrue("Hyper low should be in 1.02..2.50, got $hyperLow", hyperLow in 1.02..2.50)

        val hyperMax = com.example.ui.generateCrashTargetForMode(
            mode = com.example.ui.CrashFlightMode.HYPER_RISK,
            roll = 0.99,
            jitter = 0.99
        )
        assertTrue("Hyper max should cap <= 75.0, got $hyperMax", hyperMax in 25.01..75.0)

        val crashDefault = com.example.ui.RocketCrashState()
        assertEquals(com.example.ui.CrashFlightMode.CLASSIC_ORBIT, crashDefault.flightMode)
        assertEquals(0L, crashDefault.remainingBetCoins)
        assertEquals(0, crashDefault.winStreak)
        assertEquals(9, com.example.data.ZikuRoomGameId.entries.size)
    }

    @Test
    fun `firebase startup resource validator detects missing google-services keys cleanly`() {
        val missingAll = FirebaseBootstrap.validateStartupResources(emptyMap())
        assertEquals(listOf("google_app_id", "google_api_key", "project_id"), missingAll)

        val partial = FirebaseBootstrap.validateStartupResources(
            mapOf(
                "google_app_id" to "1:123:android:abc",
                "google_api_key" to " ",
                "project_id" to "my-project"
            )
        )
        assertEquals(listOf("google_api_key"), partial)

        val complete = FirebaseBootstrap.validateStartupResources(
            mapOf(
                "google_app_id" to "1:123:android:abc",
                "google_api_key" to "AIzaRealKeyFromConfig",
                "project_id" to "my-project"
            )
        )
        assertTrue(complete.isEmpty())

        val unavailable = FirebaseInitState.Unavailable(
            reason = "Missing google-services.json",
            packageName = "com.aistudio.zikuvoiceparty.kxqrmz",
            missingResources = missingAll
        )
        assertEquals("com.aistudio.zikuvoiceparty.kxqrmz", unavailable.packageName)
        assertEquals(3, unavailable.missingResources.size)
    }
}
