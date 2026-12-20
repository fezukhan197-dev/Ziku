package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.AdminAccessContext
import com.example.data.AdminManagedUser
import com.example.data.AdminRole
import com.example.data.AdminSupportTicket
import com.example.data.PRIMARY_SUPER_ADMIN_EMAIL
import com.example.data.PermissionStatus
import com.example.data.VoiceRoom
import com.example.data.countryFlagFor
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
fun AdminRoleManagementContent(
    access: AdminAccessContext,
    users: List<AdminManagedUser>,
    preselectedUser: AdminManagedUser?,
    onAssignRole: (AdminManagedUser, AdminRole) -> Unit
) {
    var searchQuery by remember { mutableStateOf(preselectedUser?.zikuId ?: "") }
    var selectedTarget by remember(preselectedUser) { mutableStateOf(preselectedUser) }
    var pendingConfirm by remember { mutableStateOf<Pair<AdminManagedUser, AdminRole>?>(null) }

    LaunchedEffect(users, searchQuery) {
        val q = searchQuery.trim()
        if (q.isNotEmpty()) {
            users.firstOrNull { it.zikuId.equals(q, ignoreCase = true) }?.let { selectedTarget = it }
        }
    }

    val assignableRoles = remember(access.isPrimarySuperAdmin) {
        buildList {
            add(AdminRole.NORMAL_USER)
            add(AdminRole.COIN_SELLER)
            add(AdminRole.CS_WORK)
            add(AdminRole.MANAGER)
            if (access.isPrimarySuperAdmin) {
                add(AdminRole.SUPER_ADMIN)
            }
        }
    }

    val matching = remember(users, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) users.take(8)
        else users.filter {
            it.zikuId.contains(q, ignoreCase = true) ||
                it.displayName.contains(q, ignoreCase = true) ||
                it.email.contains(q, ignoreCase = true)
        }.take(10)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_role_management_screen"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminSectionHeader(
                title = "Role Management",
                subtitle = "Assign or remove privileged roles. Primary Super Admin ($PRIMARY_SUPER_ADMIN_EMAIL) is permanently protected.",
                icon = Icons.Default.ManageAccounts,
                accent = ZikuGold
            )
        }

        if (access.role != AdminRole.SUPER_ADMIN) {
            item {
                EmptyAdminPlaceholder("Restricted: Only Super Admin can manage privileged roles.")
            }
        } else {
            item {
                AdminUserSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search User ID or Username to assign role",
                    testTag = "admin_role_search_input"
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    matching.forEach { u ->
                        val isSelected = selectedTarget?.uid == u.uid
                        Surface(
                            color = if (isSelected) ZikuCardElevated else ZikuCardSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, if (isSelected) ZikuGold else Color.White.copy(alpha = 0.1f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedTarget = u
                                    searchQuery = u.zikuId
                                }
                                .testTag("admin_role_pick_${u.zikuId}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(u.displayName, color = ZikuTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("ID: ${u.zikuId}", color = ZikuTextSecondary, fontSize = 11.sp)
                                }
                                AdminRoleBadgePill(u.role, u.isPrimarySuperAdmin)
                            }
                        }
                    }
                }
            }

            selectedTarget?.let { target ->
                item {
                    Surface(
                        color = ZikuCardSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, ZikuCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Selected Account", color = ZikuCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("${target.displayName} (ID: ${target.zikuId})", color = ZikuTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                }
                                AdminRoleBadgePill(target.role, target.isPrimarySuperAdmin)
                            }

                            if (target.isPrimarySuperAdmin) {
                                Surface(
                                    color = ZikuGold.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = "Protected Account: $PRIMARY_SUPER_ADMIN_EMAIL is the Primary Super Admin and cannot be demoted or removed.",
                                        color = ZikuGold,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            } else {
                                Text("Select Role to Assign:", color = ZikuTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                assignableRoles.forEach { roleOption ->
                                    val isCurrent = target.role == roleOption
                                    OutlinedButton(
                                        onClick = { pendingConfirm = target to roleOption },
                                        enabled = !isCurrent,
                                        border = BorderStroke(1.dp, if (isCurrent) roleOption.badgeColor else roleOption.badgeColor.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(46.dp)
                                            .testTag("admin_assign_role_${roleOption.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = roleOption.displayTitle,
                                                color = roleOption.badgeColor,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.sp
                                            )
                                            Text(
                                                text = if (isCurrent) "Current Role" else "Assign ->",
                                                color = if (isCurrent) ZikuTextSecondary else ZikuTextPrimary,
                                                fontSize = 11.sp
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
    }

    pendingConfirm?.let { (target, newRole) ->
        AdminConfirmDialog(
            title = "Confirm Role Assignment",
            message = "Change ${target.displayName} (ID:${target.zikuId}) from ${target.role.displayTitle} to ${newRole.displayTitle}?",
            confirmLabel = "Confirm Role",
            isDestructive = newRole == AdminRole.NORMAL_USER,
            onConfirm = {
                pendingConfirm = null
                onAssignRole(target, newRole)
            },
            onDismiss = { pendingConfirm = null }
        )
    }
}

@Composable
fun AdminManagersContent(
    access: AdminAccessContext,
    users: List<AdminManagedUser>,
    rooms: List<VoiceRoom>,
    tickets: List<AdminSupportTicket>,
    onUpdateStaffPermission: (AdminManagedUser, PermissionStatus) -> Unit,
    onRemoveManagerRole: (AdminManagedUser) -> Unit,
    onModerateRoom: (room: VoiceRoom, setActive: Boolean, reason: String) -> Unit
) {
    val managers = remember(users) { users.filter { it.role == AdminRole.MANAGER } }
    var pendingRoomConfirm by remember { mutableStateOf<Pair<VoiceRoom, Boolean>?>(null) }
    var roomSearchQuery by remember { mutableStateOf("") }
    val filteredRooms = remember(rooms, roomSearchQuery) {
        val q = roomSearchQuery.trim()
        if (q.isEmpty()) rooms
        else rooms.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.hostName.contains(q, ignoreCase = true) ||
                it.roomCode.contains(q, ignoreCase = true) ||
                it.country.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_managers_screen"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminSectionHeader(
                title = "Managers & Room Moderation",
                subtitle = "Voice room monitoring, escalated user reports & Manager roster (cannot modify coins or roles).",
                icon = Icons.Default.SupervisorAccount,
                accent = ZikuCyan
            )
        }

        if (access.role == AdminRole.SUPER_ADMIN) {
            item {
                Text("Assigned Managers (${managers.size})", color = ZikuGold, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            }
            if (managers.isEmpty()) {
                item { EmptyAdminPlaceholder("No Managers assigned yet. Use Role Management to promote a user.") }
            } else {
                items(managers, key = { it.uid }) { mgr ->
                    Surface(
                        color = ZikuCardSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ZikuCyan.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(mgr.displayName, color = ZikuTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("ID: ${mgr.zikuId}", color = ZikuTextSecondary, fontSize = 11.sp)
                                }
                                AccountStatusPill(mgr.accountStatus, mgr.permissionStatus)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val nextPerm = if (mgr.permissionStatus == PermissionStatus.ACTIVE) {
                                    PermissionStatus.SUSPENDED
                                } else {
                                    PermissionStatus.ACTIVE
                                }
                                OutlinedButton(
                                    onClick = { onUpdateStaffPermission(mgr, nextPerm) },
                                    border = BorderStroke(1.dp, if (nextPerm == PermissionStatus.SUSPENDED) ZikuRuby else ZikuEmerald),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (nextPerm == PermissionStatus.SUSPENDED) "Suspend Perm" else "Activate Perm",
                                        color = if (nextPerm == PermissionStatus.SUSPENDED) ZikuRuby else ZikuEmerald,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onRemoveManagerRole(mgr) },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Demote User", color = ZikuTextSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Voice Room Monitoring & Moderation (Super Admin + Manager)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MeetingRoom, contentDescription = null, tint = ZikuCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Voice Rooms (${rooms.count { it.active }} Live • ${rooms.count { !it.active }} Paused)",
                        color = ZikuTextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
        item {
            AdminUserSearchBar(
                query = roomSearchQuery,
                onQueryChange = { roomSearchQuery = it },
                placeholder = "Search rooms by title, host, country or #code",
                testTag = "admin_rooms_search_field"
            )
        }
        if (filteredRooms.isEmpty()) {
            item {
                EmptyAdminPlaceholder(
                    if (roomSearchQuery.isBlank()) "No voice rooms found." else "No rooms match \"$roomSearchQuery\"."
                )
            }
        } else {
            items(filteredRooms, key = { it.id }) { room ->
                Surface(
                    color = ZikuCardSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (room.active) ZikuEmerald.copy(alpha = 0.4f) else ZikuRuby.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${countryFlagFor(room.country)} ${room.title}",
                                color = ZikuTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Host: ${room.hostName} • Code #${room.roomCode} • ${room.activeCount} online",
                                color = ZikuTextSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                text = if (room.active) "STATUS: LIVE" else "STATUS: PAUSED BY MOD",
                                color = if (room.active) ZikuEmerald else ZikuRuby,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { pendingRoomConfirm = room to !room.active },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (room.active) ZikuRuby else ZikuEmerald,
                                contentColor = if (room.active) Color.White else ZikuObsidian
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("admin_room_mod_${room.roomCode}")
                        ) {
                            Icon(
                                imageVector = if (room.active) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (room.active) "Pause" else "Reopen", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        val escalated = tickets.filter { it.status == "ESCALATED" || it.category == "REPORT" }
        if (escalated.isNotEmpty()) {
            item {
                Text(
                    text = "Escalated & Abuse Reports (${escalated.size})",
                    color = ZikuAmber,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
            items(escalated, key = { it.id }) { t ->
                Surface(
                    color = ZikuCardElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ZikuAmber.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${t.subject} [${t.status}]", color = ZikuGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("User: ${t.displayName} (ID:${t.zikuId})", color = ZikuCyan, fontSize = 11.sp)
                        Text(t.description, color = ZikuTextPrimary, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    pendingRoomConfirm?.let { (room, nextActive) ->
        AdminConfirmDialog(
            title = if (nextActive) "Reopen Voice Room?" else "Pause Voice Room?",
            message = "${if (nextActive) "Restore" else "Pause"} room '${room.title}' (#${room.roomCode}) hosted by ${room.hostName}?",
            confirmLabel = if (nextActive) "Reopen Room" else "Pause Room",
            isDestructive = !nextActive,
            onConfirm = {
                pendingRoomConfirm = null
                onModerateRoom(room, nextActive, "Voice room moderation via Admin Panel")
            },
            onDismiss = { pendingRoomConfirm = null }
        )
    }
}

@Composable
fun AdminCsWorkContent(
    access: AdminAccessContext,
    users: List<AdminManagedUser>,
    tickets: List<AdminSupportTicket>,
    onUpdateStaffPermission: (AdminManagedUser, PermissionStatus) -> Unit,
    onRemoveCsRole: (AdminManagedUser) -> Unit,
    onHandleTicket: (ticket: AdminSupportTicket, newStatus: String, replyText: String) -> Unit
) {
    val csMembers = remember(users) { users.filter { it.role == AdminRole.CS_WORK } }
    var selectedTicket by remember { mutableStateOf<AdminSupportTicket?>(null) }
    var statusFilter by remember { mutableStateOf("ALL") }

    val visibleTickets = remember(tickets, statusFilter) {
        if (statusFilter == "ALL") tickets else tickets.filter { it.status == statusFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_cs_work_screen"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminSectionHeader(
                title = "CS WORK & Support Queue",
                subtitle = "Reply to user tickets, mark resolved, or escalate to Super Admin (no coin/role access).",
                icon = Icons.Default.SupportAgent,
                accent = ZikuEmerald
            )
        }

        if (access.role == AdminRole.SUPER_ADMIN) {
            item {
                Text("CS WORK Staff (${csMembers.size})", color = ZikuGold, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            }
            if (csMembers.isEmpty()) {
                item { EmptyAdminPlaceholder("No CS WORK members assigned yet. Assign via Role Management.") }
            } else {
                items(csMembers, key = { it.uid }) { cs ->
                    Surface(
                        color = ZikuCardSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ZikuEmerald.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(cs.displayName, color = ZikuTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("ID: ${cs.zikuId}", color = ZikuTextSecondary, fontSize = 11.sp)
                                }
                                AccountStatusPill(cs.accountStatus, cs.permissionStatus)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val nextPerm = if (cs.permissionStatus == PermissionStatus.ACTIVE) {
                                    PermissionStatus.SUSPENDED
                                } else {
                                    PermissionStatus.ACTIVE
                                }
                                OutlinedButton(
                                    onClick = { onUpdateStaffPermission(cs, nextPerm) },
                                    border = BorderStroke(1.dp, if (nextPerm == PermissionStatus.SUSPENDED) ZikuRuby else ZikuEmerald),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (nextPerm == PermissionStatus.SUSPENDED) "Suspend Perm" else "Activate Perm",
                                        color = if (nextPerm == PermissionStatus.SUSPENDED) ZikuRuby else ZikuEmerald,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onRemoveCsRole(cs) },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Remove", color = ZikuTextSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Ticket Filter Chips
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf("ALL", "OPEN", "IN_PROGRESS", "ESCALATED", "RESOLVED").forEach { status ->
                    val active = statusFilter == status
                    Surface(
                        color = if (active) ZikuEmerald.copy(alpha = 0.2f) else ZikuCardSurface,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (active) ZikuEmerald else Color.White.copy(alpha = 0.15f)),
                        modifier = Modifier.clickable { statusFilter = status }
                    ) {
                        Text(
                            text = status.replace("_", " "),
                            color = if (active) ZikuEmerald else ZikuTextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        if (visibleTickets.isEmpty()) {
            item { EmptyAdminPlaceholder("No support tickets in \"$statusFilter\".") }
        } else {
            items(visibleTickets, key = { it.id }) { ticket ->
                val statusColor = when (ticket.status) {
                    "RESOLVED" -> ZikuEmerald
                    "ESCALATED" -> ZikuRuby
                    "IN_PROGRESS" -> ZikuCyan
                    else -> ZikuAmber
                }
                Surface(
                    color = ZikuCardSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedTicket = ticket }
                        .testTag("admin_ticket_${ticket.id}")
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = ticket.subject,
                                color = ZikuTextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = statusColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, statusColor)
                            ) {
                                Text(
                                    text = ticket.status,
                                    color = statusColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${ticket.displayName} (ID:${ticket.zikuId}) • ${ticket.category} • ${formatAdminTimestamp(ticket.createdAt)}",
                            color = ZikuCyan,
                            fontSize = 11.sp
                        )
                        Text(ticket.description, color = ZikuTextSecondary, fontSize = 12.sp)
                        if (ticket.replyText.isNotBlank()) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                            Text(
                                text = "Staff Reply (${ticket.handledByRole}): ${ticket.replyText}",
                                color = ZikuEmerald,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }

    selectedTicket?.let { ticket ->
        var replyInput by remember(ticket.id) { mutableStateOf(ticket.replyText) }
        AlertDialog(
            onDismissRequest = { selectedTicket = null },
            containerColor = ZikuMidnight,
            title = {
                Text("Handle Ticket: ${ticket.subject}", color = ZikuGold, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("From: ${ticket.displayName} (ID:${ticket.zikuId})", color = ZikuCyan, fontSize = 12.sp)
                    Text(ticket.description, color = ZikuTextPrimary, fontSize = 13.sp)
                    OutlinedTextField(
                        value = replyInput,
                        onValueChange = { if (it.length <= 450) replyInput = it },
                        label = { Text("Customer Care Reply / Notes") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = {
                                selectedTicket = null
                                onHandleTicket(ticket, "IN_PROGRESS", replyInput)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ZikuCyan, contentColor = ZikuObsidian),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("In Progress", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                selectedTicket = null
                                onHandleTicket(ticket, "ESCALATED", replyInput.ifBlank { "Escalated to Super Admin" })
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ZikuAmber, contentColor = ZikuObsidian),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Escalate", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = {
                            selectedTicket = null
                            onHandleTicket(ticket, "RESOLVED", replyInput.ifBlank { "Resolved by ZIKU Support" })
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ZikuEmerald, contentColor = ZikuObsidian),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Mark Resolved", fontWeight = FontWeight.ExtraBold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedTicket = null }) {
                    Text("Close", color = ZikuTextSecondary)
                }
            }
        )
    }
}
