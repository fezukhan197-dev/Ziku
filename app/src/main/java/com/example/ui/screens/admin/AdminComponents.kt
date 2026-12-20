package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountStatus
import com.example.data.AdminDataMode
import com.example.data.AdminRole
import com.example.data.PermissionStatus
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
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AdminRoleBadgePill(
    role: AdminRole,
    isPrimarySuperAdmin: Boolean = false,
    modifier: Modifier = Modifier
) {
    val label = if (isPrimarySuperAdmin && role == AdminRole.SUPER_ADMIN) {
        "PRIMARY SUPER ADMIN"
    } else {
        role.badgeLabel
    }
    val tint = role.badgeColor
    Surface(
        color = tint.copy(alpha = 0.16f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.7f)),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = tint,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun AccountStatusPill(
    status: AccountStatus,
    permissionStatus: PermissionStatus? = null
) {
    val isSuspended = status == AccountStatus.SUSPENDED || permissionStatus == PermissionStatus.SUSPENDED
    val color = if (isSuspended) ZikuRuby else ZikuEmerald
    val text = when {
        status == AccountStatus.SUSPENDED -> "SUSPENDED"
        permissionStatus == PermissionStatus.SUSPENDED -> "PERM SUSPENDED"
        else -> "ACTIVE"
    }
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, color.copy(alpha = 0.65f))
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun DemoVsLiveBanner(
    dataMode: AdminDataMode,
    isDemoRolePreviewActive: Boolean,
    effectiveRole: AdminRole,
    onSwitchToLive: () -> Unit
) {
    val isDemo = dataMode == AdminDataMode.DEMO_SANDBOX
    val bgColor = if (isDemo) ZikuAmber.copy(alpha = 0.16f) else ZikuEmerald.copy(alpha = 0.12f)
    val borderColor = if (isDemo) ZikuAmber else ZikuEmerald.copy(alpha = 0.65f)
    val accent = if (isDemo) ZikuAmber else ZikuEmerald

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_mode_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isDemo) Icons.Default.Science else Icons.Default.VerifiedUser,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isDemo) {
                            if (isDemoRolePreviewActive) {
                                "DEMO SANDBOX • Previewing ${effectiveRole.displayTitle}"
                            } else {
                                "DEMO SANDBOX MODE (Simulated Coins Only)"
                            }
                        } else {
                            "LIVE FIREBASE PRODUCTION MODE"
                        },
                        color = accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (isDemo) {
                            "Includes Sample User ID 123456 & demo staff. Real Firebase balances are untouched."
                        } else {
                            "Connected to Firestore RBAC rules & real transactional audit logs."
                        },
                        color = ZikuTextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
            if (isDemo) {
                TextButton(
                    onClick = onSwitchToLive,
                    modifier = Modifier.testTag("admin_banner_switch_live_button")
                ) {
                    Text("Go Live", color = ZikuGold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun AdminStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ZikuCardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    color = ZikuTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                color = ZikuTextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = accentColor,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AdminUserSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "Search by User ID (e.g. 123456) or Username",
    testTag: String = "admin_user_search_input"
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = { Text(placeholder, color = ZikuTextSecondary, fontSize = 13.sp) },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = "Search", tint = ZikuCyan)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear search", tint = ZikuTextSecondary)
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = ZikuTextPrimary,
            unfocusedTextColor = ZikuTextPrimary,
            focusedBorderColor = ZikuCyan,
            unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
            focusedContainerColor = ZikuCardSurface,
            unfocusedContainerColor = ZikuCardSurface
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
fun AdminSectionHeader(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Default.AdminPanelSettings,
    accent: Color = ZikuGold
) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(ZikuCardElevated, ZikuCardSurface)
                )
            )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, color = ZikuTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, color = ZikuTextSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun AdminConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val accent = if (isDestructive) ZikuRuby else ZikuGold
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZikuMidnight,
        icon = {
            Icon(
                imageVector = Icons.Default.WarningAmber,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(title, color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        },
        text = {
            Text(message, color = ZikuTextPrimary, fontSize = 14.sp)
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = if (isDestructive) Color.White else ZikuObsidian
                ),
                modifier = Modifier.testTag("admin_confirm_dialog_yes")
            ) {
                Text(confirmLabel, fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("admin_confirm_dialog_cancel")
            ) {
                Text("Cancel", color = ZikuTextSecondary, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

fun formatAdminTimestamp(ts: Timestamp?): String {
    if (ts == null) return "Just now"
    val fmt = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    return fmt.format(ts.toDate())
}
