package com.example.ui.screens.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AdminDataMode
import com.example.data.AdminManagedUser
import com.example.data.AdminRole
import com.example.data.AdminSection
import com.example.ui.AdminViewModel
import com.example.ui.theme.ZikuAmber
import com.example.ui.theme.ZikuCardElevated
import com.example.ui.theme.ZikuCardSurface
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMidnight
import com.example.ui.theme.ZikuObsidian
import com.example.ui.theme.ZikuRuby
import com.example.ui.theme.ZikuTextPrimary
import com.example.ui.theme.ZikuTextSecondary

@Composable
fun AdminPanelScreen(
    adminViewModel: AdminViewModel,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val liveAccess by adminViewModel.liveAccessContext.collectAsStateWithLifecycle()
    val activeAccess by adminViewModel.activeAccessContext.collectAsStateWithLifecycle()
    val dataMode by adminViewModel.dataMode.collectAsStateWithLifecycle()
    val demoRolePreview by adminViewModel.demoRolePreview.collectAsStateWithLifecycle()
    val selectedSection by adminViewModel.selectedSection.collectAsStateWithLifecycle()
    val userSearchQuery by adminViewModel.userSearchQuery.collectAsStateWithLifecycle()
    val filteredUsers by adminViewModel.filteredUsers.collectAsStateWithLifecycle()
    val allUsers by adminViewModel.managedUsers.collectAsStateWithLifecycle()
    val transactions by adminViewModel.transactions.collectAsStateWithLifecycle()
    val filteredTransactions by adminViewModel.filteredTransactions.collectAsStateWithLifecycle()
    val txFilters by adminViewModel.txFilters.collectAsStateWithLifecycle()
    val activityLogs by adminViewModel.activityLogs.collectAsStateWithLifecycle()
    val sellerRequests by adminViewModel.sellerRequests.collectAsStateWithLifecycle()
    val supportTickets by adminViewModel.supportTickets.collectAsStateWithLifecycle()
    val rooms by adminViewModel.rooms.collectAsStateWithLifecycle()
    val metrics by adminViewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val isBusy by adminViewModel.isBusy.collectAsStateWithLifecycle()

    var preselectedCoinUser by remember { mutableStateOf<AdminManagedUser?>(null) }
    var preselectedRoleUser by remember { mutableStateOf<AdminManagedUser?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(adminViewModel) {
        adminViewModel.adminToast.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Fail-closed access guard: normal users or suspended staff cannot remain inside Admin Panel
    if (!liveAccess.canAccessAdminPanel) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ZikuObsidian)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = ZikuCardSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ZikuRuby)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = "Access Restricted", tint = ZikuRuby, modifier = Modifier.size(40.dp))
                    Text("Admin Access Restricted", color = ZikuRuby, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text(
                        text = "Your account does not currently have active staff permissions.",
                        color = ZikuTextSecondary,
                        fontSize = 13.sp
                    )
                    Surface(
                        color = ZikuGold,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .clickable(onClick = onBack)
                            .testTag("admin_denied_back_button")
                    ) {
                        Text(
                            text = "Return to Profile",
                            color = ZikuObsidian,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
        return
    }

    val allowedSections = activeAccess.allowedSections()
    val activeSection = if (selectedSection in allowedSections) selectedSection else AdminSection.DASHBOARD

    Scaffold(
        containerColor = ZikuObsidian,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                color = ZikuMidnight,
                border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.28f))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("admin_panel_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Profile",
                                    tint = ZikuGold
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = ZikuGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "ZIKU ADMIN PANEL",
                                    color = ZikuGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = activeAccess.role.displayTitle,
                                    color = ZikuCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Quick Demo vs Live pill toggle in Top Bar
                        Surface(
                            color = if (dataMode == AdminDataMode.DEMO_SANDBOX) ZikuAmber.copy(alpha = 0.2f) else ZikuEmerald.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(
                                1.dp,
                                if (dataMode == AdminDataMode.DEMO_SANDBOX) ZikuAmber else ZikuEmerald
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    adminViewModel.setDataMode(
                                        if (dataMode == AdminDataMode.LIVE_FIREBASE) {
                                            AdminDataMode.DEMO_SANDBOX
                                        } else {
                                            AdminDataMode.LIVE_FIREBASE
                                        }
                                    )
                                }
                                .testTag("admin_topbar_mode_toggle")
                        ) {
                            Text(
                                text = if (dataMode == AdminDataMode.DEMO_SANDBOX) "DEMO" else "LIVE",
                                color = if (dataMode == AdminDataMode.DEMO_SANDBOX) ZikuAmber else ZikuEmerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (isBusy) {
                        LinearProgressIndicator(
                            color = ZikuGold,
                            trackColor = ZikuCardSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWide = maxWidth >= 640.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (isWide) {
                    // Tablet/Foldable side navigation rail for Admin Panel sections
                    Surface(
                        color = ZikuMidnight,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier
                            .width(170.dp)
                            .fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            allowedSections.forEach { sec ->
                                val selected = sec == activeSection
                                Surface(
                                    color = if (selected) ZikuGold.copy(alpha = 0.18f) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp),
                                    border = if (selected) BorderStroke(1.dp, ZikuGold) else null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { adminViewModel.selectSection(sec) }
                                        .testTag("admin_nav_${sec.name.lowercase()}")
                                ) {
                                    Text(
                                        text = sec.title,
                                        color = if (selected) ZikuGold else ZikuTextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    if (!isWide) {
                        // Compact horizontal section bar for phones
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ZikuMidnight)
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            allowedSections.forEach { sec ->
                                val selected = sec == activeSection
                                Surface(
                                    color = if (selected) ZikuGold else ZikuCardElevated,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) ZikuGold else Color.White.copy(alpha = 0.14f)
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { adminViewModel.selectSection(sec) }
                                        .testTag("admin_nav_${sec.name.lowercase()}")
                                ) {
                                    Text(
                                        text = sec.shortTitle,
                                        color = if (selected) ZikuObsidian else ZikuTextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }

                    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                        DemoVsLiveBanner(
                            dataMode = dataMode,
                            isDemoRolePreviewActive = demoRolePreview != null,
                            effectiveRole = activeAccess.role,
                            onSwitchToLive = { adminViewModel.setDataMode(AdminDataMode.LIVE_FIREBASE) }
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (activeSection) {
                            AdminSection.DASHBOARD -> AdminDashboardContent(
                                access = activeAccess,
                                metrics = metrics,
                                transactions = transactions,
                                logs = activityLogs,
                                tickets = supportTickets,
                                rooms = rooms,
                                onOpenSection = { sec -> adminViewModel.selectSection(sec) }
                            )
                            AdminSection.USER_MANAGEMENT -> AdminUserManagementContent(
                                access = activeAccess,
                                users = filteredUsers,
                                searchQuery = userSearchQuery,
                                transactions = transactions,
                                onSearchChange = { adminViewModel.setUserSearchQuery(it) },
                                onOpenCoinAdjustment = { user ->
                                    preselectedCoinUser = user
                                    adminViewModel.selectSection(AdminSection.COIN_MANAGEMENT)
                                },
                                onOpenRoleAssignment = { user ->
                                    preselectedRoleUser = user
                                    adminViewModel.selectSection(AdminSection.ROLE_MANAGEMENT)
                                },
                                onUpdateAccountStatus = { user, st, reason ->
                                    adminViewModel.updateAccountStatus(user, st, reason)
                                }
                            )
                            AdminSection.COIN_MANAGEMENT -> AdminCoinManagementContent(
                                access = activeAccess,
                                users = allUsers,
                                preselectedUser = preselectedCoinUser,
                                transactions = transactions,
                                onAdjustCoins = { target, isAdd, amount, note ->
                                    adminViewModel.adjustUserCoins(target, isAdd, amount, note)
                                }
                            )
                            AdminSection.COIN_SELLERS -> AdminCoinSellersContent(
                                access = activeAccess,
                                users = allUsers,
                                sellerRequests = sellerRequests,
                                transactions = transactions,
                                onAssignSellerRole = { target, role ->
                                    adminViewModel.assignRole(target, role)
                                },
                                onAdjustSellerAllocation = { seller, isAdd, amt, cap ->
                                    adminViewModel.adjustSellerAllocation(seller, isAdd, amt, cap)
                                },
                                onUpdateSellerPermission = { seller, perm ->
                                    adminViewModel.updateStaffPermissionStatus(seller, perm)
                                },
                                onReviewSellerRequest = { req, approve ->
                                    adminViewModel.reviewSellerAllocationRequest(req, approve)
                                },
                                onDistributeCoinsAsSeller = { target, amt, note ->
                                    adminViewModel.distributeCoinsAsSeller(target, amt, note)
                                },
                                onSubmitAllocationRequest = { amt, note ->
                                    adminViewModel.submitSellerAllocationRequest(amt, note)
                                }
                            )
                            AdminSection.ROLE_MANAGEMENT -> AdminRoleManagementContent(
                                access = activeAccess,
                                users = allUsers,
                                preselectedUser = preselectedRoleUser,
                                onAssignRole = { target, role ->
                                    adminViewModel.assignRole(target, role)
                                }
                            )
                            AdminSection.MANAGERS -> AdminManagersContent(
                                access = activeAccess,
                                users = allUsers,
                                rooms = rooms,
                                tickets = supportTickets,
                                onUpdateStaffPermission = { mgr, perm ->
                                    adminViewModel.updateStaffPermissionStatus(mgr, perm)
                                },
                                onRemoveManagerRole = { mgr ->
                                    adminViewModel.assignRole(mgr, AdminRole.NORMAL_USER)
                                },
                                onModerateRoom = { room, active, reason ->
                                    adminViewModel.moderateVoiceRoom(room, active, reason)
                                }
                            )
                            AdminSection.CS_WORK -> AdminCsWorkContent(
                                access = activeAccess,
                                users = allUsers,
                                tickets = supportTickets,
                                onUpdateStaffPermission = { cs, perm ->
                                    adminViewModel.updateStaffPermissionStatus(cs, perm)
                                },
                                onRemoveCsRole = { cs ->
                                    adminViewModel.assignRole(cs, AdminRole.NORMAL_USER)
                                },
                                onHandleTicket = { ticket, status, reply ->
                                    adminViewModel.updateSupportTicket(ticket, status, reply)
                                }
                            )
                            AdminSection.TRANSACTION_HISTORY -> AdminTransactionHistoryContent(
                                transactions = filteredTransactions,
                                filters = txFilters,
                                onUpdateFilters = { transform -> adminViewModel.updateTxFilters(transform) }
                            )
                            AdminSection.ACTIVITY_LOGS -> AdminActivityLogsContent(
                                logs = activityLogs
                            )
                            AdminSection.SETTINGS -> AdminSettingsContent(
                                liveAccess = liveAccess,
                                activeAccess = activeAccess,
                                dataMode = dataMode,
                                demoRolePreview = demoRolePreview,
                                onSelectDataMode = { adminViewModel.setDataMode(it) },
                                onSelectDemoRolePreview = { adminViewModel.setDemoRolePreview(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}
