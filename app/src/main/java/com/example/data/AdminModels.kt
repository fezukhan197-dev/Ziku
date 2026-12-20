package com.example.data

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val PRIMARY_SUPER_ADMIN_EMAIL = "fezuk06@gmail.com"

fun isVerifiedPrimarySuperAdmin(email: String?, emailVerified: Boolean): Boolean {
    if (!emailVerified || email.isNullOrBlank()) return false
    return email.trim().equals(PRIMARY_SUPER_ADMIN_EMAIL, ignoreCase = true)
}

enum class AdminRole(
    val displayTitle: String,
    val badgeLabel: String,
    val badgeColor: Color,
    val hierarchyLevel: Int
) {
    SUPER_ADMIN(
        displayTitle = "SUPER ADMIN",
        badgeLabel = "SUPER ADMIN",
        badgeColor = Color(0xFFFFD700),
        hierarchyLevel = 4
    ),
    MANAGER(
        displayTitle = "MANAGER",
        badgeLabel = "MANAGER",
        badgeColor = Color(0xFF00E5FF),
        hierarchyLevel = 3
    ),
    CS_WORK(
        displayTitle = "CS WORK",
        badgeLabel = "CS WORK",
        badgeColor = Color(0xFF00E676),
        hierarchyLevel = 2
    ),
    COIN_SELLER(
        displayTitle = "COIN SELLER",
        badgeLabel = "COIN SELLER",
        badgeColor = Color(0xFFFF9F1C),
        hierarchyLevel = 1
    ),
    NORMAL_USER(
        displayTitle = "NORMAL USER",
        badgeLabel = "NORMAL USER",
        badgeColor = Color(0xFF94A3B8),
        hierarchyLevel = 0
    );

    val isStaffRole: Boolean
        get() = this != NORMAL_USER

    companion object {
        fun fromRaw(raw: String?): AdminRole =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: NORMAL_USER
    }
}

enum class PermissionStatus {
    ACTIVE,
    SUSPENDED;

    companion object {
        fun fromRaw(raw: String?): PermissionStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: ACTIVE
    }
}

enum class AccountStatus {
    ACTIVE,
    SUSPENDED;

    companion object {
        fun fromRaw(raw: String?): AccountStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: ACTIVE
    }
}

enum class AdminDataMode(val label: String) {
    LIVE_FIREBASE("Live Firebase"),
    DEMO_SANDBOX("Demo Sandbox")
}

enum class AdminSection(
    val title: String,
    val shortTitle: String
) {
    DASHBOARD("Dashboard", "Home"),
    USER_MANAGEMENT("User Management", "Users"),
    COIN_MANAGEMENT("Coin Management", "Coins +/-"),
    COIN_SELLERS("Coin Sellers", "Sellers"),
    ROLE_MANAGEMENT("Role Management", "Roles"),
    MANAGERS("Managers", "Managers"),
    CS_WORK("CS WORK", "CS Work"),
    TRANSACTION_HISTORY("Transaction History", "History"),
    ACTIVITY_LOGS("Activity Logs", "Logs"),
    SETTINGS("Settings", "Settings")
}

@Keep
@IgnoreExtraProperties
data class AdminRoleRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val zikuId: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = AdminRole.NORMAL_USER.name,
    val permissionStatus: String = PermissionStatus.ACTIVE.name,
    val accountStatus: String = AccountStatus.ACTIVE.name,
    val primarySuperAdmin: Boolean = false,
    val sellerInventoryCoins: Long = 0L,
    val sellerTotalDistributedCoins: Long = 0L,
    val sellerMaxLimitCoins: Long = 0L,
    val assignedByUid: String = "",
    val assignedByEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val roleEnum: AdminRole
        get() = AdminRole.fromRaw(role)

    val permissionEnum: PermissionStatus
        get() = PermissionStatus.fromRaw(permissionStatus)

    val accountEnum: AccountStatus
        get() = AccountStatus.fromRaw(accountStatus)

    val isProtectedPrimary: Boolean
        get() = primarySuperAdmin || email.trim().equals(PRIMARY_SUPER_ADMIN_EMAIL, ignoreCase = true)
}

