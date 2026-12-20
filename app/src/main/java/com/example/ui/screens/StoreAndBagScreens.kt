package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PublicProfile
import com.example.data.StoreCategory
import com.example.data.StoreItemSpec
import com.example.data.UserPrivate
import com.example.data.ZikuCatalog
import com.example.data.formatIndianCoins
import com.example.ui.UiState
import com.example.ui.components.FramedAvatar
import com.example.ui.components.ZikuStyledBagIcon
import com.example.ui.components.ZikuStyledDressIcon
import com.example.ui.theme.ZikuCardSurface
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMidnight
import com.example.ui.theme.ZikuObsidian
import java.util.Locale

@Composable
fun StoreScreen(
    user: UserPrivate,
    searchableProfilesState: UiState<List<PublicProfile>>,
    onBack: () -> Unit,
    onOpenBag: () -> Unit,
    onBuyItem: (StoreItemSpec) -> Unit,
    onSendItem: (StoreItemSpec, PublicProfile) -> Unit
) {
    BackHandler { onBack() }
    var selectedCategory by remember { mutableStateOf(StoreCategory.VEHICLE) }
    var tryPreviewItem by remember { mutableStateOf<StoreItemSpec?>(null) }
    var sendGiftItem by remember { mutableStateOf<StoreItemSpec?>(null) }

    val itemsForTab = remember(selectedCategory) {
        ZikuCatalog.storeItems.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ZikuObsidian)
    ) {
        // Royal Purple Store Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ZikuMidnight)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("subscreen_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "Store",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = Color(0xFF7E22CE),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.6f)),
                modifier = Modifier
                    .clickable(onClick = onOpenBag)
                    .padding(end = 6.dp)
                    .testTag("store_open_bag_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ZikuStyledBagIcon(size = 18.dp)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Bag", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Balance Strip + 3 Pill Category Tabs
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ZikuMidnight)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StoreTabPill(
                    label = "Vehicle",
                    selected = selectedCategory == StoreCategory.VEHICLE,
                    tag = "store_tab_vehicle",
                    onClick = { selectedCategory = StoreCategory.VEHICLE }
                )
                StoreTabPill(
                    label = "Avatar Frame",
                    selected = selectedCategory == StoreCategory.AVATAR_FRAME,
                    tag = "store_tab_frame",
                    onClick = { selectedCategory = StoreCategory.AVATAR_FRAME }
                )
                StoreTabPill(
                    label = "Theme",
                    selected = selectedCategory == StoreCategory.THEME,
                    tag = "store_tab_theme",
                    onClick = { selectedCategory = StoreCategory.THEME }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "🪙 Wallet Balance: ${formatIndianCoins(user.coins)} Coins",
                color = ZikuGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val columns = if (maxWidth >= 560.dp) 3 else 2
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(itemsForTab, key = { it.id }) { item ->
                    val isOwned = when (item.category) {
                        StoreCategory.VEHICLE -> user.ownedVehicles.contains(item.id)
                        StoreCategory.AVATAR_FRAME -> user.ownedFrames.contains(item.id)
                        StoreCategory.THEME -> user.ownedThemes.contains(item.id)
                    }
                    val isEquipped = when (item.category) {
                        StoreCategory.VEHICLE -> user.equippedVehicle == item.id
                        StoreCategory.AVATAR_FRAME -> user.equippedFrame == item.id
                        StoreCategory.THEME -> user.equippedTheme == item.id
                    }

                    if (item.category == StoreCategory.THEME) {
                        StoreThemeCard(
                            item = item,
                            isOwned = isOwned,
                            isEquipped = isEquipped,
                            onTry = { tryPreviewItem = item },
                            onSend = { sendGiftItem = item },
                            onBuy = { onBuyItem(item) }
                        )
                    } else {
                        StoreCosmeticCard(
                            item = item,
                            user = user,
                            isOwned = isOwned,
                            isEquipped = isEquipped,
                            onTry = { tryPreviewItem = item },
                            onSend = { sendGiftItem = item },
                            onBuy = { onBuyItem(item) }
                        )
                    }
                }
            }
        }
    }

    tryPreviewItem?.let { item ->
        AlertDialog(
            onDismissRequest = { tryPreviewItem = null },
            containerColor = ZikuMidnight,
            title = { Text("Try Preview: ${item.name}", color = ZikuGold, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (item.category == StoreCategory.AVATAR_FRAME) {
                        FramedAvatar(
                            photoUrl = user.photoUrl,
                            displayName = user.displayName,
                            equippedFrame = item.id,
                            size = 84.dp,
                            animateFrame = true
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Brush.linearGradient(listOf(item.primaryColor, item.secondaryColor))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = item.emoji, fontSize = 54.sp)
                        }
                    }
                    Text(item.subtitle, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "Duration: ${item.durationLabel} • Price: ${String.format(Locale.US, "%,d", item.coinPrice)} Coins",
                        color = ZikuCyan,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        tryPreviewItem = null
                        onBuyItem(item)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22D3EE), contentColor = ZikuObsidian)
                ) {
                    Text("Buy & Equip", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { tryPreviewItem = null }) {
                    Text("Close", color = Color.White)
                }
            }
        )
    }

    sendGiftItem?.let { item ->
        val profiles = (searchableProfilesState as? UiState.Success)?.data
            ?.filter { it.userId != user.userId }
            ?: emptyList()
        StoreSendRecipientDialog(
            item = item,
            profiles = profiles,
            onDismiss = { sendGiftItem = null },
            onSelectRecipient = { target ->
                sendGiftItem = null
                onSendItem(item, target)
            }
        )
    }
}

