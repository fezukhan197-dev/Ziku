package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountStatus
import com.example.data.AdminAccessContext
import com.example.data.AdminActivityLog
import com.example.data.AdminCoinTransaction
import com.example.data.AdminDashboardMetrics
import com.example.data.AdminDataMode
import com.example.data.AdminManagedUser
import com.example.data.AdminPanelBackend
import com.example.data.AdminRole
import com.example.data.AdminSection
import com.example.data.AdminSellerRequest
import com.example.data.AdminSupportTicket
import com.example.data.DemoAdminPanelService
import com.example.data.FirebaseAdminPanelService
import com.example.data.PermissionStatus
import com.example.data.UserPrivate
import com.example.data.VoiceRoom
import com.example.data.formatIndianCoins
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class TransactionTypeFilter(val label: String) {
    ALL("All Types"),
    ADDED("Added Coins"),
    DEDUCTED("Deducted Coins"),
    SELLER_TRANSFER("Seller Transfers")
}

enum class TransactionDateFilter(val label: String, val days: Int?) {
    ALL("All Time", null),
    TODAY("24h", 1),
    WEEK("7 Days", 7),
    MONTH("30 Days", 30)
}

data class TransactionFilterState(
    val userIdQuery: String = "",
    val sellerIdQuery: String = "",
    val typeFilter: TransactionTypeFilter = TransactionTypeFilter.ALL,
    val dateFilter: TransactionDateFilter = TransactionDateFilter.ALL,
    val statusFilter: String = "ALL" // ALL, COMPLETED, FAILED
)

