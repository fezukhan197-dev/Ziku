package com.example.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import java.util.UUID

interface AdminPanelBackend {
    fun observeAccessContext(currentUser: UserPrivate, firebaseUser: FirebaseUser?): Flow<AdminAccessContext>
    fun observeUsers(access: AdminAccessContext): Flow<List<AdminManagedUser>>
    fun observeTransactions(access: AdminAccessContext): Flow<List<AdminCoinTransaction>>
    fun observeActivityLogs(access: AdminAccessContext): Flow<List<AdminActivityLog>>
    fun observeSellerRequests(access: AdminAccessContext): Flow<List<AdminSellerRequest>>
    fun observeSupportTickets(access: AdminAccessContext): Flow<List<AdminSupportTicket>>
    fun observeRooms(access: AdminAccessContext): Flow<List<VoiceRoom>>

    suspend fun assignRole(
        actor: AdminAccessContext,
        targetUser: AdminManagedUser,
        newRole: AdminRole
    ): Result<String>

    suspend fun updateUserAccountStatus(
        actor: AdminAccessContext,
        targetUser: AdminManagedUser,
        newStatus: AccountStatus,
        reason: String
    ): Result<String>

    suspend fun updateStaffPermissionStatus(
        actor: AdminAccessContext,
        targetUser: AdminManagedUser,
        newStatus: PermissionStatus
    ): Result<String>

    suspend fun adjustUserCoins(
        actor: AdminAccessContext,
        targetUser: AdminManagedUser,
        isAdd: Boolean,
        amountCoins: Long,
        note: String
    ): Result<AdminCoinTransaction>

    suspend fun adjustSellerAllocation(
        actor: AdminAccessContext,
        seller: AdminManagedUser,
        isAdd: Boolean,
        amountCoins: Long,
        maxLimitCoins: Long?
    ): Result<String>

    suspend fun distributeCoinsAsSeller(
        actor: AdminAccessContext,
        targetUser: AdminManagedUser,
        amountCoins: Long,
        note: String
    ): Result<AdminCoinTransaction>

    suspend fun submitSellerAllocationRequest(
        actor: AdminAccessContext,
        requestedCoins: Long,
        note: String
    ): Result<String>

    suspend fun reviewSellerAllocationRequest(
        actor: AdminAccessContext,
        request: AdminSellerRequest,
        approve: Boolean
    ): Result<String>

    suspend fun moderateVoiceRoom(
        actor: AdminAccessContext,
        room: VoiceRoom,
        setActive: Boolean,
        reason: String
    ): Result<String>

    suspend fun updateSupportTicket(
        actor: AdminAccessContext,
        ticket: AdminSupportTicket,
        newStatus: String,
        replyText: String
    ): Result<String>
}

@OptIn(ExperimentalCoroutinesApi::class)
class FirebaseAdminPanelService(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) : AdminPanelBackend {

    private fun generateTxCode(prefix: String): String {
        val shortId = UUID.randomUUID().toString().replace("-", "").take(8).uppercase()
        return "$prefix-$shortId"
    }

