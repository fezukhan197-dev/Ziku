package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import com.example.audio.WelcomeVoiceLauncher
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AccountStatus
import com.example.data.RoomSeat
import com.example.data.UserPrivate
import com.example.data.VoiceRoom
import com.example.data.ZikuRepository
import com.example.data.countryFlagFor
import com.example.ui.AdminViewModel
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.components.GiftCelebrationOverlay
import com.example.ui.components.RocketLaunchOverlay
import com.example.ui.components.ZikuStyledHomeIcon
import com.example.ui.components.ZikuStyledMessageIcon
import com.example.ui.components.ZikuStyledProfileIcon
import com.example.ui.screens.BagScreen
import com.example.ui.screens.CpSpaceScreen
import com.example.ui.screens.CustomerCareScreen
import com.example.ui.screens.DailyTaskBottomSheet
import com.example.ui.screens.FamilyScreen
import com.example.ui.screens.FirebaseConfigErrorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InviteFriendScreen
import com.example.ui.screens.LevelScreen
import com.example.ui.screens.MedalScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.ProfileDestination
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SecuritySystemScreen
import com.example.ui.screens.StoreScreen
import com.example.ui.screens.VipSvipScreen
import com.example.ui.screens.VoiceRoomScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WelcomeSplashScreen
import com.example.ui.screens.admin.AdminPanelScreen
import com.example.ui.theme.ZikuCardSurface
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta
import com.example.ui.theme.ZikuMidnight
import com.example.ui.theme.ZikuObsidian
import com.example.ui.theme.ZikuRuby
import com.example.ui.theme.ZikuVoicePartyTheme
import com.example.voice.LiveKitVoiceManager
import com.example.voice.VoiceConnectionState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialFirebaseState = FirebaseBootstrap.initializeSafely(this)
        if (initialFirebaseState is FirebaseInitState.Unavailable) {
            Log.e(
                "MainActivity",
                "Startup halted safely without Firebase: ${initialFirebaseState.reason} (${initialFirebaseState.technicalDetails.orEmpty()})"
            )
        }
        enableEdgeToEdge()
        setContent {
            ZikuVoicePartyTheme {
                var firebaseState by remember { mutableStateOf(initialFirebaseState) }
                when (val activeState = firebaseState) {
                    is FirebaseInitState.Ready -> {
                        ZikuRootApp()
                    }
                    is FirebaseInitState.Unavailable -> {
                        FirebaseConfigErrorScreen(
                            state = activeState,
                            onRetry = {
                                firebaseState = FirebaseBootstrap.initializeSafely(this@MainActivity)
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        if (isFinishing) {
            WelcomeVoiceLauncher.releaseTts()
        }
        super.onDestroy()
    }
}

@Composable
fun ZikuRootApp() {
    val context = LocalContext.current
    var initState by remember(context) { mutableStateOf(FirebaseBootstrap.initializeSafely(context)) }
    val readyState = initState as? FirebaseInitState.Ready
    if (readyState == null) {
        val unavailable = initState as FirebaseInitState.Unavailable
        FirebaseConfigErrorScreen(
            state = unavailable,
            onRetry = { initState = FirebaseBootstrap.initializeSafely(context) }
        )
        return
    }

    val firebaseAuth = remember(readyState) { FirebaseAuth.getInstance(readyState.app) }
    var currentUser by remember(firebaseAuth) { mutableStateOf(firebaseAuth.currentUser) }
    var showWelcomeSplash by rememberSaveable(readyState.projectId) {
        mutableStateOf(firebaseAuth.currentUser != null)
    }

    LaunchedEffect(currentUser?.uid) {
        if (currentUser != null) {
            WelcomeVoiceLauncher.playOnceOnAppLaunch(context)
        }
    }

    DisposableEffect(firebaseAuth) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        firebaseAuth.addAuthStateListener(listener)
        onDispose { firebaseAuth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = firebaseAuth.currentUser
                showWelcomeSplash = false
            }
        )
    } else {
        Crossfade(
            targetState = showWelcomeSplash,
            animationSpec = tween(durationMillis = 450),
            label = "welcomeSplashTransition"
        ) { showingSplash ->
            if (showingSplash) {
                WelcomeSplashScreen(
                    onFinished = { showWelcomeSplash = false }
                )
            } else {
                key(user.uid) {
                    ZikuAuthenticatedShell(firebaseUser = user)
                }
            }
        }
    }
}

@Composable
fun ZikuAuthenticatedShell(firebaseUser: FirebaseUser) {
    val uid = firebaseUser.uid
    val viewModel: MainViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                MainViewModel(ZikuRepository(db), uid, LiveKitVoiceManager(app))
            }
        }
    )

    val adminViewModel: AdminViewModel = viewModel(
        key = "admin_$uid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                AdminViewModel(db = db, auth = Firebase.auth)
            }
        }
    )

    LaunchedEffect(uid) {
        viewModel.ensureUserInitialized(firebaseUser)
    }

    val userState by viewModel.userState.collectAsStateWithLifecycle()
    val userSyncError by viewModel.userSyncError.collectAsStateWithLifecycle()
    val roomsState by viewModel.roomsState.collectAsStateWithLifecycle()
    val searchableProfilesState by viewModel.searchableProfilesState.collectAsStateWithLifecycle()
    val directChatsState by viewModel.directChatsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val supportTicketsState by viewModel.supportTicketsState.collectAsStateWithLifecycle()
    val transactionsState by viewModel.transactionsState.collectAsStateWithLifecycle()
    val familiesState by viewModel.familiesState.collectAsStateWithLifecycle()

    val selectedRoomId by viewModel.selectedRoomId.collectAsStateWithLifecycle()
    val isRoomMinimized by viewModel.isRoomMinimized.collectAsStateWithLifecycle()
    val selectedChatId by viewModel.selectedChatId.collectAsStateWithLifecycle()
    val activeRoomState by viewModel.activeRoomState.collectAsStateWithLifecycle()
    val activeSeatsState by viewModel.activeRoomSeatsState.collectAsStateWithLifecycle()
    val activeRoomMessagesState by viewModel.activeRoomMessagesState.collectAsStateWithLifecycle()
    val activeDirectMessagesState by viewModel.activeDirectMessagesState.collectAsStateWithLifecycle()
    val rocketEvent by viewModel.rocketEvent.collectAsStateWithLifecycle()
    val giftCelebration by viewModel.giftCelebration.collectAsStateWithLifecycle()
    val roomEffectsSettings by viewModel.roomEffectsSettings.collectAsStateWithLifecycle()
    val voiceConnectionState by viewModel.voiceConnectionState.collectAsStateWithLifecycle()
    val liveAdminAccess by adminViewModel.liveAccessContext.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Home, 1 = Message, 2 = Profile
    var profileDestination by remember { mutableStateOf(ProfileDestination.HUB) }
    var openCreateRoomTrigger by remember { mutableIntStateOf(0) }
    var showDailyTaskSheet by remember { mutableStateOf(false) }

    val userPrivate: UserPrivate? = (userState as? UiState.Success)?.data
    LaunchedEffect(userPrivate, firebaseUser) {
        adminViewModel.bindSession(userPrivate, firebaseUser)
    }
    val activeRoom = (activeRoomState as? UiState.Success)?.data
    val activeSeats = (activeSeatsState as? UiState.Success)?.data ?: emptyList()
    val unreadNotifs = ((notificationsState as? UiState.Success)?.data ?: emptyList()).count { it.unread }
    val syncFailureMessage = (userState as? UiState.Error)?.message ?: userSyncError

    if (userPrivate != null &&
        userPrivate.accountStatus == AccountStatus.SUSPENDED.name &&
        !liveAdminAccess.isPrimarySuperAdmin
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ZikuObsidian)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = ZikuCardSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ZikuRuby)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Account Suspended", color = ZikuRuby, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text(
                        text = "Account ID ${userPrivate.zikuId} has been suspended by ZIKU PARTY moderation. Contact Support if you believe this is an error.",
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { signOut(credentialManager, scope) },
                        colors = ButtonDefaults.buttonColors(containerColor = ZikuRuby, contentColor = Color.White),
                        modifier = Modifier.testTag("suspended_signout_button")
                    ) {
                        Text("Sign Out", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ZikuObsidian)
    ) {
        if (selectedRoomId != null && userPrivate != null && !isRoomMinimized) {
            VoiceRoomScreen(
                roomState = activeRoomState,
                seatsState = activeSeatsState,
                messagesState = activeRoomMessagesState,
                user = userPrivate,
                selectedGameModeFlow = viewModel.selectedGameMode,
                luckyFruitStateFlow = viewModel.luckyFruitState,
                greedyStateFlow = viewModel.greedyState,
                crashStateFlow = viewModel.crashState,
                arcadeHubStateFlow = viewModel.arcadeHubState,
                activeLuckyComboFlow = viewModel.activeLuckyCombo,
                roomEffectsSettingsFlow = viewModel.roomEffectsSettings,
                giftBannerStripEventFlow = viewModel.giftBannerStripEvent,
                voiceConnectionStateFlow = viewModel.voiceConnectionState,
                voiceActiveSpeakersFlow = viewModel.voiceActiveSpeakers,
                voiceServerConfigFlow = viewModel.voiceServerConfig,
                onClearGiftBannerStrip = { viewModel.clearGiftBannerStrip() },
                onToggleGiftBannerStrip = { viewModel.toggleGiftBannerStrip() },
                onToggleGiftAnimations = { viewModel.toggleGiftAnimations() },
                onToggleRocketEffects = { viewModel.toggleRocketEffects() },
                onToggleRoomSounds = { viewModel.toggleRoomSounds() },
                onSetAllEffects = { enabled -> viewModel.setAllEffectsEnabled(enabled) },
                onUpdateRoomHostSettings = { title, country, category ->
                    viewModel.updateRoomHostSettings(selectedRoomId!!, title, country, category)
                },
                onToggleSeatLock = { seatIdx -> viewModel.toggleSeatLock(selectedRoomId!!, seatIdx) },
                onHostSetSeatMuted = { seatIdx, muted ->
                    viewModel.hostSetSeatMuted(selectedRoomId!!, seatIdx, muted)
                },
                onKickSeatOccupant = { seatIdx -> viewModel.kickSeatOccupant(selectedRoomId!!, seatIdx) },
                onSaveVoiceServerConfig = { url, endpoint ->
                    viewModel.updateVoiceServerConfig(url, endpoint, userPrivate)
                },
                onRetryVoiceConnection = { viewModel.retryVoiceConnection(userPrivate) },
                onMinimizeRoom = { viewModel.minimizeRoom() },
                onLeaveRoom = { viewModel.leaveRoom() },
                onToggleSeat = { seat -> viewModel.toggleSeat(selectedRoomId!!, seat, userPrivate) },
                onToggleMicMute = { seat -> viewModel.toggleMicMute(selectedRoomId!!, seat) },
                onSendChat = { text -> viewModel.sendRoomChat(selectedRoomId!!, userPrivate, text) },
                onSendGift = { room, gift, recipient ->
                    viewModel.sendGift(selectedRoomId!!, room, userPrivate, gift, recipient)
                },
                onTriggerRocketBooster = { room ->
                    viewModel.triggerManualRocketLaunch(selectedRoomId!!, room, userPrivate)
                },
                onFuelRocketEvent = { room, tierSpec, boostPct, cost ->
                    viewModel.fuelRoomRocket(selectedRoomId!!, room, userPrivate, tierSpec, boostPct, cost)
                },
                onSelectGameMode = { mode -> viewModel.selectGameMode(mode) },
                onOpenWallet = {
                    viewModel.minimizeRoom()
                    selectedTab = 2
                    profileDestination = ProfileDestination.WALLET
                },
                onSelectLuckyFruitChip = { amount, isAllIn ->
                    viewModel.selectLuckyFruitChip(amount, isAllIn)
                },
                onPlaceLuckyFruitBet = { slot ->
                    viewModel.placeLuckyFruitBet(slot, userPrivate)
                },
                onDoubleLuckyFruitBets = {
                    viewModel.doubleLuckyFruitBets(userPrivate)
                },
                onClearLuckyFruitBets = {
                    viewModel.clearLuckyFruitBets()
                },
                onSelectGreedyChip = { amount, isAllIn ->
                    viewModel.selectGreedyChip(amount, isAllIn)
                },
                onPlaceGreedyBet = { slot ->
                    viewModel.placeGreedyBet(slot, userPrivate)
                },
                onPlaceGreedyFruitBasket = {
                    viewModel.placeGreedyFruitBasketBet(userPrivate)
                },
                onDoubleGreedyBets = {
                    viewModel.doubleGreedyBets(userPrivate)
                },
                onClearGreedyBets = {
                    viewModel.clearGreedyBets()
                },
                onSelectCrashChip = { amount, isAllIn ->
                    viewModel.selectCrashChip(amount, isAllIn)
                },
                onSelectCrashAutoCashout = { target ->
                    viewModel.selectCrashAutoCashout(target)
                },
                onPlaceCrashBet = {
                    viewModel.placeCrashBet(userPrivate)
                },
                onDoubleCrashBet = {
                    viewModel.doubleCrashBet(userPrivate)
                },
                onClearCrashBet = {
                    viewModel.clearCrashBet()
                },
                onCashOutCrash = {
                    viewModel.cashOutCrash()
                },
                onArcadeAction = { action ->
                    viewModel.handleArcadeAction(action, userPrivate)
                }
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 48.dp, start = 16.dp, end = 16.dp)
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = ZikuObsidian,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useRail) {
                            ZikuPartyBottomBar(
                                selectedTab = selectedTab,
                                unreadAlerts = unreadNotifs,
                                onSelectTab = { tab ->
                                    selectedTab = tab
                                    if (tab != 2) profileDestination = ProfileDestination.HUB
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(containerColor = ZikuMidnight) {
                                NavItems(
                                    selectedTab = selectedTab,
                                    unreadAlerts = unreadNotifs,
                                    onSelect = { tab ->
                                        selectedTab = tab
                                        if (tab != 2) profileDestination = ProfileDestination.HUB
                                    }
                                ).forEach { item ->
                                    NavigationRailItem(
                                        selected = item.selected,
                                        onClick = item.onClick,
                                        icon = item.icon,
                                        label = { Text(item.label) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = ZikuGold,
                                            selectedTextColor = ZikuGold,
                                            indicatorColor = ZikuMagenta.copy(alpha = 0.25f),
                                            unselectedIconColor = Color.White.copy(alpha = 0.65f),
                                            unselectedTextColor = Color.White.copy(alpha = 0.65f)
                                        ),
                                        modifier = Modifier.testTag(item.tag)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            when (selectedTab) {
                                0 -> HomeScreen(
                                    user = userPrivate,
                                    roomsState = roomsState,
                                    openCreateTrigger = openCreateRoomTrigger,
                                    onJoinRoom = { room ->
                                        if (userPrivate != null) {
                                            viewModel.enterRoom(room.id)
                                        } else {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Syncing your Ziku profile...")
                                            }
                                        }
                                    },
                                    onCreateRoom = { title, country, cat ->
                                        userPrivate?.let { viewModel.createRoom(it, title, country, cat) }
                                    },
                                    onOpenDailyTask = {
                                        if (userPrivate != null) {
                                            showDailyTaskSheet = true
                                        } else {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Syncing your Ziku profile...")
                                            }
                                        }
                                    },
                                    onProfileSyncPending = {
                                        if (syncFailureMessage != null) {
                                            viewModel.ensureUserInitialized(firebaseUser)
                                        } else {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Account setup finishing, please wait...")
                                            }
                                        }
                                    }
                                )
                                1 -> {
                                    if (userPrivate == null) {
                                        UserSyncPendingOrRetry(
                                            errorMessage = syncFailureMessage,
                                            onRetry = { viewModel.ensureUserInitialized(firebaseUser) },
                                            onSignOut = { signOut(credentialManager, scope) }
                                        )
                                    } else {
                                        MessagesScreen(
                                            currentUser = userPrivate,
                                            searchableProfilesState = searchableProfilesState,
                                            directChatsState = directChatsState,
                                            notificationsState = notificationsState,
                                            selectedChatId = selectedChatId,
                                            directMessagesState = activeDirectMessagesState,
                                            onOpenChat = { id -> viewModel.openDirectChatScreen(id) },
                                            onStartChatWithProfile = { target ->
                                                viewModel.startChatWithProfile(userPrivate, target)
                                            },
                                            onSendDirectMessage = { chat, text ->
                                                viewModel.sendDirectMessage(chat, userPrivate, text)
                                            },
                                            onMarkNotifRead = { notifId -> viewModel.markNotificationRead(notifId) },
                                            onReportGlitch = { subj, desc ->
                                                viewModel.submitSupportOrGlitch(userPrivate, subj, desc, true)
                                            }
                                        )
                                    }
                                }
                                2 -> {
                                    if (userPrivate == null) {
                                        UserSyncPendingOrRetry(
                                            errorMessage = syncFailureMessage,
                                            onRetry = { viewModel.ensureUserInitialized(firebaseUser) },
                                            onSignOut = { signOut(credentialManager, scope) }
                                        )
                                    } else {
                                        when (profileDestination) {
                                            ProfileDestination.HUB -> ProfileScreen(
                                                user = userPrivate,
                                                adminAccessContext = liveAdminAccess,
                                                onNavigate = { dest -> profileDestination = dest },
                                                onCopiedToast = { msg ->
                                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                                },
                                                onRedeemCdKey = { code ->
                                                    viewModel.redeemCdKey(userPrivate, code)
                                                },
                                                onUpdateProfile = { name, country, photo, gender ->
                                                    viewModel.updateUserProfile(name, country, photo, gender)
                                                }
                                            )
                                            ProfileDestination.WALLET -> WalletScreen(
                                                user = userPrivate,
                                                transactionsState = transactionsState,
                                                onBack = { profileDestination = ProfileDestination.HUB },
                                                onRechargePackage = { pkg -> viewModel.rechargeWallet(userPrivate, pkg) },
                                                onOpenCustomerService = { profileDestination = ProfileDestination.SUPPORT }
                                            )
                                            ProfileDestination.VIP -> VipSvipScreen(
                                                user = userPrivate,
                                                initialTab = 0,
                                                onBack = { profileDestination = ProfileDestination.HUB },
                                                onUnlockAndEquip = { spec -> viewModel.unlockOrEquipVip(userPrivate, spec) }
                                            )
                                            ProfileDestination.SVIP -> VipSvipScreen(
                                                user = userPrivate,
                                                initialTab = 1,
                                                onBack = { profileDestination = ProfileDestination.HUB },
                                                onUnlockAndEquip = { spec -> viewModel.unlockOrEquipVip(userPrivate, spec) }
                                            )
                                            ProfileDestination.LEVEL -> LevelScreen(
                                                user = userPrivate,
                                                onBack = { profileDestination = ProfileDestination.HUB },
                                                onGainXpBoost = { viewModel.gainActivityXp(userPrivate) },
                                                onClaimMilestone = { lvl -> viewModel.claimLevelMilestone(userPrivate, lvl) }
                                            )
                                            ProfileDestination.MEDAL -> MedalScreen(
                                                user = userPrivate,
                                                onBack = { profileDestination = ProfileDestination.HUB },
                                                onToggleMedal = { medal -> viewModel.toggleMedal(userPrivate, medal) }
                                            )
                                            ProfileDestination.CP_SPACE -> CpSpaceScreen(
                                                user = userPrivate,
                                                searchableProfilesState = searchableProfilesState,
                                                onBack = { profileDestination = ProfileDestination.HUB },
                                                onBindPartner = { target -> viewModel.bindCpPartner(userPrivate, target) },
                                                onUpgradeCpLevel = { viewModel.upgradeCpLevel(userPrivate) },
                                                onUnbindPartner = { viewModel.unbindCpPartner(userPrivate) }
                                            )
                                            ProfileDestination.FAMILY -> FamilyScreen(
                                                user = userPrivate,
                                                familiesState = familiesState,
                                                onBack = { profileDestination = ProfileDestination.HUB },
                                                onCreateFamily = { name, motto -> viewModel.createFamily(userPrivate, name, motto) },
                                                onJoinFamily = { family -> viewModel.joinFamily(userPrivate, family) }
                                            )
                                            ProfileDestination.BAG -> BagScreen(
                                                user = userPrivate,
                                                onBack = { profileDestination = ProfileDestination.HUB },
                                                onOpenStore = { profileDestination = ProfileDestination.DRESS_STORE },
                                                onEquipToggle = { item, equip -> viewModel.equipStoreItem(userPrivate, item, equip) }
                                            )
                                            ProfileDestination.DRESS_STORE -> StoreScreen(
                                                user = userPrivate,
                                                searchableProfilesState = searchableProfilesState,
                                                onBack = { profileDestination = ProfileDestination.HUB },
                                                onOpenBag = { profileDestination = ProfileDestination.BAG },
                                                onBuyItem = { item -> viewModel.buyStoreItem(userPrivate, item) },
                                                onSendItem = { item, target -> viewModel.sendStoreGift(userPrivate, item, target) }
                                            )
                                            ProfileDestination.INVITE -> InviteFriendScreen(
                                                user = userPrivate,
                                                onBack = { profileDestination = ProfileDestination.HUB },
                                                onShareInvite = { viewModel.recordInvite(userPrivate) }
                                            )
                                            ProfileDestination.SECURITY -> SecuritySystemScreen(
                                                user = userPrivate,
                                                onBack = { profileDestination = ProfileDestination.HUB },
                                                onUpdateSecurity = { pin, tfa ->
                                                    viewModel.updateSecurity(userPrivate, pin, tfa)
                                                },
                                                onSignOut = {
                                                    signOut(credentialManager, scope)
                                                }
                                            )
                                            ProfileDestination.SUPPORT -> CustomerCareScreen(
                                                user = userPrivate,
                                                ticketsState = supportTicketsState,
                                                onBack = { profileDestination = ProfileDestination.HUB },
                                                onSubmitTicket = { subj, desc, isGlitch ->
                                                    viewModel.submitSupportOrGlitch(userPrivate, subj, desc, isGlitch)
                                                }
                                            )
                                            ProfileDestination.ADMIN_PANEL -> AdminPanelScreen(
                                                adminViewModel = adminViewModel,
                                                onBack = { profileDestination = ProfileDestination.HUB }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Floating Mini Voice Room Bar when minimized (stays connected & lets user talk!)
                if (selectedRoomId != null && isRoomMinimized && userPrivate != null) {
                    MiniVoiceRoomBar(
                        room = activeRoom,
                        seats = activeSeats,
                        currentUser = userPrivate,
                        voiceConnectionState = voiceConnectionState,
                        onMaximize = { viewModel.maximizeRoom() },
                        onToggleMicOrSeat = {
                            val roomId = selectedRoomId ?: return@MiniVoiceRoomBar
                            val mySeat = activeSeats.firstOrNull { it.occupantUid == userPrivate.userId }
                            if (mySeat != null) {
                                viewModel.toggleMicMute(roomId, mySeat)
                            } else {
                                val emptySeat = activeSeats.firstOrNull { it.occupantUid.isEmpty() && !it.locked }
                                if (emptySeat != null) {
                                    viewModel.toggleSeat(roomId, emptySeat, userPrivate)
                                }
                            }
                        },
                        onPermissionDenied = {
                            scope.launch {
                                snackbarHostState.showSnackbar("Microphone permission needed to unmute in voice room.")
                            }
                        },
                        onExitRoom = { viewModel.leaveRoom() },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(
                                start = 12.dp,
                                end = 12.dp,
                                bottom = if (useRail) 16.dp else 74.dp
                            )
                            .navigationBarsPadding()
                    )
                }
            }
        }

        if (showDailyTaskSheet && userPrivate != null) {
            DailyTaskBottomSheet(
                user = userPrivate,
                onDismiss = { showDailyTaskSheet = false },
                onClaimDailyTask = { viewModel.claimDailyTask(userPrivate) },
                onOpenLevelRewards = {
                    selectedTab = 2
                    profileDestination = ProfileDestination.LEVEL
                }
            )
        }

        // Animated Gift Celebration Overlay (Relationship, Family, Lucky Combo!)
        GiftCelebrationOverlay(
            event = if (roomEffectsSettings.giftAnimationsEnabled) giftCelebration else null,
            onFinished = { viewModel.clearGiftCelebration() }
        )

        // Giant Upward Rocket Animation Overlay above everything!
        RocketLaunchOverlay(
            event = if (roomEffectsSettings.rocketEffectsEnabled) rocketEvent else null,
            onFinished = { viewModel.clearRocketEvent() }
        )
    }
}

@Composable
private fun MiniVoiceRoomBar(
    room: VoiceRoom?,
    seats: List<RoomSeat>,
    currentUser: UserPrivate,
    voiceConnectionState: VoiceConnectionState,
    onMaximize: () -> Unit,
    onToggleMicOrSeat: () -> Unit,
    onPermissionDenied: () -> Unit,
    onExitRoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mySeat = seats.firstOrNull { it.occupantUid == currentUser.userId }
    val isUnmuted = mySeat != null && !mySeat.muted

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onToggleMicOrSeat() else onPermissionDenied()
    }

    Surface(
        color = Color(0xFF1A103F),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, ZikuGold),
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onMaximize)
            .testTag("mini_room_floating_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(ZikuMagenta, ZikuCyan))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = countryFlagFor(room?.country ?: "India"),
                    fontSize = 20.sp
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = room?.title ?: "Ziku Voice Room",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                if (voiceConnectionState is VoiceConnectionState.Error) ZikuRuby else ZikuEmerald
                            )
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = when {
                            isUnmuted && voiceConnectionState is VoiceConnectionState.Connected -> "LiveKit Mic On • Tap to return"
                            isUnmuted -> "Mic Live • Tap to return"
                            voiceConnectionState is VoiceConnectionState.Connected -> "Audio Connected • Tap to return"
                            else -> "Minimized • Tap to return"
                        },
                        color = ZikuCyan,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = {
                    if (mySeat == null || !mySeat.muted) {
                        onToggleMicOrSeat()
                    } else {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) onToggleMicOrSeat() else micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isUnmuted) ZikuEmerald else ZikuCardSurface)
                    .border(1.dp, if (isUnmuted) ZikuEmerald else ZikuCyan.copy(alpha = 0.5f), CircleShape)
                    .testTag("mini_room_mic_button")
            ) {
                Icon(
                    imageVector = if (isUnmuted) Icons.Default.Mic else Icons.Default.MicOff,
                    contentDescription = if (isUnmuted) "Mute mic" else "Unmute mic",
                    tint = if (isUnmuted) ZikuObsidian else Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            IconButton(
                onClick = onExitRoom,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ZikuRuby.copy(alpha = 0.22f))
                    .border(1.dp, ZikuRuby, CircleShape)
                    .testTag("mini_room_close_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Exit minimized room",
                    tint = ZikuRuby,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun ZikuPartyBottomBar(
    selectedTab: Int,
    unreadAlerts: Int,
    onSelectTab: (Int) -> Unit
) {
    Surface(
        color = Color(0xFF1B0938),
        border = BorderStroke(1.dp, Color(0xFFA855F7).copy(alpha = 0.48f)),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            BottomDockTab(
                label = "Home",
                selected = selectedTab == 0,
                tag = "nav_home_tab",
                onClick = { onSelectTab(0) },
                modifier = Modifier.weight(1f)
            ) {
                ZikuStyledHomeIcon(selected = selectedTab == 0)
            }

            BottomDockTab(
                label = "Message",
                selected = selectedTab == 1,
                tag = "nav_message_tab",
                onClick = { onSelectTab(1) },
                modifier = Modifier.weight(1f)
            ) {
                BadgedBox(
                    badge = {
                        if (unreadAlerts > 0) {
                            Badge(containerColor = ZikuMagenta) {
                                Text(unreadAlerts.coerceAtMost(99).toString())
                            }
                        }
                    }
                ) {
                    ZikuStyledMessageIcon(selected = selectedTab == 1)
                }
            }

            BottomDockTab(
                label = "Profile",
                selected = selectedTab == 2,
                tag = "nav_profile_tab",
                onClick = { onSelectTab(2) },
                modifier = Modifier.weight(1f)
            ) {
                ZikuStyledProfileIcon(selected = selectedTab == 2)
            }
        }
    }
}

@Composable
private fun BottomDockTab(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .then(
                    if (selected) {
                        Modifier
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF6B21A8).copy(alpha = 0.65f),
                                        Color(0xFF9333EA).copy(alpha = 0.45f)
                                    )
                                )
                            )
                            .border(
                                1.dp,
                                ZikuGold.copy(alpha = 0.55f),
                                RoundedCornerShape(14.dp)
                            )
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 16.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (selected) ZikuGold else Color(0xFFC4B5FD),
            maxLines = 1
        )
    }
}

