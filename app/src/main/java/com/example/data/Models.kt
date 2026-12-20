package com.example.data

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserPrivate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val zikuId: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val email: String = "",
    val role: String = "NORMAL_USER",
    val accountStatus: String = "ACTIVE",
    val coins: Long = 0L,
    val xp: Long = 0L,
    val userLevel: Int = 1,
    val claimedMilestones: List<Int> = emptyList(),
    val vipLevel: Int = 0,
    val svipLevel: Int = 0,
    val equippedFrame: String = "NONE",
    val gender: String = "MALE",
    val country: String = "India",
    val followingCount: Int = 0,
    val followersCount: Int = 0,
    val visitorsCount: Int = 0,
    val ownedVehicles: List<String> = emptyList(),
    val equippedVehicle: String = "NONE",
    val ownedFrames: List<String> = emptyList(),
    val ownedThemes: List<String> = emptyList(),
    val equippedTheme: String = "NONE",
    val ownedMedals: List<String> = emptyList(),
    val showcaseMedals: List<String> = emptyList(),
    val cpPartnerUid: String = "",
    val cpPartnerName: String = "",
    val cpPartnerZikuId: String = "",
    val cpLevel: Int = 0,
    val familyId: String = "",
    val familyName: String = "",
    val redeemedCdKeys: List<String> = emptyList(),
    val welcomeBonusClaimed: Boolean = false,
    val dailyTaskClaimedDays: List<Int> = emptyList(),
    val dailyTaskLastClaimEpochDay: Long = 0L,
    val securityPinEnabled: Boolean = false,
    val twoFactorEnabled: Boolean = false,
    val inviteCode: String = "",
    val invitedCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val zikuId: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val userLevel: Int = 1,
    val vipLevel: Int = 0,
    val svipLevel: Int = 0,
    val equippedFrame: String = "NONE",
    val country: String = "India",
    val role: String = "NORMAL_USER",
    val accountStatus: String = "ACTIVE",
    val searchable: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VoiceRoom(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostZikuId: String = "",
    val hostName: String = "",
    val hostVipLevel: Int = 0,
    val hostSvipLevel: Int = 0,
    val title: String = "",
    val country: String = "India",
    val category: String = "Party",
    val roomCode: String = "",
    val active: Boolean = true,
    val activeCount: Int = 1,
    val rocketHeat: Long = 0L,
    val rocketTier: Int = 1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomSeat(
    @DocumentId val id: String = "",
    val seatIndex: Int = 0,
    val occupantUid: String = "",
    val occupantZikuId: String = "",
    val occupantName: String = "",
    val occupantPhotoUrl: String = "",
    val vipLevel: Int = 0,
    val svipLevel: Int = 0,
    val equippedFrame: String = "NONE",
    val muted: Boolean = true,
    val locked: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomMessage(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val senderId: String = "",
    val senderZikuId: String = "",
    val senderName: String = "",
    val vipLevel: Int = 0,
    val svipLevel: Int = 0,
    val text: String = "",
    val msgType: String = "CHAT",
    val giftName: String = "",
    val giftCoins: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DirectChat(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val peer1Uid: String = "",
    val peer1Name: String = "",
    val peer1ZikuId: String = "",
    val peer2Uid: String = "",
    val peer2Name: String = "",
    val peer2ZikuId: String = "",
    val lastMessage: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DirectMessage(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "SYSTEM",
    val unread: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val zikuId: String = "",
    val subject: String = "",
    val description: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val amountCoins: Long = 0L,
    val amountInr: Int = 0,
    val txType: String = "RECHARGE",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyGroup(
    @DocumentId val id: String = "",
    val name: String = "",
    val motto: String = "",
    val leaderUid: String = "",
    val leaderName: String = "",
    val memberUids: List<String> = emptyList(),
    val memberCount: Int = 1,
    val weeklyScoreCoins: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CountryOption(
    val name: String,
    val flag: String,
    val labelHindi: String
)

data class WalletPackage(
    val priceInr: Int,
    val coins: Long,
    val label: String,
    val badge: String? = null
)

enum class GiftCategory {
    LUCKY_COMBO,
    RELATIONSHIP,
    FAMILY,
    ROCKET_CLASSIC
}

data class GiftItem(
    val id: String,
    val name: String,
    val emoji: String,
    val coins: Long,
    val heatBoost: Long,
    val triggersRocket: Boolean,
    val category: GiftCategory = GiftCategory.ROCKET_CLASSIC,
    val isCombo: Boolean = false,
    val accentColor: Color = Color(0xFFFFD700)
)

data class DailyTaskDaySpec(
    val day: Int,
    val coins: Long,
    val label: String,
    val emoji: String
)

const val VOICE_ROOM_SEAT_COUNT = 9

data class GreedySlot(
    val id: String,
    val name: String,
    val emoji: String,
    val multiplier: Int,
    val weight: Int,
    val accentColor: Color
)

data class VipTierSpec(
    val code: String,
    val isSvip: Boolean,
    val level: Int,
    val title: String,
    val badgeText: String,
    val unlockCostCoins: Long,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val perkSummary: String
)

enum class StoreCategory {
    VEHICLE,
    AVATAR_FRAME,
    THEME
}

data class StoreItemSpec(
    val id: String,
    val category: StoreCategory,
    val name: String,
    val durationLabel: String,
    val coinPrice: Long,
    val emoji: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val subtitle: String
)

enum class MedalScope {
    PERSONAL_ACHIEVEMENT,
    PERSONAL_ACTIVITY,
    PERSONAL_GIFT,
    ROOM_ACHIEVEMENT,
    ROOM_ACTIVITY
}

data class MedalSpec(
    val id: String,
    val title: String,
    val scope: MedalScope,
    val stars: Int,
    val emoji: String,
    val accentColor: Color,
    val requirementLabel: String
)

data class LevelPrivilegeItem(
    val minLevel: Int,
    val section: String,
    val title: String,
    val subtitle: String,
    val stars: Int,
    val accentColor: Color,
    val emoji: String
)

data class CpPrivilegeItem(
    val title: String,
    val description: String,
    val emoji: String,
    val accentColor: Color
)

data class FamilyRankShowcase(
    val rank: Int,
    val name: String,
    val members: Int,
    val scoreText: String,
    val crestColor: Color,
    val badgeEmoji: String
)

data class FamilyRoleReward(
    val title: String,
    val duration: String,
    val stars: Int,
    val emoji: String,
    val accentColor: Color
)

data class RocketRewardCard(
    val title: String,
    val valueText: String,
    val durationText: String,
    val stars: Int,
    val emoji: String,
    val accentColor: Color
)

data class RocketTierSpec(
    val tierLevel: Int,
    val title: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val fuelTargetCoins: Long,
    val top1Rewards: List<RocketRewardCard>,
    val top2Rewards: List<RocketRewardCard>,
    val top3Rewards: List<RocketRewardCard>,
    val inRoomRewards: List<RocketRewardCard>
)

data class CdKeyPromo(
    val code: String,
    val bonusCoins: Long,
    val title: String
)

enum class GameZoneCategory(val title: String, val badgeEmoji: String) {
    SOLID_SLOT("Solid & Slot Arena", "🎰"),
    ROCKET_CRASH("Rocket Crash Zone", "🚀"),
    GREEDY("Greedy Games", "🎡")
}

enum class ZikuRoomGameId(val category: GameZoneCategory) {
    SOLID_LUCKY_FRUIT(GameZoneCategory.SOLID_SLOT),
    SOLID_ROYAL_777(GameZoneCategory.SOLID_SLOT),
    SOLID_DRAGON_VAULT(GameZoneCategory.SOLID_SLOT),
    CRASH_ZIKU_ORBIT(GameZoneCategory.ROCKET_CRASH),
    CRASH_HYPER_JET(GameZoneCategory.ROCKET_CRASH),
    GREEDY_FERRIS(GameZoneCategory.GREEDY),
    GREEDY_BANQUET(GameZoneCategory.GREEDY),
    GREEDY_CYBER(GameZoneCategory.GREEDY),
    GREEDY_SAFARI(GameZoneCategory.GREEDY)
}

data class RoomGameSpec(
    val id: ZikuRoomGameId,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val category: GameZoneCategory,
    val badgeText: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color
)

object ZikuCatalog {
    val countries = listOf(
        CountryOption("All", "🌍", "सभी"),
        CountryOption("India", "🇮🇳", "भारत"),
        CountryOption("Pakistan", "🇵🇰", "पाकिस्तान"),
        CountryOption("France", "🇫🇷", "फ्रांस"),
        CountryOption("UAE", "🇦🇪", "यूएई"),
        CountryOption("USA", "🇺🇸", "यूएसए"),
        CountryOption("UK", "🇬🇧", "यूके"),
        CountryOption("Turkey", "🇹🇷", "तुर्की"),
        CountryOption("Saudi Arabia", "🇸🇦", "सऊदी"),
        CountryOption("Indonesia", "🇮🇩", "इंडोनेशिया"),
        CountryOption("Brazil", "🇧🇷", "ब्राजील"),
        CountryOption("Bangladesh", "🇧🇩", "बांग्लादेश"),
        CountryOption("Nepal", "🇳🇵", "नेपाल")
    )

    val walletPackages = listOf(
        WalletPackage(100, 3_000_000L, "30 Lakh Coins", "Starter"),
        WalletPackage(200, 6_000_000L, "60 Lakh Coins", null),
        WalletPackage(500, 15_000_000L, "1.5 Crore Coins", "Popular"),
        WalletPackage(1000, 30_000_000L, "3 Crore Coins", null),
        WalletPackage(2000, 60_000_000L, "6 Crore Coins", "Hot"),
        WalletPackage(5000, 150_000_000L, "15 Crore Coins", "Mega"),
        WalletPackage(10000, 300_000_000L, "30 Crore Coins", "Royal King")
    )

    val gifts = listOf(
        // Lucky Combo Gifts (rapid continuous tapping combo!)
        GiftItem("lucky_777", "Lucky 777", "🍀", 50_000L, 10L, false, GiftCategory.LUCKY_COMBO, true, Color(0xFF00E676)),
        GiftItem("lucky_gem", "Lucky Diamond", "💎", 500_000L, 15L, false, GiftCategory.LUCKY_COMBO, true, Color(0xFF00E5FF)),
        GiftItem("lucky_rain", "Lucky Coin Pot", "🪙", 2_000_000L, 25L, false, GiftCategory.LUCKY_COMBO, true, Color(0xFFFFD700)),
        GiftItem("lucky_crown", "Lucky Crown", "👑", 5_000_000L, 40L, false, GiftCategory.LUCKY_COMBO, true, Color(0xFFFF9F1C)),
        GiftItem("lucky_bag", "Super Lucky Bag", "🧧", 6_000_000L, 50L, false, GiftCategory.LUCKY_COMBO, true, Color(0xFFFF2E93)),
        // Relationship Animated Gifts (2M / 5M / 6M)
        GiftItem("rel_rose_heart", "Eternal Rose Heart", "🌹", 2_000_000L, 25L, false, GiftCategory.RELATIONSHIP, false, Color(0xFFFF4D6D)),
        GiftItem("rel_proposal", "Starlight Ring", "💍", 5_000_000L, 45L, false, GiftCategory.RELATIONSHIP, false, Color(0xFFF472B6)),
        GiftItem("rel_swan", "True Love Swan", "🦢", 5_000_000L, 45L, false, GiftCategory.RELATIONSHIP, false, Color(0xFFE879F9)),
        GiftItem("rel_castle", "Couple Sky Castle", "💞", 6_000_000L, 60L, false, GiftCategory.RELATIONSHIP, false, Color(0xFFEC4899)),
        // Family Animated Gifts (2M / 5M / 6M)
        GiftItem("fam_lion", "Family Lion Crest", "🦁", 2_000_000L, 25L, false, GiftCategory.FAMILY, false, Color(0xFFF59E0B)),
        GiftItem("fam_trophy", "Squad Victory Cup", "🏆", 5_000_000L, 45L, false, GiftCategory.FAMILY, false, Color(0xFFFFD700)),
        GiftItem("fam_yacht", "Imperial Family Yacht", "🛥️", 6_000_000L, 60L, false, GiftCategory.FAMILY, false, Color(0xFF38BDF8)),
        // Classic & Rocket Gifts
        GiftItem("rose", "Crystal Rose", "🌷", 1_000L, 10L, false, GiftCategory.ROCKET_CLASSIC, false, Color(0xFFFB7185)),
        GiftItem("mic", "Neon Mic", "🎤", 10_000L, 20L, false, GiftCategory.ROCKET_CLASSIC, false, Color(0xFF22D3EE)),
        GiftItem("car", "Cyber Drift", "🏎️", 200_000L, 35L, false, GiftCategory.ROCKET_CLASSIC, false, Color(0xFF60A5FA)),
        GiftItem("rocket", "Ziku Rocket", "🚀", 500_000L, 100L, true, GiftCategory.ROCKET_CLASSIC, false, Color(0xFFFFD700)),
        GiftItem("castle", "Sky Citadel", "🏰", 1_500_000L, 100L, true, GiftCategory.ROCKET_CLASSIC, false, Color(0xFFA855F7)),
        GiftItem("dragon", "Inferno Dragon", "🐉", 5_000_000L, 100L, true, GiftCategory.ROCKET_CLASSIC, false, Color(0xFFEF4444))
    )

    // 7-Day Daily Task schedule: 90L -> 90L -> 1.2Cr -> 1.5Cr -> 2Cr -> 3Cr -> 7Cr
    val dailyTaskSchedule = listOf(
        DailyTaskDaySpec(1, 9_000_000L, "90 Lakh", "🪙"),
        DailyTaskDaySpec(2, 9_000_000L, "90 Lakh", "🪙"),
        DailyTaskDaySpec(3, 12_000_000L, "1.2 Cr", "💰"),
        DailyTaskDaySpec(4, 15_000_000L, "1.5 Cr", "💰"),
        DailyTaskDaySpec(5, 20_000_000L, "2 Cr", "💎"),
        DailyTaskDaySpec(6, 30_000_000L, "3 Cr", "🏆"),
        DailyTaskDaySpec(7, 70_000_000L, "7 Cr", "👑")
    )

    // 8 Lucky Fruit slots (4 top x5 fruits + 4 bottom high-multiplier fruits) matching Lucky Fruit arcade cabinet
    val luckyFruitSlots = listOf(
        GreedySlot("orange", "Orange", "🍊", 5, 20, Color(0xFFFF9F1C)),
        GreedySlot("lemon", "Lemon", "🍋", 5, 20, Color(0xFFFFE066)),
        GreedySlot("grapes", "Grapes", "🍇", 5, 20, Color(0xFF9B5DE5)),
        GreedySlot("cherry", "Cherry", "🍒", 5, 20, Color(0xFFFF3B5C)),
        GreedySlot("apple", "Apple", "🍎", 10, 10, Color(0xFFFF4D6D)),
        GreedySlot("watermelon", "Watermelon", "🍉", 15, 6, Color(0xFF00E676)),
        GreedySlot("mango", "Mango", "🥭", 25, 3, Color(0xFFFFB703)),
        GreedySlot("strawberry", "Strawberry", "🍓", 45, 1, Color(0xFFFF2E93))
    )

    // 8 Greedy Ferris Wheel slots clockwise from 12 o'clock: Apple x5, Lemon x5, Strawberry x5, Mango x5, Fish x10, Burger x15, Pizza x25, Chicken x45
    val greedySlots = listOf(
        GreedySlot("apple", "Apple", "🍎", 5, 20, Color(0xFFFF4D6D)),
        GreedySlot("lemon", "Lemon", "🍋", 5, 20, Color(0xFFFFE066)),
        GreedySlot("strawberry", "Strawberry", "🍓", 5, 20, Color(0xFFFF2E93)),
        GreedySlot("mango", "Mango", "🥭", 5, 20, Color(0xFFFFB703)),
        GreedySlot("fish", "Fish", "🐟", 10, 10, Color(0xFF00E5FF)),
        GreedySlot("burger", "Burger", "🍔", 15, 6, Color(0xFF9B5DE5)),
        GreedySlot("pizza", "Pizza", "🍕", 25, 3, Color(0xFFFF9F1C)),
        GreedySlot("chicken", "Chicken", "🍗", 45, 1, Color(0xFFFF6B00))
    )

    val greedyChipOptions = listOf(
        1_000L,
        5_000L,
        10_000L,
        50_000L,
        100_000L,
        500_000L
    )

    val chestMilestones = listOf(
        5_000_000L to "5M",
        50_000_000L to "50M",
        250_000_000L to "250M",
        500_000_000L to "500M",
        2_500_000_000L to "2.5B"
    )

    val crashAutoCashoutOptions = listOf<Double?>(
        null, 1.5, 2.0, 5.0, 10.0, 20.0, 35.0
    )

    val roomGames: List<RoomGameSpec> = listOf(
        // 3 Solid & Slot Games
        RoomGameSpec(
            id = ZikuRoomGameId.SOLID_LUCKY_FRUIT,
            title = "Lucky Fruit",
            subtitle = "Classic 8-Fruit Solid Arcade",
            emoji = "🍒",
            category = GameZoneCategory.SOLID_SLOT,
            badgeText = "x45",
            primaryColor = Color(0xFF00E676),
            secondaryColor = Color(0xFF064E3B),
            accentColor = Color(0xFFFFD700)
        ),
        RoomGameSpec(
            id = ZikuRoomGameId.SOLID_ROYAL_777,
            title = "Royal 777",
            subtitle = "Triple-Reel Crown Slots",
            emoji = "7️⃣",
            category = GameZoneCategory.SOLID_SLOT,
            badgeText = "x50",
            primaryColor = Color(0xFFFFD700),
            secondaryColor = Color(0xFF581C87),
            accentColor = Color(0xFFFF2E93)
        ),
        RoomGameSpec(
            id = ZikuRoomGameId.SOLID_DRAGON_VAULT,
            title = "Dragon Vault",
            subtitle = "3x3 Solid Gold Treasure",
            emoji = "🐉",
            category = GameZoneCategory.SOLID_SLOT,
            badgeText = "x40",
            primaryColor = Color(0xFFF59E0B),
            secondaryColor = Color(0xFF14532D),
            accentColor = Color(0xFF22D3EE)
        ),
        // 2 Rocket Crash Games
        RoomGameSpec(
            id = ZikuRoomGameId.CRASH_ZIKU_ORBIT,
            title = "Ziku Rocket",
            subtitle = "Instant Launch • 1.05x–50x",
            emoji = "🚀",
            category = GameZoneCategory.ROCKET_CRASH,
            badgeText = "50x",
            primaryColor = Color(0xFFFF2E93),
            secondaryColor = Color(0xFF3B0764),
            accentColor = Color(0xFFFFD700)
        ),
        RoomGameSpec(
            id = ZikuRoomGameId.CRASH_HYPER_JET,
            title = "HyperNova Jet",
            subtitle = "Instant Radar • 1.05x–75x",
            emoji = "🛩️",
            category = GameZoneCategory.ROCKET_CRASH,
            badgeText = "75x",
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFF1E1B4B),
            accentColor = Color(0xFFA855F7)
        ),
        // 4 Greedy Games (each with a unique layout & theme)
        RoomGameSpec(
            id = ZikuRoomGameId.GREEDY_FERRIS,
            title = "Greedy Wheel",
            subtitle = "Royal Rotating Ferris Wheel",
            emoji = "🎡",
            category = GameZoneCategory.GREEDY,
            badgeText = "x45",
            primaryColor = Color(0xFFFFBE0B),
            secondaryColor = Color(0xFF4C1D95),
            accentColor = Color(0xFFFF4D6D)
        ),
        RoomGameSpec(
            id = ZikuRoomGameId.GREEDY_BANQUET,
            title = "Royal Banquet",
            subtitle = "Imperial Feast Diamond Table",
            emoji = "🍷",
            category = GameZoneCategory.GREEDY,
            badgeText = "x45",
            primaryColor = Color(0xFFE11D48),
            secondaryColor = Color(0xFF4A0422),
            accentColor = Color(0xFFFFD700)
        ),
        RoomGameSpec(
            id = ZikuRoomGameId.GREEDY_CYBER,
            title = "Cyber Spin",
            subtitle = "Neon Octagon Holo-Radar",
            emoji = "⚡",
            category = GameZoneCategory.GREEDY,
            badgeText = "x45",
            primaryColor = Color(0xFF06B6D4),
            secondaryColor = Color(0xFF172554),
            accentColor = Color(0xFFE879F9)
        ),
        RoomGameSpec(
            id = ZikuRoomGameId.GREEDY_SAFARI,
            title = "Jungle Totem",
            subtitle = "Safari Temple Twin Pillars",
            emoji = "🦁",
            category = GameZoneCategory.GREEDY,
            badgeText = "x45",
            primaryColor = Color(0xFF10B981),
            secondaryColor = Color(0xFF3F2305),
            accentColor = Color(0xFFFBBF24)
        )
    )

    val slot777Symbols: List<Pair<String, Int>> = listOf(
        "7️⃣" to 50,
        "👑" to 25,
        "💎" to 15,
        "🔔" to 10,
        "🍇" to 6,
        "🍒" to 4
    )

    val dragonVaultTargets: List<GreedySlot> = listOf(
        GreedySlot("jade_lotus", "Jade Lotus", "🪷", 4, 42, Color(0xFF10B981)),
        GreedySlot("gold_ingot", "Gold Ingot", "🪙", 10, 35, Color(0xFFFFD700)),
        GreedySlot("imperial_dragon", "Dragon King", "🐉", 25, 23, Color(0xFFFF2E93))
    )

    val banquetGreedySlots: List<GreedySlot> = listOf(
        GreedySlot("steak", "Steak", "🥩", 5, 20, Color(0xFFE11D48)),
        GreedySlot("grapes_feast", "Grapes", "🍇", 5, 20, Color(0xFFA855F7)),
        GreedySlot("cheese", "Cheese", "🧀", 5, 20, Color(0xFFFBBF24)),
        GreedySlot("cake", "Cake", "🍰", 5, 20, Color(0xFFF472B6)),
        GreedySlot("wine", "Wine", "🍷", 10, 10, Color(0xFFDC2626)),
        GreedySlot("prawn", "Prawn", "🍤", 15, 6, Color(0xFFFB923C)),
        GreedySlot("lobster", "Lobster", "🦞", 25, 3, Color(0xFFEF4444)),
        GreedySlot("royal_crown", "Crown", "👑", 45, 1, Color(0xFFFFD700))
    )

    val cyberGreedySlots: List<GreedySlot> = listOf(
        GreedySlot("battery", "Cell", "🔋", 5, 20, Color(0xFF34D399)),
        GreedySlot("headset", "Audio", "🎧", 5, 20, Color(0xFFEC4899)),
        GreedySlot("chip", "Chip", "💾", 5, 20, Color(0xFF60A5FA)),
        GreedySlot("radar", "Radar", "📡", 5, 20, Color(0xFF22D3EE)),
        GreedySlot("volt", "Volt", "⚡", 10, 10, Color(0xFFFACC15)),
        GreedySlot("ufo", "UFO", "🛸", 15, 6, Color(0xFFA855F7)),
        GreedySlot("robot", "CyberBot", "🤖", 25, 3, Color(0xFF38BDF8)),
        GreedySlot("crystal", "Core", "💎", 45, 1, Color(0xFFE879F9))
    )

    val safariGreedySlots: List<GreedySlot> = listOf(
        GreedySlot("banana", "Banana", "🍌", 5, 20, Color(0xFFFACC15)),
        GreedySlot("pineapple", "Pine", "🍍", 5, 20, Color(0xFFF59E0B)),
        GreedySlot("coconut", "Coco", "🥥", 5, 20, Color(0xFFD97706)),
        GreedySlot("mango_wild", "Mango", "🥭", 5, 20, Color(0xFFFB923C)),
        GreedySlot("parrot", "Parrot", "🦜", 10, 10, Color(0xFF22C55E)),
        GreedySlot("monkey", "Monkey", "🐒", 15, 6, Color(0xFFB45309)),
        GreedySlot("tiger", "Tiger", "🐯", 25, 3, Color(0xFFF97316)),
        GreedySlot("lion", "King Lion", "🦁", 45, 1, Color(0xFFFFD700))
    )

    val vipTiers: List<VipTierSpec> = listOf(
        VipTierSpec("VIP_1", false, 1, "Neon Spark", "VIP 1", 100_000L, Color(0xFF00E5FF), Color(0xFF3A86FF), Color(0xFFFFFFFF), "Cyan Wing Frame + Entry Banner"),
        VipTierSpec("VIP_2", false, 2, "Emerald Viper", "VIP 2", 250_000L, Color(0xFF00E676), Color(0xFF00B4D8), Color(0xFFB9FBC0), "Venom Emerald Aura + Chat Glow"),
        VipTierSpec("VIP_3", false, 3, "Amethyst Knight", "VIP 3", 500_000L, Color(0xFF9B5DE5), Color(0xFFF15BB5), Color(0xFFE0AAFF), "Royal Amethyst Crest + Mic Wave"),
        VipTierSpec("VIP_4", false, 4, "Crimson Phoenix", "VIP 4", 1_000_000L, Color(0xFFFF3B5C), Color(0xFFFF9F1C), Color(0xFFFFD166), "Blazing Phoenix Wings + Room Spotlight"),
        VipTierSpec("VIP_5", false, 5, "Obsidian Wolf", "VIP 5", 2_500_000L, Color(0xFF4CC9F0), Color(0xFF7209B7), Color(0xFFFF2E93), "Obsidian Fang Frame + Priority Seat"),
        VipTierSpec("VIP_6", false, 6, "Solar Titan", "VIP 6", 5_000_000L, Color(0xFFFFD166), Color(0xFFFF6B00), Color(0xFFFFFFFF), "Molten Gold Halo + Gift Boost"),
        VipTierSpec("VIP_7", false, 7, "Cyber Valkyrie", "VIP 7", 8_000_000L, Color(0xFFFF2E93), Color(0xFF00E5FF), Color(0xFFFFD166), "Dual Blade Frame + Rocket Flare"),
        VipTierSpec("VIP_8", false, 8, "Celestial Lion", "VIP 8", 12_000_000L, Color(0xFFFFBE0B), Color(0xFFFB5607), Color(0xFFFF006E), "Golden Mane Crest + Anti-Kick"),
        VipTierSpec("VIP_9", false, 9, "Royal Emperor", "VIP 9", 20_000_000L, Color(0xFFFFD700), Color(0xFFFF007F), Color(0xFF00F5D4), "Imperial Crown Aura + VIP Lounge")
    )

    val svipTiers: List<VipTierSpec> = listOf(
        SvipTier("SVIP_1", 1, "Infernal Demon", "SVIP 1", 30_000_000L, Color(0xFFFF0055), Color(0xFF8A0030), Color(0xFFFFD166)),
        SvipTier("SVIP_2", 2, "Abyssal Kraken", "SVIP 2", 50_000_000L, Color(0xFF00F5D4), Color(0xFF005F73), Color(0xFF9B5DE5)),
        SvipTier("SVIP_3", 3, "Thunder Shogun", "SVIP 3", 75_000_000L, Color(0xFF3A86FF), Color(0xFFFFBE0B), Color(0xFFFFFFFF)),
        SvipTier("SVIP_4", 4, "Blood Samurai", "SVIP 4", 100_000_000L, Color(0xFFD90429), Color(0xFF2B2D42), Color(0xFFFFD166)),
        SvipTier("SVIP_5", 5, "Cosmic Hydra", "SVIP 5", 130_000_000L, Color(0xFF9D4EDD), Color(0xFF00E5FF), Color(0xFFFF2E93)),
        SvipTier("SVIP_6", 6, "Astral Overlord", "SVIP 6", 160_000_000L, Color(0xFFFF9F1C), Color(0xFFFF006E), Color(0xFF00F5D4)),
        SvipTier("SVIP_7", 7, "Void Singularity", "SVIP 7", 200_000_000L, Color(0xFF7209B7), Color(0xFF4CC9F0), Color(0xFFFFD700)),
        SvipTier("SVIP_8", 8, "Immortal Dragon", "SVIP 8", 250_000_000L, Color(0xFFFFD700), Color(0xFFD90429), Color(0xFF00E5FF)),
        SvipTier("SVIP_9", 9, "Supreme Ziku God", "SVIP 9", 300_000_000L, Color(0xFFFFD700), Color(0xFFFF2E93), Color(0xFF00E5FF))
    )

    private fun SvipTier(
        code: String,
        level: Int,
        title: String,
        badge: String,
        cost: Long,
        primary: Color,
        secondary: Color,
        accent: Color
    ) = VipTierSpec(
        code = code,
        isSvip = true,
        level = level,
        title = title,
        badgeText = badge,
        unlockCostCoins = cost,
        primaryColor = primary,
        secondaryColor = secondary,
        accentColor = accent,
        perkSummary = "Dangerous Animated Frame + All-Room Rocket Entrance + Sovereign Crown"
    )

    // Store / Dress Catalog (Screenshots 160939, 160942, 160944)
    val storeItems: List<StoreItemSpec> = listOf(
        // Vehicles (7 items)
        StoreItemSpec("VEH_PINK_KOI", StoreCategory.VEHICLE, "Sakura Koi", "3D", 2_500_000L, "🐠", Color(0xFFFF8FAB), Color(0xFFFFC2D1), "Pearl Bubble Entrance"),
        StoreItemSpec("VEH_SQUIRREL_SCOOTER", StoreCategory.VEHICLE, "Scooter Buddy", "3D", 4_500_000L, "🛵", Color(0xFFFFB703), Color(0xFF2EC4B6), "Beach Vespa Ride"),
        StoreItemSpec("VEH_ARCTIC_YACHT", StoreCategory.VEHICLE, "Polar Yacht", "3D", 7_000_000L, "🛥️", Color(0xFF3A86FF), Color(0xFFE0FBFC), "Luxury Iceberg Cruiser"),
        StoreItemSpec("VEH_CRYSTAL_SWAN", StoreCategory.VEHICLE, "Floral Swan", "3D", 5_000_000L, "🦢", Color(0xFFF15BB5), Color(0xFFFFD166), "Rose Arch Glide"),
        StoreItemSpec("VEH_SUBMARINE", StoreCategory.VEHICLE, "Neon Submarine", "3D", 2_500_000L, "🔱", Color(0xFF7209B7), Color(0xFF4CC9F0), "Deep Sea Explorer"),
        StoreItemSpec("VEH_COBALT_SUPER", StoreCategory.VEHICLE, "Cobalt Supercar", "3D", 5_000_000L, "🏎️", Color(0xFF2563EB), Color(0xFF60A5FA), "Nitro Room Entry"),
        StoreItemSpec("VEH_GOLD_BIKE", StoreCategory.VEHICLE, "Golden Cycle", "3D", 1_000_000L, "🚲", Color(0xFFFFD700), Color(0xFFB45309), "24K Gold Ride"),
        // Avatar Frames (3 items)
        StoreItemSpec("STORE_FRAME_FROST", StoreCategory.AVATAR_FRAME, "Frost Crown", "3D", 8_000_000L, "❄️", Color(0xFF38BDF8), Color(0xFFFFD700), "Glacier Crystal Halo"),
        StoreItemSpec("STORE_FRAME_JELLY", StoreCategory.AVATAR_FRAME, "Ocean Jellyfish", "3D", 500_000L, "🪼", Color(0xFF22D3EE), Color(0xFFA855F7), "Reef Shell Aura"),
        StoreItemSpec("STORE_FRAME_NEON_MIC", StoreCategory.AVATAR_FRAME, "Beat Headset", "3D", 150_000L, "🎧", Color(0xFFEC4899), Color(0xFF06B6D4), "Musical Rhythm Ring"),
        // Room Themes (2 items)
        StoreItemSpec("THEME_BEACH_FEAST", StoreCategory.THEME, "Sunset Beach", "30D", 2_700_000L, "🏖️", Color(0xFF0EA5E9), Color(0xFFF59E0B), "Seafood Cove Backdrop"),
        StoreItemSpec("THEME_STARRY_NIGHT", StoreCategory.THEME, "Starry Night", "30D", 2_400_000L, "🌌", Color(0xFF1E3A8A), Color(0xFF6366F1), "Midnight Cosmos Room")
    )

    private val storeFrameSpecs: List<VipTierSpec> = listOf(
        VipTierSpec("STORE_FRAME_FROST", false, 8, "Frost Crown", "FROST", 8_000_000L, Color(0xFF38BDF8), Color(0xFFFFD700), Color(0xFFE0F2FE), "Glacier Crystal Halo"),
        VipTierSpec("STORE_FRAME_JELLY", false, 5, "Ocean Jellyfish", "OCEAN", 500_000L, Color(0xFF22D3EE), Color(0xFFA855F7), Color(0xFFA5F3FC), "Reef Shell Aura"),
        VipTierSpec("STORE_FRAME_NEON_MIC", false, 3, "Beat Headset", "BEATS", 150_000L, Color(0xFFEC4899), Color(0xFF06B6D4), Color(0xFFFCE7F3), "Musical Rhythm Ring")
    )

    fun findFrameSpec(code: String): VipTierSpec? =
        (vipTiers + svipTiers + storeFrameSpecs).firstOrNull { it.code == code }

    fun findStoreItem(id: String): StoreItemSpec? =
        storeItems.firstOrNull { it.id == id }

    // Medals Catalog (Screenshots 160842, 160845, 160851, 160857)
    val medals: List<MedalSpec> = listOf(
        // Personal Achievements
        MedalSpec("MEDAL_SVIP_BADGE", "SVIP Badge", MedalScope.PERSONAL_ACHIEVEMENT, 3, "👑", Color(0xFFFFD700), "Unlock SVIP Tier 1+"),
        MedalSpec("MEDAL_CP_MEMORIAL", "CP Memorial Day", MedalScope.PERSONAL_ACHIEVEMENT, 2, "🐬", Color(0xFFF472B6), "Bind a CP Partner"),
        MedalSpec("MEDAL_CP_LEVEL", "CP Level Badge", MedalScope.PERSONAL_ACHIEVEMENT, 3, "💖", Color(0xFFEC4899), "Reach CP Level 1+"),
        MedalSpec("MEDAL_MILLIONAIRE", "Millionaire", MedalScope.PERSONAL_ACHIEVEMENT, 2, "🪙", Color(0xFFFBBF24), "Hold 5M+ Coins"),
        MedalSpec("MEDAL_CONTRIBUTION", "King of Contribution", MedalScope.PERSONAL_ACHIEVEMENT, 2, "💎", Color(0xFF38BDF8), "Send Room Gifts"),
        MedalSpec("MEDAL_CHARM", "King of Charm", MedalScope.PERSONAL_ACHIEVEMENT, 2, "⭐", Color(0xFFA855F7), "Join Mic Seat"),
        MedalSpec("MEDAL_GUARDIAN", "Party Guardian", MedalScope.PERSONAL_ACHIEVEMENT, 2, "🛡️", Color(0xFF22D3EE), "Create or Host Room"),
        MedalSpec("MEDAL_GIFT_BOX", "Gift Maestro", MedalScope.PERSONAL_ACHIEVEMENT, 2, "🎁", Color(0xFFFB7185), "Send 3+ Room Gifts"),
        MedalSpec("MEDAL_LV10", "Lv.10 Pioneer", MedalScope.PERSONAL_ACHIEVEMENT, 1, "🏅", Color(0xFF34D399), "Reach Level 10"),
        // Personal Activities
        MedalSpec("MEDAL_CP_TOP1", "CP-TOP1", MedalScope.PERSONAL_ACTIVITY, 3, "🔱", Color(0xFFFFD700), "CP Ranking Champion"),
        MedalSpec("MEDAL_CP_TOP2", "CP-TOP2", MedalScope.PERSONAL_ACTIVITY, 2, "💫", Color(0xFF60A5FA), "CP Ranking Runner-Up"),
        MedalSpec("MEDAL_CP_TOP3", "CP-TOP 3", MedalScope.PERSONAL_ACTIVITY, 2, "🌙", Color(0xFFC084FC), "CP Ranking Top 3"),
        MedalSpec("MEDAL_PURE_LOVE", "Pure Love", MedalScope.PERSONAL_ACTIVITY, 2, "🦢", Color(0xFFF9A8D4), "Weekly Romance Event"),
        MedalSpec("MEDAL_FAM_TOP3", "Family Medal (Top3)", MedalScope.PERSONAL_ACTIVITY, 2, "🏆", Color(0xFF38BDF8), "Top 3 Family Reward"),
        MedalSpec("MEDAL_FAM_TOP2", "Family Medal (Top2)", MedalScope.PERSONAL_ACTIVITY, 3, "🏆", Color(0xFFC084FC), "Top 2 Family Reward"),
        MedalSpec("MEDAL_FAM_TOP1", "Family Medal (Top1)", MedalScope.PERSONAL_ACTIVITY, 3, "👑", Color(0xFFFFD700), "Top 1 Family Reward"),
        // Personal Gift
        MedalSpec("MEDAL_LEGEND_GIFT", "Legend Road • Gift", MedalScope.PERSONAL_GIFT, 2, "🦅", Color(0xFF93C5FD), "Send Rocket Gift"),
        // Room Medals (Activity & Achievement)
        MedalSpec("ROOM_STARCROWN_1", "StarCrown Top1", MedalScope.ROOM_ACTIVITY, 4, "🎙️", Color(0xFFFFD700), "Room Rocket #1"),
        MedalSpec("ROOM_STARCROWN_2", "StarCrown Top2", MedalScope.ROOM_ACTIVITY, 3, "🎧", Color(0xFF60A5FA), "Room Rocket #2"),
        MedalSpec("ROOM_STARCROWN_3", "StarCrown Top3", MedalScope.ROOM_ACTIVITY, 2, "🎵", Color(0xFFC084FC), "Room Rocket #3"),
        MedalSpec("ROOM_1B_MEDAL", "1B Room Medal", MedalScope.ROOM_ACTIVITY, 2, "🤝", Color(0xFF34D399), "Active Room Milestone"),
        MedalSpec("ROOM_WELCOME", "Welcome Room", MedalScope.ROOM_ACTIVITY, 2, "🎊", Color(0xFFFBBF24), "Host Welcome Party"),
        MedalSpec("ROOM_PARTY", "Party Room", MedalScope.ROOM_ACTIVITY, 2, "🎉", Color(0xFFF472B6), "9-Seat Party Host"),
        MedalSpec("ROOM_HOST_CROWN", "Sovereign Room", MedalScope.ROOM_ACHIEVEMENT, 3, "🏰", Color(0xFFFFD700), "Room Heat 100%")
    )

    // Level Privilege Showcase Sections (Screenshots 160813, 160820, 160828, 160833)
    val levelPrivilegeSections: List<LevelPrivilegeItem> = listOf(
        // Level Medal
        LevelPrivilegeItem(1, "Level Medal", "Lv.1~Lv.9", "Bronze Crest", 1, Color(0xFFB4785A), "🥉"),
        LevelPrivilegeItem(10, "Level Medal", "Lv.10~Lv.19", "Silver Crest", 1, Color(0xFF94A3B8), "🥈"),
        LevelPrivilegeItem(20, "Level Medal", "Lv.20~Lv.29", "Amber Gold Crest", 2, Color(0xFFF59E0B), "🥇"),
        LevelPrivilegeItem(30, "Level Medal", "Lv.30~Lv.39", "Platinum Crest", 2, Color(0xFFA78BFA), "💠"),
        LevelPrivilegeItem(40, "Level Medal", "Lv.40~Lv.49", "Amethyst Crest", 3, Color(0xFFC084FC), "🔮"),
        LevelPrivilegeItem(50, "Level Medal", "Lv.50~Lv.59", "Sapphire Crest", 3, Color(0xFF3B82F6), "💎"),
        // VIP Rewards
        LevelPrivilegeItem(21, "VIP", "VIP1 • 3D *1", "Wolf Crest Trial", 2, Color(0xFF38BDF8), "🐺"),
        LevelPrivilegeItem(32, "VIP", "VIP1 • 7D *1", "Wolf Crest Pass", 2, Color(0xFF38BDF8), "🐺"),
        LevelPrivilegeItem(42, "VIP", "VIP1 • 10D *1", "Wolf Crest Extended", 2, Color(0xFF38BDF8), "🐺"),
        LevelPrivilegeItem(50, "VIP", "VIP2 • 11D *1", "Emerald Leopard", 3, Color(0xFF10B981), "🐆"),
        LevelPrivilegeItem(70, "VIP", "VIP2 • 12D *1", "Jade Leopard", 3, Color(0xFF10B981), "🐆"),
        LevelPrivilegeItem(100, "VIP", "VIP2 • 13D *1", "Supreme Leopard", 3, Color(0xFFFFD700), "👑"),
        // Coins Unlock Milestones
        LevelPrivilegeItem(2, "Coins", "*2,000", "Starter Coins", 1, Color(0xFFFFD700), "🪙"),
        LevelPrivilegeItem(4, "Coins", "*16,000", "Rising Pouch", 1, Color(0xFFFFD700), "🪙"),
        LevelPrivilegeItem(6, "Coins", "*45,000", "Party Purse", 1, Color(0xFFFFD700), "🪙"),
        LevelPrivilegeItem(8, "Coins", "*80,000", "Silver Stack", 2, Color(0xFFFFD700), "🪙"),
        LevelPrivilegeItem(10, "Coins", "*120,000", "Royal Stack", 2, Color(0xFFFFD700), "💰"),
        LevelPrivilegeItem(12, "Coins", "*170,000", "Golden Vault", 2, Color(0xFFFFD700), "💰"),
        // Personal Badge
        LevelPrivilegeItem(10, "Personal Badge", "Badge 10", "Level Medal", 1, Color(0xFFD97706), "🛡️"),
        LevelPrivilegeItem(20, "Personal Badge", "Badge 20", "Level Medal", 1, Color(0xFF0EA5E9), "🛡️"),
        LevelPrivilegeItem(30, "Personal Badge", "Badge 30", "Level Medal", 1, Color(0xFFEC4899), "🛡️"),
        LevelPrivilegeItem(40, "Personal Badge", "Badge 40", "Level Medal", 1, Color(0xFF10B981), "🛡️"),
        LevelPrivilegeItem(50, "Personal Badge", "Badge 50", "Level Medal", 1, Color(0xFF8B5CF6), "🛡️"),
        LevelPrivilegeItem(60, "Personal Badge", "Badge 60", "Level Medal", 1, Color(0xFF14B8A6), "🛡️"),
        // Vehicle
        LevelPrivilegeItem(2, "Vehicle", "Lv.2-14", "Vehicle Lv.2", 1, Color(0xFF94A3B8), "🏍️"),
        LevelPrivilegeItem(15, "Vehicle", "Lv.15-24", "Vehicle Lv.15", 2, Color(0xFF64748B), "🚙"),
        LevelPrivilegeItem(25, "Vehicle", "Lv.25-34", "Vehicle Lv.25", 2, Color(0xFFFBBF24), "🚐"),
        LevelPrivilegeItem(35, "Vehicle", "Lv.35-44", "Vehicle Lv.35", 2, Color(0xFF3B82F6), "🏎️"),
        LevelPrivilegeItem(45, "Vehicle", "Lv.45-54", "Vehicle Lv.45", 3, Color(0xFFA855F7), "🚘"),
        LevelPrivilegeItem(55, "Vehicle", "Lv.55-64", "Vehicle Lv.55", 3, Color(0xFFFFD700), "🏁"),
        // Avatar Frame
        LevelPrivilegeItem(1, "Avatar Frame", "Lv.1-9", "Frame Lv.1", 1, Color(0xFF94A3B8), "⭕"),
        LevelPrivilegeItem(10, "Avatar Frame", "Lv.10-19", "Frame Lv.10", 2, Color(0xFFCBD5E1), "🪞"),
        LevelPrivilegeItem(20, "Avatar Frame", "Lv.20-29", "Frame Lv.20", 2, Color(0xFF2DD4BF), "🟢"),
        LevelPrivilegeItem(30, "Avatar Frame", "Lv.30-39", "Frame Lv.30", 2, Color(0xFFF59E0B), "👑"),
        LevelPrivilegeItem(40, "Avatar Frame", "Lv.40-49", "Frame Lv.40", 2, Color(0xFF38BDF8), "❄️"),
        LevelPrivilegeItem(50, "Avatar Frame", "Lv.50-59", "Frame Lv.50", 3, Color(0xFFE2E8F0), "✨"),
        // Custom ID
        LevelPrivilegeItem(20, "Custom ID", "8-Digit", "3D *1", 2, Color(0xFFEF4444), "🆔"),
        LevelPrivilegeItem(30, "Custom ID", "8-Digit+", "3D *1", 2, Color(0xFFEF4444), "🆔"),
        LevelPrivilegeItem(40, "Custom ID", "7-Digit", "7D *1", 2, Color(0xFFF59E0B), "🆔"),
        LevelPrivilegeItem(50, "Custom ID", "7-Digit+", "7D *1", 3, Color(0xFFF59E0B), "🆔"),
        LevelPrivilegeItem(60, "Custom ID", "7-Digit VIP", "7D *1", 3, Color(0xFFFFD700), "🆔"),
        LevelPrivilegeItem(70, "Custom ID", "6-Digit Rare", "7D *1", 3, Color(0xFFFFD700), "🆔")
    )

    val cpPrivileges: List<CpPrivilegeItem> = listOf(
        CpPrivilegeItem("Room Profile Panel", "Display shared couple banner inside every voice room", "💑", Color(0xFFEC4899)),
        CpPrivilegeItem("Profile Page", "Exclusive twin-avatar header badge on both profiles", "💞", Color(0xFFA855F7)),
        CpPrivilegeItem("CP Bind Frame Background", "Glowing pastel gradient background for CP showcase", "🎀", Color(0xFFF472B6)),
        CpPrivilegeItem("CP Icon", "Unlock sparkling pink crystal heart Lv badge", "💖", Color(0xFFE11D48)),
        CpPrivilegeItem("CP room theme", "Romantic moonlit palace room backdrop", "🌙", Color(0xFF8B5CF6)),
        CpPrivilegeItem("Mic Position Emoji", "Dual animated whale heart reaction on voice seats", "🐋", Color(0xFF38BDF8))
    )

    val seededTopFamilies: List<FamilyRankShowcase> = listOf(
        FamilyRankShowcase(1, "ZIKU ROYAL KINGS", 49, "19.9B", Color(0xFFFFD700), "👑"),
        FamilyRankShowcase(2, "STARLIGHT SQUAD", 50, "11.2B", Color(0xFFC084FC), "⚡"),
        FamilyRankShowcase(3, "YARO KI DUNIYA", 47, "10.2B", Color(0xFF60A5FA), "🔥")
    )

    val familyRoleRewards: Map<String, List<FamilyRoleReward>> = mapOf(
        "Leader" to listOf(
            FamilyRoleReward("Family Emoji", "7D", 4, "🥳", Color(0xFF38BDF8)),
            FamilyRoleReward("Room Name RGB", "7D *1", 4, "🌈", Color(0xFFFF2E93)),
            FamilyRoleReward("Family Star", "7D", 4, "👑", Color(0xFFFFD700)),
            FamilyRoleReward("Family Medal", "7D", 5, "🏆", Color(0xFFFF9F1C)),
            FamilyRoleReward("TOP1 Family", "7D", 5, "🎖️", Color(0xFFEF4444)),
            FamilyRoleReward("Palace Room Theme", "7D *1", 5, "🏛️", Color(0xFF00E5FF))
        ),
        "Top1" to listOf(
            FamilyRoleReward("Top1 Crown Frame", "7D", 5, "👑", Color(0xFFFFD700)),
            FamilyRoleReward("Family Medal", "7D", 4, "🏅", Color(0xFFFF9F1C)),
            FamilyRoleReward("RGB Chat Bubble", "7D *1", 4, "💬", Color(0xFFEC4899))
        ),
        "Top2" to listOf(
            FamilyRoleReward("Top2 Wing Frame", "7D", 4, "🪽", Color(0xFFC084FC)),
            FamilyRoleReward("Family Star", "7D", 3, "⭐", Color(0xFF38BDF8))
        ),
        "Top3" to listOf(
            FamilyRoleReward("Top3 Crest Frame", "7D", 3, "🛡️", Color(0xFF60A5FA)),
            FamilyRoleReward("Family Emoji", "7D", 3, "🎉", Color(0xFF34D399))
        ),
        "Member" to listOf(
            FamilyRoleReward("Family Badge", "7D", 3, "🔱", Color(0xFFFBBF24)),
            FamilyRoleReward("Family Emoji Pack", "7D", 2, "✨", Color(0xFF22D3EE))
        )
    )

    val rocketEventTiers: List<RocketTierSpec> = listOf(
        RocketTierSpec(
            tierLevel = 1,
            title = "Lv.1 Sapphire Rocket (2 Cr)",
            primaryColor = Color(0xFF3B82F6),
            secondaryColor = Color(0xFF22D3EE),
            fuelTargetCoins = 20_000_000L, // 2 Crore Coins
            top1Rewards = listOf(
                RocketRewardCard("EXP", "*25,000,000", "Instant", 3, "🎫", Color(0xFFFBBF24)),
                RocketRewardCard("Coins", "*12,000,000", "Bonus", 3, "💰", Color(0xFFFFD700)),
                RocketRewardCard("Helicopter", "Ride", "1D", 3, "🚁", Color(0xFF38BDF8)),
                RocketRewardCard("Top3 Frame", "Avatar", "1D", 3, "⭕", Color(0xFFF59E0B))
            ),
            top2Rewards = listOf(
                RocketRewardCard("EXP", "*12,000,000", "Instant", 2, "🎫", Color(0xFFFBBF24)),
                RocketRewardCard("Coins", "*6,000,000", "Bonus", 2, "🪙", Color(0xFFFFD700)),
                RocketRewardCard("Jet Ski", "Ride", "1D", 2, "🚤", Color(0xFF22D3EE))
            ),
            top3Rewards = listOf(
                RocketRewardCard("EXP", "*6,000,000", "Instant", 2, "🎫", Color(0xFFFBBF24)),
                RocketRewardCard("Coins", "*3,000,000", "Bonus", 2, "🪙", Color(0xFFFFD700))
            ),
            inRoomRewards = listOf(
                RocketRewardCard("EXP Drop", "*1,500,000", "All Seats", 2, "⚡", Color(0xFF38BDF8)),
                RocketRewardCard("Lucky Rain", "*1,000,000", "Gift Box", 2, "🎁", Color(0xFF34D399))
            )
        ),
        RocketTierSpec(
            tierLevel = 2,
            title = "Lv.2 Nebula Rocket (6 Cr)",
            primaryColor = Color(0xFFA855F7),
            secondaryColor = Color(0xFFE879F9),
            fuelTargetCoins = 60_000_000L, // 6 Crore Coins
            top1Rewards = listOf(
                RocketRewardCard("EXP", "*65,000,000", "Instant", 4, "🎫", Color(0xFFFBBF24)),
                RocketRewardCard("Coins", "*35,000,000", "Bonus", 4, "💰", Color(0xFFFFD700)),
                RocketRewardCard("Red Plane", "Ride", "2D", 3, "🛩️", Color(0xFFEF4444)),
                RocketRewardCard("Top2 Frame", "Avatar", "2D", 4, "🌟", Color(0xFFA855F7))
            ),
            top2Rewards = listOf(
                RocketRewardCard("EXP", "*32,000,000", "Instant", 3, "🎫", Color(0xFFFBBF24)),
                RocketRewardCard("Coins", "*18,000,000", "Bonus", 3, "💰", Color(0xFFFFD700)),
                RocketRewardCard("Helicopter", "Ride", "2D", 3, "🚁", Color(0xFF38BDF8))
            ),
            top3Rewards = listOf(
                RocketRewardCard("EXP", "*16,000,000", "Instant", 3, "🎫", Color(0xFFFBBF24)),
                RocketRewardCard("Coins", "*9,000,000", "Bonus", 3, "🪙", Color(0xFFFFD700))
            ),
            inRoomRewards = listOf(
                RocketRewardCard("EXP Shower", "*3,500,000", "All Seats", 3, "⚡", Color(0xFFA855F7)),
                RocketRewardCard("Chest Bounty", "*2,500,000", "Room Drop", 3, "🪙", Color(0xFFFFD700))
            )
        ),
        RocketTierSpec(
            tierLevel = 3,
            title = "Lv.3 Inferno Rocket (10 Cr)",
            primaryColor = Color(0xFFEF4444),
            secondaryColor = Color(0xFFFFD700),
            fuelTargetCoins = 100_000_000L, // 10 Crore Coins
            top1Rewards = listOf(
                RocketRewardCard("EXP", "*120,000,000", "Instant", 5, "🎫", Color(0xFFFBBF24)),
                RocketRewardCard("Coins", "*60,000,000", "Bonus", 5, "💰", Color(0xFFFFD700)),
                RocketRewardCard("Spaceship", "Ride", "3D", 5, "🚀", Color(0xFFFF9F1C)),
                RocketRewardCard("Top1 Frame", "Avatar", "3D", 5, "👑", Color(0xFFFFD700))
            ),
            top2Rewards = listOf(
                RocketRewardCard("EXP", "*60,000,000", "Instant", 4, "🎫", Color(0xFFFBBF24)),
                RocketRewardCard("Coins", "*30,000,000", "Bonus", 4, "💰", Color(0xFFFFD700)),
                RocketRewardCard("Red Plane", "Ride", "3D", 4, "🛩️", Color(0xFFEF4444))
            ),
            top3Rewards = listOf(
                RocketRewardCard("EXP", "*30,000,000", "Instant", 4, "🎫", Color(0xFFFBBF24)),
                RocketRewardCard("Coins", "*15,000,000", "Bonus", 4, "💰", Color(0xFFFFD700))
            ),
            inRoomRewards = listOf(
                RocketRewardCard("Galaxy EXP", "*8,000,000", "All Seats", 4, "🌌", Color(0xFF38BDF8)),
                RocketRewardCard("Sovereign Rain", "*5,000,000", "Room Drop", 4, "💎", Color(0xFFFFD700))
            )
        )
    )

    val validCdKeys: Map<String, CdKeyPromo> = mapOf(
        "ZIKU2026" to CdKeyPromo("ZIKU2026", 5_000_000L, "Ziku 2026 Official Pack"),
        "PARTY100K" to CdKeyPromo("PARTY100K", 1_000_000L, "Voice Party Starter Key"),
        "FREEMILLION" to CdKeyPromo("FREEMILLION", 2_500_000L, "Golden Gift CD-KEY"),
        "VIPWELCOME" to CdKeyPromo("VIPWELCOME", 3_000_000L, "VIP Member Welcome Key")
    )
}

fun formatGameChip(coins: Long): String {
    return when {
        coins >= 1_000_000_000L -> {
            val b = coins / 1_000_000_000.0
            if (b % 1.0 == 0.0) "${b.toLong()}B" else String.format(java.util.Locale.US, "%.1fB", b)
        }
        coins >= 1_000_000L -> {
            val m = coins / 1_000_000.0
            if (m % 1.0 == 0.0) "${m.toLong()}M" else String.format(java.util.Locale.US, "%.1fM", m)
        }
        coins >= 1_000L -> {
            val k = coins / 1_000.0
            if (k % 1.0 == 0.0) "${k.toLong()}K" else String.format(java.util.Locale.US, "%.1fK", k)
        }
        else -> coins.toString()
    }
}

fun formatIndianCoins(coins: Long): String {
    return when {
        coins >= 10_000_000L -> {
            val cr = coins / 10_000_000.0
            if (cr % 1.0 == 0.0) "${cr.toLong()} Cr" else String.format(java.util.Locale.US, "%.2f Cr", cr)
        }
        coins >= 100_000L -> {
            val lakh = coins / 100_000.0
            if (lakh % 1.0 == 0.0) "${lakh.toLong()} Lakh" else String.format(java.util.Locale.US, "%.1f Lakh", lakh)
        }
        coins >= 1_000L -> {
            val k = coins / 1_000.0
            if (k % 1.0 == 0.0) "${k.toLong()}K" else String.format(java.util.Locale.US, "%.1fK", k)
        }
        else -> coins.toString()
    }
}

fun countryFlagFor(country: String): String =
    ZikuCatalog.countries.firstOrNull { it.name.equals(country, ignoreCase = true) }?.flag ?: "🌍"