@Keep
@IgnoreExtraProperties
data class AdminCoinTransaction(
    @DocumentId val id: String = "",
    val txCode: String = "",
    val senderUid: String = "",
    val senderZikuId: String = "",
    val senderName: String = "",
    val senderRole: String = AdminRole.SUPER_ADMIN.name,
    val receiverUid: String = "",
    val receiverZikuId: String = "",
    val receiverName: String = "",
    val txType: String = "ADMIN_ADD", // ADMIN_ADD, ADMIN_DEDUCT, SELLER_TRANSFER, SELLER_ALLOC_ADD, SELLER_ALLOC_DEDUCT
    val amountCoins: Long = 0L,
    val previousBalance: Long = 0L,
    val newBalance: Long = 0L,
    val status: String = "COMPLETED", // COMPLETED, FAILED
    val note: String = "",
    @get:Exclude val isDemo: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminActivityLog(
    @DocumentId val id: String = "",
    val adminUid: String = "",
    val adminZikuId: String = "",
    val adminName: String = "",
    val adminRole: String = AdminRole.SUPER_ADMIN.name,
    val action: String = "",
    val targetUid: String = "",
    val targetZikuId: String = "",
    val targetName: String = "",
    val details: String = "",
    val result: String = "SUCCESS", // SUCCESS, DENIED, FAILED
    @get:Exclude val isDemo: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminSellerRequest(
    @DocumentId val id: String = "",
    val sellerUid: String = "",
    val sellerZikuId: String = "",
    val sellerName: String = "",
    val requestedCoins: Long = 0L,
    val note: String = "",
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val reviewedByUid: String = "",
    @get:Exclude val isDemo: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminSupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val zikuId: String = "",
    val displayName: String = "",
    val subject: String = "",
    val description: String = "",
    val category: String = "SUPPORT", // SUPPORT, GLITCH_ALERT, REPORT
    val status: String = "OPEN", // OPEN, IN_PROGRESS, ESCALATED, RESOLVED
    val replyText: String = "",
    val handledByUid: String = "",
    val handledByRole: String = "",
    @get:Exclude val isDemo: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class AdminManagedUser(
    val uid: String,
    val zikuId: String,
    val displayName: String,
    val email: String = "",
    val photoUrl: String = "",
    val country: String = "India",
    val role: AdminRole = AdminRole.NORMAL_USER,
    val permissionStatus: PermissionStatus = PermissionStatus.ACTIVE,
    val accountStatus: AccountStatus = AccountStatus.ACTIVE,
    val coins: Long = 0L,
    val userLevel: Int = 1,
    val vipLevel: Int = 0,
    val svipLevel: Int = 0,
    val sellerInventoryCoins: Long = 0L,
    val sellerTotalDistributedCoins: Long = 0L,
    val sellerMaxLimitCoins: Long = 0L,
    val isPrimarySuperAdmin: Boolean = false,
    val createdAt: Timestamp? = null,
    val isDemo: Boolean = false
)

data class AdminDashboardMetrics(
    val totalRegisteredUsers: Int = 0,
    val activeUsers: Int = 0,
    val totalVoiceRooms: Int = 0,
    val onlineUsers: Int = 0,
    val totalManagers: Int = 0,
    val totalCsWorkMembers: Int = 0,
    val totalCoinSellers: Int = 0,
    val totalCoinsDistributed: Long = 0L
)

data class AdminAccessContext(
    val uid: String = "",
    val zikuId: String = "",
    val displayName: String = "",
    val email: String = "",
    val emailVerified: Boolean = false,
    val isPrimarySuperAdmin: Boolean = false,
    val role: AdminRole = AdminRole.NORMAL_USER,
    val permissionStatus: PermissionStatus = PermissionStatus.ACTIVE,
    val accountStatus: AccountStatus = AccountStatus.ACTIVE,
    val sellerInventoryCoins: Long = 0L,
    val sellerTotalDistributedCoins: Long = 0L,
    val sellerMaxLimitCoins: Long = 0L
) {
    val canAccessAdminPanel: Boolean
        get() = (isPrimarySuperAdmin || role.isStaffRole) &&
            permissionStatus == PermissionStatus.ACTIVE &&
            accountStatus == AccountStatus.ACTIVE

    fun allowedSections(effectiveRole: AdminRole = role): List<AdminSection> = when (effectiveRole) {
        AdminRole.SUPER_ADMIN -> AdminSection.entries
        AdminRole.MANAGER -> listOf(
            AdminSection.DASHBOARD,
            AdminSection.USER_MANAGEMENT,
            AdminSection.MANAGERS,
            AdminSection.CS_WORK,
            AdminSection.ACTIVITY_LOGS,
            AdminSection.SETTINGS
        )
        AdminRole.CS_WORK -> listOf(
            AdminSection.DASHBOARD,
            AdminSection.USER_MANAGEMENT,
            AdminSection.CS_WORK,
            AdminSection.ACTIVITY_LOGS,
            AdminSection.SETTINGS
        )
        AdminRole.COIN_SELLER -> listOf(
            AdminSection.DASHBOARD,
            AdminSection.COIN_SELLERS,
            AdminSection.TRANSACTION_HISTORY,
            AdminSection.ACTIVITY_LOGS,
            AdminSection.SETTINGS
        )
        AdminRole.NORMAL_USER -> emptyList()
    }
}
