package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountStatus
import com.example.data.AdminAccessContext
import com.example.data.AdminActivityLog
import com.example.data.AdminCoinTransaction
import com.example.data.AdminDashboardMetrics
import com.example.data.AdminManagedUser
import com.example.data.AdminRole
import com.example.data.AdminSection
import com.example.data.AdminSupportTicket
import com.example.data.VoiceRoom
import com.example.data.countryFlagFor
import com.example.data.formatIndianCoins
import com.example.ui.components.FramedAvatar
import com.example.ui.components.ZikuStyledRoomIcon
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
import com.example.ui.theme.ZikuTextPrimary
import com.example.ui.theme.ZikuTextSecondary

@Composable
fun AdminDashboardContent(
    access: AdminAccessContext,
    metrics: AdminDashboardMetrics,
    transactions: List<AdminCoinTransaction>,
    logs: List<AdminActivityLog>,
    tickets: List<AdminSupportTicket>,
    rooms: List<VoiceRoom>,
    onOpenSection: (AdminSection) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_dashboard_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminSectionHeader(
                title = "${access.role.displayTitle} Dashboard",
                subtitle = if (access.isPrimarySuperAdmin) {
                    "Primary Super Admin (${access.email}) • Full System Authority"
                } else {
                    "Active Staff ID: ${access.zikuId} • Role-scoped live overview"
                },
                icon = Icons.Default.Dashboard,
                accent = access.role.badgeColor
            )
        }

        // Role-tailored KPI metrics
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (access.role) {
                    AdminRole.SUPER_ADMIN -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AdminStatCard(
                                title = "Registered Users",
                                value = metrics.totalRegisteredUsers.toString(),
                                subtitle = "${metrics.activeUsers} active accounts",
                                icon = Icons.Default.People,
                                accentColor = ZikuCyan,
                                modifier = Modifier.weight(1f)
                            )
                            AdminStatCard(
                                title = "Voice Rooms",
                                value = metrics.totalVoiceRooms.toString(),
                                subtitle = "${metrics.onlineUsers} in rooms • ${rooms.size} total",
                                icon = Icons.Default.MeetingRoom,
                                accentColor = ZikuMagenta,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AdminStatCard(
                                title = "Managers / CS",
                                value = "${metrics.totalManagers} / ${metrics.totalCsWorkMembers}",
                                subtitle = "Staff oversight",
                                icon = Icons.Default.SupervisorAccount,
                                accentColor = ZikuEmerald,
                                modifier = Modifier.weight(1f)
                            )
                            AdminStatCard(
                                title = "Coin Sellers",
                                value = metrics.totalCoinSellers.toString(),
                                subtitle = "${formatIndianCoins(metrics.totalCoinsDistributed)} distributed",
                                icon = Icons.Default.Storefront,
                                accentColor = ZikuAmber,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    AdminRole.COIN_SELLER -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AdminStatCard(
                                title = "Seller Inventory",
                                value = formatIndianCoins(access.sellerInventoryCoins),
                                subtitle = "Cap: ${formatIndianCoins(access.sellerMaxLimitCoins)}",
                                icon = Icons.Default.AccountBalanceWallet,
                                accentColor = ZikuAmber,
                                modifier = Modifier.weight(1f)
                            )
                            AdminStatCard(
                                title = "Coins Distributed",
                                value = formatIndianCoins(access.sellerTotalDistributedCoins),
                                subtitle = "${transactions.size} transfers",
                                icon = Icons.Default.MonetizationOn,
                                accentColor = ZikuEmerald,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    AdminRole.MANAGER -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AdminStatCard(
                                title = "Active Rooms",
                                value = metrics.totalVoiceRooms.toString(),
                                subtitle = "${metrics.onlineUsers} users in rooms",
                                icon = Icons.Default.MeetingRoom,
                                accentColor = ZikuCyan,
                                modifier = Modifier.weight(1f)
                            )
                            AdminStatCard(
                                title = "Escalated / Open",
                                value = tickets.count { it.status != "RESOLVED" }.toString(),
                                subtitle = "Support reports",
                                icon = Icons.Default.SupportAgent,
                                accentColor = ZikuAmber,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    AdminRole.CS_WORK -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AdminStatCard(
                                title = "Open Tickets",
                                value = tickets.count { it.status == "OPEN" }.toString(),
                                subtitle = "${tickets.count { it.status == "IN_PROGRESS" }} in progress",
                                icon = Icons.Default.SupportAgent,
                                accentColor = ZikuEmerald,
                                modifier = Modifier.weight(1f)
                            )
                            AdminStatCard(
                                title = "Resolved Tickets",
                                value = tickets.count { it.status == "RESOLVED" }.toString(),
                                subtitle = "${tickets.count { it.status == "ESCALATED" }} escalated",
                                icon = Icons.Default.CheckCircle,
                                accentColor = ZikuCyan,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    AdminRole.NORMAL_USER -> Unit
                }
            }
        }

        // Quick Actions Bar matching allowed sections
        item {
            Surface(
                color = ZikuCardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Quick Staff Actions",
                        color = ZikuGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        access.allowedSections().filter {
                            it != AdminSection.DASHBOARD && it != AdminSection.SETTINGS
                        }.take(3).forEach { sec ->
                            OutlinedButton(
                                onClick = { onOpenSection(sec) },
                                border = BorderStroke(1.dp, ZikuCyan.copy(alpha = 0.6f)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_quick_${sec.name.lowercase()}")
                            ) {
                                Text(
                                    text = sec.shortTitle,
                                    color = ZikuCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (access.role == AdminRole.SUPER_ADMIN) {
                        OutlinedButton(
                            onClick = { onOpenSection(AdminSection.MANAGERS) },
                            border = BorderStroke(1.dp, ZikuMagenta.copy(alpha = 0.65f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_quick_moderate_rooms")
                        ) {
                            ZikuStyledRoomIcon(
                                size = 18.dp,
                                tintOverride = ZikuMagenta
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Moderate Voice Rooms (${rooms.count { it.active }} Live)",
                                color = ZikuMagenta,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Recent Transactions (for Super Admin & Coin Seller)
        if (access.role == AdminRole.SUPER_ADMIN || access.role == AdminRole.COIN_SELLER) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Coin Transactions",
                        color = ZikuTextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    TextButton(onClick = { onOpenSection(AdminSection.TRANSACTION_HISTORY) }) {
                        Text("View All", color = ZikuGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (transactions.isEmpty()) {
                item {
                    EmptyAdminPlaceholder("No coin transactions logged yet.")
                }
            } else {
                items(transactions.take(4), key = { it.id.ifBlank { it.txCode } }) { tx ->
                    TransactionSummaryRow(tx)
                }
            }
        }

        // Recent Admin Activity Logs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Admin Activity",
                    color = ZikuTextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
                TextButton(onClick = { onOpenSection(AdminSection.ACTIVITY_LOGS) }) {
                    Text("Full Audit", color = ZikuCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (logs.isEmpty()) {
            item { EmptyAdminPlaceholder("No staff activity records yet.") }
        } else {
            items(logs.take(5), key = { it.id.ifBlank { "${it.action}_${it.createdAt}" } }) { log ->
                ActivityLogCard(log)
            }
        }
    }
}

@Composable
fun AdminUserManagementContent(
    access: AdminAccessContext,
    users: List<AdminManagedUser>,
    searchQuery: String,
    transactions: List<AdminCoinTransaction>,
    onSearchChange: (String) -> Unit,
    onOpenCoinAdjustment: (AdminManagedUser) -> Unit,
    onOpenRoleAssignment: (AdminManagedUser) -> Unit,
    onUpdateAccountStatus: (AdminManagedUser, AccountStatus, String) -> Unit
) {
    var selectedUserForDetails by remember { mutableStateOf<AdminManagedUser?>(null) }
    var pendingStatusChange by remember { mutableStateOf<Pair<AdminManagedUser, AccountStatus>?>(null) }

    val canSeeWalletBalances = access.role == AdminRole.SUPER_ADMIN || access.role == AdminRole.MANAGER
    val canModerateUsers = access.role == AdminRole.SUPER_ADMIN || access.role == AdminRole.MANAGER

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_users_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AdminSectionHeader(
                title = "User Management",
                subtitle = "Search by User ID or username, inspect profiles & enforce moderation.",
                icon = Icons.Default.Groups,
                accent = ZikuCyan
            )
        }
        item {
            AdminUserSearchBar(
                query = searchQuery,
                onQueryChange = onSearchChange,
                testTag = "admin_users_search_field"
            )
        }
        if (users.isEmpty()) {
            item {
                EmptyAdminPlaceholder("No users match \"$searchQuery\".")
            }
        } else {
            items(users, key = { it.uid }) { user ->
                Surface(
                    color = ZikuCardSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.dp,
                        if (user.isPrimarySuperAdmin) ZikuGold.copy(alpha = 0.65f)
                        else Color.White.copy(alpha = 0.1f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedUserForDetails = user }
                        .testTag("admin_user_card_${user.zikuId}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FramedAvatar(
                                photoUrl = user.photoUrl,
                                displayName = user.displayName,
                                equippedFrame = "NONE",
                                size = 48.dp,
                                animateFrame = false
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = user.displayName,
                                        color = ZikuTextPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Text(countryFlagFor(user.country), fontSize = 13.sp)
                                }
                                Text(
                                    text = "ID: ${user.zikuId} • Lv.${user.userLevel}" +
                                        if (user.email.isNotBlank() && access.role == AdminRole.SUPER_ADMIN) {
                                            " • ${user.email}"
                                        } else "",
                                    color = ZikuTextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AdminRoleBadgePill(user.role, user.isPrimarySuperAdmin)
                                    AccountStatusPill(user.accountStatus, user.permissionStatus)
                                }
                            }
                            if (canSeeWalletBalances) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = formatIndianCoins(user.coins),
                                        color = ZikuGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                    Text("Coins", color = ZikuTextSecondary, fontSize = 10.sp)
                                }
                            }
                        }

                        if (canModerateUsers) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (access.role == AdminRole.SUPER_ADMIN) {
                                    OutlinedButton(
                                        onClick = { onOpenCoinAdjustment(user) },
                                        border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.7f)),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_user_coins_btn_${user.zikuId}")
                                    ) {
                                        Text("Coins +/-", color = ZikuGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    if (!user.isPrimarySuperAdmin) {
                                        OutlinedButton(
                                            onClick = { onOpenRoleAssignment(user) },
                                            border = BorderStroke(1.dp, ZikuCyan.copy(alpha = 0.7f)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("admin_user_role_btn_${user.zikuId}")
                                        ) {
                                            Text("Role", color = ZikuCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                val canToggleThisAccount = !user.isPrimarySuperAdmin &&
                                    (access.role == AdminRole.SUPER_ADMIN || user.role == AdminRole.NORMAL_USER)
                                if (canToggleThisAccount) {
                                    val targetStatus = if (user.accountStatus == AccountStatus.ACTIVE) {
                                        AccountStatus.SUSPENDED
                                    } else {
                                        AccountStatus.ACTIVE
                                    }
                                    Button(
                                        onClick = { pendingStatusChange = user to targetStatus },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (targetStatus == AccountStatus.SUSPENDED) ZikuRuby else ZikuEmerald,
                                            contentColor = if (targetStatus == AccountStatus.SUSPENDED) Color.White else ZikuObsidian
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_user_status_btn_${user.zikuId}")
                                    ) {
                                        Icon(
                                            imageVector = if (targetStatus == AccountStatus.SUSPENDED) Icons.Default.Block else Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (targetStatus == AccountStatus.SUSPENDED) "Suspend" else "Activate",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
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

    selectedUserForDetails?.let { user ->
        val userTxs = transactions.filter { it.receiverUid == user.uid || it.senderUid == user.uid }
        AlertDialog(
            onDismissRequest = { selectedUserForDetails = null },
            containerColor = ZikuMidnight,
            title = {
                Column {
                    Text(user.displayName, color = ZikuGold, fontWeight = FontWeight.ExtraBold)
                    Text("User ID: ${user.zikuId}", color = ZikuCyan, fontSize = 12.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminRoleBadgePill(user.role, user.isPrimarySuperAdmin)
                    AccountStatusPill(user.accountStatus, user.permissionStatus)
                    Text("Country: ${user.country} • Level ${user.userLevel} • VIP ${user.vipLevel}", color = ZikuTextPrimary, fontSize = 13.sp)
                    if (canSeeWalletBalances) {
                        Text(
                            text = "Wallet Balance: ${formatIndianCoins(user.coins)} (${user.coins} Coins)",
                            color = ZikuGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Text(
                        text = "Registered: ${formatAdminTimestamp(user.createdAt)}",
                        color = ZikuTextSecondary,
                        fontSize = 12.sp
                    )
                    if (access.role == AdminRole.SUPER_ADMIN) {
                        HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                        Text("Recent Coin History (${userTxs.size})", color = ZikuCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        if (userTxs.isEmpty()) {
                            Text("No admin/seller transactions for this user yet.", color = ZikuTextSecondary, fontSize = 12.sp)
                        } else {
                            userTxs.take(4).forEach { tx ->
                                Text(
                                    text = "• ${tx.txCode}: ${tx.txType} ${formatIndianCoins(tx.amountCoins)} (${tx.previousBalance} -> ${tx.newBalance})",
                                    color = ZikuTextPrimary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedUserForDetails = null }) {
                    Text("Close", color = ZikuGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    pendingStatusChange?.let { (user, targetStatus) ->
        val isSuspending = targetStatus == AccountStatus.SUSPENDED
        AdminConfirmDialog(
            title = if (isSuspending) "Suspend Account?" else "Reactivate Account?",
            message = "Confirm setting ${user.displayName} (ID:${user.zikuId}) account status to ${targetStatus.name}?",
            confirmLabel = if (isSuspending) "Suspend User" else "Reactivate",
            isDestructive = isSuspending,
            onConfirm = {
                pendingStatusChange = null
                onUpdateAccountStatus(user, targetStatus, "Admin panel moderation")
            },
            onDismiss = { pendingStatusChange = null }
        )
    }
}

@Composable
fun EmptyAdminPlaceholder(message: String) {
    Surface(
        color = ZikuCardSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(message, color = ZikuTextSecondary, fontSize = 13.sp)
        }
    }
}
