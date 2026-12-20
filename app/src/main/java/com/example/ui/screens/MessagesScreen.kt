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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DirectChat
import com.example.data.DirectMessage
import com.example.data.PublicProfile
import com.example.data.UserNotification
import com.example.data.UserPrivate
import com.example.ui.UiState
import com.example.ui.components.FramedAvatar
import com.example.ui.components.VipSvipBadgePill
import com.example.ui.components.ZikuStyledMessageIcon
import com.example.ui.theme.ZikuAmber
import com.example.ui.theme.ZikuCardElevated
import com.example.ui.theme.ZikuCardSurface
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta
import com.example.ui.theme.ZikuMidnight
import com.example.ui.theme.ZikuObsidian
import com.example.ui.theme.ZikuRuby

@Composable
fun MessagesScreen(
    currentUser: UserPrivate,
    searchableProfilesState: UiState<List<PublicProfile>>,
    directChatsState: UiState<List<DirectChat>>,
    notificationsState: UiState<List<UserNotification>>,
    selectedChatId: String?,
    directMessagesState: UiState<List<DirectMessage>>,
    onOpenChat: (String?) -> Unit,
    onStartChatWithProfile: (PublicProfile) -> Unit,
    onSendDirectMessage: (DirectChat, String) -> Unit,
    onMarkNotifRead: (String) -> Unit,
    onReportGlitch: (subject: String, desc: String) -> Unit
) {
    val activeChat = remember(selectedChatId, directChatsState) {
        val list = (directChatsState as? UiState.Success)?.data ?: emptyList()
        list.firstOrNull { it.id == selectedChatId }
    }

    if (selectedChatId != null && activeChat != null) {
        DirectChatDetailScreen(
            currentUser = currentUser,
            chat = activeChat,
            messagesState = directMessagesState,
            onBack = { onOpenChat(null) },
            onSend = { text -> onSendDirectMessage(activeChat, text) }
        )
        return
    }

    var searchIdQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showGlitchDialog by remember { mutableStateOf(false) }

    val notifications = (notificationsState as? UiState.Success)?.data ?: emptyList()
    val unreadCount = notifications.count { it.unread }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ZikuObsidian)
            .widthIn(max = 720.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = Color(0xFF0A336E),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ZikuGold),
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("messages_brand_logo")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ziku_party_official_logo),
                        contentDescription = "ZIKU PARTY Logo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Messages & Alerts",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Search by Ziku ID or check Glitch Notifications",
                        style = MaterialTheme.typography.labelSmall,
                        color = ZikuCyan
                    )
                }
            }
            Button(
                onClick = { showGlitchDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = ZikuCardElevated),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.testTag("messages_report_glitch_button")
            ) {
                Icon(Icons.Default.BugReport, contentDescription = null, tint = ZikuAmber, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Glitch Alert", fontSize = 11.sp, color = ZikuGold)
            }
        }

        // Search User by Ziku ID Bar
        OutlinedTextField(
            value = searchIdQuery,
            onValueChange = { searchIdQuery = it },
            placeholder = { Text("Search user by Ziku ID (e.g. ${currentUser.zikuId}) or name...") },
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ZikuMagenta) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ZikuMagenta,
                unfocusedBorderColor = ZikuCardElevated,
                focusedContainerColor = ZikuCardSurface,
                unfocusedContainerColor = ZikuCardSurface,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("message_id_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Show matching user directory results when searching by ID
        if (searchIdQuery.isNotBlank()) {
            val profiles = (searchableProfilesState as? UiState.Success)?.data ?: emptyList()
            val matches = profiles.filter {
                it.userId != currentUser.userId && (
                    it.zikuId.contains(searchIdQuery.trim(), ignoreCase = true) ||
                        it.displayName.contains(searchIdQuery.trim(), ignoreCase = true)
                    )
            }
            Surface(
                color = ZikuCardSurface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .border(1.dp, ZikuCyan.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "ID Search Results (${matches.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = ZikuCyan
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (matches.isEmpty()) {
                        Text(
                            text = "No user found for ID \"$searchIdQuery\". Share your ID (${currentUser.zikuId}) with friends!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        matches.take(6).forEach { profile ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onStartChatWithProfile(profile) }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FramedAvatar(
                                        photoUrl = profile.photoUrl,
                                        displayName = profile.displayName,
                                        equippedFrame = profile.equippedFrame,
                                        size = 40.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(profile.displayName, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text("ID: ${profile.zikuId} • Lv.${profile.userLevel}", style = MaterialTheme.typography.labelSmall, color = ZikuGold)
                                    }
                                }
                                Surface(color = ZikuMagenta, shape = RoundedCornerShape(10.dp)) {
                                    Text(
                                        text = "Message",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tabs: Chats vs Glitch & System Notifications
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = ZikuMidnight,
            contentColor = ZikuMagenta,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = ZikuMagenta
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Direct Chats") },
                icon = { ZikuStyledMessageIcon(selected = selectedTab == 0, size = 20.dp) },
                modifier = Modifier.testTag("messages_tab_chats")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(if (unreadCount > 0) "Glitch & Notices ($unreadCount)" else "Glitch & Notices") },
                icon = { Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("messages_tab_notices")
            )
        }

        if (selectedTab == 0) {
            DirectChatsListPane(
                currentUser = currentUser,
                directChatsState = directChatsState,
                searchableProfilesState = searchableProfilesState,
                onOpenChat = { onOpenChat(it.id) },
                onStartChatWithProfile = onStartChatWithProfile
            )
        } else {
            NotificationsListPane(
                notificationsState = notificationsState,
                onMarkRead = onMarkNotifRead,
                onReportGlitchClick = { showGlitchDialog = true }
            )
        }
    }

    if (showGlitchDialog) {
        ReportGlitchDialog(
            onDismiss = { showGlitchDialog = false },
            onSubmit = { subj, desc ->
                showGlitchDialog = false
                onReportGlitch(subj, desc)
                selectedTab = 1
            }
        )
    }
}

@Composable
private fun DirectChatsListPane(
    currentUser: UserPrivate,
    directChatsState: UiState<List<DirectChat>>,
    searchableProfilesState: UiState<List<PublicProfile>>,
    onOpenChat: (DirectChat) -> Unit,
    onStartChatWithProfile: (PublicProfile) -> Unit
) {
    when (directChatsState) {
        UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = ZikuMagenta)
        }
        is UiState.Error -> Text(directChatsState.message, color = ZikuRuby, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val chats = directChatsState.data
            val otherUsers = ((searchableProfilesState as? UiState.Success)?.data ?: emptyList())
                .filter { it.userId != currentUser.userId }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (chats.isEmpty()) {
                    item {
                        Surface(
                            color = ZikuCardSurface,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ZikuStyledMessageIcon(selected = true, size = 38.dp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No private chats yet", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text(
                                    text = "Search any friend's Ziku ID above to start messaging! Your ID is ${currentUser.zikuId}.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(chats, key = { it.id }) { chat ->
                        val isPeer1Me = chat.peer1Uid == currentUser.userId
                        val peerName = if (isPeer1Me) chat.peer2Name else chat.peer1Name
                        val peerZiku = if (isPeer1Me) chat.peer2ZikuId else chat.peer1ZikuId

                        Surface(
                            color = ZikuCardSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenChat(chat) }
                                .testTag("direct_chat_card_${chat.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(ZikuMagenta),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = peerName.take(1).uppercase(),
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(peerName, color = Color.White, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("ID $peerZiku", style = MaterialTheme.typography.labelSmall, color = ZikuGold)
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = chat.lastMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (otherUsers.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Active Ziku Members",
                            style = MaterialTheme.typography.titleMedium,
                            color = ZikuGold
                        )
                    }
                    items(otherUsers.take(10), key = { it.userId }) { member ->
                        Surface(
                            color = ZikuCardSurface.copy(alpha = 0.75f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onStartChatWithProfile(member) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FramedAvatar(
                                        photoUrl = member.photoUrl,
                                        displayName = member.displayName,
                                        equippedFrame = member.equippedFrame,
                                        size = 38.dp,
                                        animateFrame = false
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(member.displayName, color = Color.White, fontWeight = FontWeight.SemiBold)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            VipSvipBadgePill(member.vipLevel, member.svipLevel)
                                        }
                                        Text("ID: ${member.zikuId}", style = MaterialTheme.typography.labelSmall, color = ZikuCyan)
                                    }
                                }
                                Text("Chat", color = ZikuMagenta, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationsListPane(
    notificationsState: UiState<List<UserNotification>>,
    onMarkRead: (String) -> Unit,
    onReportGlitchClick: () -> Unit
) {
    when (notificationsState) {
        UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = ZikuMagenta)
        }
        is UiState.Error -> Text(notificationsState.message, color = ZikuRuby, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Surface(
                        color = ZikuCardElevated,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ZikuAmber.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .clickable(onClick = onReportGlitchClick)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Campaign, contentDescription = null, tint = ZikuGold, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("App Glitch & Broadcast Center", color = ZikuGold, fontWeight = FontWeight.Bold)
                                Text(
                                    "Any app glitch, audio fix, or reward notice arrives here immediately. Tap to report a glitch.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                items(notificationsState.data, key = { it.id }) { notif ->
                    val badgeColor = when (notif.category) {
                        "GLITCH_ALERT" -> ZikuAmber
                        "REWARD" -> ZikuGold
                        "SUPPORT" -> ZikuCyan
                        else -> ZikuMagenta
                    }
                    Surface(
                        color = if (notif.unread) ZikuCardElevated else ZikuCardSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (notif.unread) badgeColor.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f),
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { if (notif.unread) onMarkRead(notif.id) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(color = badgeColor.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = notif.category.replace("_", " "),
                                        color = badgeColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                if (notif.unread) {
                                    Text("NEW", color = ZikuMagenta, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(notif.title, color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(notif.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DirectChatDetailScreen(
    currentUser: UserPrivate,
    chat: DirectChat,
    messagesState: UiState<List<DirectMessage>>,
    onBack: () -> Unit,
    onSend: (String) -> Unit
) {
    BackHandler { onBack() }
    val isPeer1Me = chat.peer1Uid == currentUser.userId
    val peerName = if (isPeer1Me) chat.peer2Name else chat.peer1Name
    val peerZiku = if (isPeer1Me) chat.peer2ZikuId else chat.peer1ZikuId

    var input by remember { mutableStateOf("") }
    val messages = (messagesState as? UiState.Success)?.data ?: emptyList()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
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
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("direct_chat_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Column {
                Text(peerName, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("Ziku ID: $peerZiku", style = MaterialTheme.typography.labelSmall, color = ZikuGold)
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(messages, key = { index, msg -> msg.id.ifEmpty { "dm_${index}_${msg.senderId}_${msg.text.hashCode()}" } }) { _, msg ->
                val isMine = msg.senderId == currentUser.userId
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (isMine) ZikuMagenta else ZikuCardSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Text(
                            text = msg.text,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ZikuMidnight)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { if (it.length <= 500) input = it },
                placeholder = { Text("Type a message...") },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (input.isNotBlank()) {
                        onSend(input)
                        input = ""
                    }
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ZikuMagenta)
                    .testTag("direct_chat_send_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }
}

@Composable
private fun ReportGlitchDialog(
    onDismiss: () -> Unit,
    onSubmit: (subject: String, desc: String) -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZikuMidnight,
        title = { Text("Report App Glitch", color = ZikuGold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Facing an audio, rocket, or login glitch? Log it here to receive live patch alerts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { if (it.length <= 100) subject = it },
                    label = { Text("Glitch Title") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 500) description = it },
                    label = { Text("Details") },
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (subject.trim().length >= 2 && description.trim().length >= 5) {
                        onSubmit(subject, description)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ZikuMagenta)
            ) {
                Text("Send Alert")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
