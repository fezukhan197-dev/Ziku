package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import com.example.ui.components.ZikuStyledRocketIcon
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FamilyGroup
import com.example.data.RocketRewardCard
import com.example.data.RocketTierSpec
import com.example.data.UserPrivate
import com.example.data.VoiceRoom
import com.example.data.ZikuCatalog
import com.example.data.formatIndianCoins
import com.example.ui.UiState
import com.example.ui.theme.ZikuAmber
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta
import com.example.ui.theme.ZikuMidnight
import com.example.ui.theme.ZikuObsidian
import com.example.ui.theme.ZikuRuby
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun FamilyScreen(
    user: UserPrivate,
    familiesState: UiState<List<FamilyGroup>>,
    onBack: () -> Unit,
    onCreateFamily: (name: String, motto: String) -> Unit,
    onJoinFamily: (FamilyGroup) -> Unit
) {
    BackHandler { onBack() }

    var selectedMainTab by remember { mutableIntStateOf(0) } // 0=This Week, 1=Last Week, 2=Rewards
    var selectedRole by remember { mutableStateOf("Leader") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var remainingSeconds by remember { mutableLongStateOf((2L * 86400L) + (13L * 3600L) + (20L * 60L) + 41L) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            remainingSeconds = if (remainingSeconds > 0L) remainingSeconds - 1L else (2L * 86400L) + 49200L
        }
    }

    val days = (remainingSeconds / 86400L).toInt()
    val hours = ((remainingSeconds % 86400L) / 3600L).toInt()
    val mins = ((remainingSeconds % 3600L) / 60L).toInt()
    val secs = (remainingSeconds % 60L).toInt()

    val liveFamilies = (familiesState as? UiState.Success)?.data ?: emptyList()
    val topDisplayName = liveFamilies.firstOrNull()?.name
        ?: ZikuCatalog.seededTopFamilies.first().name

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF170730))
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 94.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Golden Statue Hall Header (Screenshots 160919 & 160927)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF5A4015), Color(0xFF8C6622), Color(0xFF281C08), Color(0xFF100B05))
                            )
                        )
                ) {
                    // Subtle golden sanctuary arches & twin statues silhouette
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x88FFD700), Color.Transparent),
                                center = Offset(w * 0.5f, h * 0.45f),
                                radius = w * 0.48f
                            ),
                            center = Offset(w * 0.5f, h * 0.45f),
                            radius = w * 0.48f
                        )
                        // Golden temple pillars
                        drawRect(
                            color = Color(0x33FFD700),
                            topLeft = Offset(w * 0.08f, 0f),
                            size = Size(w * 0.10f, h * 0.85f)
                        )
                        drawRect(
                            color = Color(0x33FFD700),
                            topLeft = Offset(w * 0.82f, 0f),
                            size = Size(w * 0.10f, h * 0.85f)
                        )
                    }

                    // Top Navigation Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.35f))
                                .testTag("family_back_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }

                        if (user.familyName.isNotBlank()) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = "🛡️ My Family: ${user.familyName}",
                                    color = ZikuGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { showRulesDialog = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.35f))
                                .testTag("family_rules_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.HelpOutline,
                                contentDescription = "Family Rules",
                                tint = Color.White
                            )
                        }
                    }

                    // Center Lion-Wing Crest Pedestal (Top 1 Family)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFFFFE066), Color(0xFFD97706), Color(0xFF92400E)))
                                )
                                .border(3.dp, Color(0xFFFFF3B0), RoundedCornerShape(26.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("👑", fontSize = 36.sp)
                                Text(
                                    text = "BEST",
                                    color = Color(0xFF451A03),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "FAMILY",
                                    color = Color(0xFF7C2D12),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = Color(0xFF7C2D12),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.5.dp, ZikuGold)
                        ) {
                            Text(
                                text = topDisplayName,
                                color = Color(0xFFFFF8E1),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = Color(0xFF53330C),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "Top 1",
                                color = Color(0xFFFDE68A),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 28.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // 3 Golden-Crimson Pill Tabs: This Week / Last Week / Rewards
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("This Week", "Last Week", "Rewards").forEachIndexed { idx, label ->
                        val selected = selectedMainTab == idx
                        Surface(
                            color = if (selected) Color(0xFF991B1B) else Color(0xFF3E240B),
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.2.dp,
                                color = if (selected) ZikuGold else Color(0xFFB48332)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clickable { selectedMainTab = idx }
                                .testTag("family_tab_${label.lowercase().replace(" ", "_")}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    color = if (selected) Color(0xFFFFF8E1) else Color(0xFFE7D3B0),
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (selectedMainTab == 0 || selectedMainTab == 1) {
                // Countdown Row
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedMainTab == 0) "Countdown" else "Cycle Ended • Next",
                            color = Color(0xFFE5D4B3),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        CountdownTile(String.format(Locale.US, "%02d", days))
                        Text(" Days ", color = Color(0xFFE5D4B3), fontSize = 12.sp)
                        CountdownTile(String.format(Locale.US, "%02d", hours))
                        Text(" : ", color = ZikuGold, fontWeight = FontWeight.Bold)
                        CountdownTile(String.format(Locale.US, "%02d", mins))
                        Text(" : ", color = ZikuGold, fontWeight = FontWeight.Bold)
                        CountdownTile(String.format(Locale.US, "%02d", secs))
                    }
                }

                // Live Firestore Families (if created by users)
                if (liveFamilies.isNotEmpty()) {
                    item {
                        Text(
                            text = "LIVE ZIKU FAMILIES",
                            color = ZikuGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                        )
                    }
                    itemsIndexed(liveFamilies, key = { _, f -> f.id }) { idx, family ->
                        val isMember = family.memberUids.contains(user.userId) || user.familyId == family.id
                        val isLeader = family.leaderUid == user.userId
                        LiveFamilyRowCard(
                            rank = idx + 1,
                            family = family,
                            isMember = isMember,
                            isLeader = isLeader,
                            onJoin = { onJoinFamily(family) }
                        )
                    }
                }

                // Ranked Top Showcase Cards (TOP1 / TOP2 / TOP3) matching Screenshot 160919
                item {
                    Text(
                        text = if (selectedMainTab == 0) "WEEKLY HALL OF FAME" else "LAST WEEK CHAMPIONS",
                        color = Color(0xFFD6B982),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                    )
                }

                val showcaseList = if (selectedMainTab == 1) {
                    ZikuCatalog.seededTopFamilies.reversed().mapIndexed { i, item ->
                        item.copy(rank = i + 1)
                    }
                } else {
                    ZikuCatalog.seededTopFamilies
                }

                items(showcaseList, key = { "${selectedMainTab}_${it.rank}_${it.name}" }) { showcase ->
                    val bgGradient = when (showcase.rank) {
                        1 -> listOf(Color(0xFF5A1E08), Color(0xFF3E1305))
                        2 -> listOf(Color(0xFF3A0F52), Color(0xFF220733))
                        else -> listOf(Color(0xFF0E294D), Color(0xFF07162C))
                    }
                    val borderClr = when (showcase.rank) {
                        1 -> ZikuGold
                        2 -> Color(0xFFC084FC)
                        else -> Color(0xFF60A5FA)
                    }
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.4.dp, borderClr),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(bgGradient))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TOP${showcase.rank}",
                                color = ZikuGold,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                modifier = Modifier.width(58.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(showcase.crestColor.copy(alpha = 0.22f))
                                    .border(1.5.dp, showcase.crestColor, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(showcase.badgeEmoji, fontSize = 24.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = showcase.name,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Groups,
                                        contentDescription = null,
                                        tint = ZikuGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = showcase.members.toString(),
                                        color = Color(0xFFD6D3D1),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("🪙", fontSize = 20.sp)
                                Text(
                                    text = showcase.scoreText,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            } else {
                // Rewards Tab (Screenshot 160927)
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            color = Color(0xFF8C1D13),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.5.dp, ZikuGold)
                        ) {
                            Text(
                                text = "Top1 Family",
                                color = Color(0xFFFFF8E1),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                modifier = Modifier.padding(horizontal = 28.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Role Filter Pills: Leader / Top1 / Top2 / Top3 / Member
                item {
                    val roles = listOf("Leader", "Top1", "Top2", "Top3", "Member")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        roles.forEach { role ->
                            val active = selectedRole == role
                            Surface(
                                color = if (active) Color(0xFF9A1B12) else Color(0xFF3E290F),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (active) ZikuGold else Color(0xFF8F6B2D)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clickable { selectedRole = role }
                                    .testTag("family_role_${role.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = role,
                                        color = if (active) Color.White else Color(0xFFE7D3B0),
                                        fontSize = 12.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                val roleRewards = ZikuCatalog.familyRoleRewards[selectedRole] ?: emptyList()
                val rewardRows = roleRewards.chunked(3)
                items(rewardRows) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { reward ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = Color(0xFF28190A),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.5.dp, ZikuGold),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(108.dp)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        Surface(
                                            color = Color(0xFFB4831D),
                                            shape = RoundedCornerShape(bottomEnd = 10.dp),
                                            modifier = Modifier.align(Alignment.TopStart)
                                        ) {
                                            Text(
                                                text = reward.duration,
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier.align(Alignment.Center),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(reward.emoji, fontSize = 36.sp)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                    repeat(reward.stars) {
                                        Icon(
                                            Icons.Default.Star,
                                            contentDescription = null,
                                            tint = ZikuGold,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = reward.title,
                                    color = Color(0xFFFAF3E0),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Bottom Ornate Frame Action Bar ("Create For SVIP4")
        Surface(
            color = Color(0xFF1F160B),
            border = BorderStroke(2.dp, ZikuGold),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = Color(0xFF525866),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(2.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .height(48.dp)
                        .clickable { showCreateDialog = true }
                        .testTag("family_create_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (user.svipLevel >= 4) "Create Family (SVIP4 Unlocked)" else "Create For SVIP4",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var nameInput by remember { mutableStateOf("") }
        var mottoInput by remember { mutableStateOf("United We Party on Ziku!") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = ZikuMidnight,
            title = {
                Text("Create Ziku Family", color = ZikuGold, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (user.svipLevel >= 4) {
                            "SVIP4+ verified! Create your official Ziku Family and climb the Weekly Ranking."
                        } else {
                            "Preview access enabled: Create your Family squad now (SVIP4 unlocks exclusive Leader Aura perks)."
                        },
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 40) nameInput = it },
                        label = { Text("Family Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("family_name_input")
                    )
                    OutlinedTextField(
                        value = mottoInput,
                        onValueChange = { if (it.length <= 120) mottoInput = it },
                        label = { Text("Family Motto") },
                        maxLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("family_motto_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameInput.trim().length >= 2) {
                            onCreateFamily(nameInput, mottoInput)
                            showCreateDialog = false
                        }
                    },
                    enabled = nameInput.trim().length >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = ZikuGold, contentColor = ZikuObsidian),
                    modifier = Modifier.testTag("family_create_confirm_button")
                ) {
                    Text("Create Family", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }

    if (showRulesDialog) {
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            containerColor = ZikuMidnight,
            title = { Text("Family Weekly Rules", color = ZikuGold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "• Every gift sent in Ziku Voice Rooms adds to your Family's Weekly Score.",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                    Text(
                        "• TOP 1 Family Leader & top contributors win 7D Crown Frames, RGB Room Name, and Palace Room Themes.",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                    Text(
                        "• Tap Join on any active live Family to team up immediately.",
                        color = ZikuCyan,
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showRulesDialog = false }) {
                    Text("Got it", color = ZikuGold)
                }
            }
        )
    }
}

@Composable
private fun CountdownTile(text: String) {
    Surface(
        color = Color(0xFF2B2012),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, Color(0xFF8C6622))
    ) {
        Text(
            text = text,
            color = Color(0xFFFFF8E1),
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun LiveFamilyRowCard(
    rank: Int,
    family: FamilyGroup,
    isMember: Boolean,
    isLeader: Boolean,
    onJoin: () -> Unit
) {
    Surface(
        color = Color(0xFF23170A),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, if (isMember) ZikuEmerald else ZikuGold.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#$rank",
                color = ZikuGold,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                modifier = Modifier.width(34.dp)
            )
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ZikuGold.copy(alpha = 0.16f))
                    .border(1.dp, ZikuGold, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🛡️", fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = family.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${family.memberCount} members • Leader: ${family.leaderName}",
                    color = Color(0xFFD6D3D1),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Score: ${formatIndianCoins(family.weeklyScoreCoins)}",
                    color = ZikuGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (isMember) {
                Surface(
                    color = ZikuEmerald.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, ZikuEmerald)
                ) {
                    Text(
                        text = if (isLeader) "Leader" else "Joined ✓",
                        color = ZikuEmerald,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            } else {
                Button(
                    onClick = onJoin,
                    colors = ButtonDefaults.buttonColors(containerColor = ZikuGold, contentColor = ZikuObsidian),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("family_join_${family.id}")
                ) {
                    Text("Join", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RocketEventBottomSheet(
    user: UserPrivate,
    room: VoiceRoom,
    onDismiss: () -> Unit,
    onFuelRocket: (tierSpec: RocketTierSpec, boostPercent: Int, coinCost: Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTierLevel by remember(room.rocketTier) { mutableIntStateOf(room.rocketTier.coerceIn(1, 3)) }
    var selectedRewardTab by remember { mutableIntStateOf(0) } // 0=TOP1, 1=TOP2, 2=TOP3, 3=In Room
    var showRulesDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var resetSeconds by remember { mutableLongStateOf((13L * 3600L) + (18L * 60L) + 42L) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            resetSeconds = if (resetSeconds > 0L) resetSeconds - 1L else 48000L
        }
    }

    val activeTier = remember(selectedTierLevel) {
        ZikuCatalog.rocketEventTiers.firstOrNull { it.tierLevel == selectedTierLevel }
            ?: ZikuCatalog.rocketEventTiers.first()
    }
    val heatPct = room.rocketHeat.coerceIn(0L, 100L).toInt()
    val stepCost = (activeTier.fuelTargetCoins / 4L).coerceAtLeast(100_000L)
    val fullCost = activeTier.fuelTargetCoins

    val infiniteTransition = rememberInfiniteTransition(label = "rocketFloat")
    val hoverY by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hoverY"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0A0F2C),
        contentColor = Color.White,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0D1438), Color(0xFF15124A), Color(0xFF090C24))
                    )
                )
                .padding(bottom = 16.dp)
        ) {
            // Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = room.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "ID:${room.roomCode} • ${activeTier.title}",
                        color = ZikuCyan,
                        fontSize = 11.sp
                    )
                }

                Surface(
                    color = Color(0xFF1E293B),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "🪙 ${formatIndianCoins(user.coins)}",
                        color = ZikuGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .testTag("rocket_event_close")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            // Center Cosmic Stage: Left Tier Selector + Center Detailed Rocket + Right Fuel Tube
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .padding(horizontal = 12.dp)
            ) {
                // Radial cosmic glow + launchpad ring
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.52f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                activeTier.primaryColor.copy(alpha = 0.32f * glowPulse),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = size.width * 0.42f
                        ),
                        center = Offset(cx, cy),
                        radius = size.width * 0.42f
                    )
                    // Sci-fi thruster launchpad oval
                    drawOval(
                        brush = Brush.horizontalGradient(
                            listOf(activeTier.secondaryColor.copy(alpha = 0.25f), activeTier.primaryColor.copy(alpha = 0.7f), activeTier.secondaryColor.copy(alpha = 0.25f))
                        ),
                        topLeft = Offset(cx - 115.dp.toPx(), size.height * 0.76f),
                        size = Size(230.dp.toPx(), 46.dp.toPx())
                    )
                    drawOval(
                        color = ZikuCyan.copy(alpha = 0.85f),
                        topLeft = Offset(cx - 96.dp.toPx(), size.height * 0.78f),
                        size = Size(192.dp.toPx(), 32.dp.toPx()),
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }

                // Left Vertical Tier Rail: Lv.3, Lv.2, Lv.1 (Matching Screenshots 161116/21/29)
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ZikuCatalog.rocketEventTiers.sortedByDescending { it.tierLevel }.forEach { tier ->
                        val isSelected = tier.tierLevel == selectedTierLevel
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) tier.primaryColor.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.28f)
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) ZikuCyan else Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedTierLevel = tier.tierLevel }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("rocket_tier_${tier.tierLevel}")
                        ) {
                            MiniRocketGlyph(primary = tier.primaryColor, secondary = tier.secondaryColor)
                            Spacer(modifier = Modifier.height(2.dp))
                            Surface(
                                color = if (isSelected) ZikuCyan else Color(0xFF1E1B4B),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "Lv.${tier.tierLevel}",
                                    color = if (isSelected) ZikuObsidian else Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formatIndianCoins(tier.fuelTargetCoins),
                                color = ZikuGold,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Center Hero Multi-Thruster Rocket
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = hoverY.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DetailedRocketIllustration(
                        primary = activeTier.primaryColor,
                        secondary = activeTier.secondaryColor,
                        glowPulse = glowPulse,
                        modifier = Modifier.size(160.dp, 210.dp)
                    )
                }

                // Right Vertical Glass Fuel Tube
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(176.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0F172A).copy(alpha = 0.85f))
                            .border(1.5.dp, Color(0xFF94A3B8), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        val fillFraction = (heatPct / 100f).coerceIn(0.04f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(fillFraction)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(ZikuCyan, activeTier.primaryColor)
                                    )
                                )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = Color(0xFF0891B2),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFF67E8F9))
                    ) {
                        Text(
                            text = "${heatPct}%",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // History Button + Reset Countdown + Rules Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { showHistoryDialog = true },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4F46E5))
                        .border(1.dp, Color(0xFFA5B4FC), CircleShape)
                        .testTag("rocket_event_history")
                ) {
                    Icon(Icons.Default.Description, contentDescription = "Rocket Log", tint = Color.White, modifier = Modifier.size(18.dp))
                }

                val h = (resetSeconds / 3600L).toInt()
                val m = ((resetSeconds % 3600L) / 60L).toInt()
                val s = (resetSeconds % 60L).toInt()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Reset countdown: ",
                        color = Color(0xFFCBD5E1),
                        fontSize = 12.sp
                    )
                    CountdownDarkTile(String.format(Locale.US, "%02d", h))
                    Text(" : ", color = Color.White, fontWeight = FontWeight.Bold)
                    CountdownDarkTile(String.format(Locale.US, "%02d", m))
                    Text(" : ", color = Color.White, fontWeight = FontWeight.Bold)
                    CountdownDarkTile(String.format(Locale.US, "%02d", s))
                }

                IconButton(
                    onClick = { showRulesDialog = true },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4F46E5))
                        .border(1.dp, Color(0xFFA5B4FC), CircleShape)
                        .testTag("rocket_event_rules")
                ) {
                    Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Rocket Rules", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            // Interactive Fuel & Launch Action Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onFuelRocket(activeTier, 25, stepCost) },
                    border = BorderStroke(1.5.dp, ZikuCyan),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("rocket_fuel_25_button")
                ) {
                    Text(
                        text = "Fuel +25% (${formatIndianCoins(stepCost)})",
                        color = ZikuCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
                Button(
                    onClick = { onFuelRocket(activeTier, 100, fullCost) },
                    colors = ButtonDefaults.buttonColors(containerColor = activeTier.primaryColor),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("rocket_launch_100_button")
                ) {
                    ZikuStyledRocketIcon(size = 18.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Launch (${formatIndianCoins(fullCost)})",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }

            // Bottom Neon Cyber Rewards Panel
            Surface(
                color = Color(0xFF1A1464),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                border = BorderStroke(1.5.dp, Color(0xFF38BDF8)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = Color(0xFF2563EB),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.5.dp, Color(0xFF67E8F9))
                    ) {
                        Text(
                            text = "Rewards",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 5.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Tabs: TOP1 / TOP2 / TOP3 / In Room
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf("TOP1", "TOP2", "TOP3", "In Room").forEachIndexed { idx, label ->
                            val selected = selectedRewardTab == idx
                            Surface(
                                color = if (selected) Color(0xFF4F46E5) else Color.Transparent,
                                shape = RoundedCornerShape(50),
                                border = if (selected) BorderStroke(1.dp, ZikuCyan) else null,
                                modifier = Modifier
                                    .clickable { selectedRewardTab = idx }
                                    .testTag("rocket_reward_tab_$idx")
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) Color.White else Color(0xFFCBD5E1),
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val cards = when (selectedRewardTab) {
                        0 -> activeTier.top1Rewards
                        1 -> activeTier.top2Rewards
                        2 -> activeTier.top3Rewards
                        else -> activeTier.inRoomRewards
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(cards, key = { "${activeTier.tierLevel}_${selectedRewardTab}_${it.title}_${it.valueText}" }) { card ->
                            RocketRewardItemCard(card = card)
                        }
                    }
                }
            }
        }
    }

    if (showRulesDialog) {
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            containerColor = ZikuMidnight,
            title = { Text("Rocket Event Rules", color = ZikuGold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "• Switch between Lv.1 Sapphire, Lv.2 Nebula, and Lv.3 Inferno Rockets on the left rail.",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                    Text(
                        "• Reach 100% Fuel to trigger a Giant Rocket Launch across the entire Voice Room and earn instant TOP1 Coin + XP drops.",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showRulesDialog = false }) {
                    Text("Close", color = ZikuCyan)
                }
            }
        )
    }

    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            containerColor = ZikuMidnight,
            title = { Text("Room Rocket Log", color = ZikuCyan, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Room: ${room.title} (ID: ${room.roomCode})",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        "Active Rocket Tier: Lv.${activeTier.tierLevel} (${activeTier.title})",
                        color = ZikuGold,
                        fontSize = 13.sp
                    )
                    Text(
                        "Current Fuel Level: $heatPct% — Top1 Prize: ${activeTier.top1Rewards.getOrNull(1)?.valueText ?: "Coins"} Coins",
                        color = ZikuEmerald,
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showHistoryDialog = false }) {
                    Text("OK", color = ZikuCyan)
                }
            }
        )
    }
}

@Composable
private fun CountdownDarkTile(text: String) {
    Surface(
        color = Color(0xFF1E293B),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, Color(0xFF475569))
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun RocketRewardItemCard(card: RocketRewardCard) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(84.dp)
    ) {
        Surface(
            color = Color(0xFF1E1B70),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, Color(0xFF38BDF8)),
            modifier = Modifier.size(82.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(card.emoji, fontSize = 34.sp)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
            repeat(card.stars.coerceIn(1, 5)) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = ZikuGold,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
        Text(
            text = card.title,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (card.valueText == "Ride" || card.valueText == "Avatar") card.durationText else card.valueText,
            color = ZikuGold,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun MiniRocketGlyph(primary: Color, secondary: Color) {
    Canvas(modifier = Modifier.size(28.dp, 32.dp)) {
        val w = size.width
        val h = size.height
        val body = Path().apply {
            moveTo(w * 0.5f, h * 0.05f)
            quadraticTo(w * 0.85f, h * 0.4f, w * 0.72f, h * 0.76f)
            lineTo(w * 0.28f, h * 0.76f)
            quadraticTo(w * 0.15f, h * 0.4f, w * 0.5f, h * 0.05f)
            close()
        }
        drawPath(body, brush = Brush.verticalGradient(listOf(secondary, primary)))
        drawCircle(
            color = Color(0xFFE0F2FE),
            radius = w * 0.14f,
            center = Offset(w * 0.5f, h * 0.42f)
        )
        // Fins
        val leftFin = Path().apply {
            moveTo(w * 0.25f, h * 0.55f)
            lineTo(w * 0.05f, h * 0.82f)
            lineTo(w * 0.30f, h * 0.76f)
            close()
        }
        val rightFin = Path().apply {
            moveTo(w * 0.75f, h * 0.55f)
            lineTo(w * 0.95f, h * 0.82f)
            lineTo(w * 0.70f, h * 0.76f)
            close()
        }
        drawPath(leftFin, color = primary)
        drawPath(rightFin, color = primary)
    }
}

@Composable
private fun DetailedRocketIllustration(
    primary: Color,
    secondary: Color,
    glowPulse: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Exhaust plasma jets (3 thrusters)
        val flameColor = secondary.copy(alpha = 0.8f * glowPulse)
        drawOval(
            brush = Brush.verticalGradient(listOf(Color.White, flameColor, Color.Transparent)),
            topLeft = Offset(w * 0.43f, h * 0.78f),
            size = Size(w * 0.14f, h * 0.20f)
        )
        drawOval(
            brush = Brush.verticalGradient(listOf(Color.White, flameColor, Color.Transparent)),
            topLeft = Offset(w * 0.20f, h * 0.76f),
            size = Size(w * 0.10f, h * 0.16f)
        )
        drawOval(
            brush = Brush.verticalGradient(listOf(Color.White, flameColor, Color.Transparent)),
            topLeft = Offset(w * 0.70f, h * 0.76f),
            size = Size(w * 0.10f, h * 0.16f)
        )

        // Side wings
        val leftWing = Path().apply {
            moveTo(w * 0.28f, h * 0.42f)
            lineTo(w * 0.04f, h * 0.72f)
            lineTo(w * 0.24f, h * 0.72f)
            close()
        }
        val rightWing = Path().apply {
            moveTo(w * 0.72f, h * 0.42f)
            lineTo(w * 0.96f, h * 0.72f)
            lineTo(w * 0.76f, h * 0.72f)
            close()
        }
        drawPath(leftWing, brush = Brush.linearGradient(listOf(primary, secondary)))
        drawPath(rightWing, brush = Brush.linearGradient(listOf(primary, secondary)))

        // Side booster pods
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFE2E8F0), primary)),
            topLeft = Offset(w * 0.17f, h * 0.56f),
            size = Size(w * 0.14f, h * 0.22f),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFE2E8F0), primary)),
            topLeft = Offset(w * 0.69f, h * 0.56f),
            size = Size(w * 0.14f, h * 0.22f),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
        )

        // Main Fuselage
        val fuselage = Path().apply {
            moveTo(w * 0.50f, h * 0.04f)
            quadraticTo(w * 0.80f, h * 0.26f, w * 0.72f, h * 0.75f)
            lineTo(w * 0.28f, h * 0.75f)
            quadraticTo(w * 0.20f, h * 0.26f, w * 0.50f, h * 0.04f)
            close()
        }
        drawPath(
            fuselage,
            brush = Brush.horizontalGradient(listOf(primary, Color(0xFFF8FAFC), secondary))
        )
        drawPath(
            fuselage,
            color = Color.White.copy(alpha = 0.55f),
            style = Stroke(width = 2.dp.toPx())
        )

        // Cockpit window
        drawOval(
            brush = Brush.radialGradient(listOf(Color(0xFFBAE6FD), Color(0xFF1D4ED8), Color(0xFF0F172A))),
            topLeft = Offset(w * 0.40f, h * 0.26f),
            size = Size(w * 0.20f, h * 0.20f)
        )
        drawOval(
            color = ZikuCyan,
            topLeft = Offset(w * 0.40f, h * 0.26f),
            size = Size(w * 0.20f, h * 0.20f),
            style = Stroke(width = 2.5.dp.toPx())
        )

        // Nose cone highlight
        drawCircle(
            color = Color.White.copy(alpha = 0.65f),
            radius = w * 0.03f,
            center = Offset(w * 0.50f, h * 0.14f)
        )
    }
}
