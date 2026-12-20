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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdminAccessContext
import com.example.data.AdminCoinTransaction
import com.example.data.AdminManagedUser
import com.example.data.AdminRole
import com.example.data.AdminSellerRequest
import com.example.data.PermissionStatus
import com.example.data.formatIndianCoins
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
fun AdminCoinManagementContent(
    access: AdminAccessContext,
    users: List<AdminManagedUser>,
    preselectedUser: AdminManagedUser?,
    transactions: List<AdminCoinTransaction>,
    onAdjustCoins: (target: AdminManagedUser, isAdd: Boolean, amount: Long, note: String) -> Unit
) {
    var userQuery by remember { mutableStateOf(preselectedUser?.zikuId ?: "") }
    var selectedTarget by remember(preselectedUser) { mutableStateOf(preselectedUser) }
    var coinAmountInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    var confirmAction by remember { mutableStateOf<Triple<AdminManagedUser, Boolean, Long>?>(null) }

    LaunchedEffect(users, userQuery) {
        val trimmed = userQuery.trim()
        if (trimmed.isNotEmpty()) {
            val exact = users.firstOrNull { it.zikuId.equals(trimmed, ignoreCase = true) }
            if (exact != null) selectedTarget = exact
        }
    }

    val matchingUsers = remember(users, userQuery) {
        val q = userQuery.trim()
        if (q.isEmpty()) users.take(6)
        else users.filter {
            it.zikuId.contains(q, ignoreCase = true) ||
                it.displayName.contains(q, ignoreCase = true)
        }.take(8)
    }
    val parsedAmount = coinAmountInput.trim().toLongOrNull() ?: 0L

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_coin_management_screen"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminSectionHeader(
                title = "Coin Management (Plus & Minus)",
                subtitle = "Exact coin credit & deduction with atomic balance checks & audit trail.",
                icon = Icons.Default.MonetizationOn,
                accent = ZikuGold
            )
        }

        if (access.role != AdminRole.SUPER_ADMIN) {
            item {
                EmptyAdminPlaceholder("Restricted: Only Super Admin can add or deduct coins directly.")
            }
        } else {
            item {
                AdminUserSearchBar(
                    query = userQuery,
                    onQueryChange = { userQuery = it },
                    placeholder = "Enter exact User ID (e.g. 123456) or Name",
                    testTag = "admin_coin_user_search"
                )
            }

            // Quick pick results
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    matchingUsers.forEach { u ->
                        val isSelected = selectedTarget?.uid == u.uid
                        Surface(
                            color = if (isSelected) ZikuCardElevated else ZikuCardSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.5.dp,
                                if (isSelected) ZikuGold else Color.White.copy(alpha = 0.1f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedTarget = u
                                    userQuery = u.zikuId
                                }
                                .testTag("admin_coin_pick_${u.zikuId}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = u.displayName,
                                        color = ZikuTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "ID: ${u.zikuId} • ${u.role.displayTitle}",
                                        color = ZikuTextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                                Text(
                                    text = "${u.coins} Coins",
                                    color = ZikuGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            // Adjustment Form
            selectedTarget?.let { target ->
                item {
                    Surface(
                        color = ZikuCardSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, ZikuGold.copy(alpha = 0.5f)),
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
                                Column {
                                    Text("Selected Account", color = ZikuCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("${target.displayName} (ID: ${target.zikuId})", color = ZikuTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Current Balance", color = ZikuTextSecondary, fontSize = 11.sp)
                                    Text(
                                        text = "${target.coins} (${formatIndianCoins(target.coins)})",
                                        color = ZikuGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = coinAmountInput,
                                onValueChange = { raw ->
                                    coinAmountInput = raw.filter { it.isDigit() }.take(13)
                                },
                                label = { Text("Exact Coin Quantity (e.g. 50000)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = ZikuTextPrimary,
                                    unfocusedTextColor = ZikuTextPrimary,
                                    focusedBorderColor = ZikuGold,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_coin_amount_input")
                            )

                            // Quick presets
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(10_000L, 50_000L, 500_000L, 5_000_000L).forEach { preset ->
                                    Surface(
                                        color = ZikuCardElevated,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, ZikuCyan.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { coinAmountInput = preset.toString() }
                                    ) {
                                        Text(
                                            text = formatIndianCoins(preset),
                                            color = ZikuCyan,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp)
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = noteInput,
                                onValueChange = { if (it.length <= 160) noteInput = it },
                                label = { Text("Audit Reason / Note (Optional)") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = ZikuTextPrimary,
                                    unfocusedTextColor = ZikuTextPrimary,
                                    focusedBorderColor = ZikuCyan,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_coin_note_input")
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = {
                                        if (parsedAmount > 0L) {
                                            confirmAction = Triple(target, true, parsedAmount)
                                        }
                                    },
                                    enabled = parsedAmount > 0L,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ZikuEmerald,
                                        contentColor = ZikuObsidian
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("admin_add_coins_button")
                                ) {
                                    Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ADD COINS (+)", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                }

                                Button(
                                    onClick = {
                                        if (parsedAmount > 0L) {
                                            confirmAction = Triple(target, false, parsedAmount)
                                        }
                                    },
                                    enabled = parsedAmount > 0L && target.coins >= parsedAmount,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ZikuRuby,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("admin_deduct_coins_button")
                                ) {
                                    Icon(Icons.Default.RemoveCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("DEDUCT (-)", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                }
                            }

                            if (parsedAmount > target.coins && parsedAmount > 0L) {
                                Text(
                                    text = "Deduction blocked: requested ${formatIndianCoins(parsedAmount)} exceeds user's balance (${formatIndianCoins(target.coins)}).",
                                    color = ZikuRuby,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Recent Coin Adjustments",
                    color = ZikuTextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
            items(transactions.take(8), key = { it.id.ifBlank { it.txCode } }) { tx ->
                TransactionSummaryRow(tx)
            }
        }
    }

    confirmAction?.let { (target, isAdd, amount) ->
        val projected = if (isAdd) target.coins + amount else (target.coins - amount).coerceAtLeast(0L)
        AdminConfirmDialog(
            title = if (isAdd) "Confirm Add Coins (+)" else "Confirm Deduct Coins (-)",
            message = "${if (isAdd) "Add" else "Deduct"} $amount Coins (${formatIndianCoins(amount)}) ${if (isAdd) "to" else "from"} ${target.displayName} (ID:${target.zikuId})?\n\nBalance: ${target.coins} -> $projected",
            confirmLabel = if (isAdd) "Confirm Credit" else "Confirm Deduction",
            isDestructive = !isAdd,
            onConfirm = {
                confirmAction = null
                onAdjustCoins(target, isAdd, amount, noteInput)
                coinAmountInput = ""
                noteInput = ""
            },
            onDismiss = { confirmAction = null }
        )
    }
}

@Composable
fun AdminCoinSellersContent(
    access: AdminAccessContext,
    users: List<AdminManagedUser>,
    sellerRequests: List<AdminSellerRequest>,
    transactions: List<AdminCoinTransaction>,
    onAssignSellerRole: (AdminManagedUser, AdminRole) -> Unit,
    onAdjustSellerAllocation: (seller: AdminManagedUser, isAdd: Boolean, amount: Long, maxLimit: Long?) -> Unit,
    onUpdateSellerPermission: (AdminManagedUser, PermissionStatus) -> Unit,
    onReviewSellerRequest: (AdminSellerRequest, Boolean) -> Unit,
    onDistributeCoinsAsSeller: (target: AdminManagedUser, amount: Long, note: String) -> Unit,
    onSubmitAllocationRequest: (amount: Long, note: String) -> Unit
) {
    val sellers = remember(users) { users.filter { it.role == AdminRole.COIN_SELLER } }
    var searchUserQuery by remember { mutableStateOf("") }
    var sellerAllocDialogTarget by remember { mutableStateOf<AdminManagedUser?>(null) }
    var sellerSendAmount by remember { mutableStateOf("") }
    var sellerSendNote by remember { mutableStateOf("") }
    var selectedRecipient by remember { mutableStateOf<AdminManagedUser?>(null) }
    var requestAmountInput by remember { mutableStateOf("") }
    var requestNoteInput by remember { mutableStateOf("") }
    var pendingSellerSendConfirm by remember { mutableStateOf<Pair<AdminManagedUser, Long>?>(null) }
    var pendingReviewConfirm by remember { mutableStateOf<Pair<AdminSellerRequest, Boolean>?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_coin_sellers_screen"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (access.role == AdminRole.SUPER_ADMIN) {
            item {
                AdminSectionHeader(
                    title = "Coin Sellers Management",
                    subtitle = "Assign sellers, manage coin inventories, limits, requests & permissions.",
                    icon = Icons.Default.Storefront,
                    accent = ZikuAmber
                )
            }

            // Pending allocation requests from Coin Sellers
            val pendingRequests = sellerRequests.filter { it.status == "PENDING" }
            if (pendingRequests.isNotEmpty()) {
                item {
                    Text(
                        text = "Pending Seller Allocation Requests (${pendingRequests.size})",
                        color = ZikuGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
                items(pendingRequests, key = { it.id }) { req ->
                    Surface(
                        color = ZikuCardElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ZikuAmber),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${req.sellerName} (ID:${req.sellerZikuId})", color = ZikuTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("+${formatIndianCoins(req.requestedCoins)}", color = ZikuGold, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            }
                            if (req.note.isNotBlank()) {
                                Text(req.note, color = ZikuTextSecondary, fontSize = 12.sp)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { pendingReviewConfirm = req to true },
                                    colors = ButtonDefaults.buttonColors(containerColor = ZikuEmerald, contentColor = ZikuObsidian),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Approve", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = { pendingReviewConfirm = req to false },
                                    border = BorderStroke(1.dp, ZikuRuby),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Reject", color = ZikuRuby, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("Active Coin Sellers (${sellers.size})", color = ZikuTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            }
            if (sellers.isEmpty()) {
                item { EmptyAdminPlaceholder("No Coin Sellers assigned yet. Promote a user in Role Management.") }
            } else {
                items(sellers, key = { it.uid }) { seller ->
                    Surface(
                        color = ZikuCardSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, ZikuAmber.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(seller.displayName, color = ZikuTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                    Text("ID: ${seller.zikuId}", color = ZikuTextSecondary, fontSize = 11.sp)
                                }
                                AccountStatusPill(seller.accountStatus, seller.permissionStatus)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MiniMetric("Inventory", formatIndianCoins(seller.sellerInventoryCoins), ZikuAmber)
                                MiniMetric("Distributed", formatIndianCoins(seller.sellerTotalDistributedCoins), ZikuEmerald)
                                MiniMetric("Max Limit", formatIndianCoins(seller.sellerMaxLimitCoins), ZikuCyan)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { sellerAllocDialogTarget = seller },
                                    colors = ButtonDefaults.buttonColors(containerColor = ZikuGold, contentColor = ZikuObsidian),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_seller_alloc_${seller.zikuId}")
                                ) {
                                    Text("Manage Stock", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                }
                                val nextPerm = if (seller.permissionStatus == PermissionStatus.ACTIVE) {
                                    PermissionStatus.SUSPENDED
                                } else {
                                    PermissionStatus.ACTIVE
                                }
                                OutlinedButton(
                                    onClick = { onUpdateSellerPermission(seller, nextPerm) },
                                    border = BorderStroke(1.dp, if (nextPerm == PermissionStatus.SUSPENDED) ZikuRuby else ZikuEmerald),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (nextPerm == PermissionStatus.SUSPENDED) "Suspend Perm" else "Activate Perm",
                                        color = if (nextPerm == PermissionStatus.SUSPENDED) ZikuRuby else ZikuEmerald,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onAssignSellerRole(seller, AdminRole.NORMAL_USER) },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Text("Remove", color = ZikuTextSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        } else if (access.role == AdminRole.COIN_SELLER) {
            // COIN SELLER DASHBOARD & DISTRIBUTION WORKSPACE
            item {
                AdminSectionHeader(
                    title = "Coin Seller Portal",
                    subtitle = "${access.displayName} (ID: ${access.zikuId}) • Distribute coins within allocated stock.",
                    icon = Icons.Default.AccountBalanceWallet,
                    accent = ZikuAmber
                )
            }
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AdminStatCard(
                        title = "Available Inventory",
                        value = formatIndianCoins(access.sellerInventoryCoins),
                        subtitle = "${access.sellerInventoryCoins} Coins",
                        icon = Icons.Default.Storefront,
                        accentColor = ZikuAmber,
                        modifier = Modifier.weight(1f)
                    )
                    AdminStatCard(
                        title = "Total Distributed",
                        value = formatIndianCoins(access.sellerTotalDistributedCoins),
                        subtitle = "Limit: ${formatIndianCoins(access.sellerMaxLimitCoins)}",
                        icon = Icons.Default.MonetizationOn,
                        accentColor = ZikuEmerald,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                AdminUserSearchBar(
                    query = searchUserQuery,
                    onQueryChange = { searchUserQuery = it },
                    placeholder = "Search recipient User ID or Name",
                    testTag = "seller_recipient_search"
                )
            }

            val recipients = users.filter {
                it.uid != access.uid &&
                    (searchUserQuery.isBlank() ||
                        it.zikuId.contains(searchUserQuery.trim(), ignoreCase = true) ||
                        it.displayName.contains(searchUserQuery.trim(), ignoreCase = true))
            }.take(6)

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    recipients.forEach { u ->
                        val selected = selectedRecipient?.uid == u.uid
                        Surface(
                            color = if (selected) ZikuCardElevated else ZikuCardSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (selected) ZikuAmber else Color.White.copy(alpha = 0.1f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedRecipient = u }
                                .testTag("seller_pick_${u.zikuId}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(u.displayName, color = ZikuTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("User ID: ${u.zikuId}", color = ZikuTextSecondary, fontSize = 11.sp)
                                }
                                AdminRoleBadgePill(u.role)
                            }
                        }
                    }
                }
            }

            selectedRecipient?.let { recipient ->
                val sendAmt = sellerSendAmount.toLongOrNull() ?: 0L
                item {
                    Surface(
                        color = ZikuCardSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, ZikuAmber),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Send Coins to ${recipient.displayName} (ID: ${recipient.zikuId})", color = ZikuGold, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            OutlinedTextField(
                                value = sellerSendAmount,
                                onValueChange = { raw -> sellerSendAmount = raw.filter { it.isDigit() }.take(13) },
                                label = { Text("Coins to Distribute (Max: ${access.sellerInventoryCoins})") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("seller_send_amount_input")
                            )
                            OutlinedTextField(
                                value = sellerSendNote,
                                onValueChange = { if (it.length <= 150) sellerSendNote = it },
                                label = { Text("Transfer Note (Optional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (sendAmt > 0L) pendingSellerSendConfirm = recipient to sendAmt
                                },
                                enabled = sendAmt > 0L && sendAmt <= access.sellerInventoryCoins,
                                colors = ButtonDefaults.buttonColors(containerColor = ZikuAmber, contentColor = ZikuObsidian),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("seller_distribute_submit_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("DISTRIBUTE COINS", fontWeight = FontWeight.ExtraBold)
                            }
                            if (sendAmt > access.sellerInventoryCoins) {
                                Text(
                                    text = "Blocked: Amount exceeds your available inventory (${formatIndianCoins(access.sellerInventoryCoins)}).",
                                    color = ZikuRuby,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // Request More Coin Allocation from Super Admin
            item {
                Surface(
                    color = ZikuCardSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ZikuCyan.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Request Coin Inventory from Super Admin", color = ZikuCyan, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        OutlinedTextField(
                            value = requestAmountInput,
                            onValueChange = { raw -> requestAmountInput = raw.filter { it.isDigit() }.take(13) },
                            label = { Text("Requested Coin Quantity") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = requestNoteInput,
                            onValueChange = { if (it.length <= 150) requestNoteInput = it },
                            label = { Text("Request Reason") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        val reqAmt = requestAmountInput.toLongOrNull() ?: 0L
                        Button(
                            onClick = {
                                onSubmitAllocationRequest(reqAmt, requestNoteInput)
                                requestAmountInput = ""
                                requestNoteInput = ""
                            },
                            enabled = reqAmt > 0L,
                            colors = ButtonDefaults.buttonColors(containerColor = ZikuCyan, contentColor = ZikuObsidian),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Submit Allocation Request", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            item {
                Text("My Distribution History (${transactions.size})", color = ZikuTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            }
            items(transactions.take(10), key = { it.id.ifBlank { it.txCode } }) { tx ->
                TransactionSummaryRow(tx)
            }
        }
    }

    sellerAllocDialogTarget?.let { seller ->
        var allocInput by remember { mutableStateOf("") }
        var maxLimitInput by remember { mutableStateOf(seller.sellerMaxLimitCoins.toString()) }
        val amt = allocInput.toLongOrNull() ?: 0L
        val maxCap = maxLimitInput.toLongOrNull()
        AlertDialog(
            onDismissRequest = { sellerAllocDialogTarget = null },
            containerColor = ZikuMidnight,
            title = {
                Text("Manage Seller Inventory: ${seller.displayName}", color = ZikuGold, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Current Inventory: ${formatIndianCoins(seller.sellerInventoryCoins)} (${seller.sellerInventoryCoins})",
                        color = ZikuAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = allocInput,
                        onValueChange = { raw -> allocInput = raw.filter { it.isDigit() }.take(13) },
                        label = { Text("Coins to Add or Deduct") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = maxLimitInput,
                        onValueChange = { raw -> maxLimitInput = raw.filter { it.isDigit() }.take(13) },
                        label = { Text("Max Allocation Cap") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            sellerAllocDialogTarget = null
                            onAdjustSellerAllocation(seller, true, amt, maxCap)
                        },
                        enabled = amt > 0L || maxCap != null,
                        colors = ButtonDefaults.buttonColors(containerColor = ZikuEmerald, contentColor = ZikuObsidian)
                    ) {
                        Text("+ Add", fontWeight = FontWeight.ExtraBold)
                    }
                    Button(
                        onClick = {
                            sellerAllocDialogTarget = null
                            onAdjustSellerAllocation(seller, false, amt, maxCap)
                        },
                        enabled = amt > 0L && amt <= seller.sellerInventoryCoins,
                        colors = ButtonDefaults.buttonColors(containerColor = ZikuRuby, contentColor = Color.White)
                    ) {
                        Text("- Deduct", fontWeight = FontWeight.ExtraBold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { sellerAllocDialogTarget = null }) {
                    Text("Close", color = ZikuTextSecondary)
                }
            }
        )
    }

    pendingSellerSendConfirm?.let { (recipient, amount) ->
        AdminConfirmDialog(
            title = "Confirm Seller Coin Transfer",
            message = "Distribute $amount Coins (${formatIndianCoins(amount)}) from your seller inventory to ${recipient.displayName} (ID:${recipient.zikuId})?",
            confirmLabel = "Send Coins",
            onConfirm = {
                pendingSellerSendConfirm = null
                onDistributeCoinsAsSeller(recipient, amount, sellerSendNote)
                sellerSendAmount = ""
                sellerSendNote = ""
            },
            onDismiss = { pendingSellerSendConfirm = null }
        )
    }

    pendingReviewConfirm?.let { (req, approve) ->
        AdminConfirmDialog(
            title = if (approve) "Approve Allocation Request?" else "Reject Allocation Request?",
            message = "${if (approve) "Credit" else "Reject"} ${formatIndianCoins(req.requestedCoins)} Coins requested by ${req.sellerName} (ID:${req.sellerZikuId})?",
            confirmLabel = if (approve) "Approve & Credit" else "Reject",
            isDestructive = !approve,
            onConfirm = {
                pendingReviewConfirm = null
                onReviewSellerRequest(req, approve)
            },
            onDismiss = { pendingReviewConfirm = null }
        )
    }
}

@Composable
private fun MiniMetric(label: String, value: String, color: Color) {
    Column {
        Text(label, color = ZikuTextSecondary, fontSize = 10.sp)
        Text(value, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
    }
}
