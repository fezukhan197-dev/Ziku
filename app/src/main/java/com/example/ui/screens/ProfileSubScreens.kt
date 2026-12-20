package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SupportTicket
import com.example.data.UserPrivate
import com.example.data.VipTierSpec
import com.example.data.WalletPackage
import com.example.data.WalletTransaction
import com.example.data.ZikuCatalog
import com.example.data.countryFlagFor
import com.example.data.formatIndianCoins
import com.example.ui.UiState
import com.example.ui.components.FramedAvatar
import com.example.ui.components.VipSvipBadgePill
import com.example.ui.components.ZikuStyledInviteFriendIcon
import com.example.ui.theme.ZikuAmber
import com.example.ui.theme.ZikuCardElevated
import com.example.ui.theme.ZikuCardSurface
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta
import com.example.ui.theme.ZikuMidnight
import com.example.ui.theme.ZikuObsidian
import com.example.ui.theme.ZikuRuby

@Composable
private fun SubScreenTopBar(title: String, onBack: () -> Unit) {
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
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = ZikuGold,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Surface(
            color = Color(0xFF0A336E),
            shape = RoundedCornerShape(9.dp),
            border = BorderStroke(1.dp, ZikuGold),
            modifier = Modifier
                .padding(end = 6.dp)
                .size(30.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ziku_party_official_logo),
                contentDescription = "ZIKU PARTY Logo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun WalletScreen(
    user: UserPrivate,
    transactionsState: UiState<List<WalletTransaction>>,
    onBack: () -> Unit,
    onRechargePackage: (WalletPackage) -> Unit,
    onOpenCustomerService: () -> Unit = {}
) {
    BackHandler { onBack() }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Coin, 1 = Diamond
    var selectedCountry by remember(user.country) {
        mutableStateOf(user.country.ifBlank { "India" })
    }
    var showRecordsDialog by remember { mutableStateOf(false) }
    var showCountryPicker by remember { mutableStateOf(false) }
    var showAgentPacksDialog by remember { mutableStateOf(false) }
    var pendingPackage by remember { mutableStateOf<WalletPackage?>(null) }

    val walletBgTop = Color(0xFF230B47)
    val walletBgBottom = Color(0xFF130628)
    val walletCardBg = Color(0xFF2E1259)
    val walletPillBg = Color(0xFF471E82)
    val walletGold = Color(0xFFE7B84A)

    val txList = (transactionsState as? UiState.Success)?.data ?: emptyList()
    val diamondBalance = (user.xp / 2L).coerceAtLeast(0L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(walletBgTop, walletBgBottom)))
            .testTag("wallet_screen")
    ) {
        // Centered Wallet Top Header matching screenshot
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .testTag("subscreen_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text(
                text = "Wallet",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Coin / Diamond Sub-Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("Coin", "Diamond").forEachIndexed { idx, label ->
                val active = selectedTab == idx
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedTab = idx }
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .testTag(if (idx == 0) "wallet_tab_coin" else "wallet_tab_diamond")
                ) {
                    Text(
                        text = label,
                        color = if (active) Color.White else Color.White.copy(alpha = 0.45f),
                        fontSize = 15.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (active) walletGold else Color.Transparent)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Balance Card
            item {
                Surface(
                    color = walletCardBg,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, Color(0xFF6B21A8)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selectedTab == 0) walletGold else ZikuCyan
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (selectedTab == 0) "★" else "💎",
                                        fontSize = 12.sp,
                                        color = if (selectedTab == 0) Color(0xFF6B4800) else Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (selectedTab == 0) "balance:" else "diamond balance:",
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 14.sp
                                )
                            }

                            Surface(
                                color = walletPillBg,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showRecordsDialog = true }
                                    .testTag("wallet_recharge_records_button")
                            ) {
                                Text(
                                    text = "Recharge records",
                                    color = Color.White.copy(alpha = 0.88f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = if (selectedTab == 0) {
                                "%,d".format(user.coins)
                            } else {
                                "%,d".format(diamondBalance)
                            },
                            color = if (selectedTab == 0) walletGold else ZikuCyan,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (selectedTab == 0) {
                                "${formatIndianCoins(user.coins)} Coins • ID ${user.zikuId}"
                            } else {
                                "Earned from room gifts & party hosting • ID ${user.zikuId}"
                            },
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                // Golden Promo Banner matching screenshot
                item {
                    val starterPkg = ZikuCatalog.walletPackages.first()
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFFD69E2E),
                                        Color(0xFFF6D365),
                                        Color(0xFFE7B84A)
                                    )
                                )
                            )
                            .clickable { pendingPackage = starterPkg }
                            .testTag("wallet_gift_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Recharge ₹100 to receive\n${starterPkg.label} + Gift Pack",
                                    color = Color(0xFF2B1B00),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = 20.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "👑🎁",
                                fontSize = 32.sp
                            )
                        }
                    }
                }

                // Recharge methods + Country flag selector
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recharge methods",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            color = Color(0xFF3A186E),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showCountryPicker = true }
                                .testTag("wallet_country_selector")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Place,
                                    contentDescription = "Select region",
                                    tint = Color.White.copy(alpha = 0.72f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = countryFlagFor(selectedCountry),
                                    fontSize = 17.sp
                                )
                            }
                        }
                    }
                }

                // Ziku Official agent card with "The best discount" ribbon
                item {
                    Surface(
                        color = walletCardBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFF6B21A8)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showAgentPacksDialog = true }
                            .testTag("wallet_official_agent_card")
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                color = Color(0xFFFF4D5A),
                                shape = RoundedCornerShape(bottomStart = 12.dp, topEnd = 14.dp),
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Text(
                                    text = "The best discount",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ziku_party_official_logo),
                                    contentDescription = "Ziku Official Agent",
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, walletGold.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Ziku ",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontStyle = FontStyle.Italic
                                )
                                Text(
                                    text = "Official agent",
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // Centered Consult the customer service link
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(
                            onClick = onOpenCustomerService,
                            modifier = Modifier.testTag("wallet_customer_service_button")
                        ) {
                            Text(
                                text = "Consult the customer service",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Direct Coin Top-Up Packs (below Customer Service link)
                item {
                    Text(
                        text = "Instant Coin Packs ($selectedCountry)",
                        color = walletGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(ZikuCatalog.walletPackages, key = { it.priceInr }) { pkg ->
                    Surface(
                        color = walletCardBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, walletGold.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { pendingPackage = pkg }
                            .testTag("wallet_pack_${pkg.priceInr}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "🪙 ${pkg.label}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = walletGold,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    if (pkg.badge != null) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(color = Color(0xFFFF4D5A), shape = RoundedCornerShape(6.dp)) {
                                            Text(
                                                text = pkg.badge,
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "%,d Coins".format(pkg.coins),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                            }
                            Surface(
                                color = walletGold,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "₹%,d".format(pkg.priceInr),
                                    color = Color(0xFF2B1B00),
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // Diamond Tab content
                item {
                    Surface(
                        color = walletCardBg,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, ZikuCyan.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "How Diamonds Work",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "• Host 12-seat voice rooms and receive Rose, Relationship, Family & Rocket gifts to grow your Diamonds.\n• Official agents & customer care handle verified Diamond settlements.",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                            Button(
                                onClick = onOpenCustomerService,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ZikuCyan,
                                    contentColor = ZikuObsidian
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                            ) {
                                Text("Consult Customer Service", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCountryPicker) {
        AlertDialog(
            onDismissRequest = { showCountryPicker = false },
            containerColor = walletCardBg,
            title = { Text("Select Recharge Region", color = walletGold, fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(
                    modifier = Modifier.height(280.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(ZikuCatalog.countries.filter { it.name != "All" }, key = { it.name }) { option ->
                        val isSelected = option.name.equals(selectedCountry, ignoreCase = true)
                        Surface(
                            color = if (isSelected) walletGold.copy(alpha = 0.2f) else Color(0xFF1A150D),
                            shape = RoundedCornerShape(10.dp),
                            border = if (isSelected) BorderStroke(1.dp, walletGold) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedCountry = option.name
                                    showCountryPicker = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = option.flag, fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "${option.name} (${option.labelHindi})",
                                    color = Color.White,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCountryPicker = false }) {
                    Text("Close", color = walletGold)
                }
            }
        )
    }

    if (showRecordsDialog) {
        AlertDialog(
            onDismissRequest = { showRecordsDialog = false },
            containerColor = walletCardBg,
            title = { Text("Recharge & Coin Records", color = walletGold, fontWeight = FontWeight.Bold) },
            text = {
                if (txList.isEmpty()) {
                    Text(
                        text = "No recharge or coin records found yet.",
                        color = Color.White.copy(alpha = 0.72f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(txList.take(30), key = { it.id }) { tx ->
                            Surface(
                                color = Color(0xFF1A150D),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tx.title,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = tx.txType,
                                            color = Color.White.copy(alpha = 0.55f),
                                            fontSize = 11.sp
                                        )
                                    }
                                    val positive = tx.amountCoins >= 0
                                    Text(
                                        text = (if (positive) "+" else "-") + formatIndianCoins(kotlin.math.abs(tx.amountCoins)),
                                        color = if (positive) ZikuEmerald else ZikuRuby,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRecordsDialog = false }) {
                    Text("Close", color = walletGold)
                }
            }
        )
    }

    if (showAgentPacksDialog) {
        AlertDialog(
            onDismissRequest = { showAgentPacksDialog = false },
            containerColor = walletCardBg,
            title = {
                Text(
                    text = "Ziku Official Agent ($selectedCountry)",
                    color = walletGold,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Verified Ziku Coin Sellers offer the best bonus discounts for ID ${user.zikuId}. Choose an instant coin pack or contact Customer Care for agent top-up:",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp
                    )
                    LazyColumn(
                        modifier = Modifier.height(210.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(ZikuCatalog.walletPackages, key = { it.priceInr }) { pkg ->
                            Surface(
                                color = Color(0xFF1A150D),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, walletGold.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showAgentPacksDialog = false
                                        pendingPackage = pkg
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "🪙 ${pkg.label}",
                                        color = walletGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "₹%,d".format(pkg.priceInr),
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAgentPacksDialog = false
                        onOpenCustomerService()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = walletGold,
                        contentColor = Color(0xFF2B1B00)
                    )
                ) {
                    Text("Contact Support", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAgentPacksDialog = false }) {
                    Text("Close", color = Color.White.copy(alpha = 0.7f))
                }
            }
        )
    }

    pendingPackage?.let { pkg ->
        AlertDialog(
            onDismissRequest = { pendingPackage = null },
            containerColor = walletCardBg,
            title = { Text("Confirm Coin Pack", color = walletGold, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Credit ${pkg.label} (%,d Coins) for ₹%,d to Ziku ID ${user.zikuId}?"
                        .format(pkg.coins, pkg.priceInr),
                    color = Color.White
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingPackage = null
                        onRechargePackage(pkg)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = walletGold,
                        contentColor = Color(0xFF2B1B00)
                    )
                ) {
                    Text("Confirm ₹${pkg.priceInr}", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPackage = null }) {
                    Text("Cancel", color = Color.White.copy(alpha = 0.7f))
                }
            }
        )
    }
}

@Composable
fun VipSvipScreen(
    user: UserPrivate,
    initialTab: Int,
    onBack: () -> Unit,
    onUnlockAndEquip: (VipTierSpec) -> Unit
) {
    BackHandler { onBack() }
    var tab by remember { mutableIntStateOf(initialTab) }
    val tiers = if (tab == 0) ZikuCatalog.vipTiers else ZikuCatalog.svipTiers

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ZikuObsidian)
    ) {
        SubScreenTopBar(title = "VIP (1–9) & SVIP (1–9)", onBack = onBack)

        TabRow(selectedTabIndex = tab, containerColor = ZikuMidnight, contentColor = ZikuGold) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("VIP 1 – 9") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("SVIP 1 – 9") })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.5.dp, ZikuGold.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_vip_banner),
                        contentDescription = "VIP SVIP Royal Crest",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(ZikuObsidian.copy(alpha = 0.88f), Color.Transparent)))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (tab == 0) "ROYAL VIP FRAMES (1–9)" else "DANGEROUS SVIP FRAMES (1–9)",
                            style = MaterialTheme.typography.titleLarge,
                            color = ZikuGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Coins: ${formatIndianCoins(user.coins)} • Equipped: ${user.equippedFrame}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }
            }

            items(tiers, key = { it.code }) { spec ->
                val isUnlocked = if (spec.isSvip) user.svipLevel >= spec.level else user.vipLevel >= spec.level
                val isEquipped = user.equippedFrame == spec.code

                Surface(
                    color = ZikuCardSurface,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.5.dp,
                            Brush.horizontalGradient(listOf(spec.primaryColor, spec.secondaryColor)),
                            RoundedCornerShape(20.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FramedAvatar(
                            photoUrl = user.photoUrl,
                            displayName = user.displayName,
                            equippedFrame = spec.code,
                            size = 56.dp,
                            isSpeaking = isEquipped,
                            animateFrame = isEquipped
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                VipSvipBadgePill(
                                    vipLevel = if (!spec.isSvip) spec.level else 0,
                                    svipLevel = if (spec.isSvip) spec.level else 0
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(spec.title, color = spec.accentColor, fontWeight = FontWeight.ExtraBold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = spec.perkSummary,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onUnlockAndEquip(spec) },
                                enabled = !isEquipped,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isUnlocked) ZikuEmerald else spec.primaryColor,
                                    contentColor = if (isUnlocked) ZikuObsidian else Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("vip_action_${spec.code}")
                            ) {
                                Text(
                                    text = when {
                                        isEquipped -> "Equipped ✓"
                                        isUnlocked -> "Equip Frame"
                                        else -> "Unlock (${formatIndianCoins(spec.unlockCostCoins)})"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InviteFriendScreen(
    user: UserPrivate,
    onBack: () -> Unit,
    onShareInvite: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var rewardInfoTitle by remember { mutableStateOf<String?>(null) }
    var rewardInfoBody by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF180205))
    ) {
        SubScreenTopBar(title = "Invitation Rewards", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Royal Red & Gold Treasure Chest Hero Banner (Screenshot 3)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_invite_chest),
                        contentDescription = "Invite Friends Royal Treasure",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF2B0308).copy(alpha = 0.65f),
                                        Color.Transparent,
                                        Color(0xFF180205)
                                    )
                                )
                            )
                    )

                    // Top floating Lucky Bag ticker pill
                    Surface(
                        color = Color(0xFF5D0812).copy(alpha = 0.9f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .border(1.dp, ZikuGold.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🎁", fontSize = 15.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Invite Friends to Get 1,000,000 Coins!",
                                color = ZikuGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // Bottom title banner overlay
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "INVITE FRIENDS TO GET COINS",
                            color = ZikuGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            // "How to get rewards" Gold-Cornered Dark Crimson Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "How to get rewards",
                        style = MaterialTheme.typography.titleLarge,
                        color = ZikuGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = Color(0xFF280409),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, ZikuGold.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            InviteRewardStepRow(
                                label = "Invite 1 friend",
                                rewardText = "1,000,000",
                                onInfoClick = {
                                    rewardInfoTitle = "Invite 1 Friend"
                                    rewardInfoBody = "Share your referral code ${user.inviteCode}. When a friend joins Ziku Voice Party using your link, you unlock up to 1,000,000 bonus coins!"
                                }
                            )
                            InviteRewardStepRow(
                                label = "Friends do recharge",
                                rewardText = "1,000,000",
                                onInfoClick = {
                                    rewardInfoTitle = "Friend Recharge Bonus"
                                    rewardInfoBody = "Earn up to 1,000,000 bonus coins when your invited friends complete a coin recharge in Wallet."
                                }
                            )
                            InviteRewardStepRow(
                                label = "Friends send gifts",
                                rewardText = "Bonus",
                                onInfoClick = {
                                    rewardInfoTitle = "Gift Commission Bonus"
                                    rewardInfoBody = "Receive extra commission coins whenever your invited friends send gifts or rockets inside voice rooms."
                                }
                            )
                        }
                    }
                }
            }

            // "Invitation Rewards" Share & Code Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Invitation Rewards",
                        style = MaterialTheme.typography.titleLarge,
                        color = ZikuGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = Color(0xFF280409),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, ZikuGold.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Invite friends to get coins",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "◆  Coins to withdraw  ◆",
                                color = ZikuGold.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                color = Color(0xFF470811),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, ZikuGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Referral Code: ${user.inviteCode}",
                                        color = ZikuGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Invited Friends: ${user.invitedCount} • Earned: ${formatIndianCoins(user.invitedCount * 100_000L)}",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Join me on Ziku Voice Party (ज़ीकू वॉइस पार्टी)! Search my ID ${user.zikuId} or use invite code ${user.inviteCode}!"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Invite via"))
                                    onShareInvite()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ZikuGold,
                                    contentColor = Color(0xFF3A040A)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("invite_share_button")
                            ) {
                                ZikuStyledInviteFriendIcon(size = 20.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Invite Friends & Claim Bonus", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (rewardInfoTitle != null && rewardInfoBody != null) {
        AlertDialog(
            onDismissRequest = {
                rewardInfoTitle = null
                rewardInfoBody = null
            },
            containerColor = Color(0xFF2A050A),
            title = { Text(rewardInfoTitle!!, color = ZikuGold, fontWeight = FontWeight.Bold) },
            text = { Text(rewardInfoBody!!, color = Color.White) },
            confirmButton = {
                Button(
                    onClick = {
                        rewardInfoTitle = null
                        rewardInfoBody = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ZikuGold, contentColor = Color(0xFF2A050A))
                ) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun InviteRewardStepRow(
    label: String,
    rewardText: String,
    onInfoClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            modifier = Modifier.weight(1.25f)
        )
        Text(
            text = "Get",
            color = ZikuGold.copy(alpha = 0.8f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Text(
            text = rewardText,
            color = ZikuGold,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            modifier = Modifier.weight(0.95f),
            textAlign = TextAlign.End
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            color = ZikuGold,
            shape = androidx.compose.foundation.shape.CircleShape,
            modifier = Modifier
                .size(26.dp)
                .clickable(onClick = onInfoClick)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "?",
                    color = Color(0xFF280409),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun SecuritySystemScreen(
    user: UserPrivate,
    onBack: () -> Unit,
    onUpdateSecurity: (pinEnabled: Boolean, twoFactorEnabled: Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    BackHandler { onBack() }
    var pinEnabled by remember(user.securityPinEnabled) { mutableStateOf(user.securityPinEnabled) }
    var twoFactor by remember(user.twoFactorEnabled) { mutableStateOf(user.twoFactorEnabled) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ZikuObsidian)
    ) {
        SubScreenTopBar(title = "Security System (सिक्योर)", onBack = onBack)
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(color = ZikuCardSurface, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = ZikuEmerald, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Bound Account Verified", color = Color.White, fontWeight = FontWeight.Bold)
                        Text(user.email.ifBlank { "ZIKU Verified Account" }, style = MaterialTheme.typography.bodyMedium, color = ZikuCyan)
                    }
                }
            }

            Surface(color = ZikuCardSurface, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = ZikuGold)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Wallet & Gift PIN Lock", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Protect high-value coin transfers", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = pinEnabled,
                        onCheckedChange = {
                            pinEnabled = it
                            onUpdateSecurity(pinEnabled, twoFactor)
                        }
                    )
                }
            }

            Surface(color = ZikuCardSurface, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ZikuCyan)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("2-Step Login Guard", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Alert on new device sign-in", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = twoFactor,
                        onCheckedChange = {
                            twoFactor = it
                            onUpdateSecurity(pinEnabled, twoFactor)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(containerColor = ZikuRuby),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("security_sign_out_button")
            ) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CustomerCareScreen(
    user: UserPrivate,
    ticketsState: UiState<List<SupportTicket>>,
    onBack: () -> Unit,
    onSubmitTicket: (subject: String, desc: String, isGlitch: Boolean) -> Unit
) {
    BackHandler { onBack() }
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isGlitch by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ZikuObsidian)
    ) {
        SubScreenTopBar(title = "Support & Customer Care", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(color = ZikuCardSurface, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("24/7 Ziku Customer Care", color = ZikuGold, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Account ID: ${user.zikuId}", color = ZikuCyan, style = MaterialTheme.typography.labelLarge)
                        OutlinedTextField(
                            value = subject,
                            onValueChange = { if (it.length <= 100) subject = it },
                            label = { Text("Issue Subject") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { if (it.length <= 500) description = it },
                            label = { Text("Describe your issue or app glitch") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(checked = isGlitch, onCheckedChange = { isGlitch = it })
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Send Glitch Alert Notification to Inbox", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        }
                        Button(
                            onClick = {
                                if (subject.trim().length >= 2 && description.trim().length >= 5) {
                                    onSubmitTicket(subject, description, isGlitch)
                                    subject = ""
                                    description = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ZikuMagenta),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Submit to Customer Care")
                        }
                    }
                }
            }

            val tickets = (ticketsState as? UiState.Success)?.data ?: emptyList()
            if (tickets.isNotEmpty()) {
                item {
                    Text("Your Support Tickets", color = ZikuCyan, style = MaterialTheme.typography.titleMedium)
                }
                items(tickets, key = { it.id }) { t ->
                    Surface(color = ZikuCardSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(t.subject, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(t.status, color = ZikuEmerald, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(t.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
