package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdminAccessContext
import com.example.data.AdminActivityLog
import com.example.data.AdminCoinTransaction
import com.example.data.AdminDataMode
import com.example.data.AdminRole
import com.example.data.PRIMARY_SUPER_ADMIN_EMAIL
import com.example.data.formatIndianCoins
import com.example.ui.TransactionDateFilter
import com.example.ui.TransactionFilterState
import com.example.ui.TransactionTypeFilter
import com.example.ui.theme.ZikuAmber
import com.example.ui.theme.ZikuCardElevated
import com.example.ui.theme.ZikuCardSurface
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuObsidian
import com.example.ui.theme.ZikuRuby
import com.example.ui.theme.ZikuTextPrimary
import com.example.ui.theme.ZikuTextSecondary

@Composable
fun AdminTransactionHistoryContent(
    transactions: List<AdminCoinTransaction>,
    filters: TransactionFilterState,
    onUpdateFilters: ((TransactionFilterState) -> TransactionFilterState) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_tx_history_screen"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AdminSectionHeader(
                title = "Immutable Transaction History",
                subtitle = "Filter by User ID, Seller ID, Added/Deducted coins, Date & Status.",
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                accent = ZikuGold
            )
        }

        item {
            Surface(
                color = ZikuCardSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = filters.userIdQuery,
                            onValueChange = { q -> onUpdateFilters { it.copy(userIdQuery = q) } },
                            label = { Text("Receiver User ID") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_tx_filter_userid")
                        )
                        OutlinedTextField(
                            value = filters.sellerIdQuery,
                            onValueChange = { q -> onUpdateFilters { it.copy(sellerIdQuery = q) } },
                            label = { Text("Sender / Seller ID") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_tx_filter_sellerid")
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        TransactionTypeFilter.entries.forEach { typeOpt ->
                            FilterChipPill(
                                label = typeOpt.label,
                                selected = filters.typeFilter == typeOpt,
                                accent = ZikuGold,
                                onClick = { onUpdateFilters { it.copy(typeFilter = typeOpt) } }
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        TransactionDateFilter.entries.forEach { dateOpt ->
                            FilterChipPill(
                                label = dateOpt.label,
                                selected = filters.dateFilter == dateOpt,
                                accent = ZikuCyan,
                                onClick = { onUpdateFilters { it.copy(dateFilter = dateOpt) } }
                            )
                        }
                        listOf("ALL", "COMPLETED", "FAILED").forEach { st ->
                            FilterChipPill(
                                label = "Status: $st",
                                selected = filters.statusFilter == st,
                                accent = ZikuEmerald,
                                onClick = { onUpdateFilters { it.copy(statusFilter = st) } }
                            )
                        }
                    }
                }
            }
        }

        if (transactions.isEmpty()) {
            item { EmptyAdminPlaceholder("No transactions match the current filters.") }
        } else {
            items(transactions, key = { it.id.ifBlank { it.txCode } }) { tx ->
                TransactionSummaryRow(tx)
            }
        }
    }
}