@Composable
private fun UserSyncPendingOrRetry(
    errorMessage: String?,
    onRetry: () -> Unit,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        if (errorMessage == null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = ZikuGold)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Setting up your Ziku profile...",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            Surface(
                color = ZikuCardSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ZikuRuby.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Account Sync Failed",
                        color = ZikuGold,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(containerColor = ZikuEmerald, contentColor = ZikuObsidian),
                            modifier = Modifier.testTag("sync_retry_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            border = BorderStroke(1.dp, ZikuRuby),
                            modifier = Modifier.testTag("sync_signout_button")
                        ) {
                            Text("Sign Out", color = ZikuRuby, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private data class NavTabItem(
    val label: String,
    val selected: Boolean,
    val tag: String,
    val onClick: () -> Unit,
    val icon: @Composable () -> Unit
)

private fun NavItems(
    selectedTab: Int,
    unreadAlerts: Int,
    onSelect: (Int) -> Unit
): List<NavTabItem> = listOf(
    NavTabItem(
        label = "Home",
        selected = selectedTab == 0,
        tag = "nav_home_tab",
        onClick = { onSelect(0) },
        icon = { ZikuStyledHomeIcon(selected = selectedTab == 0) }
    ),
    NavTabItem(
        label = "Message",
        selected = selectedTab == 1,
        tag = "nav_message_tab",
        onClick = { onSelect(1) },
        icon = {
            BadgedBox(
                badge = {
                    if (unreadAlerts > 0) {
                        Badge(containerColor = ZikuMagenta) {
                            Text(unreadAlerts.coerceAtMost(99).toString())
                        }
                    }
                }
            ) {
                ZikuStyledMessageIcon(selected = selectedTab == 1)
            }
        }
    ),
    NavTabItem(
        label = "Profile",
        selected = selectedTab == 2,
        tag = "nav_profile_tab",
        onClick = { onSelect(2) },
        icon = { ZikuStyledProfileIcon(selected = selectedTab == 2) }
    )
)
