package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LevelPrivilegeItem
import com.example.data.UserPrivate
import com.example.data.ZikuCatalog
import com.example.ui.components.FramedAvatar
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta
import com.example.ui.theme.ZikuMidnight
import com.example.ui.theme.ZikuObsidian
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LevelScreen(
    user: UserPrivate,
    onBack: () -> Unit,
    onGainXpBoost: () -> Unit,
    onClaimMilestone: (Int) -> Unit
) {
    BackHandler { onBack() }
    var showUpgradeInfo by remember { mutableStateOf(false) }
    var selectedSectionModal by remember { mutableStateOf<String?>(null) }
    var showAll100Grid by remember { mutableStateOf(false) }

    val xpPerLevel = 150L
    val currentLevelFloor = (user.userLevel - 1) * xpPerLevel
    val xpIntoLevel = (user.xp - currentLevelFloor).coerceIn(0L, xpPerLevel)
    val xpRemaining = (xpPerLevel - xpIntoLevel).coerceAtLeast(0L)

    val sectionsInOrder = listOf(
        "Level Medal",
        "VIP",
        "Coins",
        "Personal Badge",
        "Vehicle",
        "Avatar Frame",
        "Custom ID"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF170730))
    ) {
        // Royal Purple & Gold Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF210B42))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("subscreen_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "Level & Privileges",
                color = Color(0xFFF3D08E),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onGainXpBoost,
                colors = ButtonDefaults.buttonColors(containerColor = ZikuEmerald, contentColor = ZikuObsidian),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.testTag("level_boost_xp_button")
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text("+10 Lv XP", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.width(6.dp))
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

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Luxury Champagne Gold Header Card (Screenshot 160813)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFE7CA95), Color(0xFFF4DFB4), Color(0xFFBA8C46))
                            )
                        )
                        .border(1.5.dp, Color(0xFFFFEAB8), RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FramedAvatar(
                                    photoUrl = user.photoUrl,
                                    displayName = user.displayName,
                                    equippedFrame = user.equippedFrame,
                                    size = 50.dp,
                                    animateFrame = false
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = user.displayName,
                                        color = Color(0xFF53330A),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 17.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(color = Color(0xFF8C6226), shape = CircleShape) {
                                            Text(
                                                text = "ID",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = user.zikuId,
                                            color = Color(0xFF6B4616),
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "$xpRemaining needed for the next level.",
                                color = Color(0xFF5E3B10),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            LinearProgressIndicator(
                                progress = { (xpIntoLevel.toFloat() / xpPerLevel.toFloat()).coerceIn(0f, 1f) },
                                color = Color(0xFFD97706),
                                trackColor = Color(0xFF785120).copy(alpha = 0.25f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Lv.${user.userLevel}   ${xpIntoLevel}/${xpPerLevel}  (Max 100)",
                                color = Color(0xFF5E3B10),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                color = Color(0xFF9C7133).copy(alpha = 0.72f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .clickable { showUpgradeInfo = true }
                                    .testTag("level_how_to_upgrade")
                            ) {
                                Text(
                                    text = "How to upgrade?",
                                    color = Color(0xFFFFF4DC),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Hexagonal Level Emblem Badge on Right (Screenshot 160813)
                        HexagonalLevelCrest(level = user.userLevel)
                    }
                }
            }

            // 1 Crore Milestone Fast Strip (Preserves every 10th level 1 Crore Coins reward!)
            item {
                Surface(
                    color = Color(0xFF28104F),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "1 Crore Coins Milestones (Lv.10 – Lv.100)",
                                color = ZikuGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                            Surface(
                                color = Color(0xFF332D24),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .clickable { showAll100Grid = !showAll100Grid }
                                    .testTag("level_toggle_full_grid")
                            ) {
                                Text(
                                    text = if (showAll100Grid) "Compact" else "View 1–100",
                                    color = Color(0xFFE7CA95),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val displayLevels = if (showAll100Grid) (1..100).toList() else (10..100 step 10).toList()
                        val rows = displayLevels.chunked(5)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            rows.forEach { rowLvls ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowLvls.forEach { lvl ->
                                        val isMilestone = lvl % 10 == 0
                                        val reached = user.userLevel >= lvl
                                        val claimed = user.claimedMilestones.contains(lvl)
                                        Surface(
                                            color = when {
                                                isMilestone && reached && !claimed -> ZikuMagenta
                                                reached -> Color(0xFF28362B)
                                                else -> Color(0xFF262420)
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(
                                                1.dp,
                                                when {
                                                    isMilestone -> ZikuGold
                                                    reached -> ZikuEmerald
                                                    else -> Color.White.copy(alpha = 0.08f)
                                                }
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable(enabled = isMilestone && reached && !claimed) {
                                                    onClaimMilestone(lvl)
                                                }
                                                .testTag("level_tile_$lvl")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = "Lv.$lvl",
                                                    color = if (reached) Color.White else Color(0xFF9C9386),
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 11.sp
                                                )
                                                Text(
                                                    text = when {
                                                        isMilestone && claimed -> "Claimed ✓"
                                                        isMilestone && reached -> "CLAIM 1Cr"
                                                        isMilestone -> "🎁 1 Cr"
                                                        reached -> "Open"
                                                        else -> "Locked"
                                                    },
                                                    color = when {
                                                        isMilestone -> ZikuGold
                                                        reached -> ZikuEmerald
                                                        else -> Color.Gray
                                                    },
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                    if (rowLvls.size < 5) {
                                        repeat(5 - rowLvls.size) { Spacer(modifier = Modifier.weight(1f)) }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Privilege Sections matching Screenshots 160813, 160820, 160828, 160833
            sectionsInOrder.forEach { sectionName ->
                val sectionItems = ZikuCatalog.levelPrivilegeSections.filter { it.section == sectionName }
                item(key = "section_$sectionName") {
                    LevelPrivilegeSectionBlock(
                        title = sectionName,
                        userLevel = user.userLevel,
                        items = sectionItems,
                        onViewMore = { selectedSectionModal = sectionName }
                    )
                }
            }

            // Bottom Customize Room Theme Banner (Screenshot 160833)
            item {
                Surface(
                    color = Color(0xFF1D1B17),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFF473B27)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🪽 Customize Room Theme 🪽", color = Color(0xFFE7CA95), fontWeight = FontWeight.ExtraBold)
                            Text("Unlocks custom VIP room skin uploading at Level 60+", color = Color(0xFFA8A095), fontSize = 12.sp)
                        }
                        Surface(
                            color = if (user.userLevel >= 60) ZikuEmerald else Color(0xFF332D24),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (user.userLevel >= 60) "Unlocked" else "Lv.60",
                                color = if (user.userLevel >= 60) ZikuObsidian else Color(0xFFE7CA95),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showUpgradeInfo) {
        AlertDialog(
            onDismissRequest = { showUpgradeInfo = false },
            containerColor = ZikuMidnight,
            title = { Text("How to Upgrade Level", color = ZikuGold, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Earn Party XP by sending room gifts, launching Rockets, playing Lucky Fruit / Greedy Wheel / Rocket Crash, or tapping '+10 Lv XP'. Every 10th level rewards 1 Crore Coins!",
                    color = Color.White
                )
            },
            confirmButton = {
                Button(onClick = { showUpgradeInfo = false }) { Text("Got It") }
            }
        )
    }

    selectedSectionModal?.let { sec ->
        val allItems = ZikuCatalog.levelPrivilegeSections.filter { it.section == sec }
        AlertDialog(
            onDismissRequest = { selectedSectionModal = null },
            containerColor = Color(0xFF1A1815),
            title = { Text("🪽 $sec Privileges 🪽", color = Color(0xFFE7CA95), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    allItems.forEach { item ->
                        val unlocked = user.userLevel >= item.minLevel
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${item.emoji} Lv.${item.minLevel} — ${item.title} (${item.subtitle})",
                                color = if (unlocked) ZikuGold else Color.White.copy(alpha = 0.78f),
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (unlocked) "✓" else "Locked",
                                color = if (unlocked) ZikuEmerald else Color.Gray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedSectionModal = null }) {
                    Text("Close", color = ZikuGold)
                }
            }
        )
    }
}

@Composable
private fun HexagonalLevelCrest(level: Int) {
    Box(
        modifier = Modifier.size(94.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val rOuter = size.minDimension * 0.46f
            val hexPath = Path()
            for (i in 0 until 6) {
                val angle = Math.toRadians((60 * i - 30).toDouble())
                val x = cx + (rOuter * cos(angle)).toFloat()
                val y = cy + (rOuter * sin(angle)).toFloat()
                if (i == 0) hexPath.moveTo(x, y) else hexPath.lineTo(x, y)
            }
            hexPath.close()
            drawPath(
                path = hexPath,
                brush = Brush.linearGradient(listOf(Color(0xFF1D2B4E), Color(0xFF0B132B)))
            )
            drawPath(
                path = hexPath,
                brush = Brush.linearGradient(listOf(Color(0xFF7DD3FC), Color(0xFFFDE68A), Color(0xFF60A5FA))),
                style = Stroke(width = 4.dp.toPx())
            )
            drawCircle(
                color = Color(0xFF38BDF8),
                radius = 5.dp.toPx(),
                center = Offset(cx - rOuter * 0.85f, cy)
            )
            drawCircle(
                color = Color(0xFF38BDF8),
                radius = 5.dp.toPx(),
                center = Offset(cx + rOuter * 0.85f, cy)
            )
        }
        Text(
            text = "Lv.$level",
            color = Color(0xFFFFD8A8),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp
        )
    }
}

@Composable
private fun LevelPrivilegeSectionBlock(
    title: String,
    userLevel: Int,
    items: List<LevelPrivilegeItem>,
    onViewMore: () -> Unit
) {
    Surface(
        color = Color(0xFF250E49),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color(0xFF5B21B6)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🪽  $title  🪽",
                color = Color(0xFFF3D59B),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            val rows = items.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { item ->
                            val unlocked = userLevel >= item.minLevel
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF26231F))
                                    .border(
                                        width = if (unlocked) 1.4.dp else 1.dp,
                                        color = if (unlocked) ZikuGold else Color.White.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                            ) {
                                // Top-left Lv pill ribbon
                                Surface(
                                    color = if (unlocked) Color(0xFFB45309) else Color(0xFF5A4B35),
                                    shape = RoundedCornerShape(bottomEnd = 10.dp)
                                ) {
                                    Text(
                                        text = "Lv.${item.minLevel}",
                                        color = Color(0xFFFFEBC2),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 24.dp, bottom = 10.dp, start = 6.dp, end = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(item.accentColor.copy(alpha = 0.2f))
                                            .border(1.2.dp, item.accentColor.copy(alpha = 0.65f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = item.emoji, fontSize = 24.sp)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        repeat(item.stars) {
                                            Text("⭐", fontSize = 9.sp)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.title,
                                        color = if (unlocked) Color(0xFFFDE68A) else Color(0xFFD6CFC4),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.subtitle,
                                        color = if (unlocked) ZikuEmerald else Color(0xFF8C8478),
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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

            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = Color(0xFF332D24),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, Color(0xFF6B5940)),
                modifier = Modifier.clickable(onClick = onViewMore)
            ) {
                Text(
                    text = "View More",
                    color = Color(0xFFE7CA95),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 7.dp)
                )
            }
        }
    }
}