    override fun observeAccessContext(
        currentUser: UserPrivate,
        firebaseUser: FirebaseUser?
    ): Flow<AdminAccessContext> {
        val uid = auth.currentUser?.uid ?: currentUser.userId
        val email = (firebaseUser?.email ?: currentUser.email).trim()
        val emailVerified = firebaseUser?.isEmailVerified == true
        val isPrimary = isVerifiedPrimarySuperAdmin(email, emailVerified)

        return db.collection("admin_roles").document(uid)
            .snapshots()
            .map { snap ->
                val record = if (snap.exists()) {
                    snap.toObject(AdminRoleRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null

                if (isPrimary) {
                    AdminAccessContext(
                        uid = uid,
                        zikuId = currentUser.zikuId.ifBlank { record?.zikuId.orEmpty() },
                        displayName = currentUser.displayName.ifBlank { "Primary Super Admin" },
                        email = email,
                        emailVerified = true,
                        isPrimarySuperAdmin = true,
                        role = AdminRole.SUPER_ADMIN,
                        permissionStatus = PermissionStatus.ACTIVE,
                        accountStatus = AccountStatus.ACTIVE,
                        sellerInventoryCoins = record?.sellerInventoryCoins ?: 0L,
                        sellerTotalDistributedCoins = record?.sellerTotalDistributedCoins ?: 0L,
                        sellerMaxLimitCoins = record?.sellerMaxLimitCoins ?: 0L
                    )
                } else if (record != null) {
                    AdminAccessContext(
                        uid = uid,
                        zikuId = currentUser.zikuId.ifBlank { record.zikuId },
                        displayName = currentUser.displayName.ifBlank { record.displayName },
                        email = email.ifBlank { record.email },
                        emailVerified = emailVerified,
                        isPrimarySuperAdmin = false,
                        role = record.roleEnum,
                        permissionStatus = record.permissionEnum,
                        accountStatus = AccountStatus.fromRaw(
                            if (currentUser.accountStatus == AccountStatus.SUSPENDED.name) {
                                AccountStatus.SUSPENDED.name
                            } else {
                                record.accountStatus
                            }
                        ),
                        sellerInventoryCoins = record.sellerInventoryCoins,
                        sellerTotalDistributedCoins = record.sellerTotalDistributedCoins,
                        sellerMaxLimitCoins = record.sellerMaxLimitCoins
                    )
                } else {
                    AdminAccessContext(
                        uid = uid,
                        zikuId = currentUser.zikuId,
                        displayName = currentUser.displayName,
                        email = email,
                        emailVerified = emailVerified,
                        isPrimarySuperAdmin = false,
                        role = AdminRole.fromRaw(currentUser.role).let {
                            // Unbacked SUPER_ADMIN claims in users doc are ignored unless backed by admin_roles
                            if (it == AdminRole.SUPER_ADMIN) AdminRole.NORMAL_USER else it
                        },
                        permissionStatus = PermissionStatus.ACTIVE,
                        accountStatus = AccountStatus.fromRaw(currentUser.accountStatus)
                    )
                }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(
                    AdminAccessContext(
                        uid = uid,
                        zikuId = currentUser.zikuId,
                        displayName = currentUser.displayName,
                        email = email,
                        emailVerified = emailVerified,
                        isPrimarySuperAdmin = isPrimary,
                        role = if (isPrimary) AdminRole.SUPER_ADMIN else AdminRole.NORMAL_USER,
                        permissionStatus = PermissionStatus.ACTIVE,
                        accountStatus = AccountStatus.fromRaw(currentUser.accountStatus)
                    )
                )
            }
    }

    override fun observeUsers(access: AdminAccessContext): Flow<List<AdminManagedUser>> {
        if (!access.canAccessAdminPanel) return flowOf(emptyList())
        return when (access.role) {
            AdminRole.SUPER_ADMIN -> {
                val usersFlow = db.collection("users").snapshots().map { snap ->
                    snap.toObjects(UserPrivate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                val rolesFlow = db.collection("admin_roles").snapshots().map { snap ->
                    snap.toObjects(AdminRoleRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }.catch { emit(emptyList()) }

                combine(usersFlow, rolesFlow) { users, roles ->
                    val roleByUid = roles.associateBy { it.userId }
                    users.map { u ->
                        val r = roleByUid[u.userId]
                        val isPrimary = u.email.trim().equals(PRIMARY_SUPER_ADMIN_EMAIL, ignoreCase = true) ||
                            r?.primarySuperAdmin == true
                        AdminManagedUser(
                            uid = u.userId,
                            zikuId = u.zikuId,
                            displayName = u.displayName,
                            email = u.email,
                            photoUrl = u.photoUrl,
                            country = u.country,
                            role = if (isPrimary) AdminRole.SUPER_ADMIN else (r?.roleEnum ?: AdminRole.fromRaw(u.role)),
                            permissionStatus = r?.permissionEnum ?: PermissionStatus.ACTIVE,
                            accountStatus = AccountStatus.fromRaw(u.accountStatus),
                            coins = u.coins,
                            userLevel = u.userLevel,
                            vipLevel = u.vipLevel,
                            svipLevel = u.svipLevel,
                            sellerInventoryCoins = r?.sellerInventoryCoins ?: 0L,
                            sellerTotalDistributedCoins = r?.sellerTotalDistributedCoins ?: 0L,
                            sellerMaxLimitCoins = r?.sellerMaxLimitCoins ?: 0L,
                            isPrimarySuperAdmin = isPrimary,
                            createdAt = u.createdAt,
                            isDemo = false
                        )
                    }.sortedWith(
                        compareByDescending<AdminManagedUser> { it.isPrimarySuperAdmin }
                            .thenByDescending { it.role.hierarchyLevel }
                            .thenByDescending { it.coins }
                    )
                }.catch { emit(emptyList()) }
            }
            AdminRole.MANAGER -> {
                db.collection("users").snapshots().map { snap ->
                    snap.toObjects(UserPrivate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { u ->
                            val isPrimary = u.email.trim().equals(PRIMARY_SUPER_ADMIN_EMAIL, ignoreCase = true)
                            AdminManagedUser(
                                uid = u.userId,
                                zikuId = u.zikuId,
                                displayName = u.displayName,
                                email = u.email,
                                photoUrl = u.photoUrl,
                                country = u.country,
                                role = if (isPrimary) AdminRole.SUPER_ADMIN else AdminRole.fromRaw(u.role),
                                permissionStatus = PermissionStatus.ACTIVE,
                                accountStatus = AccountStatus.fromRaw(u.accountStatus),
                                coins = u.coins,
                                userLevel = u.userLevel,
                                vipLevel = u.vipLevel,
                                svipLevel = u.svipLevel,
                                isPrimarySuperAdmin = isPrimary,
                                createdAt = u.createdAt,
                                isDemo = false
                            )
                        }
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }.catch { emit(emptyList()) }
            }
            AdminRole.CS_WORK, AdminRole.COIN_SELLER -> {
                db.collection("public_profiles")
                    .whereEqualTo("searchable", true)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .map { p ->
                                AdminManagedUser(
                                    uid = p.userId,
                                    zikuId = p.zikuId,
                                    displayName = p.displayName,
                                    photoUrl = p.photoUrl,
                                    country = p.country,
                                    role = AdminRole.fromRaw(p.role),
                                    permissionStatus = PermissionStatus.ACTIVE,
                                    accountStatus = AccountStatus.fromRaw(p.accountStatus),
                                    coins = 0L, // Hidden for CS Work & Coin Sellers in public profile view
                                    userLevel = p.userLevel,
                                    vipLevel = p.vipLevel,
                                    svipLevel = p.svipLevel,
                                    isPrimarySuperAdmin = p.role == AdminRole.SUPER_ADMIN.name,
                                    createdAt = p.createdAt,
                                    isDemo = false
                                )
                            }
                            .sortedBy { it.displayName.lowercase() }
                    }.catch { emit(emptyList()) }
            }
            AdminRole.NORMAL_USER -> flowOf(emptyList())
        }
    }

    override fun observeTransactions(access: AdminAccessContext): Flow<List<AdminCoinTransaction>> {
        if (!access.canAccessAdminPanel) return flowOf(emptyList())
        return when (access.role) {
            AdminRole.SUPER_ADMIN -> {
                db.collection("admin_transactions")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .snapshots()
                    .map { it.toObjects(AdminCoinTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { emit(emptyList()) }
            }
            AdminRole.COIN_SELLER -> {
                db.collection("admin_transactions")
                    .whereEqualTo("senderUid", access.uid)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(AdminCoinTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                    }
                    .catch { emit(emptyList()) }
            }
            else -> flowOf(emptyList())
        }
    }

    override fun observeActivityLogs(access: AdminAccessContext): Flow<List<AdminActivityLog>> {
        if (!access.canAccessAdminPanel) return flowOf(emptyList())
        return if (access.role == AdminRole.SUPER_ADMIN) {
            db.collection("admin_activity_logs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(AdminActivityLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { emit(emptyList()) }
        } else {
            db.collection("admin_activity_logs")
                .whereEqualTo("adminUid", access.uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminActivityLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { emit(emptyList()) }
        }
    }

    override fun observeSellerRequests(access: AdminAccessContext): Flow<List<AdminSellerRequest>> {
        if (!access.canAccessAdminPanel) return flowOf(emptyList())
        return when (access.role) {
            AdminRole.SUPER_ADMIN -> {
                db.collection("admin_seller_requests")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .snapshots()
                    .map { it.toObjects(AdminSellerRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { emit(emptyList()) }
            }
            AdminRole.COIN_SELLER -> {
                db.collection("admin_seller_requests")
                    .whereEqualTo("sellerUid", access.uid)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(AdminSellerRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                    }
                    .catch { emit(emptyList()) }
            }
            else -> flowOf(emptyList())
        }
    }

    override fun observeSupportTickets(access: AdminAccessContext): Flow<List<AdminSupportTicket>> {
        if (!access.canAccessAdminPanel) return flowOf(emptyList())
        return when (access.role) {
            AdminRole.SUPER_ADMIN, AdminRole.MANAGER, AdminRole.CS_WORK -> {
                db.collection("admin_support_tickets")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .snapshots()
                    .map { it.toObjects(AdminSupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { emit(emptyList()) }
            }
            else -> flowOf(emptyList())
        }
    }

    override fun observeRooms(access: AdminAccessContext): Flow<List<VoiceRoom>> {
        if (!access.canAccessAdminPanel) return flowOf(emptyList())
        return if (access.role == AdminRole.SUPER_ADMIN || access.role == AdminRole.MANAGER) {
            db.collection("rooms")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VoiceRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.activeCount }
                }
                .catch { emit(emptyList()) }
        } else {
            db.collection("rooms")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(VoiceRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.activeCount }
                }
                .catch { emit(emptyList()) }
        }
    }

    override suspend fun assignRole(
        actor: AdminAccessContext,
        targetUser: AdminManagedUser,
        newRole: AdminRole
    ): Result<String> = runCatchingAdmin {
        require(actor.canAccessAdminPanel && actor.role == AdminRole.SUPER_ADMIN) {
            "Only an active Super Admin can assign or remove roles."
        }
        require(!targetUser.isPrimarySuperAdmin || actor.isPrimarySuperAdmin) {
            "Primary Super Admin account ($PRIMARY_SUPER_ADMIN_EMAIL) is protected and cannot be modified."
        }
        if (targetUser.isPrimarySuperAdmin && newRole != AdminRole.SUPER_ADMIN) {
            throw IllegalStateException("Primary Super Admin account cannot be demoted or removed.")
        }
        if (newRole == AdminRole.SUPER_ADMIN) {
            require(actor.isPrimarySuperAdmin) {
                "Only the Primary Super Admin ($PRIMARY_SUPER_ADMIN_EMAIL) can assign SUPER ADMIN."
            }
        }

        val roleRef = db.collection("admin_roles").document(targetUser.uid)
        val userRef = db.collection("users").document(targetUser.uid)
        val pubRef = db.collection("public_profiles").document(targetUser.uid)
        val logRef = db.collection("admin_activity_logs").document()

        db.runTransaction { tx ->
            val roleSnap = tx.get(roleRef)
            val userSnap = tx.get(userRef)
            val pubSnap = tx.get(pubRef)
            val existingEmail = userSnap.getString("email") ?: targetUser.email
            if (existingEmail.trim().equals(PRIMARY_SUPER_ADMIN_EMAIL, ignoreCase = true) &&
                newRole != AdminRole.SUPER_ADMIN
            ) {
                throw IllegalStateException("Primary Super Admin account is permanently protected.")
            }

            tx.update(
                userRef,
                mapOf(
                    "role" to newRole.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (pubSnap.exists()) {
                tx.update(
                    pubRef,
                    mapOf(
                        "role" to newRole.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (!roleSnap.exists()) {
                tx.set(
                    roleRef,
                    mapOf(
                        "userId" to targetUser.uid,
                        "zikuId" to targetUser.zikuId,
                        "displayName" to targetUser.displayName.ifBlank { "Ziku User" }.take(60),
                        "email" to existingEmail.take(150),
                        "role" to newRole.name,
                        "permissionStatus" to PermissionStatus.ACTIVE.name,
                        "accountStatus" to targetUser.accountStatus.name,
                        "primarySuperAdmin" to false,
                        "sellerInventoryCoins" to 0L,
                        "sellerTotalDistributedCoins" to 0L,
                        "sellerMaxLimitCoins" to if (newRole == AdminRole.COIN_SELLER) 10_000_000L else 0L,
                        "assignedByUid" to actor.uid,
                        "assignedByEmail" to actor.email.take(150),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to targetUser.displayName.ifBlank { "Ziku User" }.take(60),
                    "role" to newRole.name,
                    "permissionStatus" to PermissionStatus.ACTIVE.name,
                    "assignedByUid" to actor.uid,
                    "assignedByEmail" to actor.email.take(150),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (newRole != AdminRole.COIN_SELLER) {
                    updates["sellerInventoryCoins"] = 0L
                    updates["sellerMaxLimitCoins"] = 0L
                }
                tx.update(roleRef, updates)
            }

            tx.set(
                logRef,
                buildActivityLogMap(
                    actor = actor,
                    action = "ASSIGN_ROLE",
                    targetUid = targetUser.uid,
                    targetZikuId = targetUser.zikuId,
                    targetName = targetUser.displayName,
                    details = "Changed role ${targetUser.role.displayTitle} -> ${newRole.displayTitle}",
                    result = "SUCCESS"
                )
            )
        }.await()

        "${targetUser.displayName} is now ${newRole.displayTitle}."
    }

    override suspend fun updateUserAccountStatus(
        actor: AdminAccessContext,
        targetUser: AdminManagedUser,
        newStatus: AccountStatus,
        reason: String
    ): Result<String> = runCatchingAdmin {
        require(actor.canAccessAdminPanel) { "Access denied." }
        require(!targetUser.isPrimarySuperAdmin) {
            "Primary Super Admin account ($PRIMARY_SUPER_ADMIN_EMAIL) cannot be suspended."
        }
        val cleanReason = reason.trim().ifBlank { "Admin moderation action" }.take(180)
        when (actor.role) {
            AdminRole.SUPER_ADMIN -> Unit
            AdminRole.MANAGER -> {
                require(targetUser.role == AdminRole.NORMAL_USER) {
                    "Managers can only moderate Normal User accounts."
                }
            }
            else -> throw IllegalStateException("Your role cannot suspend or reactivate accounts.")
        }

        val userRef = db.collection("users").document(targetUser.uid)
        val pubRef = db.collection("public_profiles").document(targetUser.uid)
        val roleRef = db.collection("admin_roles").document(targetUser.uid)
        val logRef = db.collection("admin_activity_logs").document()

        db.runTransaction { tx ->
            val userSnap = tx.get(userRef)
            val pubSnap = tx.get(pubRef)
            val roleSnap = if (actor.role == AdminRole.SUPER_ADMIN) tx.get(roleRef) else null

            val targetEmail = userSnap.getString("email") ?: targetUser.email
            if (targetEmail.trim().equals(PRIMARY_SUPER_ADMIN_EMAIL, ignoreCase = true)) {
                throw IllegalStateException("Primary Super Admin cannot be suspended.")
            }

            tx.update(
                userRef,
                mapOf(
                    "accountStatus" to newStatus.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (pubSnap.exists()) {
                tx.update(
                    pubRef,
                    mapOf(
                        "accountStatus" to newStatus.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (actor.role == AdminRole.SUPER_ADMIN && roleSnap != null && roleSnap.exists()) {
                tx.update(
                    roleRef,
                    mapOf(
                        "accountStatus" to newStatus.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            tx.set(
                logRef,
                buildActivityLogMap(
                    actor = actor,
                    action = if (newStatus == AccountStatus.SUSPENDED) "SUSPEND_USER" else "REACTIVATE_USER",
                    targetUid = targetUser.uid,
                    targetZikuId = targetUser.zikuId,
                    targetName = targetUser.displayName,
                    details = "Account status -> ${newStatus.name}. Reason: $cleanReason",
                    result = "SUCCESS"
                )
            )
        }.await()

        "${targetUser.displayName} account marked ${newStatus.name}."
    }

    override suspend fun updateStaffPermissionStatus(
        actor: AdminAccessContext,
        targetUser: AdminManagedUser,
        newStatus: PermissionStatus
    ): Result<String> = runCatchingAdmin {
        require(actor.canAccessAdminPanel && actor.role == AdminRole.SUPER_ADMIN) {
            "Only Super Admin can suspend or reactivate staff permissions."
        }
        require(!targetUser.isPrimarySuperAdmin) {
            "Primary Super Admin permissions cannot be suspended."
        }

        val roleRef = db.collection("admin_roles").document(targetUser.uid)
        val logRef = db.collection("admin_activity_logs").document()

        db.runTransaction { tx ->
            val roleSnap = tx.get(roleRef)
            require(roleSnap.exists()) { "Staff role record not found for ${targetUser.displayName}." }
            if (roleSnap.getBoolean("primarySuperAdmin") == true) {
                throw IllegalStateException("Primary Super Admin permissions are protected.")
            }
            tx.update(
                roleRef,
                mapOf(
                    "permissionStatus" to newStatus.name,
                    "assignedByUid" to actor.uid,
                    "assignedByEmail" to actor.email.take(150),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            tx.set(
                logRef,
                buildActivityLogMap(
                    actor = actor,
                    action = if (newStatus == PermissionStatus.SUSPENDED) "SUSPEND_STAFF_PERM" else "REACTIVATE_STAFF_PERM",
                    targetUid = targetUser.uid,
                    targetZikuId = targetUser.zikuId,
                    targetName = targetUser.displayName,
                    details = "${targetUser.role.displayTitle} permission -> ${newStatus.name}",
                    result = "SUCCESS"
                )
            )
        }.await()

        "${targetUser.displayName} (${targetUser.role.displayTitle}) permission is now ${newStatus.name}."
    }

    override suspend fun adjustUserCoins(
        actor: AdminAccessContext,
        targetUser: AdminManagedUser,
        isAdd: Boolean,
        amountCoins: Long,
        note: String
    ): Result<AdminCoinTransaction> = runCatchingAdmin {
        require(actor.canAccessAdminPanel && actor.role == AdminRole.SUPER_ADMIN) {
            "Only an active Super Admin can directly add or deduct user coins."
        }
        require(amountCoins > 0L) { "Coin amount must be greater than zero." }
        val cleanNote = note.trim().ifBlank {
            if (isAdd) "Super Admin Coin Credit" else "Super Admin Coin Deduction"
        }.take(200)
        val txCode = generateTxCode(if (isAdd) "ADM-ADD" else "ADM-SUB")
        val txType = if (isAdd) "ADMIN_ADD" else "ADMIN_DEDUCT"

        val userRef = db.collection("users").document(targetUser.uid)
        val adminTxRef = db.collection("admin_transactions").document()
        val userTxRef = userRef.collection("transactions").document()
        val notifRef = userRef.collection("notifications").document()
        val logRef = db.collection("admin_activity_logs").document()

        val resultTx = db.runTransaction { tx ->
            val snap = tx.get(userRef)
            require(snap.exists()) { "User ID ${targetUser.zikuId} does not exist." }
            val currentCoins = snap.getLong("coins") ?: 0L
            val targetName = (snap.getString("displayName") ?: targetUser.displayName).ifBlank { "Ziku User" }.take(60)
            val targetZikuId = (snap.getString("zikuId") ?: targetUser.zikuId).ifBlank { "100000" }.take(16)

            val newBalance = if (isAdd) {
                currentCoins + amountCoins
            } else {
                if (currentCoins < amountCoins) {
                    throw IllegalStateException(
                        "Insufficient user balance (${formatIndianCoins(currentCoins)}) to deduct ${formatIndianCoins(amountCoins)}!"
                    )
                }
                currentCoins - amountCoins
            }

            tx.update(
                userRef,
                mapOf(
                    "coins" to newBalance,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            tx.set(
                adminTxRef,
                mapOf(
                    "txCode" to txCode,
                    "senderUid" to actor.uid,
                    "senderZikuId" to actor.zikuId.ifBlank { "ADMIN" },
                    "senderName" to actor.displayName.ifBlank { "Super Admin" }.take(60),
                    "senderRole" to AdminRole.SUPER_ADMIN.name,
                    "receiverUid" to targetUser.uid,
                    "receiverZikuId" to targetZikuId,
                    "receiverName" to targetName,
                    "txType" to txType,
                    "amountCoins" to amountCoins,
                    "previousBalance" to currentCoins,
                    "newBalance" to newBalance,
                    "status" to "COMPLETED",
                    "note" to cleanNote,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            tx.set(
                userTxRef,
                mapOf(
                    "userId" to targetUser.uid,
                    "title" to if (isAdd) "Admin Credit (+${formatIndianCoins(amountCoins)})" else "Admin Deduction (-${formatIndianCoins(amountCoins)})",
                    "amountCoins" to (if (isAdd) amountCoins else -amountCoins),
                    "amountInr" to 0,
                    "txType" to txType,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            tx.set(
                notifRef,
                mapOf(
                    "userId" to targetUser.uid,
                    "title" to if (isAdd) "Coins Credited by Admin" else "Wallet Adjusted by Admin",
                    "body" to "${if (isAdd) "+" else "-"}${formatIndianCoins(amountCoins)} Coins • Ref $txCode • New Balance: ${formatIndianCoins(newBalance)}",
                    "category" to "REWARD",
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            tx.set(
                logRef,
                buildActivityLogMap(
                    actor = actor,
                    action = if (isAdd) "ADMIN_ADD_COINS" else "ADMIN_DEDUCT_COINS",
                    targetUid = targetUser.uid,
                    targetZikuId = targetZikuId,
                    targetName = targetName,
                    details = "${if (isAdd) "+" else "-"}$amountCoins coins ($currentCoins -> $newBalance) [$txCode] $cleanNote",
                    result = "SUCCESS"
                )
            )

            AdminCoinTransaction(
                id = adminTxRef.id,
                txCode = txCode,
                senderUid = actor.uid,
                senderZikuId = actor.zikuId,
                senderName = actor.displayName,
                senderRole = AdminRole.SUPER_ADMIN.name,
                receiverUid = targetUser.uid,
                receiverZikuId = targetZikuId,
                receiverName = targetName,
                txType = txType,
                amountCoins = amountCoins,
                previousBalance = currentCoins,
                newBalance = newBalance,
                status = "COMPLETED",
                note = cleanNote,
                createdAt = Timestamp.now(),
                isDemo = false
            )
        }.await()

        resultTx
    }

    override suspend fun adjustSellerAllocation(
        actor: AdminAccessContext,
        seller: AdminManagedUser,
        isAdd: Boolean,
        amountCoins: Long,
        maxLimitCoins: Long?
    ): Result<String> = runCatchingAdmin {
        require(actor.canAccessAdminPanel && actor.role == AdminRole.SUPER_ADMIN) {
            "Only Super Admin can allocate or adjust Coin Seller inventory."
        }
        require(seller.role == AdminRole.COIN_SELLER) {
            "${seller.displayName} must have the COIN SELLER role before receiving seller inventory."
        }
        require(amountCoins >= 0L) { "Inventory amount cannot be negative." }

        val roleRef = db.collection("admin_roles").document(seller.uid)
        val adminTxRef = db.collection("admin_transactions").document()
        val logRef = db.collection("admin_activity_logs").document()
        val txCode = generateTxCode(if (isAdd) "ALLOC-ADD" else "ALLOC-SUB")

        val newInventory = db.runTransaction { tx ->
            val roleSnap = tx.get(roleRef)
            require(roleSnap.exists()) { "Coin Seller role record not found." }
            val currentInv = roleSnap.getLong("sellerInventoryCoins") ?: 0L
            val currentMax = roleSnap.getLong("sellerMaxLimitCoins") ?: 0L
            val updatedInv = if (isAdd) {
                currentInv + amountCoins
            } else {
                if (currentInv < amountCoins) {
                    throw IllegalStateException("Seller inventory (${formatIndianCoins(currentInv)}) is less than deduction amount.")
                }
                currentInv - amountCoins
            }
            val updatedMax = maxLimitCoins?.coerceAtLeast(updatedInv) ?: maxOf(currentMax, updatedInv)

            tx.update(
                roleRef,
                mapOf(
                    "sellerInventoryCoins" to updatedInv,
                    "sellerMaxLimitCoins" to updatedMax,
                    "assignedByUid" to actor.uid,
                    "assignedByEmail" to actor.email.take(150),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (amountCoins > 0L) {
                tx.set(
                    adminTxRef,
                    mapOf(
                        "txCode" to txCode,
                        "senderUid" to actor.uid,
                        "senderZikuId" to actor.zikuId.ifBlank { "ADMIN" },
                        "senderName" to actor.displayName.ifBlank { "Super Admin" }.take(60),
                        "senderRole" to AdminRole.SUPER_ADMIN.name,
                        "receiverUid" to seller.uid,
                        "receiverZikuId" to seller.zikuId,
                        "receiverName" to seller.displayName.ifBlank { "Coin Seller" }.take(60),
                        "txType" to if (isAdd) "SELLER_ALLOC_ADD" else "SELLER_ALLOC_DEDUCT",
                        "amountCoins" to amountCoins,
                        "previousBalance" to currentInv,
                        "newBalance" to updatedInv,
                        "status" to "COMPLETED",
                        "note" to "Seller inventory allocation (Max cap: ${formatIndianCoins(updatedMax)})",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            tx.set(
                logRef,
                buildActivityLogMap(
                    actor = actor,
                    action = if (isAdd) "SELLER_ALLOC_ADD" else "SELLER_ALLOC_DEDUCT",
                    targetUid = seller.uid,
                    targetZikuId = seller.zikuId,
                    targetName = seller.displayName,
                    details = "Seller inventory ${if (isAdd) "+" else "-"}$amountCoins -> $updatedInv (Cap: $updatedMax)",
                    result = "SUCCESS"
                )
            )
            updatedInv
        }.await()

        "Updated ${seller.displayName}'s seller inventory to ${formatIndianCoins(newInventory)} Coins."
    }

    override suspend fun distributeCoinsAsSeller(
        actor: AdminAccessContext,
        targetUser: AdminManagedUser,
        amountCoins: Long,
        note: String
    ): Result<AdminCoinTransaction> = runCatchingAdmin {
        require(actor.canAccessAdminPanel && actor.role == AdminRole.COIN_SELLER) {
            "Only an active Coin Seller can distribute from seller inventory."
        }
        require(targetUser.uid != actor.uid) {
            "Coin Sellers cannot transfer inventory coins to their own personal wallet."
        }
        require(amountCoins > 0L) { "Transfer amount must be positive." }

        val cleanNote = note.trim().ifBlank { "Official Coin Seller Top-Up" }.take(200)
        val txCode = generateTxCode("SLR-TX")

        val sellerRoleRef = db.collection("admin_roles").document(actor.uid)
        val targetUserRef = db.collection("users").document(targetUser.uid)
        val adminTxRef = db.collection("admin_transactions").document()
        val userTxRef = targetUserRef.collection("transactions").document()
        val notifRef = targetUserRef.collection("notifications").document()
        val logRef = db.collection("admin_activity_logs").document()

        db.runTransaction { tx ->
            val sellerSnap = tx.get(sellerRoleRef)
            val targetSnap = tx.get(targetUserRef)

            require(sellerSnap.exists()) { "Coin Seller permission record not found." }
            require(sellerSnap.getString("role") == AdminRole.COIN_SELLER.name) {
                "Your Coin Seller role is no longer active."
            }
            require(sellerSnap.getString("permissionStatus") == PermissionStatus.ACTIVE.name) {
                "Your Coin Seller permission is suspended."
            }
            require(targetSnap.exists()) { "Target User ID ${targetUser.zikuId} not found." }

            val sellerInv = sellerSnap.getLong("sellerInventoryCoins") ?: 0L
            val sellerDistributed = sellerSnap.getLong("sellerTotalDistributedCoins") ?: 0L
            if (sellerInv < amountCoins) {
                throw IllegalStateException(
                    "Insufficient seller inventory (${formatIndianCoins(sellerInv)}). Request more coins from Super Admin!"
                )
            }

            val prevUserCoins = targetSnap.getLong("coins") ?: 0L
            val nextUserCoins = prevUserCoins + amountCoins
            val targetName = (targetSnap.getString("displayName") ?: targetUser.displayName).ifBlank { "Ziku User" }.take(60)
            val targetZikuId = (targetSnap.getString("zikuId") ?: targetUser.zikuId).ifBlank { "100000" }.take(16)

            tx.update(
                sellerRoleRef,
                mapOf(
                    "sellerInventoryCoins" to (sellerInv - amountCoins),
                    "sellerTotalDistributedCoins" to (sellerDistributed + amountCoins),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            tx.update(
                targetUserRef,
                mapOf(
                    "coins" to nextUserCoins,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            tx.set(
                adminTxRef,
                mapOf(
                    "txCode" to txCode,
                    "senderUid" to actor.uid,
                    "senderZikuId" to actor.zikuId.ifBlank { "SELLER" },
                    "senderName" to actor.displayName.ifBlank { "Coin Seller" }.take(60),
                    "senderRole" to AdminRole.COIN_SELLER.name,
                    "receiverUid" to targetUser.uid,
                    "receiverZikuId" to targetZikuId,
                    "receiverName" to targetName,
                    "txType" to "SELLER_TRANSFER",
                    "amountCoins" to amountCoins,
                    "previousBalance" to prevUserCoins,
                    "newBalance" to nextUserCoins,
                    "status" to "COMPLETED",
                    "note" to cleanNote,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            tx.set(
                userTxRef,
                mapOf(
                    "userId" to targetUser.uid,
                    "title" to "Coin Seller Credit (${actor.displayName})",
                    "amountCoins" to amountCoins,
                    "amountInr" to 0,
                    "txType" to "SELLER_TRANSFER",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            tx.set(
                notifRef,
                mapOf(
                    "userId" to targetUser.uid,
                    "title" to "Received ${formatIndianCoins(amountCoins)} Coins!",
                    "body" to "Coin Seller ${actor.displayName} sent ${formatIndianCoins(amountCoins)} Coins • Ref $txCode",
                    "category" to "REWARD",
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            tx.set(
                logRef,
                buildActivityLogMap(
                    actor = actor,
                    action = "SELLER_DISTRIBUTE",
                    targetUid = targetUser.uid,
                    targetZikuId = targetZikuId,
                    targetName = targetName,
                    details = "Distributed $amountCoins coins [$txCode] • Seller remaining: ${sellerInv - amountCoins}",
                    result = "SUCCESS"
                )
            )

            AdminCoinTransaction(
                id = adminTxRef.id,
                txCode = txCode,
                senderUid = actor.uid,
                senderZikuId = actor.zikuId,
                senderName = actor.displayName,
                senderRole = AdminRole.COIN_SELLER.name,
                receiverUid = targetUser.uid,
                receiverZikuId = targetZikuId,
                receiverName = targetName,
                txType = "SELLER_TRANSFER",
                amountCoins = amountCoins,
                previousBalance = prevUserCoins,
                newBalance = nextUserCoins,
                status = "COMPLETED",
                note = cleanNote,
                createdAt = Timestamp.now(),
                isDemo = false
            )
        }.await()
    }

    override suspend fun submitSellerAllocationRequest(
        actor: AdminAccessContext,
        requestedCoins: Long,
        note: String
    ): Result<String> = runCatchingAdmin {
        require(actor.canAccessAdminPanel && actor.role == AdminRole.COIN_SELLER) {
            "Only active Coin Sellers can submit inventory allocation requests."
        }
        require(requestedCoins > 0L) { "Requested coin quantity must be greater than zero." }
        val cleanNote = note.trim().ifBlank { "Requesting inventory top-up" }.take(200)
        val reqRef = db.collection("admin_seller_requests").document()
        val logRef = db.collection("admin_activity_logs").document()

        val batch = db.batch()
        batch.set(
            reqRef,
            mapOf(
                "sellerUid" to actor.uid,
                "sellerZikuId" to actor.zikuId,
                "sellerName" to actor.displayName.ifBlank { "Coin Seller" }.take(60),
                "requestedCoins" to requestedCoins,
                "note" to cleanNote,
                "status" to "PENDING",
                "reviewedByUid" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            logRef,
            buildActivityLogMap(
                actor = actor,
                action = "SELLER_REQ_SUBMIT",
                targetUid = actor.uid,
                targetZikuId = actor.zikuId,
                targetName = actor.displayName,
                details = "Requested ${formatIndianCoins(requestedCoins)} inventory coins ($cleanNote)",
                result = "SUCCESS"
            )
        )
        batch.commit().await()
        "Inventory request for ${formatIndianCoins(requestedCoins)} Coins submitted to Super Admin."
    }

    override suspend fun reviewSellerAllocationRequest(
        actor: AdminAccessContext,
        request: AdminSellerRequest,
        approve: Boolean
    ): Result<String> = runCatchingAdmin {
        require(actor.canAccessAdminPanel && actor.role == AdminRole.SUPER_ADMIN) {
            "Only Super Admin can approve or reject seller requests."
        }
        val reqRef = db.collection("admin_seller_requests").document(request.id)
        val roleRef = db.collection("admin_roles").document(request.sellerUid)
        val adminTxRef = db.collection("admin_transactions").document()
        val logRef = db.collection("admin_activity_logs").document()
        val txCode = generateTxCode("REQ-APR")

        db.runTransaction { tx ->
            val reqSnap = tx.get(reqRef)
            val roleSnap = tx.get(roleRef)
            require(reqSnap.exists()) { "Request no longer exists." }
            require(reqSnap.getString("status") == "PENDING") { "Request already processed." }

            if (approve) {
                require(roleSnap.exists() && roleSnap.getString("role") == AdminRole.COIN_SELLER.name) {
                    "Seller account is not an active Coin Seller."
                }
                val currentInv = roleSnap.getLong("sellerInventoryCoins") ?: 0L
                val currentMax = roleSnap.getLong("sellerMaxLimitCoins") ?: 0L
                val nextInv = currentInv + request.requestedCoins
                val nextMax = maxOf(currentMax, nextInv)
                tx.update(
                    roleRef,
                    mapOf(
                        "sellerInventoryCoins" to nextInv,
                        "sellerMaxLimitCoins" to nextMax,
                        "assignedByUid" to actor.uid,
                        "assignedByEmail" to actor.email.take(150),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    adminTxRef,
                    mapOf(
                        "txCode" to txCode,
                        "senderUid" to actor.uid,
                        "senderZikuId" to actor.zikuId.ifBlank { "ADMIN" },
                        "senderName" to actor.displayName.ifBlank { "Super Admin" }.take(60),
                        "senderRole" to AdminRole.SUPER_ADMIN.name,
                        "receiverUid" to request.sellerUid,
                        "receiverZikuId" to request.sellerZikuId,
                        "receiverName" to request.sellerName.ifBlank { "Coin Seller" }.take(60),
                        "txType" to "SELLER_ALLOC_ADD",
                        "amountCoins" to request.requestedCoins,
                        "previousBalance" to currentInv,
                        "newBalance" to nextInv,
                        "status" to "COMPLETED",
                        "note" to "Approved seller allocation request",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            tx.update(
                reqRef,
                mapOf(
                    "status" to if (approve) "APPROVED" else "REJECTED",
                    "reviewedByUid" to actor.uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            tx.set(
                logRef,
                buildActivityLogMap(
                    actor = actor,
                    action = if (approve) "SELLER_REQ_APPROVE" else "SELLER_REQ_REJECT",
                    targetUid = request.sellerUid,
                    targetZikuId = request.sellerZikuId,
                    targetName = request.sellerName,
                    details = "${if (approve) "Approved" else "Rejected"} ${formatIndianCoins(request.requestedCoins)} coins",
                    result = "SUCCESS"
                )
            )
        }.await()

        if (approve) {
            "Approved ${formatIndianCoins(request.requestedCoins)} Coins for ${request.sellerName}."
        } else {
            "Rejected request from ${request.sellerName}."
        }
    }

    override suspend fun moderateVoiceRoom(
        actor: AdminAccessContext,
        room: VoiceRoom,
        setActive: Boolean,
        reason: String
    ): Result<String> = runCatchingAdmin {
        require(actor.canAccessAdminPanel && (actor.role == AdminRole.SUPER_ADMIN || actor.role == AdminRole.MANAGER)) {
            "Only Super Admin or Manager can moderate voice rooms."
        }
        val cleanReason = reason.trim().ifBlank { "Moderation review" }.take(180)
        val batch = db.batch()
        batch.update(
            db.collection("rooms").document(room.id),
            mapOf(
                "active" to setActive,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            db.collection("admin_activity_logs").document(),
            buildActivityLogMap(
                actor = actor,
                action = if (setActive) "ROOM_REOPEN" else "ROOM_PAUSE",
                targetUid = room.hostId.ifBlank { room.id },
                targetZikuId = room.roomCode,
                targetName = room.title,
                details = "Room ${room.title} (#${room.roomCode}) -> ${if (setActive) "ACTIVE" else "PAUSED"}. $cleanReason",
                result = "SUCCESS"
            )
        )
        batch.commit().await()
        "Room '${room.title}' marked ${if (setActive) "ACTIVE" else "PAUSED"}."
    }

    override suspend fun updateSupportTicket(
        actor: AdminAccessContext,
        ticket: AdminSupportTicket,
        newStatus: String,
        replyText: String
    ): Result<String> = runCatchingAdmin {
        require(
            actor.canAccessAdminPanel &&
                actor.role in listOf(AdminRole.SUPER_ADMIN, AdminRole.MANAGER, AdminRole.CS_WORK)
        ) {
            "Only CS WORK, Manager, or Super Admin can handle support tickets."
        }
        val safeStatus = newStatus.takeIf { it in listOf("OPEN", "IN_PROGRESS", "ESCALATED", "RESOLVED") }
            ?: "IN_PROGRESS"
        val cleanReply = replyText.trim().take(500)

        val batch = db.batch()
        batch.update(
            db.collection("admin_support_tickets").document(ticket.id),
            mapOf(
                "status" to safeStatus,
                "replyText" to cleanReply,
                "handledByUid" to actor.uid,
                "handledByRole" to actor.role.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            db.collection("admin_activity_logs").document(),
            buildActivityLogMap(
                actor = actor,
                action = "TICKET_$safeStatus",
                targetUid = ticket.userId,
                targetZikuId = ticket.zikuId,
                targetName = ticket.displayName,
                details = "Ticket '${ticket.subject}' -> $safeStatus. ${cleanReply.take(120)}",
                result = "SUCCESS"
            )
        )
        batch.commit().await()
        "Ticket #${ticket.id.take(6)} updated to $safeStatus."
    }

    private fun buildActivityLogMap(
        actor: AdminAccessContext,
        action: String,
        targetUid: String,
        targetZikuId: String,
        targetName: String,
        details: String,
        result: String
    ): Map<String, Any> = mapOf(
        "adminUid" to actor.uid,
        "adminZikuId" to actor.zikuId.ifBlank { "STAFF" }.take(16),
        "adminName" to actor.displayName.ifBlank { actor.role.displayTitle }.take(60),
        "adminRole" to actor.role.name,
        "action" to action.take(60),
        "targetUid" to targetUid.take(128),
        "targetZikuId" to targetZikuId.ifBlank { "N/A" }.take(16),
        "targetName" to targetName.take(60),
        "details" to details.take(300),
        "result" to result,
        "createdAt" to FieldValue.serverTimestamp()
    )

    private inline fun <T> runCatchingAdmin(block: () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * Isolated Demo Sandbox service for safe multi-role testing (including User ID "123456",
 * Manager, CS WORK, and Coin Seller workflows) without modifying real production coins.
 */
class DemoAdminPanelService : AdminPanelBackend {

    private val usersFlow = MutableStateFlow(seedDemoUsers())
    private val transactionsFlow = MutableStateFlow(seedDemoTransactions())
    private val logsFlow = MutableStateFlow(seedDemoLogs())
    private val sellerRequestsFlow = MutableStateFlow(seedDemoSellerRequests())
    private val supportTicketsFlow = MutableStateFlow(seedDemoTickets())
    private val roomsFlow = MutableStateFlow(seedDemoRooms())

    fun syncSignedInPrimaryContext(currentUser: UserPrivate, firebaseUser: FirebaseUser?) {
        val email = (firebaseUser?.email ?: currentUser.email).trim()
        val isPrimary = isVerifiedPrimarySuperAdmin(email, firebaseUser?.isEmailVerified == true)
        if (!isPrimary) return
        usersFlow.update { list ->
            val withoutOld = list.filterNot { it.uid == currentUser.userId || it.isPrimarySuperAdmin }
            val primaryDemo = AdminManagedUser(
                uid = currentUser.userId,
                zikuId = currentUser.zikuId.ifBlank { "101168422" },
                displayName = currentUser.displayName.ifBlank { "Fezu Primary Super Admin" },
                email = PRIMARY_SUPER_ADMIN_EMAIL,
                photoUrl = currentUser.photoUrl,
                country = currentUser.country,
                role = AdminRole.SUPER_ADMIN,
                permissionStatus = PermissionStatus.ACTIVE,
                accountStatus = AccountStatus.ACTIVE,
                coins = currentUser.coins,
                userLevel = currentUser.userLevel,
                vipLevel = currentUser.vipLevel,
                svipLevel = currentUser.svipLevel,
                sellerInventoryCoins = 0L,
                sellerTotalDistributedCoins = 0L,
                sellerMaxLimitCoins = 0L,
                isPrimarySuperAdmin = true,
                createdAt = currentUser.createdAt ?: Timestamp.now(),
                isDemo = true
            )
            listOf(primaryDemo) + withoutOld
        }
    }

    override fun observeAccessContext(
        currentUser: UserPrivate,
        firebaseUser: FirebaseUser?
    ): Flow<AdminAccessContext> {
        return usersFlow.map { users ->
            val match = users.firstOrNull { it.uid == currentUser.userId }
            val email = (firebaseUser?.email ?: currentUser.email).trim()
            val emailVerified = firebaseUser?.isEmailVerified == true
            val isPrimary = isVerifiedPrimarySuperAdmin(email, emailVerified)
            AdminAccessContext(
                uid = currentUser.userId,
                zikuId = currentUser.zikuId.ifBlank { match?.zikuId ?: "101168422" },
                displayName = currentUser.displayName.ifBlank { match?.displayName ?: "Ziku Admin" },
                email = email,
                emailVerified = emailVerified,
                isPrimarySuperAdmin = isPrimary,
                role = if (isPrimary) AdminRole.SUPER_ADMIN else (match?.role ?: AdminRole.fromRaw(currentUser.role)),
                permissionStatus = if (isPrimary) PermissionStatus.ACTIVE else (match?.permissionStatus ?: PermissionStatus.ACTIVE),
                accountStatus = if (isPrimary) AccountStatus.ACTIVE else (match?.accountStatus ?: AccountStatus.fromRaw(currentUser.accountStatus)),
                sellerInventoryCoins = match?.sellerInventoryCoins ?: 0L,
                sellerTotalDistributedCoins = match?.sellerTotalDistributedCoins ?: 0L,
                sellerMaxLimitCoins = match?.sellerMaxLimitCoins ?: 0L
            )
        }
    }

    override fun observeUsers(access: AdminAccessContext): Flow<List<AdminManagedUser>> = usersFlow

    override fun observeTransactions(access: AdminAccessContext): Flow<List<AdminCoinTransaction>> =
        transactionsFlow.map { txs ->
            if (access.role == AdminRole.COIN_SELLER) txs.filter { it.senderUid == access.uid } else txs
        }

    override fun observeActivityLogs(access: AdminAccessContext): Flow<List<AdminActivityLog>> =
        logsFlow.map { logs ->
            if (access.role == AdminRole.SUPER_ADMIN) logs else logs.filter { it.adminUid == access.uid }
        }

    override fun observeSellerRequests(access: AdminAccessContext): Flow<List<AdminSellerRequest>> =
        sellerRequestsFlow.map { reqs ->
            if (access.role == AdminRole.COIN_SELLER) reqs.filter { it.sellerUid == access.uid } else reqs
        }

    override fun observeSupportTickets(access: AdminAccessContext): Flow<List<AdminSupportTicket>> =
        supportTicketsFlow

    override fun observeRooms(access: AdminAccessContext): Flow<List<VoiceRoom>> =
        roomsFlow

    override suspend fun assignRole(
        actor: AdminAccessContext,
        targetUser: AdminManagedUser,
        newRole: AdminRole
    ): Result<String> = runCatching {
        require(actor.canAccessAdminPanel && actor.role == AdminRole.SUPER_ADMIN) {
            "Only Super Admin can change roles."
        }
        require(!targetUser.isPrimarySuperAdmin) {
            "Primary Super Admin ($PRIMARY_SUPER_ADMIN_EMAIL) cannot be demoted or removed."
        }
        if (newRole == AdminRole.SUPER_ADMIN) {
            require(actor.isPrimarySuperAdmin) {
                "Only Primary Super Admin can assign SUPER ADMIN."
            }
        }
        usersFlow.update { list ->
            list.map { u ->
                if (u.uid == targetUser.uid) {
                    u.copy(
                        role = newRole,
                        permissionStatus = PermissionStatus.ACTIVE,
                        sellerInventoryCoins = if (newRole == AdminRole.COIN_SELLER) u.sellerInventoryCoins else 0L,
                        sellerMaxLimitCoins = if (newRole == AdminRole.COIN_SELLER) maxOf(u.sellerMaxLimitCoins, 10_000_000L) else 0L
                    )
                } else u
            }
        }
        appendLog(actor, "ASSIGN_ROLE", targetUser, "Demo Role ${targetUser.role.displayTitle} -> ${newRole.displayTitle}")
        "[DEMO] ${targetUser.displayName} is now ${newRole.displayTitle}."
    }

    override suspend fun updateUserAccountStatus(
        actor: AdminAccessContext,
        targetUser: AdminManagedUser,
        newStatus: AccountStatus,
        reason: String
    ): Result<String> = runCatching {
        require(actor.canAccessAdminPanel) { "Access denied." }
        require(!targetUser.isPrimarySuperAdmin) {
            "Primary Super Admin account ($PRIMARY_SUPER_ADMIN_EMAIL) cannot be suspended."
        }
        if (actor.role == AdminRole.MANAGER) {
            require(targetUser.role == AdminRole.NORMAL_USER) {
                "Managers can only moderate Normal Users."
            }
        } else {
            require(actor.role == AdminRole.SUPER_ADMIN) {
                "Only Super Admin or Manager can update account status."
            }
        }
        usersFlow.update { list ->
            list.map { u -> if (u.uid == targetUser.uid) u.copy(accountStatus = newStatus) else u }
        }
        appendLog(
            actor,
            if (newStatus == AccountStatus.SUSPENDED) "SUSPEND_USER" else "REACTIVATE_USER",
            targetUser,
            "Demo status -> ${newStatus.name}. ${reason.trim().ifBlank { "Moderation" }}"
        )
        "[DEMO] ${targetUser.displayName} is now ${newStatus.name}."
    }

    override suspend fun updateStaffPermissionStatus(
        actor: AdminAccessContext,
        targetUser: AdminManagedUser,
        newStatus: PermissionStatus
    ): Result<String> = runCatching {
        require(actor.canAccessAdminPanel && actor.role == AdminRole.SUPER_ADMIN) {
            "Only Super Admin can change staff permissions."
        }
        require(!targetUser.isPrimarySuperAdmin) {
            "Primary Super Admin permissions cannot be suspended."
        }
        usersFlow.update { list ->
            list.map { u -> if (u.uid == targetUser.uid) u.copy(permissionStatus = newStatus) else u }
        }
        appendLog(actor, "STAFF_PERMISSION", targetUser, "Demo permission -> ${newStatus.name}")
        "[DEMO] ${targetUser.displayName} permission is now ${newStatus.name}."
    }

    override suspend fun adjustUserCoins(
        actor: AdminAccessContext,
        targetUser: AdminManagedUser,
        isAdd: Boolean,
        amountCoins: Long,
        note: String
    ): Result<AdminCoinTransaction> = runCatching {
        require(actor.canAccessAdminPanel && actor.role == AdminRole.SUPER_ADMIN) {
            "Only Super Admin can add or deduct user coins."
        }
        require(amountCoins > 0L) { "Amount must be greater than zero." }
        val current = usersFlow.value.firstOrNull { it.uid == targetUser.uid }
            ?: throw IllegalStateException("Demo user not found.")
        val prev = current.coins
        val next = if (isAdd) {
            prev + amountCoins
        } else {
            require(prev >= amountCoins) {
                "Insufficient demo balance (${formatIndianCoins(prev)}) to deduct ${formatIndianCoins(amountCoins)}!"
            }
            prev - amountCoins
        }
        usersFlow.update { list ->
            list.map { u -> if (u.uid == current.uid) u.copy(coins = next) else u }
        }
        val tx = AdminCoinTransaction(
            id = "demo_tx_${System.nanoTime()}",
            txCode = "DEMO-${if (isAdd) "ADD" else "SUB"}-${(1000..9999).random()}",
            senderUid = actor.uid,
            senderZikuId = actor.zikuId,
            senderName = actor.displayName,
            senderRole = AdminRole.SUPER_ADMIN.name,
            receiverUid = current.uid,
            receiverZikuId = current.zikuId,
            receiverName = current.displayName,
            txType = if (isAdd) "ADMIN_ADD" else "ADMIN_DEDUCT",
            amountCoins = amountCoins,
            previousBalance = prev,
            newBalance = next,
            status = "COMPLETED",
            note = note.trim().ifBlank { "[DEMO] Super Admin adjustment" },
            isDemo = true,
            createdAt = Timestamp.now()
        )
        transactionsFlow.update { listOf(tx) + it }
        appendLog(actor, if (isAdd) "ADMIN_ADD_COINS" else "ADMIN_DEDUCT_COINS", current, "[DEMO] ${if (isAdd) "+" else "-"}$amountCoins ($prev -> $next)")
        tx
    }

    override suspend fun adjustSellerAllocation(
        actor: AdminAccessContext,
        seller: AdminManagedUser,
        isAdd: Boolean,
        amountCoins: Long,
        maxLimitCoins: Long?
    ): Result<String> = runCatching {
        require(actor.canAccessAdminPanel && actor.role == AdminRole.SUPER_ADMIN) {
            "Only Super Admin can adjust seller inventory."
        }
        require(seller.role == AdminRole.COIN_SELLER) { "Target must have COIN SELLER role." }
        val current = usersFlow.value.firstOrNull { it.uid == seller.uid } ?: seller
        val nextInv = if (isAdd) {
            current.sellerInventoryCoins + amountCoins
        } else {
            require(current.sellerInventoryCoins >= amountCoins) { "Exceeds seller inventory." }
            current.sellerInventoryCoins - amountCoins
        }
        val nextMax = maxLimitCoins?.coerceAtLeast(nextInv) ?: maxOf(current.sellerMaxLimitCoins, nextInv)
        usersFlow.update { list ->
            list.map { u ->
                if (u.uid == seller.uid) u.copy(sellerInventoryCoins = nextInv, sellerMaxLimitCoins = nextMax) else u
            }
        }
        if (amountCoins > 0L) {
            val tx = AdminCoinTransaction(
                id = "demo_alloc_${System.nanoTime()}",
                txCode = "DEMO-ALLOC-${(1000..9999).random()}",
                senderUid = actor.uid,
                senderZikuId = actor.zikuId,
                senderName = actor.displayName,
                senderRole = AdminRole.SUPER_ADMIN.name,
                receiverUid = seller.uid,
                receiverZikuId = seller.zikuId,
                receiverName = seller.displayName,
                txType = if (isAdd) "SELLER_ALLOC_ADD" else "SELLER_ALLOC_DEDUCT",
                amountCoins = amountCoins,
                previousBalance = current.sellerInventoryCoins,
                newBalance = nextInv,
                status = "COMPLETED",
                note = "[DEMO] Seller inventory adjustment",
                isDemo = true,
                createdAt = Timestamp.now()
            )
            transactionsFlow.update { listOf(tx) + it }
        }
        appendLog(actor, "SELLER_ALLOCATION", seller, "[DEMO] Inventory -> $nextInv (Cap: $nextMax)")
        "[DEMO] ${seller.displayName} inventory set to ${formatIndianCoins(nextInv)} Coins."
    }

    override suspend fun distributeCoinsAsSeller(
        actor: AdminAccessContext,
        targetUser: AdminManagedUser,
        amountCoins: Long,
        note: String
    ): Result<AdminCoinTransaction> = runCatching {
        require(actor.canAccessAdminPanel && actor.role == AdminRole.COIN_SELLER) {
            "Only active Coin Seller can distribute seller inventory."
        }
        require(targetUser.uid != actor.uid) { "Coin Seller cannot send coins to self." }
        require(amountCoins > 0L) { "Transfer amount must be positive." }

        val sellerRow = usersFlow.value.firstOrNull { it.uid == actor.uid }
        val sellerInv = sellerRow?.sellerInventoryCoins ?: actor.sellerInventoryCoins
        require(sellerInv >= amountCoins) {
            "Insufficient seller inventory (${formatIndianCoins(sellerInv)}). Request allocation from Super Admin!"
        }
        val target = usersFlow.value.firstOrNull { it.uid == targetUser.uid }
            ?: throw IllegalStateException("Target demo user not found.")
        val prev = target.coins
        val next = prev + amountCoins
        usersFlow.update { list ->
            list.map { u ->
                when (u.uid) {
                    actor.uid -> u.copy(
                        sellerInventoryCoins = (u.sellerInventoryCoins - amountCoins).coerceAtLeast(0L),
                        sellerTotalDistributedCoins = u.sellerTotalDistributedCoins + amountCoins
                    )
                    target.uid -> u.copy(coins = next)
                    else -> u
                }
            }
        }
        val tx = AdminCoinTransaction(
            id = "demo_slr_${System.nanoTime()}",
            txCode = "DEMO-SLR-${(1000..9999).random()}",
            senderUid = actor.uid,
            senderZikuId = actor.zikuId,
            senderName = actor.displayName,
            senderRole = AdminRole.COIN_SELLER.name,
            receiverUid = target.uid,
            receiverZikuId = target.zikuId,
            receiverName = target.displayName,
            txType = "SELLER_TRANSFER",
            amountCoins = amountCoins,
            previousBalance = prev,
            newBalance = next,
            status = "COMPLETED",
            note = note.trim().ifBlank { "[DEMO] Coin Seller Transfer" },
            isDemo = true,
            createdAt = Timestamp.now()
        )
        transactionsFlow.update { listOf(tx) + it }
        appendLog(actor, "SELLER_DISTRIBUTE", target, "[DEMO] Seller transferred $amountCoins coins")
        tx
    }

    override suspend fun submitSellerAllocationRequest(
        actor: AdminAccessContext,
        requestedCoins: Long,
        note: String
    ): Result<String> = runCatching {
        require(actor.canAccessAdminPanel && actor.role == AdminRole.COIN_SELLER) {
            "Only Coin Seller can request coin allocation."
        }
        require(requestedCoins > 0L) { "Requested coins must be positive." }
        val req = AdminSellerRequest(
            id = "demo_req_${System.nanoTime()}",
            sellerUid = actor.uid,
            sellerZikuId = actor.zikuId,
            sellerName = actor.displayName,
            requestedCoins = requestedCoins,
            note = note.trim().ifBlank { "[DEMO] Seller top-up request" },
            status = "PENDING",
            isDemo = true,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        sellerRequestsFlow.update { listOf(req) + it }
        "[DEMO] Allocation request submitted for ${formatIndianCoins(requestedCoins)} Coins."
    }

    override suspend fun reviewSellerAllocationRequest(
        actor: AdminAccessContext,
        request: AdminSellerRequest,
        approve: Boolean
    ): Result<String> = runCatching {
        require(actor.canAccessAdminPanel && actor.role == AdminRole.SUPER_ADMIN) {
            "Only Super Admin can review seller requests."
        }
        if (approve) {
            usersFlow.update { list ->
                list.map { u ->
                    if (u.uid == request.sellerUid) {
                        val nextInv = u.sellerInventoryCoins + request.requestedCoins
                        u.copy(
                            sellerInventoryCoins = nextInv,
                            sellerMaxLimitCoins = maxOf(u.sellerMaxLimitCoins, nextInv)
                        )
                    } else u
                }
            }
        }
        sellerRequestsFlow.update { list ->
            list.map { r ->
                if (r.id == request.id) {
                    r.copy(status = if (approve) "APPROVED" else "REJECTED", reviewedByUid = actor.uid)
                } else r
            }
        }
        "[DEMO] Seller request ${if (approve) "APPROVED" else "REJECTED"}."
    }

    override suspend fun moderateVoiceRoom(
        actor: AdminAccessContext,
        room: VoiceRoom,
        setActive: Boolean,
        reason: String
    ): Result<String> = runCatching {
        require(actor.canAccessAdminPanel && (actor.role == AdminRole.SUPER_ADMIN || actor.role == AdminRole.MANAGER)) {
            "Only Super Admin or Manager can moderate voice rooms."
        }
        roomsFlow.update { list ->
            list.map { r -> if (r.id == room.id) r.copy(active = setActive) else r }
        }
        logsFlow.update { list ->
            listOf(
                AdminActivityLog(
                    id = "demo_log_${System.nanoTime()}",
                    adminUid = actor.uid,
                    adminZikuId = actor.zikuId,
                    adminName = actor.displayName,
                    adminRole = actor.role.name,
                    action = if (setActive) "ROOM_REOPEN" else "ROOM_PAUSE",
                    targetUid = room.hostId,
                    targetZikuId = room.roomCode,
                    targetName = room.title,
                    details = "[DEMO] Room -> ${if (setActive) "ACTIVE" else "PAUSED"}. $reason",
                    result = "SUCCESS",
                    isDemo = true,
                    createdAt = Timestamp.now()
                )
            ) + list
        }
        "[DEMO] Room '${room.title}' marked ${if (setActive) "ACTIVE" else "PAUSED"}."
    }

    override suspend fun updateSupportTicket(
        actor: AdminAccessContext,
        ticket: AdminSupportTicket,
        newStatus: String,
        replyText: String
    ): Result<String> = runCatching {
        require(
            actor.canAccessAdminPanel &&
                actor.role in listOf(AdminRole.SUPER_ADMIN, AdminRole.MANAGER, AdminRole.CS_WORK)
        ) {
            "Only CS WORK, Manager, or Super Admin can handle tickets."
        }
        supportTicketsFlow.update { list ->
            list.map { t ->
                if (t.id == ticket.id) {
                    t.copy(
                        status = newStatus,
                        replyText = replyText.trim(),
                        handledByUid = actor.uid,
                        handledByRole = actor.role.name,
                        updatedAt = Timestamp.now()
                    )
                } else t
            }
        }
        "[DEMO] Ticket updated to $newStatus."
    }

    private fun appendLog(
        actor: AdminAccessContext,
        action: String,
        target: AdminManagedUser,
        details: String
    ) {
        val log = AdminActivityLog(
            id = "demo_log_${System.nanoTime()}",
            adminUid = actor.uid,
            adminZikuId = actor.zikuId,
            adminName = actor.displayName,
            adminRole = actor.role.name,
            action = action,
            targetUid = target.uid,
            targetZikuId = target.zikuId,
            targetName = target.displayName,
            details = details,
            result = "SUCCESS",
            isDemo = true,
            createdAt = Timestamp.now()
        )
        logsFlow.update { listOf(log) + it }
    }

    private fun seedDemoUsers(): List<AdminManagedUser> = listOf(
        AdminManagedUser(
            uid = "demo_user_123456",
            zikuId = "123456",
            displayName = "Aarav Sharma (Sample)",
            email = "aarav.demo@ziku.party",
            country = "India",
            role = AdminRole.NORMAL_USER,
            accountStatus = AccountStatus.ACTIVE,
            coins = 500_000L, // Matches prompt example: 500,000 + 50,000 = 550,000; - 10,000 = 540,000
            userLevel = 18,
            vipLevel = 2,
            createdAt = Timestamp.now(),
            isDemo = true
        ),
        AdminManagedUser(
            uid = "demo_seller_01",
            zikuId = "778899",
            displayName = "Zoya Coin Agency",
            email = "zoya.seller@ziku.party",
            country = "India",
            role = AdminRole.COIN_SELLER,
            accountStatus = AccountStatus.ACTIVE,
            coins = 250_000L,
            userLevel = 24,
            vipLevel = 4,
            sellerInventoryCoins = 5_000_000L,
            sellerTotalDistributedCoins = 12_500_000L,
            sellerMaxLimitCoins = 20_000_000L,
            createdAt = Timestamp.now(),
            isDemo = true
        ),
        AdminManagedUser(
            uid = "demo_manager_01",
            zikuId = "665544",
            displayName = "Kabir Room Manager",
            email = "kabir.mgr@ziku.party",
            country = "UAE",
            role = AdminRole.MANAGER,
            accountStatus = AccountStatus.ACTIVE,
            coins = 1_200_000L,
            userLevel = 32,
            vipLevel = 5,
            createdAt = Timestamp.now(),
            isDemo = true
        ),
        AdminManagedUser(
            uid = "demo_cs_01",
            zikuId = "554433",
            displayName = "Meera CS Support",
            email = "meera.cs@ziku.party",
            country = "India",
            role = AdminRole.CS_WORK,
            accountStatus = AccountStatus.ACTIVE,
            coins = 80_000L,
            userLevel = 12,
            vipLevel = 1,
            createdAt = Timestamp.now(),
            isDemo = true
        ),
        AdminManagedUser(
            uid = "demo_user_990011",
            zikuId = "990011",
            displayName = "Rohan Vibes",
            email = "rohan.demo@ziku.party",
            country = "Pakistan",
            role = AdminRole.NORMAL_USER,
            accountStatus = AccountStatus.ACTIVE,
            coins = 120_000L,
            userLevel = 7,
            vipLevel = 0,
            createdAt = Timestamp.now(),
            isDemo = true
        )
    )

    private fun seedDemoTransactions(): List<AdminCoinTransaction> = listOf(
        AdminCoinTransaction(
            id = "demo_tx_seed_1",
            txCode = "DEMO-SLR-8401",
            senderUid = "demo_seller_01",
            senderZikuId = "778899",
            senderName = "Zoya Coin Agency",
            senderRole = AdminRole.COIN_SELLER.name,
            receiverUid = "demo_user_123456",
            receiverZikuId = "123456",
            receiverName = "Aarav Sharma (Sample)",
            txType = "SELLER_TRANSFER",
            amountCoins = 200_000L,
            previousBalance = 300_000L,
            newBalance = 500_000L,
            status = "COMPLETED",
            note = "[DEMO] Initial agency package",
            isDemo = true,
            createdAt = Timestamp.now()
        )
    )

    private fun seedDemoLogs(): List<AdminActivityLog> = listOf(
        AdminActivityLog(
            id = "demo_log_seed_1",
            adminUid = "demo_primary",
            adminZikuId = "101168422",
            adminName = "Primary Super Admin",
            adminRole = AdminRole.SUPER_ADMIN.name,
            action = "SANDBOX_INIT",
            targetUid = "demo_user_123456",
            targetZikuId = "123456",
            targetName = "Aarav Sharma (Sample)",
            details = "[DEMO] Seeded Demo Sandbox with User ID 123456 (500,000 Demo Coins)",
            result = "SUCCESS",
            isDemo = true,
            createdAt = Timestamp.now()
        )
    )

    private fun seedDemoSellerRequests(): List<AdminSellerRequest> = listOf(
        AdminSellerRequest(
            id = "demo_req_seed_1",
            sellerUid = "demo_seller_01",
            sellerZikuId = "778899",
            sellerName = "Zoya Coin Agency",
            requestedCoins = 5_000_000L,
            note = "[DEMO] Weekend event stock replenishment",
            status = "PENDING",
            isDemo = true,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
    )

    private fun seedDemoTickets(): List<AdminSupportTicket> = listOf(
        AdminSupportTicket(
            id = "demo_tkt_1",
            userId = "demo_user_123456",
            zikuId = "123456",
            displayName = "Aarav Sharma (Sample)",
            subject = "Gift banner timing check",
            description = "[DEMO] Testing high-value gift combo banner latency in party lounge.",
            category = "GLITCH_ALERT",
            status = "OPEN",
            isDemo = true,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        ),
        AdminSupportTicket(
            id = "demo_tkt_2",
            userId = "demo_user_990011",
            zikuId = "990011",
            displayName = "Rohan Vibes",
            subject = "Room mic spam report",
            description = "[DEMO] User requested room moderation review in room #884120.",
            category = "REPORT",
            status = "IN_PROGRESS",
            isDemo = true,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
    )

    private fun seedDemoRooms(): List<VoiceRoom> = listOf(
        VoiceRoom(
            id = "demo_room_1",
            hostId = "demo_user_123456",
            hostZikuId = "123456",
            hostName = "Aarav Sharma (Sample)",
            title = "[DEMO] Midnight Bollywood Club",
            country = "India",
            category = "Music",
            roomCode = "884120",
            active = true,
            activeCount = 18,
            rocketHeat = 65L,
            rocketTier = 2
        ),
        VoiceRoom(
            id = "demo_room_2",
            hostId = "demo_user_990011",
            hostZikuId = "990011",
            hostName = "Rohan Vibes",
            title = "[DEMO] Lahore Chill Lounge",
            country = "Pakistan",
            category = "Party",
            roomCode = "774901",
            active = true,
            activeCount = 9,
            rocketHeat = 20L,
            rocketTier = 1
        )
    )
}
