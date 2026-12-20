package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AdminAccessContext
import com.example.data.UserPrivate
import com.example.data.ZikuCatalog
import com.example.data.countryFlagFor
import com.example.data.formatIndianCoins
import com.example.ui.components.FramedAvatar
import com.example.ui.components.VipSvipBadgePill
import com.example.ui.components.ZikuStyledBagIcon
import com.example.ui.components.ZikuStyledDressIcon
import com.example.ui.components.ZikuStyledInviteFriendIcon
import com.example.ui.components.ZikuStyledWalletIcon
import com.example.ui.screens.admin.AdminRoleBadgePill
import com.example.ui.theme.ZikuAmber
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta
import com.example.ui.theme.ZikuMidnight
import com.example.ui.theme.ZikuObsidian

enum class ProfileDestination {
    HUB,
    WALLET,
    VIP,
    SVIP,
    LEVEL,
    MEDAL,
    CP_SPACE,
    FAMILY,
    BAG,
    DRESS_STORE,
    INVITE,
    SECURITY,
    SUPPORT,
    ADMIN_PANEL
}

private val ImperialBgTop = Color(0xFF1E093F)
private val ImperialBgMid = Color(0xFF2B0E59)
private val ImperialBgBottom = Color(0xFF15062D)
private val ImperialGlassCard = Color(0xFF27104E)
private val ImperialGlassInner = Color(0xFF341666)
private val ImperialBorderSoft = Color(0x40F6D28B)
private val ChampagneGold = Color(0xFFF6D28B)
private val SoftLavender = Color(0xFFD6C5F4)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    user: UserPrivate,
    adminAccessContext: AdminAccessContext = AdminAccessContext(),
    onNavigate: (ProfileDestination) -> Unit,
    onCopiedToast: (String) -> Unit,
    onRedeemCdKey: (String) -> Unit,
    onUpdateProfile: (displayName: String, country: String, photoUrl: String, gender: String) -> Unit
) {
    val context = LocalContext.current
    var showCdKeyDialog by remember { mutableStateOf(false) }
    var showEditProfileSheet by remember { mutableStateOf(false) }

    val pulseTransition = rememberInfiniteTransition(label = "profile_aurora_pulse")
    val auroraShift by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aurora_shift"
    )

    val bagCount = user.ownedVehicles.size + user.ownedFrames.size + user.ownedThemes.size
    val derivedDiamonds = (user.xp / 2L).coerceAtLeast(0L)
    val xpInCurrentTier = (user.xp % 10_000L).toFloat() / 10_000f
    val xpProgress = xpInCurrentTier.coerceIn(0.08f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ImperialBgTop, ImperialBgMid, ImperialBgBottom)
                )
            )
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Imperial Aurora Hero Identity Passport
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        // Subtle luxury aurora radial glow + orbital arcs
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0x38FFD166),
                                    Color(0x14A855F7),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.88f, size.height * 0.14f),
                                radius = size.width * 0.65f * auroraShift
                            ),
                            center = Offset(size.width * 0.88f, size.height * 0.14f),
                            radius = size.width * 0.65f * auroraShift
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0x3300E5FF),
                                    Color(0x14EC4899),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.14f, size.height * 0.42f),
                                radius = size.width * 0.55f
                            ),
                            center = Offset(size.width * 0.14f, size.height * 0.42f),
                            radius = size.width * 0.55f
                        )
                        drawCircle(
                            color = Color(0x18F6D28B),
                            radius = size.width * 0.52f,
                            center = Offset(size.width * 0.86f, size.height * 0.12f),
                            style = Stroke(width = 1.dp.toPx())
                        )
                        drawCircle(
                            color = Color(0x1238BDF8),
                            radius = size.width * 0.72f,
                            center = Offset(size.width * 0.86f, size.height * 0.12f),
                            style = Stroke(width = 0.8.dp.toPx())
                        )
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Top Branding & Quick Utility Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = Color(0xFF0A2454),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.2.dp, ChampagneGold),
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("profile_brand_logo")
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ziku_party_official_logo),
                                    contentDescription = "Official ZIKU PARTY Logo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "ZIKU PARTY",
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    letterSpacing = 0.8.sp
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(ZikuEmerald)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "IMPERIAL LOUNGE",
                                        color = SoftLavender,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.1.sp
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.08f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .clickable { onNavigate(ProfileDestination.SECURITY) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = "Account Protection",
                                        tint = ZikuEmerald,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Surface(
                                color = Color(0xFF1F183A),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { showEditProfileSheet = true }
                                    .testTag("profile_edit_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Profile",
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Edit",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Identity Passport Glass Card
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF1D153B),
                                        Color(0xFF141029),
                                        Color(0xFF1F122E)
                                    )
                                )
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.BottomCenter,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { showEditProfileSheet = true }
                                        .testTag("profile_avatar_edit_trigger")
                                ) {
                                    FramedAvatar(
                                        photoUrl = user.photoUrl,
                                        displayName = user.displayName,
                                        equippedFrame = if (user.equippedFrame != "NONE") user.equippedFrame else "VIP_1",
                                        size = 78.dp,
                                        animateFrame = true
                                    )
                                    Surface(
                                        color = ChampagneGold,
                                        shape = CircleShape,
                                        border = BorderStroke(1.5.dp, ImperialBgTop),
                                        modifier = Modifier.size(22.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Change Avatar",
                                                tint = ImperialBgTop,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = user.displayName.ifBlank { "Ziku Star" },
                                            color = Color.White,
                                            fontSize = 21.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .weight(1f, fill = false)
                                                .testTag("profile_display_name")
                                        )
                                        Spacer(modifier = Modifier.width(7.dp))
                                        Surface(
                                            color = when (user.gender) {
                                                "FEMALE" -> Color(0xFFEC4899)
                                                "OTHER" -> Color(0xFFA855F7)
                                                else -> Color(0xFF0EA5E9)
                                            },
                                            shape = CircleShape,
                                            modifier = Modifier.size(19.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = when (user.gender) {
                                                        "FEMALE" -> "♀"
                                                        "OTHER" -> "✦"
                                                        else -> "♂"
                                                    },
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            color = Color.White.copy(alpha = 0.08f),
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.14f)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable {
                                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    cm.setPrimaryClip(ClipData.newPlainText("Ziku ID", user.zikuId))
                                                    onCopiedToast("Copied Ziku ID: ${user.zikuId}")
                                                }
                                                .testTag("profile_id_badge")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "ID:${user.zikuId}",
                                                    color = ChampagneGold,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    imageVector = Icons.Default.ContentCopy,
                                                    contentDescription = "Copy ID",
                                                    tint = ChampagneGold.copy(alpha = 0.8f),
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }

                                        Surface(
                                            color = Color.White.copy(alpha = 0.08f),
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier.testTag("profile_country_badge")
                                        ) {
                                            Text(
                                                text = "${countryFlagFor(user.country)} ${user.country.ifBlank { "India" }}",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(7.dp))

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        VipSvipBadgePill(vipLevel = user.vipLevel, svipLevel = user.svipLevel)
                                        AdminRoleBadgePill(
                                            role = adminAccessContext.role,
                                            isPrimarySuperAdmin = adminAccessContext.isPrimarySuperAdmin,
                                            modifier = Modifier.testTag("profile_role_badge")
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Interactive Level & EXP Progress Bar
                            Surface(
                                color = Color(0xFF100C22),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.1f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onNavigate(ProfileDestination.LEVEL) }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Bolt,
                                                contentDescription = null,
                                                tint = ChampagneGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "Level ${user.userLevel}",
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "${formatIndianCoins(user.xp)} EXP",
                                                color = SoftLavender,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        Text(
                                            text = "Perks >",
                                            color = ZikuCyan,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(7.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.White.copy(alpha = 0.08f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(xpProgress)
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(ZikuCyan, ChampagneGold, ZikuMagenta)
                                                    )
                                                )
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Recessed Glass Social Telemetry Strip
                            Surface(
                                color = Color(0xFF0E0A1D),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.08f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    ImperialStatCell(value = user.followingCount, label = "Following")
                                    VerticalHairlineDivider()
                                    ImperialStatCell(value = user.followersCount, label = "Followers")
                                    VerticalHairlineDivider()
                                    ImperialStatCell(value = user.visitorsCount, label = "Visitors")
                                    VerticalHairlineDivider()
                                    ImperialStatCell(value = user.invitedCount, label = "Invites")
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Live Coin & Diamond Vault Bar (Tap to open Wallet)
        item {
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF211B12), Color(0xFF171326), Color(0xFF111A2B))
                        )
                    )
                    .clickable { onNavigate(ProfileDestination.WALLET) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🪙", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Coins",
                                    color = SoftLavender,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(
                                text = formatIndianCoins(user.coins),
                                color = ChampagneGold,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(28.dp)
                                .background(Color.White.copy(alpha = 0.12f))
                        )

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Diamond,
                                    contentDescription = null,
                                    tint = ZikuCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Diamonds",
                                    color = SoftLavender,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(
                                text = formatIndianCoins(derivedDiamonds),
                                color = Color(0xFF7DD3FC),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Surface(
                        color = ChampagneGold,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .testTag("profile_wallet_topup_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ZikuStyledWalletIcon(size = 15.dp)
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Top Up +",
                                color = ImperialBgTop,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        // 3. Royal Crimson-Gold SVIP Privilege Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF5A0A14), Color(0xFF7D1020), Color(0xFF310710))
                        )
                    )
                    .border(1.dp, ChampagneGold.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .clickable { onNavigate(ProfileDestination.SVIP) }
                    .testTag("profile_svip_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("👑", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (user.svipLevel > 0) "SVIP ${user.svipLevel}" else "ROYAL SVIP",
                                color = ChampagneGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onNavigate(ProfileDestination.VIP) }
                            ) {
                                Text(
                                    text = "VIP ${user.vipLevel}/9",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Royal frames, entry rides & priority voice perks",
                            color = Color(0xFFF3D5CE),
                            fontSize = 12.sp
                        )
                    }

                    Surface(
                        color = Color(0xFF1D4ED8),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.8.dp, Color(0xFFE0F2FE)),
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF93C5FD), Color(0xFF1E3A8A), Color(0xFF60A5FA))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "SVIP Shield",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "SVIP",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Authorized Staff Admin Console (Hidden from Normal Users)
        if (adminAccessContext.canAccessAdminPanel) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.5.dp, ZikuGold),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF312E81))
                            )
                        )
                        .clickable { onNavigate(ProfileDestination.ADMIN_PANEL) }
                        .testTag("profile_admin_panel_entry")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ZikuGold.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = "Admin Panel",
                                    tint = ZikuGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Admin Console",
                                    color = ZikuGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "${adminAccessContext.role.displayTitle} • Manage users, coins & rooms",
                                    color = Color(0xFFE2E8F0),
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open Admin Panel",
                            tint = ZikuGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // 5. 4-Tile Signature Bento Dock (Wallet, Dress Store, Bag, Invite)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionOverline(title = "QUICK STUDIO", accentColor = ChampagneGold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BentoQuickTile(
                        title = "Wallet",
                        subtitle = formatIndianCoins(user.coins),
                        icon = Icons.Default.AccountBalanceWallet,
                        gradientColors = listOf(Color(0xFF4C1D95), Color(0xFF7C3AED)),
                        testTag = "profile_menu_wallet",
                        modifier = Modifier.weight(1f),
                        customIconContent = { ZikuStyledWalletIcon(size = 24.dp) },
                        onClick = { onNavigate(ProfileDestination.WALLET) }
                    )
                    BentoQuickTile(
                        title = "Dress",
                        subtitle = "Store",
                        icon = Icons.Default.Checkroom,
                        gradientColors = listOf(Color(0xFF701A75), Color(0xFFBE185D)),
                        testTag = "profile_menu_dress",
                        modifier = Modifier.weight(1f),
                        customIconContent = { ZikuStyledDressIcon(size = 24.dp) },
                        onClick = { onNavigate(ProfileDestination.DRESS_STORE) }
                    )
                    BentoQuickTile(
                        title = "Bag",
                        subtitle = if (bagCount > 0) "$bagCount Items" else "Empty",
                        icon = Icons.Default.Backpack,
                        gradientColors = listOf(Color(0xFF1E3A8A), Color(0xFF4338CA)),
                        testTag = "profile_menu_bag",
                        modifier = Modifier.weight(1f),
                        customIconContent = { ZikuStyledBagIcon(size = 24.dp) },
                        onClick = { onNavigate(ProfileDestination.BAG) }
                    )
                    BentoQuickTile(
                        title = "Invite",
                        subtitle = "Free 🪙",
                        icon = Icons.Default.PersonAdd,
                        gradientColors = listOf(Color(0xFF065F46), Color(0xFF047857)),
                        testTag = "profile_menu_invite",
                        modifier = Modifier.weight(1f),
                        customIconContent = { ZikuStyledInviteFriendIcon(size = 24.dp) },
                        onClick = { onNavigate(ProfileDestination.INVITE) }
                    )
                }
            }
        }

        // 6. 2x2 Social & Glory Showcase Cards (CP Space, Family, Level, Medal)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionOverline(title = "SOCIAL & HONOR", accentColor = ZikuCyan)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FeatureShowcaseCard(
                        title = "CP Space",
                        valueText = user.cpPartnerName.ifBlank { "Find Partner" },
                        badgeText = if (user.cpLevel > 0) "Lv.${user.cpLevel}" else "Pair",
                        icon = Icons.Default.Favorite,
                        accentColor = Color(0xFFF472B6),
                        bgGradient = listOf(Color(0xFF2C122B), Color(0xFF19112A)),
                        testTag = "profile_menu_cp_space",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(ProfileDestination.CP_SPACE) }
                    )
                    FeatureShowcaseCard(
                        title = "Family",
                        valueText = user.familyName.ifBlank { "Join / Create" },
                        badgeText = "Squad",
                        icon = Icons.Default.Groups,
                        accentColor = Color(0xFF60A5FA),
                        bgGradient = listOf(Color(0xFF111D3B), Color(0xFF16112C)),
                        testTag = "profile_menu_family",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(ProfileDestination.FAMILY) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FeatureShowcaseCard(
                        title = "Level",
                        valueText = "Level ${user.userLevel}",
                        badgeText = "${formatIndianCoins(user.xp)} XP",
                        icon = Icons.Default.EmojiEvents,
                        accentColor = ChampagneGold,
                        bgGradient = listOf(Color(0xFF2A1F11), Color(0xFF181228)),
                        testTag = "profile_menu_level",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(ProfileDestination.LEVEL) }
                    )
                    FeatureShowcaseCard(
                        title = "Medal",
                        valueText = if (user.showcaseMedals.isNotEmpty()) "${user.showcaseMedals.size} Equipped" else "${user.ownedMedals.size} Owned",
                        badgeText = "Honor",
                        icon = Icons.Default.MilitaryTech,
                        accentColor = ZikuAmber,
                        bgGradient = listOf(Color(0xFF2C1712), Color(0xFF181129)),
                        testTag = "profile_menu_medal",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(ProfileDestination.MEDAL) }
                    )
                }
            }
        }

        // 7. Imperial Privileges, CD-KEY & Security Glass Dock
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionOverline(title = "PRIVILEGES & GUARD", accentColor = SoftLavender)
                Surface(
                    color = ImperialGlassCard,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, ImperialBorderSoft),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ImperialGlassMenuRow(
                            icon = Icons.Default.Shield,
                            iconTint = Color(0xFFC084FC),
                            iconBg = Color(0xFF2D1B4E),
                            title = "VIP (1 to 9)",
                            subtitle = "Exclusive frames & room privileges",
                            trailingText = if (user.vipLevel > 0) "VIP ${user.vipLevel}" else "Unlock",
                            trailingColor = ChampagneGold,
                            testTag = "profile_menu_vip",
                            onClick = { onNavigate(ProfileDestination.VIP) }
                        )
                        GlassRowDivider()
                        ImperialGlassMenuRow(
                            icon = Icons.Default.ConfirmationNumber,
                            iconTint = Color(0xFFF472B6),
                            iconBg = Color(0xFF3E1632),
                            title = "CD-KEY Gift Vault",
                            subtitle = "Claim official Ziku bonus codes",
                            trailingText = "${user.redeemedCdKeys.size} Used",
                            trailingColor = ZikuCyan,
                            testTag = "profile_menu_cdkey",
                            onClick = { showCdKeyDialog = true }
                        )
                        GlassRowDivider()
                        ImperialGlassMenuRow(
                            icon = Icons.Default.Security,
                            iconTint = ZikuEmerald,
                            iconBg = Color(0xFF0E3028),
                            title = "Security System",
                            subtitle = "PIN lock, 2FA & sign-out controls",
                            trailingText = if (user.securityPinEnabled || user.twoFactorEnabled) "Active" else "Protected",
                            trailingColor = ZikuEmerald,
                            testTag = "profile_menu_security",
                            onClick = { onNavigate(ProfileDestination.SECURITY) }
                        )
                        GlassRowDivider()
                        ImperialGlassMenuRow(
                            icon = Icons.Default.SupportAgent,
                            iconTint = Color(0xFF38BDF8),
                            iconBg = Color(0xFF0F2942),
                            title = "Support & Customer Care",
                            subtitle = "24/7 Official Help & Glitch Report",
                            trailingText = "24/7 Live",
                            trailingColor = Color(0xFF7DD3FC),
                            testTag = "profile_menu_support",
                            onClick = { onNavigate(ProfileDestination.SUPPORT) }
                        )
                    }
                }
            }
        }
    }

    if (showCdKeyDialog) {
        CdKeyRedeemDialog(
            redeemed = user.redeemedCdKeys,
            onDismiss = { showCdKeyDialog = false },
            onRedeem = { code ->
                showCdKeyDialog = false
                onRedeemCdKey(code)
            }
        )
    }

    if (showEditProfileSheet) {
        EditProfileBottomSheet(
            user = user,
            onDismiss = { showEditProfileSheet = false },
            onSave = { name, country, photo, gender ->
                showEditProfileSheet = false
                onUpdateProfile(name, country, photo, gender)
            }
        )
    }
}

