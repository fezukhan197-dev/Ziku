package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.MedalScope
import com.example.data.MedalSpec
import com.example.data.PublicProfile
import com.example.data.UserPrivate
import com.example.data.ZikuCatalog
import com.example.ui.UiState
import com.example.ui.components.FramedAvatar
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMidnight
import com.example.ui.theme.ZikuObsidian

@Composable
fun MedalScreen(
    user: UserPrivate,
    onBack: () -> Unit,
    onToggleMedal: (MedalSpec) -> Unit
) {
    BackHandler { onBack() }
    var topTab by remember { mutableIntStateOf(0) } // 0 = Medal, 1 = Room Medal
    var medalSubTab by remember { mutableIntStateOf(0) } // 0 = Achievements, 1 = Activities, 2 = gift
    var roomSubTab by remember { mutableIntStateOf(0) } // 0 = Achievement, 1 = Activity
    var showRulesDialog by remember { mutableStateOf(false) }

    val activeScope = when {
        topTab == 0 && medalSubTab == 0 -> MedalScope.PERSONAL_ACHIEVEMENT
        topTab == 0 && medalSubTab == 1 -> MedalScope.PERSONAL_ACTIVITY
        topTab == 0 -> MedalScope.PERSONAL_GIFT
        topTab == 1 && roomSubTab == 0 -> MedalScope.ROOM_ACHIEVEMENT
        else -> MedalScope.ROOM_ACTIVITY
    }

    val medalsList = remember(activeScope) {
        ZikuCatalog.medals.filter { it.scope == activeScope }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF4C1D95), Color(0xFF270B52), Color(0xFF14062B))
                )
            )
    ) {
        // Header (Screenshots 160842..160857)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("subscreen_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "Medal",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = Color.White.copy(alpha = 0.16f),
                shape = CircleShape,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                modifier = Modifier
                    .size(30.dp)
                    .clickable { showRulesDialog = true }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("?", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Top Tabs: Medal | Room Medal
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MedalTopTab("Medal", topTab == 0, "medal_tab_personal") { topTab = 0 }
            Spacer(modifier = Modifier.width(36.dp))
            MedalTopTab("Room Medal", topTab == 1, "medal_tab_room") { topTab = 1 }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 10 Showcase + Slots (2 rows of 5)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (row in 0..1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (col in 0..4) {
                        val slotIdx = (row * 5) + col
                        val equippedId = user.showcaseMedals.getOrNull(slotIdx)
                        val equippedMedal = ZikuCatalog.medals.firstOrNull { it.id == equippedId }
                        Surface(
                            color = if (equippedMedal != null) equippedMedal.accentColor.copy(alpha = 0.25f) else Color(0xFF2D105B),
                            shape = CircleShape,
                            border = BorderStroke(
                                1.5.dp,
                                if (equippedMedal != null) ZikuGold else Color(0xFFA855F7).copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .size(54.dp)
                                .clickable(enabled = equippedMedal != null) {
                                    equippedMedal?.let(onToggleMedal)
                                }
                                .testTag("medal_slot_$slotIdx")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (equippedMedal != null) {
                                    Text(text = equippedMedal.emoji, fontSize = 24.sp)
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Empty Medal Slot",
                                        tint = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Obtained Medal(s): ${user.ownedMedals.size}  ",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Check >",
                color = ZikuGold,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.clickable { showRulesDialog = true }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Sub-tabs row
        if (topTab == 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MedalSubTab("Achievements", medalSubTab == 0) { medalSubTab = 0 }
                MedalSubTab("Activities", medalSubTab == 1) { medalSubTab = 1 }
                MedalSubTab("gift", medalSubTab == 2) { medalSubTab = 2 }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 42.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MedalSubTab("Achievement", roomSubTab == 0) { roomSubTab = 0 }
                MedalSubTab("Activity", roomSubTab == 1) { roomSubTab = 1 }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 3-Column Medal Grid
        val rows = medalsList.chunked(3)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(rows.indices.toList()) { rowIdx ->
                val rowItems = rows[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { medal ->
                        val owned = user.ownedMedals.contains(medal.id)
                        val equipped = user.showcaseMedals.contains(medal.id)
                        Surface(
                            color = Color(0xFF2E125E),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                width = if (equipped) 2.dp else 1.dp,
                                color = if (equipped) ZikuGold else Color(0xFF7E22CE)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onToggleMedal(medal) }
                                .testTag("medal_card_${medal.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (owned) medal.accentColor.copy(alpha = 0.28f)
                                            else Color(0xFF1E293B).copy(alpha = 0.65f)
                                        )
                                        .border(1.5.dp, if (owned) ZikuGold else Color(0xFF64748B), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = medal.emoji, fontSize = 30.sp)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    repeat(medal.stars) { Text("⭐", fontSize = 9.sp) }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = medal.title,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = when {
                                        equipped -> "Equipped ✓"
                                        owned -> "Tap to Equip"
                                        else -> "Tap to Unlock"
                                    },
                                    color = when {
                                        equipped -> ZikuEmerald
                                        owned -> ZikuGold
                                        else -> Color(0xFF93C5FD)
                                    },
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    if (rowItems.size < 3) {
                        repeat(3 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }
    }

    if (showRulesDialog) {
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            containerColor = ZikuMidnight,
            title = { Text("Ziku Medal Hall", color = ZikuGold, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Tap any Medal card to unlock & display it inside your 10 Medal Shelf slots. Earned: ${user.ownedMedals.size} Medals • Displayed: ${user.showcaseMedals.size}/10.",
                    color = Color.White
                )
            },
            confirmButton = {
                Button(onClick = { showRulesDialog = false }) { Text("Got It") }
            }
        )
    }
}

@Composable
private fun MedalTopTab(label: String, selected: Boolean, tag: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.55f),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 17.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(18.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (selected) ZikuGold else Color.Transparent)
        )
    }
}

@Composable
private fun MedalSubTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.5f),
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(14.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (selected) ZikuGold else Color.Transparent)
        )
    }
}

@Composable
fun CpSpaceScreen(
    user: UserPrivate,
    searchableProfilesState: UiState<List<PublicProfile>>,
    onBack: () -> Unit,
    onBindPartner: (PublicProfile) -> Unit,
    onUpgradeCpLevel: () -> Unit,
    onUnbindPartner: () -> Unit
) {
    BackHandler { onBack() }
    var ribbonTab by remember { mutableIntStateOf(1) } // 0 = Commemoration, 1 = Level Privilege, 2 = Rules
    var showPartnerPicker by remember { mutableStateOf(false) }
    var showNewsDialog by remember { mutableStateOf(false) }

    val hasPartner = user.cpPartnerUid.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF3E0A9E))
    ) {
        // Lavender-Pink Romantic Arch Header (Screenshot 160911)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF7C3AED), Color(0xFFD946EF), Color(0xFFFBCFE8))
                    )
                )
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0xFFEC4899),
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, Color.White),
                        modifier = Modifier
                            .size(34.dp)
                            .clickable(onClick = onBack)
                            .testTag("subscreen_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(
                        text = "CP Space",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = Color(0xFF0A336E),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, ZikuGold),
                        modifier = Modifier.size(28.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ziku_party_official_logo),
                            contentDescription = "ZIKU PARTY Logo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Twin Avatars + Pink Crystal Heart Lv.X
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        FramedAvatar(
                            photoUrl = user.photoUrl,
                            displayName = user.displayName,
                            equippedFrame = user.equippedFrame,
                            size = 64.dp,
                            animateFrame = false
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = user.displayName,
                            color = Color(0xFF4A044E),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Crystal Heart Level Emblem
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            color = Color(0xFFEC4899),
                            shape = CircleShape,
                            border = BorderStroke(2.dp, Color(0xFFFDE68A)),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("💖", fontSize = 18.sp)
                                    Text(
                                        text = "Lv ${user.cpLevel}",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            color = if (hasPartner) Color(0xFFFDF2F8) else Color.White.copy(alpha = 0.85f),
                            shape = CircleShape,
                            border = BorderStroke(2.dp, Color(0xFFEC4899)),
                            modifier = Modifier
                                .size(68.dp)
                                .clickable { showPartnerPicker = true }
                                .testTag("cp_partner_slot")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (hasPartner) {
                                    Text(
                                        text = user.cpPartnerName.take(1).uppercase(),
                                        color = Color(0xFFBE185D),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 24.sp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add CP Partner",
                                        tint = Color(0xFFEC4899),
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (hasPartner) user.cpPartnerName else "You don't have a CP yet",
                            color = Color(0xFF4A044E),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.clickable { showNewsDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = Color(0xFF9333EA), modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("NEWS", color = Color(0xFF7E22CE), fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (hasPartner && user.cpLevel < 4) {
                            Button(
                                onClick = onUpgradeCpLevel,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDB2777)),
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("cp_bless_button")
                            ) {
                                Text("Bless +1 Lv (100K)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        } else if (!hasPartner) {
                            Button(
                                onClick = { showPartnerPicker = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDB2777)),
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("cp_invite_button")
                            ) {
                                Text("Bind CP Partner", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 3 Ribbon Tabs: Commemoration | Level Privilege | Rules
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF581C87))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Commemoration", "Level Privilege", "Rules").forEachIndexed { idx, label ->
                Surface(
                    color = if (ribbonTab == idx) Color(0xFFEC4899) else Color(0xFF7E22CE),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, if (ribbonTab == idx) ZikuGold else Color(0xFFE879F9)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { ribbonTab = idx }
                        .testTag("cp_tab_$idx")
                ) {
                    Text(
                        text = label,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                    )
                }
            }
        }

        // Purple Luxury Content Pane
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF4C1D95), Color(0xFF2E1065)))),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (ribbonTab) {
                0 -> {
                    item {
                        Surface(
                            color = Color(0xFF5B21B6),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.5.dp, ZikuGold.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("💑", fontSize = 42.sp)
                                Text(
                                    text = if (hasPartner) "${user.displayName} ❤ ${user.cpPartnerName}" else "No CP Memorial Bound Yet",
                                    color = ZikuGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = if (hasPartner) "Partner Ziku ID: ${user.cpPartnerZikuId} • Current CP Level: Lv.${user.cpLevel}" else "Tap the '+' Heart Slot above to search and bind your partner by Ziku ID!",
                                    color = Color.White.copy(alpha = 0.85f),
                                    textAlign = TextAlign.Center,
                                    fontSize = 13.sp
                                )
                                if (hasPartner) {
                                    OutlinedButton(onClick = onUnbindPartner, border = BorderStroke(1.dp, Color(0xFFF472B6))) {
                                        Text("Unbind CP", color = Color(0xFFF472B6))
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    // Lv.1 .. Lv.4 Hearts Progress Row
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (lv in 1..4) {
                                val unlocked = user.cpLevel >= lv
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Surface(
                                        color = if (unlocked) Color(0xFFEC4899) else Color(0xFF6B21A8),
                                        shape = CircleShape,
                                        border = BorderStroke(1.5.dp, if (unlocked) ZikuGold else Color(0xFFF472B6)),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("Lv.$lv", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 6 Gold-Bordered CP Privilege Cards (Screenshot 160911)
                    val rows = ZikuCatalog.cpPrivileges.chunked(3)
                    items(rows.indices.toList()) { rowIdx ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rows[rowIdx].forEach { priv ->
                                Surface(
                                    color = Color(0xFF4C1D95),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.5.dp, ZikuGold),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(52.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(priv.accentColor.copy(alpha = 0.25f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(priv.emoji, fontSize = 28.sp)
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = priv.title,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    item {
                        Surface(
                            color = Color(0xFF5B21B6),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("CP Space Rules", color = ZikuGold, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                Text("1. Bind with any friend using their Ziku ID to unlock Lv.1 CP Space + 2 exclusive CP Medals.", color = Color.White, fontSize = 13.sp)
                                Text("2. Send CP Blessings or Gifts to level up from Lv.1 to Lv.4 and activate Room Profile Panels & Mic Position Emojis.", color = Color.White, fontSize = 13.sp)
                                Text("3. Both partners display the glowing Crystal Heart inside voice party rooms.", color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPartnerPicker) {
        val candidates = (searchableProfilesState as? UiState.Success)?.data
            ?.filter { it.userId != user.userId }
            ?: emptyList()
        var query by remember { mutableStateOf("") }
        val filtered = remember(candidates, query) {
            val q = query.trim().lowercase()
            if (q.isEmpty()) candidates else candidates.filter {
                it.zikuId.contains(q) || it.displayName.lowercase().contains(q)
            }
        }
        AlertDialog(
            onDismissRequest = { showPartnerPicker = false },
            containerColor = ZikuMidnight,
            title = { Text("Select CP Partner by Ziku ID", color = ZikuGold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Enter ID or Name") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (filtered.isEmpty()) {
                        Text("No other registered players found yet. Ask a friend to sign in with Google ID!", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
                    } else {
                        LazyColumn(modifier = Modifier.height(190.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(filtered.take(20), key = { it.userId }) { p ->
                                Surface(
                                    color = ZikuObsidian,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showPartnerPicker = false
                                            onBindPartner(p)
                                        }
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
                                        Text("Bind 💖", color = Color(0xFFF472B6), fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPartnerPicker = false }) { Text("Close", color = Color.White) }
            }
        )
    }

    if (showNewsDialog) {
        AlertDialog(
            onDismissRequest = { showNewsDialog = false },
            containerColor = ZikuMidnight,
            title = { Text("CP Space News", color = ZikuGold, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (hasPartner) "You are bound with ${user.cpPartnerName} (ID: ${user.cpPartnerZikuId}) at Lv.${user.cpLevel}!"
                    else "Invite any friend on ZIKU PARTY to form a CP bond and unlock couple medals & room themes.",
                    color = Color.White
                )
            },
            confirmButton = {
                Button(onClick = { showNewsDialog = false }) { Text("OK") }
            }
        )
    }
}
