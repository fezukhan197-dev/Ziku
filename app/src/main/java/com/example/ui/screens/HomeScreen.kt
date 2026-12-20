package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserPrivate
import com.example.data.VoiceRoom
import com.example.data.ZikuCatalog
import com.example.data.countryFlagFor
import com.example.ui.UiState
import com.example.ui.components.VipSvipBadgePill
import com.example.ui.components.ZikuStyledRoomIcon
import com.example.ui.theme.ZikuAmber
import com.example.ui.theme.ZikuCardElevated
import com.example.ui.theme.ZikuCardSurface
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta
import com.example.ui.theme.ZikuMidnight
import com.example.ui.theme.ZikuObsidian
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    user: UserPrivate?,
    roomsState: UiState<List<VoiceRoom>>,
    openCreateTrigger: Int = 0,
    onJoinRoom: (VoiceRoom) -> Unit,
    onCreateRoom: (title: String, country: String, category: String) -> Unit,
    onOpenDailyTask: () -> Unit = {},
    onProfileSyncPending: () -> Unit = {}
) {
    val lobbyTabs = listOf("Hot", "Chat", "Movie", "My")
    var selectedLobbyTab by remember { mutableStateOf("Hot") }
    var selectedCountry by remember { mutableStateOf("All") }
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showCreateSheet by remember { mutableStateOf(false) }
    var lastHandledTrigger by remember { mutableStateOf(openCreateTrigger) }
    var showJackpotDialog by remember { mutableStateOf(false) }

    if (openCreateTrigger != lastHandledTrigger) {
        lastHandledTrigger = openCreateTrigger
        if (user != null) showCreateSheet = true else onProfileSyncPending()
    }

    val roomsList = (roomsState as? UiState.Success)?.data ?: emptyList()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF290B52),
                        Color(0xFF1A0736),
                        Color(0xFF110424)
                    )
                )
            )
            .widthIn(max = 760.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header: Small Official ZIKU PARTY Logo + Tabs (Hot | Chat | Movie | My) + Search / Trophy / Create +
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFF0A336E),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, ZikuGold),
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("home_header_logo")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ziku_party_official_logo),
                        contentDescription = "ZIKU PARTY Logo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    lobbyTabs.forEach { tab ->
                        val isSel = selectedLobbyTab == tab
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedLobbyTab = tab }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("home_tab_${tab.lowercase()}")
                        ) {
                            Text(
                                text = tab,
                                fontSize = if (isSel) 20.sp else 16.sp,
                                fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (isSel) Color.White else Color(0xFFC4B5FD)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .width(if (isSel) 26.dp else 0.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Brush.horizontalGradient(listOf(Color(0xFFE879F9), ZikuGold)))
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            showSearchBar = !showSearchBar
                            if (!showSearchBar) searchQuery = ""
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF331463))
                            .testTag("home_search_button")
                    ) {
                        Icon(
                            imageVector = if (showSearchBar) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = "Search rooms",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = { showJackpotDialog = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF331463))
                            .testTag("home_jackpot_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Mega Jackpot Leaders",
                            tint = ZikuGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            if (user != null) showCreateSheet = true else onProfileSyncPending()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ZikuGold, ZikuAmber)))
                            .testTag("home_create_room_button")
                    ) {
                        ZikuStyledRoomIcon(size = 24.dp, showPlusBadge = true)
                    }
                }
            }

            AnimatedVisibility(visible = showSearchBar) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search room name, host, ID, or country...") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ZikuCyan) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ZikuGold,
                        unfocusedBorderColor = Color(0xFF5B21B6),
                        focusedContainerColor = Color(0xFF230C47),
                        unfocusedContainerColor = Color(0xFF230C47),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .testTag("home_search_input")
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 86.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // MegaJackpot Ticker Banner with "Go" Button (Screenshot 4)
                item {
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.2.dp, ZikuGold.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF5D0A1B), Color(0xFF8C1427), Color(0xFF4A0A14))
                                )
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = ZikuGold,
                                shape = CircleShape,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("🎰", fontSize = 16.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Top Party win 🪙 105,000 in MegaJackpot",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = ZikuGold,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .clickable {
                                        val topRoom = roomsList.firstOrNull()
                                        if (topRoom != null) {
                                            onJoinRoom(topRoom)
                                        } else if (user != null) {
                                            showCreateSheet = true
                                        } else {
                                            onProfileSyncPending()
                                        }
                                    }
                                    .testTag("home_megajackpot_go_button")
                            ) {
                                Text(
                                    text = "🎮 Go",
                                    color = Color(0xFF3E1800),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Promo Hero Banner featuring Prominent Official ZIKU PARTY Logo
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .height(118.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.5.dp, ZikuGold.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                            .clickable {
                                if (user != null) showCreateSheet = true else onProfileSyncPending()
                            }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_home_banner),
                            contentDescription = "Ziku First Recharge & Voice Party Banner",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF2E1065).copy(alpha = 0.92f),
                                            Color(0xFF581C87).copy(alpha = 0.78f),
                                            Color(0xFF3B0764).copy(alpha = 0.58f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color(0xFF0A336E),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.5.dp, ZikuGold),
                                modifier = Modifier
                                    .size(92.dp)
                                    .testTag("home_prominent_logo")
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ziku_party_official_logo),
                                    contentDescription = "Official ZIKU PARTY Logo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "ZIKU PARTY",
                                    color = ZikuGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 19.sp
                                )
                                Text(
                                    text = "Live 9-Seat Voice Rooms",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "3% First Recharge • Lucky Fruit & Wheel",
                                    color = ZikuCyan,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Country Flags Bar: All + Country Flags + Grid Badge (Screenshot 4)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(ZikuCatalog.countries, key = { it.name }) { c ->
                                val isSelected = selectedCountry == c.name
                                Surface(
                                    color = if (isSelected) Color(0xFF6D28D9) else Color(0xFF28104E),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) ZikuGold else Color(0xFFA855F7).copy(alpha = 0.25f)
                                    ),
                                    modifier = Modifier
                                        .clickable { selectedCountry = c.name }
                                        .testTag("country_chip_${c.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (c.name == "All") {
                                            Text(
                                                text = "All",
                                                color = if (isSelected) Color.White else Color(0xFFD8B4FE),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        } else {
                                            Text(text = c.flag, fontSize = 16.sp)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = c.name,
                                                color = if (isSelected) Color.White else Color(0xFFD8B4FE),
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = Color(0xFF28104E),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(32.dp)
                                .clickable { selectedCountry = "All" }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.GridView,
                                    contentDescription = "Show all countries",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                // 2-Column Square Room Grid (Screenshot 4)
                when (roomsState) {
                    UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = ZikuGold)
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Surface(
                                color = Color(0xFF260E4B),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = roomsState.message,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        val filtered = roomsState.data.filter { room ->
                            val tabMatch = when (selectedLobbyTab) {
                                "Chat" -> room.category.equals("Chat", ignoreCase = true) ||
                                    room.category.equals("Party", ignoreCase = true)
                                "Movie" -> room.category.equals("Music", ignoreCase = true) ||
                                    room.category.equals("Movie", ignoreCase = true)
                                "My" -> user != null && room.hostId == user.userId
                                else -> true
                            }
                            val countryMatch = selectedCountry == "All" ||
                                room.country.equals(selectedCountry, ignoreCase = true)
                            val queryMatch = searchQuery.isBlank() ||
                                room.title.contains(searchQuery, ignoreCase = true) ||
                                room.hostName.contains(searchQuery, ignoreCase = true) ||
                                room.country.contains(searchQuery, ignoreCase = true) ||
                                room.roomCode.contains(searchQuery, ignoreCase = true)
                            tabMatch && countryMatch && queryMatch
                        }

                        if (filtered.isEmpty()) {
                            item {
                                Surface(
                                    color = Color(0xFF260E4B),
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp)
                                        .border(1.dp, Color(0xFFA855F7).copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        ZikuStyledRoomIcon(size = 46.dp)
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "No rooms live in $selectedLobbyTab • $selectedCountry yet",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Tap + above to launch a 12-seat party room!",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFFD8B4FE)
                                        )
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Button(
                                            onClick = {
                                                if (user != null) showCreateSheet = true else onProfileSyncPending()
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ZikuGold,
                                                contentColor = ZikuObsidian
                                            )
                                        ) {
                                            Text("Create Room Now", fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        } else {
                            val pairs = filtered.chunked(2)
                            items(
                                items = pairs,
                                key = { rowRooms -> rowRooms.joinToString("_") { it.id } }
                            ) { pair ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SquarePartyRoomCard(
                                        room = pair[0],
                                        onJoinClick = { onJoinRoom(pair[0]) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (pair.size > 1) {
                                        SquarePartyRoomCard(
                                            room = pair[1],
                                            onJoinClick = { onJoinRoom(pair[1]) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Daily Task Treasure Bag (Bottom-Right, Screenshot 4)
        Surface(
            color = Color(0xFF2D1259),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, ZikuGold),
            shadowElevation = 6.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 14.dp)
                .clickable(onClick = onOpenDailyTask)
                .testTag("home_daily_task_button")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("💰", fontSize = 24.sp)
                Text(
                    text = "Daily Task",
                    color = ZikuGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp
                )
            }
        }
    }

    if (showJackpotDialog) {
        AlertDialog(
            onDismissRequest = { showJackpotDialog = false },
            containerColor = ZikuMidnight,
            title = { Text("MegaJackpot Party Leaders 🏆", color = ZikuGold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (roomsList.isEmpty()) {
                        Text("Create a room to top the party leaderboard!", color = Color.White)
                    } else {
                        roomsList.take(5).forEachIndexed { i, room ->
                            Text(
                                text = "${i + 1}. ${countryFlagFor(room.country)} ${room.title} • ${room.activeCount} live",
                                color = if (i == 0) ZikuGold else Color.White,
                                fontWeight = if (i == 0) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showJackpotDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ZikuGold, contentColor = ZikuObsidian)
                ) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showCreateSheet && user != null) {
        CreateRoomBottomSheet(
            defaultCountry = if (selectedCountry == "All") "India" else selectedCountry,
            onDismiss = { showCreateSheet = false },
            onCreate = { title, country, category ->
                showCreateSheet = false
                onCreateRoom(title, country, category)
            }
        )
    }
}

@Composable
private fun SquarePartyRoomCard(
    room: VoiceRoom,
    onJoinClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val flag = countryFlagFor(room.country)
    val cardPalette = remember(room.roomCode) {
        val palettes = listOf(
            listOf(Color(0xFF5B21B6), Color(0xFF2E1065)),
            listOf(Color(0xFF7E22CE), Color(0xFF3B0764)),
            listOf(Color(0xFF6D28D9), Color(0xFF4C1D95)),
            listOf(Color(0xFF86198F), Color(0xFF4A044E)),
            listOf(Color(0xFF4338CA), Color(0xFF311068))
        )
        palettes[abs(room.roomCode.hashCode()) % palettes.size]
    }

    Surface(
        color = Color(0xFF260E4B),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, Color(0xFFC084FC).copy(alpha = 0.55f)),
        modifier = modifier
            .aspectRatio(0.96f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onJoinClick)
            .testTag("room_card_${room.roomCode}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(cardPalette))
        ) {
            // Center Avatar Letter Emblem
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(2.dp, ZikuGold.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = room.hostName.firstOrNull()?.uppercase() ?: "Z",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // Bottom gradient scrim for readable text
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                        )
                    )
            )

            // Top-Left Live Audio Listener Pill ("||| N")
            Surface(
                color = Color.Black.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ZikuStyledRoomIcon(
                        size = 15.dp,
                        tintOverride = ZikuEmerald
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = room.activeCount.coerceAtLeast(1).toString(),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Top-Right Category Badge
            Surface(
                color = Color.Black.copy(alpha = 0.45f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                Text(
                    text = room.category,
                    color = ZikuGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            // Bottom Info: Flag + Room Title + Host VIP pill
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                if (room.hostVipLevel > 0 || room.hostSvipLevel > 0) {
                    VipSvipBadgePill(
                        vipLevel = room.hostVipLevel,
                        svipLevel = room.hostSvipLevel
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = flag, fontSize = 15.sp)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = room.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateRoomBottomSheet(
    defaultCountry: String,
    onDismiss: () -> Unit,
    onCreate: (title: String, country: String, category: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var country by remember { mutableStateOf(defaultCountry) }
    var category by remember { mutableStateOf("Party") }
    val categories = listOf("Party", "Chat", "Music", "Movie", "Games")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZikuMidnight,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Create 9-Seat Voice Room",
                style = MaterialTheme.typography.titleLarge,
                color = ZikuGold,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 60) title = it },
                label = { Text("Room Title (रूम का नाम)") },
                placeholder = { Text("e.g., Desi Vibes Night") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_room_title_input")
            )

            Spacer(modifier = Modifier.height(14.dp))
            Text("Country", style = MaterialTheme.typography.labelLarge, color = ZikuCyan)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ZikuCatalog.countries.filter { it.name != "All" }.forEach { c ->
                    FilterChip(
                        selected = country == c.name,
                        onClick = { country = c.name },
                        label = { Text("${c.flag} ${c.name}") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Room Vibe", style = MaterialTheme.typography.labelLarge, color = ZikuCyan)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    val finalTitle = title.trim().ifEmpty { "$country Party Lounge" }
                    onCreate(finalTitle, country, category)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ZikuMagenta),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_create_room_button")
            ) {
                Text("Launch Voice Room 🚀", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