@Composable
private fun StoreTabPill(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) ZikuGold else Color(0xFF331563),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Text(
            text = label,
            color = if (selected) ZikuObsidian else Color(0xFFD8B4FE),
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun StoreCosmeticCard(
    item: StoreItemSpec,
    user: UserPrivate,
    isOwned: Boolean,
    isEquipped: Boolean,
    onTry: () -> Unit,
    onSend: () -> Unit,
    onBuy: () -> Unit
) {
    Surface(
        color = ZikuCardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (isEquipped) ZikuGold else Color(0xFF6B21A8)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("store_item_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = ZikuGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = item.durationLabel,
                        color = Color(0xFFD8B4FE),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Surface(
                    color = Color(0xFF3C1972),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .clickable(onClick = onTry)
                        .testTag("store_try_${item.id}")
                ) {
                    Text(
                        text = "Try",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (item.category == StoreCategory.AVATAR_FRAME) {
                FramedAvatar(
                    photoUrl = user.photoUrl,
                    displayName = user.displayName,
                    equippedFrame = item.id,
                    size = 64.dp,
                    animateFrame = true
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(item.primaryColor.copy(alpha = 0.28f), item.secondaryColor.copy(alpha = 0.12f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = item.emoji, fontSize = 44.sp)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.name,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "🪙 ${String.format(Locale.US, "%,d", item.coinPrice)}",
                color = ZikuGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onSend,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFC084FC)),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .testTag("store_send_${item.id}")
                ) {
                    Text("Send", color = Color(0xFFE9D5FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onBuy,
                    enabled = !isEquipped,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOwned) ZikuEmerald else Color(0xFF9333EA),
                        contentColor = if (isOwned) ZikuObsidian else Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .testTag("store_buy_${item.id}")
                ) {
                    Text(
                        text = when {
                            isEquipped -> "Using"
                            isOwned -> "Equip"
                            else -> "Buy"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun StoreThemeCard(
    item: StoreItemSpec,
    isOwned: Boolean,
    isEquipped: Boolean,
    onTry: () -> Unit,
    onSend: () -> Unit,
    onBuy: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(item.primaryColor, item.secondaryColor, Color(0xFF0F172A))))
            .border(1.5.dp, if (isEquipped) ZikuGold else Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .testTag("store_item_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = Color.Black.copy(alpha = 0.35f), shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = "🕒 ${item.durationLabel}",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                IconButton(
                    onClick = onTry,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.35f))
                ) {
                    Icon(Icons.Default.OpenInFull, contentDescription = "Preview Theme", tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = item.emoji, fontSize = 52.sp)
                Text(item.name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Text(
                    text = "🪙 ${String.format(Locale.US, "%,d", item.coinPrice)}",
                    color = ZikuGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clickable(onClick = onSend)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Send", color = Color(0xFF06B6D4), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                Surface(
                    color = if (isOwned) ZikuEmerald else Color(0xFF22D3EE),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clickable(enabled = !isEquipped, onClick = onBuy)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = when {
                                isEquipped -> "Active"
                                isOwned -> "Equip"
                                else -> "Buy"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreSendRecipientDialog(
    item: StoreItemSpec,
    profiles: List<PublicProfile>,
    onDismiss: () -> Unit,
    onSelectRecipient: (PublicProfile) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(profiles, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) profiles else profiles.filter {
            it.zikuId.contains(q) || it.displayName.lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZikuMidnight,
        title = { Text("Send ${item.name} (${formatIndianCoins(item.coinPrice)})", color = ZikuGold, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search Ziku ID or Name") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (filtered.isEmpty()) {
                    Text("No other online users found yet. Try buying for yourself!", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                } else {
                    LazyColumn(modifier = Modifier.height(180.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(filtered.take(20), key = { it.userId }) { p ->
                            Surface(
                                color = ZikuObsidian,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectRecipient(p) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(p.displayName, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text("ID: ${p.zikuId}", color = ZikuCyan, fontSize = 11.sp)
                                    }
                                    Text("Send 🎁", color = ZikuGold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = Color.White) }
        }
    )
}

@Composable
fun BagScreen(
    user: UserPrivate,
    onBack: () -> Unit,
    onOpenStore: () -> Unit,
    onEquipToggle: (StoreItemSpec, Boolean) -> Unit
) {
    BackHandler { onBack() }
    var selectedCategory by remember { mutableStateOf(StoreCategory.VEHICLE) }

    val ownedIds = when (selectedCategory) {
        StoreCategory.VEHICLE -> user.ownedVehicles
        StoreCategory.AVATAR_FRAME -> user.ownedFrames
        StoreCategory.THEME -> user.ownedThemes
    }
    val ownedItems = remember(selectedCategory, ownedIds) {
        ZikuCatalog.storeItems.filter { it.category == selectedCategory && ownedIds.contains(it.id) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ZikuObsidian)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ZikuMidnight)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("subscreen_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "My Bag",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = Color(0xFF2E1065),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, ZikuGold),
                modifier = Modifier.size(30.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ziku_party_official_logo),
                    contentDescription = "ZIKU PARTY Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
                color = Color(0xFF9333EA),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.6f)),
                modifier = Modifier
                    .clickable(onClick = onOpenStore)
                    .testTag("bag_open_store_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ZikuStyledDressIcon(size = 18.dp)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Store", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ZikuMidnight)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StoreTabPill("Vehicle", selectedCategory == StoreCategory.VEHICLE, "bag_tab_vehicle") {
                selectedCategory = StoreCategory.VEHICLE
            }
            StoreTabPill("Avatar Frame", selectedCategory == StoreCategory.AVATAR_FRAME, "bag_tab_frame") {
                selectedCategory = StoreCategory.AVATAR_FRAME
            }
            StoreTabPill("Theme", selectedCategory == StoreCategory.THEME, "bag_tab_theme") {
                selectedCategory = StoreCategory.THEME
            }
        }

        if (ownedItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    ZikuStyledBagIcon(size = 56.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No ${selectedCategory.name.lowercase().replace('_', ' ')} items in Bag yet",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onOpenStore,
                        colors = ButtonDefaults.buttonColors(containerColor = ZikuGold, contentColor = ZikuObsidian)
                    ) {
                        Text("Visit Store", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(ownedItems, key = { it.id }) { item ->
                    val equipped = when (item.category) {
                        StoreCategory.VEHICLE -> user.equippedVehicle == item.id
                        StoreCategory.AVATAR_FRAME -> user.equippedFrame == item.id
                        StoreCategory.THEME -> user.equippedTheme == item.id
                    }
                    Surface(
                        color = ZikuCardSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, if (equipped) ZikuGold else Color(0xFF6B21A8)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = item.emoji, fontSize = 42.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(item.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(item.durationLabel, color = Color(0xFFD8B4FE), fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onEquipToggle(item, !equipped) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (equipped) Color(0xFF3C1972) else ZikuGold,
                                    contentColor = if (equipped) Color.White else ZikuObsidian
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (equipped) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = ZikuEmerald)
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(if (equipped) "Unequip" else "Equip", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