@Composable
fun TransactionSummaryRow(tx: AdminCoinTransaction) {
    val isDeduction = tx.txType in listOf("ADMIN_DEDUCT", "SELLER_ALLOC_DEDUCT")
    val accent = if (isDeduction) ZikuRuby else ZikuEmerald
    Surface(
        color = ZikuCardSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${tx.txCode} • ${tx.txType}",
                    color = ZikuCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "${if (isDeduction) "-" else "+"}${formatIndianCoins(tx.amountCoins)} (${tx.amountCoins})",
                    color = accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Text(
                text = "From: ${tx.senderName} (${tx.senderRole}) -> To: ${tx.receiverName} (ID:${tx.receiverZikuId})",
                color = ZikuTextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Balance: ${tx.previousBalance} -> ${tx.newBalance} • ${tx.status} • ${formatAdminTimestamp(tx.createdAt)}",
                color = ZikuTextSecondary,
                fontSize = 11.sp
            )
            if (tx.note.isNotBlank()) {
                Text("Note: ${tx.note}", color = ZikuGold, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun AdminActivityLogsContent(logs: List<AdminActivityLog>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_activity_logs_screen"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AdminSectionHeader(
                title = "Immutable Activity Logs",
                subtitle = "Every admin action, coin transfer, role change & moderation action is recorded.",
                icon = Icons.Default.History,
                accent = ZikuCyan
            )
        }
        if (logs.isEmpty()) {
            item { EmptyAdminPlaceholder("No activity logs recorded yet.") }
        } else {
            items(logs, key = { it.id.ifBlank { "${it.action}_${it.createdAt}" } }) { log ->
                ActivityLogCard(log)
            }
        }
    }
}

@Composable
fun ActivityLogCard(log: AdminActivityLog) {
    val resultColor = when (log.result) {
        "SUCCESS" -> ZikuEmerald
        "DENIED" -> ZikuRuby
        else -> ZikuAmber
    }
    Surface(
        color = ZikuCardSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, resultColor.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = log.action,
                    color = ZikuGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
                Surface(
                    color = resultColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, resultColor)
                ) {
                    Text(
                        text = log.result,
                        color = resultColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = "Actor: ${log.adminName} (${log.adminRole}, ID:${log.adminZikuId}) -> Target: ${log.targetName.ifBlank { log.targetZikuId }} (ID:${log.targetZikuId})",
                color = ZikuTextPrimary,
                fontSize = 12.sp
            )
            if (log.details.isNotBlank()) {
                Text(log.details, color = ZikuTextSecondary, fontSize = 11.sp)
            }
            Text(
                text = formatAdminTimestamp(log.createdAt),
                color = ZikuCyan,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun AdminSettingsContent(
    liveAccess: AdminAccessContext,
    activeAccess: AdminAccessContext,
    dataMode: AdminDataMode,
    demoRolePreview: AdminRole?,
    onSelectDataMode: (AdminDataMode) -> Unit,
    onSelectDemoRolePreview: (AdminRole?) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_settings_screen"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminSectionHeader(
                title = "Admin Panel Settings & Security",
                subtitle = "Primary Super Admin verification, Live vs Demo Sandbox mode & backend checklist.",
                icon = Icons.Default.Settings,
                accent = ZikuGold
            )
        }

        // Primary Super Admin Verification Card
        item {
            Surface(
                color = ZikuCardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Authenticated Admin Identity", color = ZikuGold, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Text("Signed-in Email: ${liveAccess.email.ifBlank { "N/A" }}", color = ZikuTextPrimary, fontSize = 13.sp)
                    Text(
                        text = "Email Verified by Firebase Auth: ${if (liveAccess.emailVerified) "YES" else "NO"}",
                        color = if (liveAccess.emailVerified) ZikuEmerald else ZikuRuby,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Primary Super Admin Account: $PRIMARY_SUPER_ADMIN_EMAIL",
                        color = ZikuCyan,
                        fontSize = 12.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminRoleBadgePill(liveAccess.role, liveAccess.isPrimarySuperAdmin)
                        AccountStatusPill(liveAccess.accountStatus, liveAccess.permissionStatus)
                    }
                }
            }
        }

        // Live Firebase vs Demo Sandbox Switch
        item {
            Surface(
                color = ZikuCardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ZikuAmber.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Demo Sandbox Mode", color = ZikuTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Text(
                                text = "Test multi-user coin +/- (Sample ID 123456), Coin Seller inventory & RBAC previews without affecting live Firebase data.",
                                color = ZikuTextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = dataMode == AdminDataMode.DEMO_SANDBOX,
                            onCheckedChange = { checked ->
                                onSelectDataMode(if (checked) AdminDataMode.DEMO_SANDBOX else AdminDataMode.LIVE_FIREBASE)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ZikuObsidian,
                                checkedTrackColor = ZikuAmber
                            ),
                            modifier = Modifier.testTag("admin_demo_mode_switch")
                        )
                    }

                    if (liveAccess.isPrimarySuperAdmin && dataMode == AdminDataMode.DEMO_SANDBOX) {
                        HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                        Text(
                            text = "Demo-Only Role View Preview (Active: ${activeAccess.role.displayTitle})",
                            color = ZikuCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            listOf(
                                AdminRole.SUPER_ADMIN,
                                AdminRole.MANAGER,
                                AdminRole.CS_WORK,
                                AdminRole.COIN_SELLER
                            ).forEach { r ->
                                val selected = (demoRolePreview ?: AdminRole.SUPER_ADMIN) == r
                                FilterChipPill(
                                    label = r.displayTitle,
                                    selected = selected,
                                    accent = r.badgeColor,
                                    onClick = { onSelectDemoRolePreview(if (r == AdminRole.SUPER_ADMIN) null else r) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Production Backend Security Requirements Summary
        item {
            Surface(
                color = ZikuCardElevated,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ZikuCyan.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Production Deployment Architecture", color = ZikuCyan, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Text(
                        text = "• Firebase Authentication verifies Google Sign-In & email_verified == true for $PRIMARY_SUPER_ADMIN_EMAIL.",
                        color = ZikuTextPrimary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "• Firestore Security Rules enforce atomic Coin Seller inventory deductions (getAfter), immutable transactions/logs, and protection against demoting or suspending $PRIMARY_SUPER_ADMIN_EMAIL.",
                        color = ZikuTextPrimary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "• Recommended Cloud Functions Enhancement: Add server-side callable HTTPS Cloud Functions with Firebase Custom Claims (`adminRole`) for enterprise cross-device enforcement and payment gateway webhooks.",
                        color = ZikuAmber,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) accent.copy(alpha = 0.22f) else ZikuCardElevated,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, if (selected) accent else Color.White.copy(alpha = 0.16f)),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) accent else ZikuTextSecondary,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
