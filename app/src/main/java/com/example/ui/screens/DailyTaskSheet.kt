package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyTaskDaySpec
import com.example.data.UserPrivate
import com.example.data.ZikuCatalog
import com.example.data.formatIndianCoins
import com.example.ui.theme.ZikuAmber
import com.example.ui.theme.ZikuCardElevated
import com.example.ui.theme.ZikuCardSurface
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta
import com.example.ui.theme.ZikuMidnight
import com.example.ui.theme.ZikuObsidian

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyTaskBottomSheet(
    user: UserPrivate,
    onDismiss: () -> Unit,
    onClaimDailyTask: () -> Unit,
    onOpenLevelRewards: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val todayEpochDay = remember { System.currentTimeMillis() / 86_400_000L }
    val claimedDays = user.dailyTaskClaimedDays
    val nextDayNumber = (claimedDays.size + 1).coerceAtMost(7)
    val allSevenDone = claimedDays.size >= 7
    val canClaimToday = !allSevenDone && todayEpochDay > user.dailyTaskLastClaimEpochDay
    val nextSpec = ZikuCatalog.dailyTaskSchedule[nextDayNumber - 1]

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ZikuMidnight,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "7-Day Daily Tasks 💰",
                        style = MaterialTheme.typography.titleLarge,
                        color = ZikuGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Balance: ${formatIndianCoins(user.coins)} Coins",
                        style = MaterialTheme.typography.labelMedium,
                        color = ZikuCyan
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ZikuCardSurface)
                        .testTag("daily_task_close_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close Daily Tasks", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // New User Welcome Bonus Banner: 100M Coins ONCE per ID
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, ZikuGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF3B0764), Color(0xFF1E1B4B), Color(0xFF064E3B))
                        )
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🎁", fontSize = 30.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "New User Free Bonus: 100M Coins",
                            color = ZikuGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "10 Crore starter coins credited once per Ziku ID",
                            color = Color.White.copy(alpha = 0.84f),
                            fontSize = 11.sp
                        )
                    }
                    Surface(
                        color = ZikuEmerald.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ZikuEmerald)
                    ) {
                        Text(
                            text = if (user.welcomeBonusClaimed || user.coins > 0L) "Claimed ✓" else "Active",
                            color = ZikuEmerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Daily Check-In Rewards (${claimedDays.size}/7 Claimed)",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Row 1: Days 1..4
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ZikuCatalog.dailyTaskSchedule.take(4).forEach { spec ->
                    DailyTaskDayCard(
                        spec = spec,
                        isClaimed = claimedDays.contains(spec.day) || spec.day <= claimedDays.size,
                        isReadyNow = canClaimToday && spec.day == nextDayNumber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Row 2: Days 5..7
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ZikuCatalog.dailyTaskSchedule.drop(4).forEach { spec ->
                    DailyTaskDayCard(
                        spec = spec,
                        isClaimed = claimedDays.contains(spec.day) || spec.day <= claimedDays.size,
                        isReadyNow = canClaimToday && spec.day == nextDayNumber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onClaimDailyTask,
                enabled = canClaimToday,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ZikuGold,
                    contentColor = ZikuObsidian,
                    disabledContainerColor = ZikuCardElevated,
                    disabledContentColor = Color.White.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("daily_task_claim_button")
            ) {
                Text(
                    text = when {
                        allSevenDone -> "7 Days Completed 🎉"
                        canClaimToday -> "Claim Day ${nextSpec.day} (${nextSpec.label} Coins)"
                        else -> "Come Back Tomorrow ✓"
                    },
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onOpenLevelRewards()
                },
                border = BorderStroke(1.dp, ZikuCyan.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("daily_task_open_level_button")
            ) {
                Text(
                    text = "Open Level Rewards (Lv.1–100)",
                    color = ZikuCyan,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun DailyTaskDayCard(
    spec: DailyTaskDaySpec,
    isClaimed: Boolean,
    isReadyNow: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isClaimed -> Color(0xFF064E3B).copy(alpha = 0.55f)
        isReadyNow -> Color(0xFF4C1D95)
        else -> ZikuCardSurface
    }
    val borderColor = when {
        isClaimed -> ZikuEmerald
        isReadyNow -> ZikuGold
        else -> Color.White.copy(alpha = 0.14f)
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .border(if (isReadyNow) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .testTag("daily_task_day_${spec.day}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Day ${spec.day}",
                color = if (isReadyNow) ZikuGold else Color.White.copy(alpha = 0.85f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = spec.emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = spec.label,
                color = if (spec.coins >= 1_000_000L) ZikuGold else ZikuAmber,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            when {
                isClaimed -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Claimed",
                        tint = ZikuEmerald,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Claimed", color = ZikuEmerald, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                isReadyNow -> Text(
                    text = "READY!",
                    color = ZikuMagenta,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black
                )
                else -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = Color.White.copy(alpha = 0.45f),
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Wait", color = Color.White.copy(alpha = 0.5f), fontSize = 9.sp)
                }
            }
        }
    }
}