@Composable
private fun SectionOverline(title: String, accentColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 16.dp, height = 3.dp)
                .clip(RoundedCornerShape(50))
                .background(accentColor)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            color = accentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.4.sp
        )
    }
}

@Composable
private fun ImperialStatCell(value: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 17.sp
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = label,
            color = SoftLavender,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun VerticalHairlineDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(24.dp)
            .background(Color.White.copy(alpha = 0.1f))
    )
}

@Composable
private fun BentoQuickTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    testTag: String,
    modifier: Modifier = Modifier,
    customIconContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Surface(
        color = ImperialGlassCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.09f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Brush.linearGradient(gradientColors)),
                contentAlignment = Alignment.Center
            ) {
                if (customIconContent != null) {
                    customIconContent()
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = ChampagneGold,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FeatureShowcaseCard(
    title: String,
    valueText: String,
    badgeText: String,
    icon: ImageVector,
    accentColor: Color,
    bgGradient: List<Color>,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(bgGradient))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(accentColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Surface(
                    color = accentColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(0.6.dp, accentColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = badgeText,
                        color = accentColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                color = SoftLavender,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = valueText,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun GlassRowDivider() {
    HorizontalDivider(
        color = Color.White.copy(alpha = 0.07f),
        thickness = 1.dp,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun ImperialGlassMenuRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    trailingText: String,
    trailingColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg)
                .border(0.8.dp, iconTint.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = SoftLavender,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Surface(
            color = trailingColor.copy(alpha = 0.14f),
            shape = RoundedCornerShape(50),
            border = BorderStroke(0.6.dp, trailingColor.copy(alpha = 0.38f))
        ) {
            Text(
                text = trailingText,
                color = trailingColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = SoftLavender.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun CdKeyRedeemDialog(
    redeemed: List<String>,
    onDismiss: () -> Unit,
    onRedeem: (String) -> Unit
) {
    var codeInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZikuMidnight,
        title = { Text("Redeem CD-KEY", color = ZikuGold, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter an official ZIKU PARTY gift key to claim instant bonus coins:",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { if (it.length <= 20) codeInput = it.uppercase() },
                    label = { Text("Enter CD-KEY (e.g. ZIKU2026)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cdkey_input")
                )
                Text("Official Gift Keys (Tap to fill):", color = ZikuCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ZikuCatalog.validCdKeys.keys.take(3).forEach { key ->
                        val alreadyUsed = redeemed.contains(key)
                        Surface(
                            color = if (alreadyUsed) Color.White.copy(alpha = 0.08f) else ZikuMagenta.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (alreadyUsed) Color.Gray else ZikuGold),
                            modifier = Modifier.clickable(enabled = !alreadyUsed) { codeInput = key }
                        ) {
                            Text(
                                text = if (alreadyUsed) "$key ✓" else key,
                                color = if (alreadyUsed) Color.Gray else ZikuGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onRedeem(codeInput) },
                enabled = codeInput.trim().length >= 4,
                colors = ButtonDefaults.buttonColors(containerColor = ZikuGold, contentColor = ZikuObsidian),
                modifier = Modifier.testTag("cdkey_redeem_button")
            ) {
                Text("Redeem Now", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = Color.White) }
        }
    )
}