@OptIn(ExperimentalCoroutinesApi::class)
class AdminViewModel(
    db: FirebaseFirestore,
    auth: FirebaseAuth,
    private val firebaseBackend: FirebaseAdminPanelService = FirebaseAdminPanelService(db, auth),
    private val demoBackend: DemoAdminPanelService = DemoAdminPanelService()
) : ViewModel() {

    private val currentUserState = MutableStateFlow<UserPrivate?>(null)
    private val firebaseUserState = MutableStateFlow<FirebaseUser?>(auth.currentUser)

    private val _dataMode = MutableStateFlow(AdminDataMode.LIVE_FIREBASE)
    val dataMode: StateFlow<AdminDataMode> = _dataMode.asStateFlow()

    // Demo-mode-only role preview for the Primary Super Admin to verify Manager / CS WORK / Coin Seller views
    private val _demoRolePreview = MutableStateFlow<AdminRole?>(null)
    val demoRolePreview: StateFlow<AdminRole?> = _demoRolePreview.asStateFlow()

    private val _selectedSection = MutableStateFlow(AdminSection.DASHBOARD)
    val selectedSection: StateFlow<AdminSection> = _selectedSection.asStateFlow()

    private val _userSearchQuery = MutableStateFlow("")
    val userSearchQuery: StateFlow<String> = _userSearchQuery.asStateFlow()

    private val _txFilters = MutableStateFlow(TransactionFilterState())
    val txFilters: StateFlow<TransactionFilterState> = _txFilters.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _adminToast = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val adminToast = _adminToast.asSharedFlow()

    private fun activeBackend(mode: AdminDataMode): AdminPanelBackend =
        if (mode == AdminDataMode.DEMO_SANDBOX) demoBackend else firebaseBackend

    fun bindSession(userPrivate: UserPrivate?, firebaseUser: FirebaseUser?) {
        currentUserState.value = userPrivate
        firebaseUserState.value = firebaseUser
        if (userPrivate != null) {
            demoBackend.syncSignedInPrimaryContext(userPrivate, firebaseUser)
        }
    }

    val liveAccessContext: StateFlow<AdminAccessContext> = combine(
        currentUserState,
        firebaseUserState
    ) { user, fbUser -> user to fbUser }
        .flatMapLatest { (user, fbUser) ->
            if (user == null) flowOf(AdminAccessContext())
            else firebaseBackend.observeAccessContext(user, fbUser)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminAccessContext())

    val activeAccessContext: StateFlow<AdminAccessContext> = combine(
        _dataMode,
        _demoRolePreview,
        currentUserState,
        firebaseUserState
    ) { mode, previewRole, user, fbUser ->
        Triple(mode, previewRole, user to fbUser)
    }.flatMapLatest { (mode, previewRole, pair) ->
        val (user, fbUser) = pair
        if (user == null) {
            flowOf(AdminAccessContext())
        } else {
            val baseFlow = activeBackend(mode).observeAccessContext(user, fbUser)
            baseFlow.combine(flowOf(previewRole)) { ctx, preview ->
                if (mode == AdminDataMode.DEMO_SANDBOX && ctx.isPrimarySuperAdmin && preview != null && preview != AdminRole.NORMAL_USER) {
                    val demoSellerStats = if (preview == AdminRole.COIN_SELLER) {
                        Triple(5_000_000L, 1_500_000L, 20_000_000L)
                    } else {
                        Triple(ctx.sellerInventoryCoins, ctx.sellerTotalDistributedCoins, ctx.sellerMaxLimitCoins)
                    }
                    ctx.copy(
                        role = preview,
                        sellerInventoryCoins = demoSellerStats.first,
                        sellerTotalDistributedCoins = demoSellerStats.second,
                        sellerMaxLimitCoins = demoSellerStats.third
                    )
                } else {
                    ctx
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminAccessContext())

    val managedUsers: StateFlow<List<AdminManagedUser>> = combine(
        _dataMode,
        activeAccessContext
    ) { mode, access -> mode to access }
        .flatMapLatest { (mode, access) ->
            activeBackend(mode).observeUsers(access)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredUsers: StateFlow<List<AdminManagedUser>> = combine(
        managedUsers,
        _userSearchQuery
    ) { users, query ->
        val q = query.trim()
        if (q.isEmpty()) users
        else users.filter { u ->
            u.zikuId.contains(q, ignoreCase = true) ||
                u.displayName.contains(q, ignoreCase = true) ||
                u.email.contains(q, ignoreCase = true) ||
                u.role.displayTitle.contains(q, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<AdminCoinTransaction>> = combine(
        _dataMode,
        activeAccessContext
    ) { mode, access -> mode to access }
        .flatMapLatest { (mode, access) ->
            activeBackend(mode).observeTransactions(access)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredTransactions: StateFlow<List<AdminCoinTransaction>> = combine(
        transactions,
        _txFilters
    ) { txs, filters ->
        val uidQ = filters.userIdQuery.trim()
        val sellerQ = filters.sellerIdQuery.trim()
        val cutoffMillis = filters.dateFilter.days?.let { days ->
            System.currentTimeMillis() - (days.toLong() * 86_400_000L)
        }
        txs.filter { tx ->
            val matchUser = uidQ.isEmpty() ||
                tx.receiverZikuId.contains(uidQ, ignoreCase = true) ||
                tx.receiverName.contains(uidQ, ignoreCase = true)
            val matchSeller = sellerQ.isEmpty() ||
                tx.senderZikuId.contains(sellerQ, ignoreCase = true) ||
                tx.senderName.contains(sellerQ, ignoreCase = true)
            val matchType = when (filters.typeFilter) {
                TransactionTypeFilter.ALL -> true
                TransactionTypeFilter.ADDED -> tx.txType in listOf("ADMIN_ADD", "SELLER_ALLOC_ADD")
                TransactionTypeFilter.DEDUCTED -> tx.txType in listOf("ADMIN_DEDUCT", "SELLER_ALLOC_DEDUCT")
                TransactionTypeFilter.SELLER_TRANSFER -> tx.txType == "SELLER_TRANSFER"
            }
            val matchStatus = filters.statusFilter == "ALL" || tx.status.equals(filters.statusFilter, ignoreCase = true)
            val matchDate = cutoffMillis == null || (tx.createdAt?.toDate()?.time ?: System.currentTimeMillis()) >= cutoffMillis
            matchUser && matchSeller && matchType && matchStatus && matchDate
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activityLogs: StateFlow<List<AdminActivityLog>> = combine(
        _dataMode,
        activeAccessContext
    ) { mode, access -> mode to access }
        .flatMapLatest { (mode, access) ->
            activeBackend(mode).observeActivityLogs(access)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sellerRequests: StateFlow<List<AdminSellerRequest>> = combine(
        _dataMode,
        activeAccessContext
    ) { mode, access -> mode to access }
        .flatMapLatest { (mode, access) ->
            activeBackend(mode).observeSellerRequests(access)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val supportTickets: StateFlow<List<AdminSupportTicket>> = combine(
        _dataMode,
        activeAccessContext
    ) { mode, access -> mode to access }
        .flatMapLatest { (mode, access) ->
            activeBackend(mode).observeSupportTickets(access)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rooms: StateFlow<List<VoiceRoom>> = combine(
        _dataMode,
        activeAccessContext
    ) { mode, access -> mode to access }
        .flatMapLatest { (mode, access) ->
            activeBackend(mode).observeRooms(access)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardMetrics: StateFlow<AdminDashboardMetrics> = combine(
        managedUsers,
        rooms,
        transactions
    ) { users, roomList, txList ->
        AdminDashboardMetrics(
            totalRegisteredUsers = users.size,
            activeUsers = users.count { it.accountStatus == AccountStatus.ACTIVE },
            totalVoiceRooms = roomList.count { it.active },
            onlineUsers = roomList.filter { it.active }.sumOf { maxOf(1, it.activeCount) },
            totalManagers = users.count { it.role == AdminRole.MANAGER },
            totalCsWorkMembers = users.count { it.role == AdminRole.CS_WORK },
            totalCoinSellers = users.count { it.role == AdminRole.COIN_SELLER },
            totalCoinsDistributed = txList
                .filter { it.status == "COMPLETED" && it.txType in listOf("ADMIN_ADD", "SELLER_TRANSFER") }
                .sumOf { it.amountCoins }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminDashboardMetrics())

    fun selectSection(section: AdminSection) {
        val allowed = activeAccessContext.value.allowedSections()
        _selectedSection.value = if (section in allowed) section else AdminSection.DASHBOARD
    }

    fun setDataMode(mode: AdminDataMode) {
        _dataMode.value = mode
        if (mode == AdminDataMode.LIVE_FIREBASE) {
            _demoRolePreview.value = null
        }
        _selectedSection.value = AdminSection.DASHBOARD
    }

    fun setDemoRolePreview(role: AdminRole?) {
        val liveCtx = liveAccessContext.value
        if (!liveCtx.isPrimarySuperAdmin || _dataMode.value != AdminDataMode.DEMO_SANDBOX) {
            _demoRolePreview.value = null
            return
        }
        _demoRolePreview.value = role
        _selectedSection.value = AdminSection.DASHBOARD
    }

    fun setUserSearchQuery(query: String) {
        _userSearchQuery.value = query
    }

    fun updateTxFilters(transform: (TransactionFilterState) -> TransactionFilterState) {
        _txFilters.update(transform)
    }

    fun assignRole(targetUser: AdminManagedUser, newRole: AdminRole) {
        runAdminAction {
            activeBackend(_dataMode.value)
                .assignRole(activeAccessContext.value, targetUser, newRole)
        }
    }

    fun updateAccountStatus(targetUser: AdminManagedUser, newStatus: AccountStatus, reason: String) {
        runAdminAction {
            activeBackend(_dataMode.value)
                .updateUserAccountStatus(activeAccessContext.value, targetUser, newStatus, reason)
        }
    }

    fun updateStaffPermissionStatus(targetUser: AdminManagedUser, newStatus: PermissionStatus) {
        runAdminAction {
            activeBackend(_dataMode.value)
                .updateStaffPermissionStatus(activeAccessContext.value, targetUser, newStatus)
        }
    }

    fun adjustUserCoins(
        targetUser: AdminManagedUser,
        isAdd: Boolean,
        amountCoins: Long,
        note: String
    ) {
        runAdminAction {
            val result = activeBackend(_dataMode.value)
                .adjustUserCoins(activeAccessContext.value, targetUser, isAdd, amountCoins, note)
            result.map { tx ->
                "${if (isAdd) "+" else "-"}${formatIndianCoins(tx.amountCoins)} Coins for ${tx.receiverName} (ID:${tx.receiverZikuId}) • New Bal: ${formatIndianCoins(tx.newBalance)} • Ref ${tx.txCode}"
            }
        }
    }

    fun adjustSellerAllocation(
        seller: AdminManagedUser,
        isAdd: Boolean,
        amountCoins: Long,
        maxLimitCoins: Long?
    ) {
        runAdminAction {
            activeBackend(_dataMode.value)
                .adjustSellerAllocation(activeAccessContext.value, seller, isAdd, amountCoins, maxLimitCoins)
        }
    }

    fun distributeCoinsAsSeller(
        targetUser: AdminManagedUser,
        amountCoins: Long,
        note: String
    ) {
        runAdminAction {
            val result = activeBackend(_dataMode.value)
                .distributeCoinsAsSeller(activeAccessContext.value, targetUser, amountCoins, note)
            result.map { tx ->
                "Sent ${formatIndianCoins(tx.amountCoins)} Coins to ${tx.receiverName} (ID:${tx.receiverZikuId}) • Ref ${tx.txCode}"
            }
        }
    }

    fun submitSellerAllocationRequest(requestedCoins: Long, note: String) {
        runAdminAction {
            activeBackend(_dataMode.value)
                .submitSellerAllocationRequest(activeAccessContext.value, requestedCoins, note)
        }
    }

    fun reviewSellerAllocationRequest(request: AdminSellerRequest, approve: Boolean) {
        runAdminAction {
            activeBackend(_dataMode.value)
                .reviewSellerAllocationRequest(activeAccessContext.value, request, approve)
        }
    }

    fun moderateVoiceRoom(room: VoiceRoom, setActive: Boolean, reason: String) {
        runAdminAction {
            activeBackend(_dataMode.value)
                .moderateVoiceRoom(activeAccessContext.value, room, setActive, reason)
        }
    }

    fun updateSupportTicket(ticket: AdminSupportTicket, newStatus: String, replyText: String) {
        runAdminAction {
            activeBackend(_dataMode.value)
                .updateSupportTicket(activeAccessContext.value, ticket, newStatus, replyText)
        }
    }

    private fun runAdminAction(block: suspend () -> Result<String>) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = block()
                res.onSuccess { msg -> _adminToast.emit(msg) }
                res.onFailure { err -> _adminToast.emit(err.message ?: "Admin action failed.") }
            } finally {
                _isBusy.value = false
            }
        }
    }
}
