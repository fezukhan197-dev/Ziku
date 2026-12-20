package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.abs

class ZikuRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in before accessing Firestore.")

    private fun generateZikuId(uid: String): String {
        val numeric = 1_000_000L + ((uid.hashCode().toLong() and 0x7FFFFFFFL) % 8_999_999L)
        return numeric.toString()
    }

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, uid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    fun observeUserPrivate(): Flow<UserPrivate?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserPrivate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(OperationType.GET, path, uid)
        )
    }

    fun observeActiveRooms(): Flow<List<VoiceRoom>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(VoiceRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<VoiceRoom> { it.activeCount }
                                .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                        )
                }
                .logFirestoreErrors(OperationType.LIST, "rooms", uid)
        )
    }

    fun observeRoom(roomId: String): Flow<VoiceRoom?> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms").document(roomId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(VoiceRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(OperationType.GET, "rooms/$roomId", uid)
        )
    }

    fun observeRoomSeats(roomId: String): Flow<List<RoomSeat>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms").document(roomId).collection("seats")
                .whereGreaterThanOrEqualTo("seatIndex", 0)
                .orderBy("seatIndex")
                .snapshots()
                .map { snap ->
                    snap.toObjects(RoomSeat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, "rooms/$roomId/seats", uid)
        )
    }

    fun observeRoomMessages(roomId: String): Flow<List<RoomMessage>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms").document(roomId).collection("messages")
                .whereEqualTo("roomId", roomId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(RoomMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                        .takeLast(80)
                }
                .logFirestoreErrors(OperationType.LIST, "rooms/$roomId/messages", uid)
        )
    }

    fun observeSearchableProfiles(): Flow<List<PublicProfile>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("public_profiles")
                .whereEqualTo("searchable", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, "public_profiles", uid)
        )
    }

    fun observeDirectChats(): Flow<List<DirectChat>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("direct_chats")
                .whereArrayContains("participantIds", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DirectChat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, "direct_chats", uid)
        )
    }

    fun observeDirectMessages(chatId: String): Flow<List<DirectMessage>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("direct_chats").document(chatId).collection("messages")
                .whereArrayContains("participantIds", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DirectMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, "direct_chats/$chatId/messages", uid)
        )
    }

    fun observeNotifications(): Flow<List<UserNotification>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, "users/$uid/notifications", uid)
        )
    }

    fun observeSupportTickets(): Flow<List<SupportTicket>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid).collection("support_tickets")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, "users/$uid/support_tickets", uid)
        )
    }

    fun observeTransactions(): Flow<List<WalletTransaction>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid).collection("transactions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, "users/$uid/transactions", uid)
        )
    }

    suspend fun ensureUserInitialized(firebaseUser: FirebaseUser): Result<Unit> {
        val uid = firebaseUser.uid
        return try {
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val zikuId = snap.getString("zikuId") ?: generateZikuId(uid)
            val safeName = (firebaseUser.displayName?.takeIf { it.isNotBlank() } ?: "Ziku Star $zikuId").take(60)
            val safePhoto = (firebaseUser.photoUrl?.toString() ?: "").take(500)
            val safeEmail = (firebaseUser.email ?: "").take(150)

            val isPrimary = isVerifiedPrimarySuperAdmin(safeEmail, firebaseUser.isEmailVerified)
            val initialRole = if (isPrimary) AdminRole.SUPER_ADMIN.name else AdminRole.NORMAL_USER.name

            if (!snap.exists()) {
                val batch = db.batch()
                val userPayload = mapOf(
                    "userId" to uid,
                    "zikuId" to zikuId,
                    "displayName" to safeName,
                    "photoUrl" to safePhoto,
                    "email" to safeEmail,
                    "role" to initialRole,
                    "accountStatus" to AccountStatus.ACTIVE.name,
                    "coins" to 100_000_000L, // 100 Million (10 Crore) one-time new user free bonus
                    "xp" to 120L,
                    "userLevel" to 1,
                    "claimedMilestones" to emptyList<Int>(),
                    "vipLevel" to 0,
                    "svipLevel" to 0,
                    "equippedFrame" to "NONE",
                    "country" to "India",
                    "welcomeBonusClaimed" to true,
                    "dailyTaskClaimedDays" to emptyList<Int>(),
                    "dailyTaskLastClaimEpochDay" to 0L,
                    "securityPinEnabled" to false,
                    "twoFactorEnabled" to true,
                    "inviteCode" to "ZIKU$zikuId",
                    "invitedCount" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(userRef, userPayload)

                val pubRef = db.collection("public_profiles").document(uid)
                val pubPayload = mapOf(
                    "userId" to uid,
                    "zikuId" to zikuId,
                    "displayName" to safeName,
                    "photoUrl" to safePhoto,
                    "userLevel" to 1,
                    "vipLevel" to 0,
                    "svipLevel" to 0,
                    "equippedFrame" to "NONE",
                    "country" to "India",
                    "role" to initialRole,
                    "accountStatus" to AccountStatus.ACTIVE.name,
                    "searchable" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(pubRef, pubPayload)

                if (isPrimary) {
                    val primaryRoleRef = db.collection("admin_roles").document(uid)
                    batch.set(
                        primaryRoleRef,
                        mapOf(
                            "userId" to uid,
                            "zikuId" to zikuId,
                            "displayName" to safeName,
                            "email" to PRIMARY_SUPER_ADMIN_EMAIL,
                            "role" to AdminRole.SUPER_ADMIN.name,
                            "permissionStatus" to PermissionStatus.ACTIVE.name,
                            "accountStatus" to AccountStatus.ACTIVE.name,
                            "primarySuperAdmin" to true,
                            "sellerInventoryCoins" to 0L,
                            "sellerTotalDistributedCoins" to 0L,
                            "sellerMaxLimitCoins" to 0L,
                            "assignedByUid" to uid,
                            "assignedByEmail" to PRIMARY_SUPER_ADMIN_EMAIL,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                val n1 = userRef.collection("notifications").document()
                batch.set(
                    n1,
                    mapOf(
                        "userId" to uid,
                        "title" to "Welcome Bonus: 100 Million Free Coins!",
                        "body" to "Your Ziku ID is $zikuId. Enjoy 100M (10 Crore) free starter coins & 7-Day Daily Tasks!",
                        "category" to "REWARD",
                        "unread" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                val n2 = userRef.collection("notifications").document()
                batch.set(
                    n2,
                    mapOf(
                        "userId" to uid,
                        "title" to "Glitch & System Status Broadcast",
                        "body" to "All voice servers, gift combos, rockets, and wallet pipelines are online.",
                        "category" to "GLITCH_ALERT",
                        "unread" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                val tx1 = userRef.collection("transactions").document()
                batch.set(
                    tx1,
                    mapOf(
                        "userId" to uid,
                        "title" to "New User Welcome Bonus (100M Free Coins)",
                        "amountCoins" to 100_000_000L,
                        "amountInr" to 0,
                        "txType" to "RECHARGE",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                batch.commit().await()

                // Seed starter country rooms if none exist yet so Home looks lively immediately
                val existingRooms = db.collection("rooms").whereEqualTo("active", true).limit(1).get().await()
                if (existingRooms.isEmpty) {
                    val starterRooms = listOf(
                        Triple("Desi Midnight Lounge", "India", "Music"),
                        Triple("Lahore Chai & Beats", "Pakistan", "Party"),
                        Triple("Paris Neon Vibes", "France", "Chat")
                    )
                    starterRooms.forEach { (title, country, cat) ->
                        createRoomInternal(
                            uid = uid,
                            zikuId = zikuId,
                            name = safeName,
                            photoUrl = safePhoto,
                            vip = 0,
                            svip = 0,
                            frame = "NONE",
                            title = title,
                            country = country,
                            category = cat
                        )
                    }
                }
            } else {
                // Ensure public profile exists too
                val pubRef = db.collection("public_profiles").document(uid)
                val pubSnap = pubRef.get().await()
                if (!pubSnap.exists()) {
                    pubRef.set(
                        mapOf(
                            "userId" to uid,
                            "zikuId" to zikuId,
                            "displayName" to safeName,
                            "photoUrl" to safePhoto,
                            "userLevel" to (snap.getLong("userLevel")?.toInt() ?: 1),
                            "vipLevel" to (snap.getLong("vipLevel")?.toInt() ?: 0),
                            "svipLevel" to (snap.getLong("svipLevel")?.toInt() ?: 0),
                            "equippedFrame" to (snap.getString("equippedFrame") ?: "NONE"),
                            "country" to (snap.getString("country") ?: "India"),
                            "role" to (if (isPrimary) AdminRole.SUPER_ADMIN.name else (snap.getString("role") ?: AdminRole.NORMAL_USER.name)),
                            "accountStatus" to (snap.getString("accountStatus") ?: AccountStatus.ACTIVE.name),
                            "searchable" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                if (isPrimary) {
                    val primaryRoleRef = db.collection("admin_roles").document(uid)
                    val primaryRoleSnap = primaryRoleRef.get().await()
                    val fixBatch = db.batch()
                    var hasFixes = false
                    if (!primaryRoleSnap.exists()) {
                        fixBatch.set(
                            primaryRoleRef,
                            mapOf(
                                "userId" to uid,
                                "zikuId" to zikuId,
                                "displayName" to safeName,
                                "email" to PRIMARY_SUPER_ADMIN_EMAIL,
                                "role" to AdminRole.SUPER_ADMIN.name,
                                "permissionStatus" to PermissionStatus.ACTIVE.name,
                                "accountStatus" to AccountStatus.ACTIVE.name,
                                "primarySuperAdmin" to true,
                                "sellerInventoryCoins" to 0L,
                                "sellerTotalDistributedCoins" to 0L,
                                "sellerMaxLimitCoins" to 0L,
                                "assignedByUid" to uid,
                                "assignedByEmail" to PRIMARY_SUPER_ADMIN_EMAIL,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        hasFixes = true
                    } else if (primaryRoleSnap.getString("role") != AdminRole.SUPER_ADMIN.name ||
                        primaryRoleSnap.getString("permissionStatus") != PermissionStatus.ACTIVE.name ||
                        primaryRoleSnap.getString("accountStatus") != AccountStatus.ACTIVE.name
                    ) {
                        fixBatch.update(
                            primaryRoleRef,
                            mapOf(
                                "role" to AdminRole.SUPER_ADMIN.name,
                                "permissionStatus" to PermissionStatus.ACTIVE.name,
                                "accountStatus" to AccountStatus.ACTIVE.name,
                                "assignedByUid" to uid,
                                "assignedByEmail" to PRIMARY_SUPER_ADMIN_EMAIL,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        hasFixes = true
                    }
                    if (snap.getString("role") != AdminRole.SUPER_ADMIN.name ||
                        snap.getString("accountStatus") != AccountStatus.ACTIVE.name
                    ) {
                        fixBatch.update(
                            userRef,
                            mapOf(
                                "role" to AdminRole.SUPER_ADMIN.name,
                                "accountStatus" to AccountStatus.ACTIVE.name,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        hasFixes = true
                    }
                    if (pubSnap.exists() && (pubSnap.getString("role") != AdminRole.SUPER_ADMIN.name ||
                        pubSnap.getString("accountStatus") != AccountStatus.ACTIVE.name)
                    ) {
                        fixBatch.update(
                            pubRef,
                            mapOf(
                                "role" to AdminRole.SUPER_ADMIN.name,
                                "accountStatus" to AccountStatus.ACTIVE.name,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        hasFixes = true
                    }
                    if (hasFixes) {
                        fixBatch.commit().await()
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun createRoom(
        user: UserPrivate,
        title: String,
        country: String,
        category: String
    ): Result<String> {
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(60)
            require(cleanTitle.length >= 2) { "Room title must be at least 2 characters." }
            val roomId = createRoomInternal(
                uid = uid,
                zikuId = user.zikuId,
                name = user.displayName,
                photoUrl = user.photoUrl,
                vip = user.vipLevel,
                svip = user.svipLevel,
                frame = user.equippedFrame,
                title = cleanTitle,
                country = country,
                category = category
            )
            Result.success(roomId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "rooms")
            Result.failure(e)
        }
    }

    private suspend fun createRoomInternal(
        uid: String,
        zikuId: String,
        name: String,
        photoUrl: String,
        vip: Int,
        svip: Int,
        frame: String,
        title: String,
        country: String,
        category: String
    ): String {
        val roomRef = db.collection("rooms").document()
        val roomCode = (100000L + ((roomRef.id.hashCode().toLong() and 0x7FFFFFFFL) % 899999L)).toString()
        val roomPayload = mapOf(
            "hostId" to uid,
            "hostZikuId" to zikuId,
            "hostName" to name,
            "hostVipLevel" to vip,
            "hostSvipLevel" to svip,
            "title" to title,
            "country" to country,
            "category" to category,
            "roomCode" to roomCode,
            "active" to true,
            "activeCount" to 1,
            "rocketHeat" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        roomRef.set(roomPayload).await()

        val batch = db.batch()
        for (idx in 0 until VOICE_ROOM_SEAT_COUNT) {
            val seatRef = roomRef.collection("seats").document(idx.toString())
            val isHostSeat = idx == 0
            batch.set(
                seatRef,
                mapOf(
                    "seatIndex" to idx,
                    "occupantUid" to if (isHostSeat) uid else "",
                    "occupantZikuId" to if (isHostSeat) zikuId else "",
                    "occupantName" to if (isHostSeat) name else "",
                    "occupantPhotoUrl" to if (isHostSeat) photoUrl else "",
                    "vipLevel" to if (isHostSeat) vip else 0,
                    "svipLevel" to if (isHostSeat) svip else 0,
                    "equippedFrame" to if (isHostSeat) frame else "NONE",
                    "muted" to !isHostSeat,
                    "locked" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }

        val welcomeMsgRef = roomRef.collection("messages").document()
        batch.set(
            welcomeMsgRef,
            mapOf(
                "roomId" to roomRef.id,
                "senderId" to uid,
                "senderZikuId" to zikuId,
                "senderName" to name,
                "vipLevel" to vip,
                "svipLevel" to svip,
                "text" to "Welcome to $title! Tap any of the 9 mic seats to speak or send a Rocket gift!",
                "msgType" to "SYSTEM",
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        return roomRef.id
    }

    suspend fun ensureTwelveSeatsIfHost(roomId: String) {
        try {
            val uid = requireUserId()
            val roomRef = db.collection("rooms").document(roomId)
            val roomSnap = roomRef.get().await()
            if (!roomSnap.exists() || roomSnap.getString("hostId") != uid) return
            val existingSeats = roomRef.collection("seats").get().await()
            val existingIds = existingSeats.documents.map { it.id }.toSet()
            val missing = (0 until VOICE_ROOM_SEAT_COUNT).filter { it.toString() !in existingIds }
            if (missing.isEmpty()) return
            val batch = db.batch()
            missing.forEach { idx ->
                batch.set(
                    roomRef.collection("seats").document(idx.toString()),
                    mapOf(
                        "seatIndex" to idx,
                        "occupantUid" to "",
                        "occupantZikuId" to "",
                        "occupantName" to "",
                        "occupantPhotoUrl" to "",
                        "vipLevel" to 0,
                        "svipLevel" to 0,
                        "equippedFrame" to "NONE",
                        "muted" to true,
                        "locked" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    suspend fun toggleSeatOccupancy(
        roomId: String,
        seat: RoomSeat,
        user: UserPrivate
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(seat.seatIndex in 0 until VOICE_ROOM_SEAT_COUNT) { "Invalid seat index ${seat.seatIndex}." }
            val roomRef = db.collection("rooms").document(roomId)
            val seatRefs = (0 until VOICE_ROOM_SEAT_COUNT).map { idx ->
                roomRef.collection("seats").document(idx.toString())
            }

            db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                require(roomSnap.exists()) { "Voice room no longer exists." }
                require(roomSnap.getBoolean("active") != false) { "Room is paused by moderation." }

                val seatSnaps = seatRefs.map { ref -> tx.get(ref) }
                val targetSnap = seatSnaps[seat.seatIndex]
                require(targetSnap.exists()) {
                    "Seat ${seat.seatIndex + 1} is not initialized yet. Ask the room host to refresh."
                }

                val targetOccupant = targetSnap.getString("occupantUid") ?: ""
                val targetLocked = targetSnap.getBoolean("locked") ?: false

                var occupiedCount = seatSnaps.count { !(it.getString("occupantUid").isNullOrEmpty()) }

                if (targetOccupant == uid) {
                    tx.update(
                        seatRefs[seat.seatIndex],
                        mapOf(
                            "occupantUid" to "",
                            "occupantZikuId" to "",
                            "occupantName" to "",
                            "occupantPhotoUrl" to "",
                            "vipLevel" to 0,
                            "svipLevel" to 0,
                            "equippedFrame" to "NONE",
                            "muted" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    occupiedCount = (occupiedCount - 1).coerceAtLeast(1)
                } else {
                    if (targetLocked) {
                        throw IllegalStateException("Seat ${seat.seatIndex + 1} is locked by the host.")
                    }
                    if (targetOccupant.isNotEmpty()) {
                        throw IllegalStateException("Seat ${seat.seatIndex + 1} is already taken.")
                    }

                    // Vacate any other seat currently occupied by the same user atomically
                    seatSnaps.forEachIndexed { idx, snap ->
                        if (idx != seat.seatIndex && snap.exists() && snap.getString("occupantUid") == uid) {
                            tx.update(
                                seatRefs[idx],
                                mapOf(
                                    "occupantUid" to "",
                                    "occupantZikuId" to "",
                                    "occupantName" to "",
                                    "occupantPhotoUrl" to "",
                                    "vipLevel" to 0,
                                    "svipLevel" to 0,
                                    "equippedFrame" to "NONE",
                                    "muted" to true,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                            occupiedCount = (occupiedCount - 1).coerceAtLeast(0)
                        }
                    }

                    tx.update(
                        seatRefs[seat.seatIndex],
                        mapOf(
                            "occupantUid" to uid,
                            "occupantZikuId" to user.zikuId,
                            "occupantName" to user.displayName,
                            "occupantPhotoUrl" to user.photoUrl,
                            "vipLevel" to user.vipLevel,
                            "svipLevel" to user.svipLevel,
                            "equippedFrame" to user.equippedFrame,
                            "muted" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    occupiedCount += 1
                }

                tx.update(
                    roomRef,
                    mapOf(
                        "activeCount" to occupiedCount.coerceAtLeast(1),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId/seats/${seat.seatIndex}")
            Result.failure(e)
        }
    }

    suspend fun toggleSeatLock(roomId: String, seatIndex: Int): Result<Boolean> {
        return try {
            val uid = requireUserId()
            require(seatIndex in 1 until VOICE_ROOM_SEAT_COUNT) { "Host seat cannot be locked." }
            val roomRef = db.collection("rooms").document(roomId)
            val seatRefs = (0 until VOICE_ROOM_SEAT_COUNT).map { idx ->
                roomRef.collection("seats").document(idx.toString())
            }
            val nowLocked = db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                require(roomSnap.exists()) { "Room not found." }
                require(roomSnap.getString("hostId") == uid) { "Only the room host can lock or unlock seats." }
                val seatSnaps = seatRefs.map { tx.get(it) }
                val targetSnap = seatSnaps[seatIndex]
                require(targetSnap.exists()) { "Seat does not exist." }

                val nextLocked = !(targetSnap.getBoolean("locked") ?: false)
                val wasOccupied = !(targetSnap.getString("occupantUid").isNullOrEmpty())
                val occupiedCount = seatSnaps.count { !(it.getString("occupantUid").isNullOrEmpty()) }

                val updates = mutableMapOf<String, Any>(
                    "locked" to nextLocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (nextLocked && wasOccupied) {
                    updates["occupantUid"] = ""
                    updates["occupantZikuId"] = ""
                    updates["occupantName"] = ""
                    updates["occupantPhotoUrl"] = ""
                    updates["vipLevel"] = 0
                    updates["svipLevel"] = 0
                    updates["equippedFrame"] = "NONE"
                    updates["muted"] = true
                    tx.update(
                        roomRef,
                        mapOf(
                            "activeCount" to (occupiedCount - 1).coerceAtLeast(1),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.update(seatRefs[seatIndex], updates)
                nextLocked
            }.await()
            Result.success(nowLocked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId/seats/$seatIndex")
            Result.failure(e)
        }
    }

    suspend fun hostSetSeatMuted(roomId: String, seatIndex: Int, muted: Boolean): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(seatIndex in 0 until VOICE_ROOM_SEAT_COUNT) { "Invalid seat." }
            val roomRef = db.collection("rooms").document(roomId)
            val seatRef = roomRef.collection("seats").document(seatIndex.toString())
            db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                val seatSnap = tx.get(seatRef)
                require(roomSnap.exists() && seatSnap.exists()) { "Seat not found." }
                require(roomSnap.getString("hostId") == uid) { "Only the room host can mute participants." }
                tx.update(
                    seatRef,
                    mapOf(
                        "muted" to muted,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId/seats/$seatIndex")
            Result.failure(e)
        }
    }

    suspend fun kickSeatOccupant(roomId: String, seatIndex: Int): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(seatIndex in 1 until VOICE_ROOM_SEAT_COUNT) { "Host cannot kick themselves." }
            val roomRef = db.collection("rooms").document(roomId)
            val seatRefs = (0 until VOICE_ROOM_SEAT_COUNT).map { idx ->
                roomRef.collection("seats").document(idx.toString())
            }
            db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                require(roomSnap.exists()) { "Room not found." }
                require(roomSnap.getString("hostId") == uid) { "Only the room host can remove seated guests." }
                val seatSnaps = seatRefs.map { tx.get(it) }
                val targetSnap = seatSnaps[seatIndex]
                require(targetSnap.exists()) { "Seat not found." }
                val occupant = targetSnap.getString("occupantUid") ?: ""
                if (occupant.isNotEmpty()) {
                    val occupiedCount = seatSnaps.count { !(it.getString("occupantUid").isNullOrEmpty()) }
                    tx.update(
                        seatRefs[seatIndex],
                        mapOf(
                            "occupantUid" to "",
                            "occupantZikuId" to "",
                            "occupantName" to "",
                            "occupantPhotoUrl" to "",
                            "vipLevel" to 0,
                            "svipLevel" to 0,
                            "equippedFrame" to "NONE",
                            "muted" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.update(
                        roomRef,
                        mapOf(
                            "activeCount" to (occupiedCount - 1).coerceAtLeast(1),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId/seats/$seatIndex")
            Result.failure(e)
        }
    }

    suspend fun vacateMySeats(roomId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("rooms").document(roomId)
            val seatRefs = (0 until VOICE_ROOM_SEAT_COUNT).map { idx ->
                roomRef.collection("seats").document(idx.toString())
            }
            db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                if (!roomSnap.exists()) return@runTransaction
                val seatSnaps = seatRefs.map { tx.get(it) }
                var occupiedCount = seatSnaps.count { !(it.getString("occupantUid").isNullOrEmpty()) }
                var vacatedAny = false
                seatSnaps.forEachIndexed { idx, snap ->
                    if (snap.exists() && snap.getString("occupantUid") == uid) {
                        tx.update(
                            seatRefs[idx],
                            mapOf(
                                "occupantUid" to "",
                                "occupantZikuId" to "",
                                "occupantName" to "",
                                "occupantPhotoUrl" to "",
                                "vipLevel" to 0,
                                "svipLevel" to 0,
                                "equippedFrame" to "NONE",
                                "muted" to true,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        occupiedCount = (occupiedCount - 1).coerceAtLeast(0)
                        vacatedAny = true
                    }
                }
                if (vacatedAny) {
                    tx.update(
                        roomRef,
                        mapOf(
                            "activeCount" to occupiedCount.coerceAtLeast(1),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.success(Unit)
        }
    }

    suspend fun toggleSeatMute(roomId: String, seat: RoomSeat): Result<Unit> {
        return try {
            val uid = requireUserId()
            val seatRef = db.collection("rooms").document(roomId)
                .collection("seats").document(seat.seatIndex.toString())
            db.runTransaction { tx ->
                val snap = tx.get(seatRef)
                require(snap.exists()) { "Mic seat not found." }
                require(snap.getString("occupantUid") == uid) { "You can only mute/unmute your own mic seat." }
                val currentMuted = snap.getBoolean("muted") ?: true
                tx.update(
                    seatRef,
                    mapOf(
                        "muted" to !currentMuted,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId/seats/${seat.seatIndex}")
            Result.failure(e)
        }
    }

    suspend fun sendRoomChatMessage(
        roomId: String,
        user: UserPrivate,
        text: String,
        msgType: String = "CHAT"
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(300)
            require(cleanText.isNotEmpty()) { "Message cannot be empty" }
            db.collection("rooms").document(roomId).collection("messages").document().set(
                mapOf(
                    "roomId" to roomId,
                    "senderId" to uid,
                    "senderZikuId" to user.zikuId,
                    "senderName" to user.displayName,
                    "vipLevel" to user.vipLevel,
                    "svipLevel" to user.svipLevel,
                    "text" to cleanText,
                    "msgType" to msgType,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "rooms/$roomId/messages")
            Result.failure(e)
        }
    }

    suspend fun sendRoomGift(
        roomId: String,
        currentRoom: VoiceRoom,
        user: UserPrivate,
        gift: GiftItem,
        recipientName: String,
        comboCount: Int = 1
    ): Result<Boolean> {
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val xpGain = (gift.coins / 500L).coerceAtLeast(25L)

            val newLevel = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val currentCoins = snap.getLong("coins") ?: 0L
                val currentXp = snap.getLong("xp") ?: 0L
                if (currentCoins < gift.coins) {
                    throw IllegalStateException("Coins finished! Recharge in Wallet or claim Daily Task.")
                }
                val updatedXp = currentXp + xpGain
                val updatedLevel = calculateLevelFromXp(updatedXp)
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to currentCoins - gift.coins,
                        "xp" to updatedXp,
                        "userLevel" to updatedLevel,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                updatedLevel
            }.await()

            val newHeatRaw = currentRoom.rocketHeat + gift.heatBoost
            val launchedRocket = gift.triggersRocket || newHeatRaw >= 100L
            val nextHeat = if (launchedRocket) 0L else newHeatRaw

            val batch = db.batch()
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "userLevel" to newLevel,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("rooms").document(roomId),
                mapOf(
                    "rocketHeat" to nextHeat,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val msgType = if (launchedRocket) "ROCKET" else "GIFT"
            val comboPrefix = if (gift.isCombo || comboCount > 1) "🔥 COMBO x$comboCount • " else ""
            val msgText = if (launchedRocket) {
                "🚀 LAUNCHED ${gift.name} ${gift.emoji} to $recipientName! (${formatIndianCoins(gift.coins)} Coins)"
            } else {
                "${comboPrefix}Sent ${gift.name} ${gift.emoji} to $recipientName (${formatIndianCoins(gift.coins)} Coins)"
            }
            batch.set(
                db.collection("rooms").document(roomId).collection("messages").document(),
                mapOf(
                    "roomId" to roomId,
                    "senderId" to uid,
                    "senderZikuId" to user.zikuId,
                    "senderName" to user.displayName,
                    "vipLevel" to user.vipLevel,
                    "svipLevel" to user.svipLevel,
                    "text" to msgText,
                    "msgType" to msgType,
                    "giftName" to gift.name,
                    "giftCoins" to gift.coins,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("transactions").document(),
                mapOf(
                    "userId" to uid,
                    "title" to "${if (comboCount > 1) "Combo x$comboCount " else ""}Gift: ${gift.name} to $recipientName",
                    "amountCoins" to -gift.coins,
                    "amountInr" to 0,
                    "txType" to "GIFT_SENT",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(launchedRocket)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "rooms/$roomId")
            Result.failure(e)
        }
    }

    suspend fun settleGreedyRound(
        roomId: String,
        winningSlot: GreedySlot,
        totalBetCoins: Long,
        wonCoins: Long,
        userName: String,
        zikuId: String,
        vipLevel: Int,
        svipLevel: Int
    ): Result<Long> {
        return try {
            val uid = requireUserId()
            if (totalBetCoins <= 0L && wonCoins <= 0L) return Result.success(0L)

            val userRef = db.collection("users").document(uid)
            val actualWon = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val currentCoins = snap.getLong("coins") ?: 0L
                val currentXp = snap.getLong("xp") ?: 0L
                val effectiveBet = totalBetCoins.coerceIn(0L, currentCoins)
                val safeWon = when {
                    wonCoins <= 0L || totalBetCoins <= 0L -> 0L
                    effectiveBet == totalBetCoins -> wonCoins
                    else -> (wonCoins * effectiveBet) / totalBetCoins
                }
                val updatedCoins = (currentCoins - effectiveBet + safeWon).coerceAtLeast(0L)
                val newXp = currentXp + if (safeWon > 0L) 60L else 15L
                val newLevel = calculateLevelFromXp(newXp)
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to updatedCoins,
                        "xp" to newXp,
                        "userLevel" to newLevel,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                safeWon
            }.await()

            if (actualWon > 0L) {
                val batch = db.batch()
                batch.set(
                    userRef.collection("transactions").document(),
                    mapOf(
                        "userId" to uid,
                        "title" to "Greedy Win: ${winningSlot.emoji} ${winningSlot.name} (${winningSlot.multiplier}x)",
                        "amountCoins" to actualWon,
                        "amountInr" to 0,
                        "txType" to "GAME_WIN",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    db.collection("rooms").document(roomId).collection("messages").document(),
                    mapOf(
                        "roomId" to roomId,
                        "senderId" to uid,
                        "senderZikuId" to zikuId,
                        "senderName" to userName,
                        "vipLevel" to vipLevel,
                        "svipLevel" to svipLevel,
                        "text" to "🍔 GREEDY WINNER! Won ${formatIndianCoins(actualWon)} Coins on ${winningSlot.emoji} ${winningSlot.name} (${winningSlot.multiplier}x)!",
                        "msgType" to "GAME",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            }
            Result.success(actualWon)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "rooms/$roomId/greedy")
            Result.failure(e)
        }
    }

    suspend fun settleCrashRound(
        roomId: String,
        betCoins: Long,
        wonCoins: Long,
        cashoutMultiplier: Double?,
        crashMultiplier: Double,
        userName: String,
        zikuId: String,
        vipLevel: Int,
        svipLevel: Int
    ): Result<Long> {
        return try {
            val uid = requireUserId()
            if (betCoins <= 0L && wonCoins <= 0L) return Result.success(0L)

            val userRef = db.collection("users").document(uid)
            val actualWon = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val currentCoins = snap.getLong("coins") ?: 0L
                val currentXp = snap.getLong("xp") ?: 0L
                val effectiveBet = betCoins.coerceIn(0L, currentCoins)
                val safeWon = when {
                    wonCoins <= 0L || betCoins <= 0L -> 0L
                    effectiveBet == betCoins -> wonCoins
                    else -> (wonCoins * effectiveBet) / betCoins
                }
                val updatedCoins = (currentCoins - effectiveBet + safeWon).coerceAtLeast(0L)
                val newXp = currentXp + if (safeWon > 0L) 75L else 15L
                val newLevel = calculateLevelFromXp(newXp)
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to updatedCoins,
                        "xp" to newXp,
                        "userLevel" to newLevel,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                safeWon
            }.await()

            if (actualWon > 0L && cashoutMultiplier != null) {
                val multStr = String.format(java.util.Locale.US, "%.2f", cashoutMultiplier)
                val crashStr = String.format(java.util.Locale.US, "%.2f", crashMultiplier)
                val batch = db.batch()
                batch.set(
                    userRef.collection("transactions").document(),
                    mapOf(
                        "userId" to uid,
                        "title" to "Rocket Crash Win (${multStr}x)",
                        "amountCoins" to actualWon,
                        "amountInr" to 0,
                        "txType" to "GAME_WIN",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    db.collection("rooms").document(roomId).collection("messages").document(),
                    mapOf(
                        "roomId" to roomId,
                        "senderId" to uid,
                        "senderZikuId" to zikuId,
                        "senderName" to userName,
                        "vipLevel" to vipLevel,
                        "svipLevel" to svipLevel,
                        "text" to "🚀 ROCKET CRASH WIN! Cashed out ${multStr}x for ${formatIndianCoins(actualWon)} Coins (crashed at ${crashStr}x)!",
                        "msgType" to "GAME",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            }
            Result.success(actualWon)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "rooms/$roomId/crash")
            Result.failure(e)
        }
    }

    suspend fun settleArcadeInstantRound(
        roomId: String,
        gameTitle: String,
        winSummary: String,
        betCoins: Long,
        wonCoins: Long,
        userName: String,
        zikuId: String,
        vipLevel: Int,
        svipLevel: Int
    ): Result<Long> {
        return try {
            val uid = requireUserId()
            if (betCoins <= 0L) return Result.success(0L)

            val userRef = db.collection("users").document(uid)
            val actualWon = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val currentCoins = snap.getLong("coins") ?: 0L
                val currentXp = snap.getLong("xp") ?: 0L
                val effectiveBet = betCoins.coerceIn(0L, currentCoins)
                val safeWon = when {
                    wonCoins <= 0L || effectiveBet <= 0L -> 0L
                    effectiveBet == betCoins -> wonCoins
                    else -> (wonCoins * effectiveBet) / betCoins
                }
                val updatedCoins = (currentCoins - effectiveBet + safeWon).coerceAtLeast(0L)
                val newXp = currentXp + if (safeWon > 0L) 65L else 15L
                val newLevel = calculateLevelFromXp(newXp)
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to updatedCoins,
                        "xp" to newXp,
                        "userLevel" to newLevel,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                safeWon
            }.await()

            if (actualWon > 0L) {
                val batch = db.batch()
                batch.set(
                    userRef.collection("transactions").document(),
                    mapOf(
                        "userId" to uid,
                        "title" to "$gameTitle: $winSummary",
                        "amountCoins" to actualWon,
                        "amountInr" to 0,
                        "txType" to "GAME_WIN",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    db.collection("rooms").document(roomId).collection("messages").document(),
                    mapOf(
                        "roomId" to roomId,
                        "senderId" to uid,
                        "senderZikuId" to zikuId,
                        "senderName" to userName,
                        "vipLevel" to vipLevel,
                        "svipLevel" to svipLevel,
                        "text" to "🎰 $gameTitle WINNER! Won ${formatIndianCoins(actualWon)} Coins ($winSummary)!",
                        "msgType" to "GAME",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            }
            Result.success(actualWon)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "rooms/$roomId/arcade")
            Result.failure(e)
        }
    }

    suspend fun openOrCreateDirectChat(currentUser: UserPrivate, target: PublicProfile): Result<String> {
        return try {
            val uid = requireUserId()
            require(target.userId != uid) { "You cannot chat with yourself." }
            val ids = listOf(uid, target.userId).sorted()
            val chatId = "${ids[0]}_${ids[1]}"
            val chatRef = db.collection("direct_chats").document(chatId)
            val existing = chatRef.get().await()
            if (!existing.exists()) {
                val p1 = if (ids[0] == uid) {
                    Triple(uid, currentUser.displayName, currentUser.zikuId)
                } else {
                    Triple(target.userId, target.displayName, target.zikuId)
                }
                val p2 = if (ids[0] == uid) {
                    Triple(target.userId, target.displayName, target.zikuId)
                } else {
                    Triple(uid, currentUser.displayName, currentUser.zikuId)
                }
                chatRef.set(
                    mapOf(
                        "participantIds" to ids,
                        "peer1Uid" to p1.first,
                        "peer1Name" to p1.second,
                        "peer1ZikuId" to p1.third,
                        "peer2Uid" to p2.first,
                        "peer2Name" to p2.second,
                        "peer2ZikuId" to p2.third,
                        "lastMessage" to "Started a conversation",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(chatId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "direct_chats")
            Result.failure(e)
        }
    }

    suspend fun sendDirectMessage(
        chat: DirectChat,
        currentUser: UserPrivate,
        text: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val clean = text.trim().take(500)
            require(clean.isNotEmpty()) { "Message cannot be empty" }
            val batch = db.batch()
            val chatRef = db.collection("direct_chats").document(chat.id)
            batch.set(
                chatRef.collection("messages").document(),
                mapOf(
                    "participantIds" to chat.participantIds,
                    "senderId" to uid,
                    "senderName" to currentUser.displayName,
                    "text" to clean,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                chatRef,
                mapOf(
                    "lastMessage" to clean.take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "direct_chats/${chat.id}")
            Result.failure(e)
        }
    }

    suspend fun rechargeWalletPackage(user: UserPrivate, pkg: WalletPackage): Result<Unit> {
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val txRef = userRef.collection("transactions").document()
            val notifRef = userRef.collection("notifications").document()
            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                require(snap.exists()) { "User account not found." }
                val currentCoins = snap.getLong("coins") ?: 0L
                val zikuId = (snap.getString("zikuId") ?: user.zikuId).ifBlank { "100000" }
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to currentCoins + pkg.coins,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Wallet Recharge ₹${pkg.priceInr} (${pkg.label})",
                        "amountCoins" to pkg.coins,
                        "amountInr" to pkg.priceInr,
                        "txType" to "RECHARGE",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    notifRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Wallet Credited: ${pkg.label}",
                        "body" to "₹${pkg.priceInr} pack credited ${formatIndianCoins(pkg.coins)} coins to ID $zikuId.",
                        "category" to "REWARD",
                        "unread" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${user.userId}")
            Result.failure(e)
        }
    }

    suspend fun unlockAndEquipTier(user: UserPrivate, spec: VipTierSpec): Result<Unit> {
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val profileRef = db.collection("public_profiles").document(uid)
            val txRef = userRef.collection("transactions").document()

            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                require(snap.exists()) { "User account not found." }
                val currentCoins = snap.getLong("coins") ?: 0L
                val currentVip = (snap.getLong("vipLevel") ?: 0L).toInt()
                val currentSvip = (snap.getLong("svipLevel") ?: 0L).toInt()

                val alreadyUnlocked = if (spec.isSvip) currentSvip >= spec.level else currentVip >= spec.level
                val cost = if (alreadyUnlocked) 0L else spec.unlockCostCoins
                if (currentCoins < cost) {
                    throw IllegalStateException("Need ${formatIndianCoins(cost)} coins to unlock ${spec.badgeText}.")
                }

                val newVip = if (!spec.isSvip) maxOf(currentVip, spec.level) else currentVip
                val newSvip = if (spec.isSvip) maxOf(currentSvip, spec.level) else currentSvip
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to currentCoins - cost,
                        "vipLevel" to newVip,
                        "svipLevel" to newSvip,
                        "equippedFrame" to spec.code,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    profileRef,
                    mapOf(
                        "vipLevel" to newVip,
                        "svipLevel" to newSvip,
                        "equippedFrame" to spec.code,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (cost > 0L) {
                    tx.set(
                        txRef,
                        mapOf(
                            "userId" to uid,
                            "title" to "Unlocked ${spec.badgeText} — ${spec.title}",
                            "amountCoins" to -cost,
                            "amountInr" to 0,
                            "txType" to "VIP_UNLOCK",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${user.userId}")
            Result.failure(e)
        }
    }

    suspend fun gainActivityXp(user: UserPrivate, xpBoost: Long = 500L): Result<Int> {
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val profileRef = db.collection("public_profiles").document(uid)
            val newLevel = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val currentXp = snap.getLong("xp") ?: 0L
                val updatedXp = currentXp + xpBoost
                val updatedLevel = calculateLevelFromXp(updatedXp)
                tx.update(
                    userRef,
                    mapOf(
                        "xp" to updatedXp,
                        "userLevel" to updatedLevel,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    profileRef,
                    mapOf(
                        "userLevel" to updatedLevel,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                updatedLevel
            }.await()
            Result.success(newLevel)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${user.userId}")
            Result.failure(e)
        }
    }

    suspend fun claimLevelMilestoneReward(user: UserPrivate, milestoneLevel: Int): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(milestoneLevel in 10..100 && milestoneLevel % 10 == 0) { "Invalid milestone level" }
            val rewardCoins = 10_000_000L // 1 Crore Coins
            val userRef = db.collection("users").document(uid)
            val txRef = userRef.collection("transactions").document()
            val notifRef = userRef.collection("notifications").document()

            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                require(snap.exists()) { "User account not found." }
                val currentCoins = snap.getLong("coins") ?: 0L
                val currentLevel = (snap.getLong("userLevel") ?: 1L).toInt()
                @Suppress("UNCHECKED_CAST")
                val claimed = (snap.get("claimedMilestones") as? List<Number>)?.map { it.toInt() } ?: emptyList()

                if (currentLevel < milestoneLevel) {
                    throw IllegalStateException("Reach Level $milestoneLevel first!")
                }
                if (claimed.contains(milestoneLevel)) {
                    throw IllegalStateException("Reward already claimed!")
                }

                val updatedMilestones = (claimed + milestoneLevel).distinct().sorted()
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to currentCoins + rewardCoins,
                        "claimedMilestones" to updatedMilestones,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Level $milestoneLevel Milestone (1 Crore Coins)",
                        "amountCoins" to rewardCoins,
                        "amountInr" to 0,
                        "txType" to "LEVEL_REWARD",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    notifRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Level $milestoneLevel Milestone Claimed!",
                        "body" to "1 Crore Coins (1,00,00,000) have been added to your Ziku Wallet!",
                        "category" to "REWARD",
                        "unread" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${user.userId}")
            Result.failure(e)
        }
    }

    suspend fun updateSecuritySettings(
        user: UserPrivate,
        pinEnabled: Boolean,
        twoFactorEnabled: Boolean
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "securityPinEnabled" to pinEnabled,
                    "twoFactorEnabled" to twoFactorEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${user.userId}")
            Result.failure(e)
        }
    }

    suspend fun recordInviteShare(user: UserPrivate): Result<Unit> {
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val currentCoins = snap.getLong("coins") ?: 0L
                val currentInvited = (snap.getLong("invitedCount") ?: 0L).toInt()
                tx.update(
                    userRef,
                    mapOf(
                        "invitedCount" to currentInvited + 1,
                        "coins" to currentCoins + 100_000L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${user.userId}")
            Result.failure(e)
        }
    }

    suspend fun submitGlitchOrSupportTicket(
        user: UserPrivate,
        subject: String,
        description: String,
        isGlitchAlert: Boolean
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val cleanSubject = subject.trim().take(100)
            val cleanDesc = description.trim().take(1000)
            require(cleanSubject.length >= 2 && cleanDesc.length >= 5) {
                "Please enter a subject and detailed description."
            }
            val batch = db.batch()
            val userRef = db.collection("users").document(uid)
            batch.set(
                userRef.collection("support_tickets").document(),
                mapOf(
                    "userId" to uid,
                    "zikuId" to user.zikuId,
                    "subject" to cleanSubject,
                    "description" to cleanDesc,
                    "status" to "ACKNOWLEDGED",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("admin_support_tickets").document(),
                mapOf(
                    "userId" to uid,
                    "zikuId" to user.zikuId,
                    "displayName" to user.displayName.ifBlank { "Ziku User" }.take(60),
                    "subject" to cleanSubject,
                    "description" to cleanDesc,
                    "category" to if (isGlitchAlert) "GLITCH_ALERT" else "SUPPORT",
                    "status" to "OPEN",
                    "replyText" to "",
                    "handledByUid" to "",
                    "handledByRole" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("notifications").document(),
                mapOf(
                    "userId" to uid,
                    "title" to if (isGlitchAlert) "Glitch Alert Logged: $cleanSubject" else "Support Ticket Received",
                    "body" to "Customer Care acknowledged your report for ID ${user.zikuId}. Diagnostics & patch status will update here.",
                    "category" to if (isGlitchAlert) "GLITCH_ALERT" else "SUPPORT",
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/${user.userId}/support_tickets")
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notifId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).collection("notifications").document(notifId)
                .update("unread", false)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/notifications/$notifId")
            Result.failure(e)
        }
    }

    fun observeFamilies(): Flow<List<FamilyGroup>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("families")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FamilyGroup::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.weeklyScoreCoins }
                }
                .logFirestoreErrors(OperationType.LIST, "families", uid)
        )
    }

    suspend fun buyStoreItem(user: UserPrivate, item: StoreItemSpec): Result<Unit> {
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val profileRef = db.collection("public_profiles").document(uid)
            val txRef = userRef.collection("transactions").document()

            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                require(snap.exists()) { "User account not found." }
                val currentCoins = snap.getLong("coins") ?: 0L
                val ownedField = when (item.category) {
                    StoreCategory.VEHICLE -> "ownedVehicles"
                    StoreCategory.AVATAR_FRAME -> "ownedFrames"
                    StoreCategory.THEME -> "ownedThemes"
                }
                @Suppress("UNCHECKED_CAST")
                val ownedList = (snap.get(ownedField) as? List<String>) ?: emptyList()
                val alreadyOwned = ownedList.contains(item.id)
                val cost = if (alreadyOwned) 0L else item.coinPrice
                if (currentCoins < cost) {
                    throw IllegalStateException("Need ${formatIndianCoins(cost)} coins to buy ${item.name}!")
                }

                val updates = mutableMapOf<String, Any>(
                    "coins" to currentCoins - cost,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                when (item.category) {
                    StoreCategory.VEHICLE -> {
                        updates["ownedVehicles"] = (ownedList + item.id).distinct().take(50)
                        updates["equippedVehicle"] = item.id
                    }
                    StoreCategory.AVATAR_FRAME -> {
                        updates["ownedFrames"] = (ownedList + item.id).distinct().take(50)
                        updates["equippedFrame"] = item.id
                    }
                    StoreCategory.THEME -> {
                        updates["ownedThemes"] = (ownedList + item.id).distinct().take(50)
                        updates["equippedTheme"] = item.id
                    }
                }
                tx.update(userRef, updates)
                if (item.category == StoreCategory.AVATAR_FRAME) {
                    tx.update(
                        profileRef,
                        mapOf("equippedFrame" to item.id, "updatedAt" to FieldValue.serverTimestamp())
                    )
                }
                if (cost > 0L) {
                    tx.set(
                        txRef,
                        mapOf(
                            "userId" to uid,
                            "title" to "Store Purchase: ${item.name} (${item.durationLabel})",
                            "amountCoins" to -cost,
                            "amountInr" to 0,
                            "txType" to "STORE_BUY",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${user.userId}")
            Result.failure(e)
        }
    }

    suspend fun sendStoreGift(user: UserPrivate, item: StoreItemSpec, target: PublicProfile): Result<Unit> {
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val txRef = userRef.collection("transactions").document()
            val notifRef = userRef.collection("notifications").document()

            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                require(snap.exists()) { "User account not found." }
                val currentCoins = snap.getLong("coins") ?: 0L
                val currentFollowing = (snap.getLong("followingCount") ?: 0L).toInt()
                if (currentCoins < item.coinPrice) {
                    throw IllegalStateException("Need ${formatIndianCoins(item.coinPrice)} coins to send ${item.name}!")
                }
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to currentCoins - item.coinPrice,
                        "followingCount" to currentFollowing + 1,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Sent Store Gift: ${item.name} to ${target.displayName}",
                        "amountCoins" to -item.coinPrice,
                        "amountInr" to 0,
                        "txType" to "GIFT_SENT",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    notifRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Store Gift Delivered!",
                        "body" to "You gifted ${item.name} (${item.durationLabel}) to ${target.displayName} (ID ${target.zikuId}).",
                        "category" to "REWARD",
                        "unread" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${user.userId}")
            Result.failure(e)
        }
    }

    suspend fun equipStoreItem(user: UserPrivate, item: StoreItemSpec, equip: Boolean): Result<Unit> {
        return try {
            val uid = requireUserId()
            val value = if (equip) item.id else "NONE"
            val batch = db.batch()
            val fieldName = when (item.category) {
                StoreCategory.VEHICLE -> "equippedVehicle"
                StoreCategory.AVATAR_FRAME -> "equippedFrame"
                StoreCategory.THEME -> "equippedTheme"
            }
            batch.update(
                db.collection("users").document(uid),
                mapOf(fieldName to value, "updatedAt" to FieldValue.serverTimestamp())
            )
            if (item.category == StoreCategory.AVATAR_FRAME) {
                batch.update(
                    db.collection("public_profiles").document(uid),
                    mapOf("equippedFrame" to value, "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${user.userId}")
            Result.failure(e)
        }
    }

    suspend fun toggleOrClaimMedal(user: UserPrivate, medal: MedalSpec): Result<Boolean> {
        return try {
            val uid = requireUserId()
            val updatedOwned = (user.ownedMedals + medal.id).distinct().take(50)
            val isEquipped = user.showcaseMedals.contains(medal.id)
            val updatedShowcase = if (isEquipped) {
                user.showcaseMedals.filterNot { it == medal.id }
            } else {
                (user.showcaseMedals + medal.id).distinct().take(10)
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "ownedMedals" to updatedOwned,
                    "showcaseMedals" to updatedShowcase,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(!isEquipped)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${user.userId}")
            Result.failure(e)
        }
    }

    suspend fun bindCpPartner(user: UserPrivate, partner: PublicProfile): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(partner.userId != uid) { "Select another player ID for CP Space!" }
            val newMedals = (user.ownedMedals + listOf("MEDAL_CP_MEMORIAL", "MEDAL_CP_LEVEL")).distinct().take(50)
            db.collection("users").document(uid).update(
                mapOf(
                    "cpPartnerUid" to partner.userId,
                    "cpPartnerName" to partner.displayName.take(60),
                    "cpPartnerZikuId" to partner.zikuId.take(16),
                    "cpLevel" to maxOf(user.cpLevel, 1),
                    "ownedMedals" to newMedals,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${user.userId}")
            Result.failure(e)
        }
    }

    suspend fun upgradeCpLevel(user: UserPrivate): Result<Int> {
        return try {
            val uid = requireUserId()
            val cost = 100_000L
            val userRef = db.collection("users").document(uid)
            val nextLevel = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                require(snap.exists()) { "User account not found." }
                val partner = snap.getString("cpPartnerUid") ?: ""
                require(partner.isNotBlank()) { "Bind a CP partner first!" }
                val currentCp = (snap.getLong("cpLevel") ?: 0L).toInt()
                require(currentCp < 4) { "CP Level is already at Max (Lv.4)!" }
                val currentCoins = snap.getLong("coins") ?: 0L
                if (currentCoins < cost) {
                    throw IllegalStateException("Need ${formatIndianCoins(cost)} coins to bless CP Heart!")
                }
                val updated = (currentCp + 1).coerceAtMost(4)
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to currentCoins - cost,
                        "cpLevel" to updated,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                updated
            }.await()
            Result.success(nextLevel)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${user.userId}")
            Result.failure(e)
        }
    }

    suspend fun unbindCpPartner(user: UserPrivate): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "cpPartnerUid" to "",
                    "cpPartnerName" to "",
                    "cpPartnerZikuId" to "",
                    "cpLevel" to 0,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${user.userId}")
            Result.failure(e)
        }
    }

    suspend fun createFamily(user: UserPrivate, rawName: String, rawMotto: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val name = rawName.trim().take(40)
            val motto = rawMotto.trim().ifEmpty { "United We Party on Ziku!" }.take(120)
            require(name.length >= 2) { "Family name must be at least 2 characters." }

            val famRef = db.collection("families").document()
            val batch = db.batch()
            batch.set(
                famRef,
                mapOf(
                    "name" to name,
                    "motto" to motto,
                    "leaderUid" to uid,
                    "leaderName" to user.displayName.take(60),
                    "memberUids" to listOf(uid),
                    "memberCount" to 1,
                    "weeklyScoreCoins" to 500_000L,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "familyId" to famRef.id,
                    "familyName" to name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "families")
            Result.failure(e)
        }
    }

    suspend fun joinFamily(user: UserPrivate, family: FamilyGroup): Result<Unit> {
        return try {
            val uid = requireUserId()
            val updatedMembers = (family.memberUids + uid).distinct().take(100)
            val batch = db.batch()
            batch.update(
                db.collection("families").document(family.id),
                mapOf(
                    "memberUids" to updatedMembers,
                    "memberCount" to updatedMembers.size,
                    "weeklyScoreCoins" to family.weeklyScoreCoins + 100_000L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "familyId" to family.id,
                    "familyName" to family.name.take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "families/${family.id}")
            Result.failure(e)
        }
    }

    suspend fun redeemCdKey(user: UserPrivate, rawKey: String): Result<CdKeyPromo> {
        return try {
            val uid = requireUserId()
            val normalized = rawKey.trim().uppercase()
            val promo = ZikuCatalog.validCdKeys[normalized]
                ?: throw IllegalArgumentException("Invalid CD-KEY. Try ZIKU2026 or PARTY100K")

            val userRef = db.collection("users").document(uid)
            val txRef = userRef.collection("transactions").document()
            val notifRef = userRef.collection("notifications").document()

            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                require(snap.exists()) { "User account not found." }
                val currentCoins = snap.getLong("coins") ?: 0L
                @Suppress("UNCHECKED_CAST")
                val redeemed = (snap.get("redeemedCdKeys") as? List<String>) ?: emptyList()
                if (redeemed.contains(promo.code)) {
                    throw IllegalStateException("CD-KEY ${promo.code} already redeemed!")
                }
                val updatedKeys = (redeemed + promo.code).take(30)
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to currentCoins + promo.bonusCoins,
                        "redeemedCdKeys" to updatedKeys,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "CD-KEY Redeemed: ${promo.code}",
                        "amountCoins" to promo.bonusCoins,
                        "amountInr" to 0,
                        "txType" to "CDKEY_REDEEM",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    notifRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "CD-KEY Reward Credited!",
                        "body" to "${promo.title}: +${formatIndianCoins(promo.bonusCoins)} Coins added to your wallet!",
                        "category" to "REWARD",
                        "unread" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(promo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${user.userId}")
            Result.failure(e)
        }
    }

    suspend fun fuelRoomRocketEvent(
        roomId: String,
        room: VoiceRoom,
        user: UserPrivate,
        tierSpec: RocketTierSpec,
        fuelBoostPercent: Int,
        coinCost: Long
    ): Result<Boolean> {
        return try {
            val uid = requireUserId()
            val nextRaw = room.rocketHeat + fuelBoostPercent.toLong()
            val launched = nextRaw >= 100L
            val nextHeat = if (launched) 0L else nextRaw
            val nextTier = if (launched) ((tierSpec.tierLevel % 3) + 1) else tierSpec.tierLevel

            val bonusCoins = if (launched) {
                when (tierSpec.tierLevel) {
                    3 -> 60_000_000L
                    2 -> 35_000_000L
                    else -> 12_000_000L
                }
            } else 0L
            val xpGain = if (launched) 2500L else 250L

            val userRef = db.collection("users").document(uid)
            val newLevel = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val currentCoins = snap.getLong("coins") ?: 0L
                val currentXp = snap.getLong("xp") ?: 0L
                if (currentCoins < coinCost) {
                    throw IllegalStateException("Need ${formatIndianCoins(coinCost)} coins for Rocket Lv.${tierSpec.tierLevel}!")
                }
                val updatedXp = currentXp + xpGain
                val updatedLevel = calculateLevelFromXp(updatedXp)
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to (currentCoins - coinCost + bonusCoins).coerceAtLeast(0L),
                        "xp" to updatedXp,
                        "userLevel" to updatedLevel,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                updatedLevel
            }.await()

            val batch = db.batch()
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf("userLevel" to newLevel, "updatedAt" to FieldValue.serverTimestamp())
            )
            batch.update(
                db.collection("rooms").document(roomId),
                mapOf(
                    "rocketHeat" to nextHeat,
                    "rocketTier" to nextTier,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("rooms").document(roomId).collection("messages").document(),
                mapOf(
                    "roomId" to roomId,
                    "senderId" to uid,
                    "senderZikuId" to user.zikuId,
                    "senderName" to user.displayName,
                    "vipLevel" to user.vipLevel,
                    "svipLevel" to user.svipLevel,
                    "text" to if (launched) {
                        "🚀 LV.${tierSpec.tierLevel} ${tierSpec.title.uppercase()} LAUNCHED! +${formatIndianCoins(bonusCoins)} TOP1 Coins!"
                    } else {
                        "⛽ Fueled Lv.${tierSpec.tierLevel} Rocket (+${fuelBoostPercent}% -> ${nextHeat}%)"
                    },
                    "msgType" to if (launched) "ROCKET" else "GIFT",
                    "giftName" to tierSpec.title,
                    "giftCoins" to coinCost,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            if (launched) {
                batch.set(
                    userRef.collection("transactions").document(),
                    mapOf(
                        "userId" to uid,
                        "title" to "Rocket Lv.${tierSpec.tierLevel} TOP1 Reward",
                        "amountCoins" to bonusCoins,
                        "amountInr" to 0,
                        "txType" to "ROCKET_REWARD",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(launched)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "rooms/$roomId")
            Result.failure(e)
        }
    }

    suspend fun claimDailyTaskDay(user: UserPrivate, todayEpochDay: Long): Result<DailyTaskDaySpec> {
        return try {
            val uid = requireUserId()
            val claimedSoFar = user.dailyTaskClaimedDays
            require(claimedSoFar.size < 7) { "7-Day Daily Task cycle already completed!" }
            require(todayEpochDay > user.dailyTaskLastClaimEpochDay) {
                "Today's Daily Task already claimed! Come back tomorrow."
            }

            val nextDay = claimedSoFar.size + 1
            val daySpec = ZikuCatalog.dailyTaskSchedule[nextDay - 1]
            val userRef = db.collection("users").document(uid)

            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val currentCoins = snap.getLong("coins") ?: 0L
                val lastDay = snap.getLong("dailyTaskLastClaimEpochDay") ?: 0L
                if (todayEpochDay <= lastDay) {
                    throw IllegalStateException("Today's Daily Task already claimed!")
                }
                val updatedDays = (claimedSoFar + nextDay).distinct().take(7)
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to currentCoins + daySpec.coins,
                        "dailyTaskClaimedDays" to updatedDays,
                        "dailyTaskLastClaimEpochDay" to todayEpochDay,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            val batch = db.batch()
            batch.set(
                userRef.collection("transactions").document(),
                mapOf(
                    "userId" to uid,
                    "title" to "Daily Task Day ${daySpec.day} (${daySpec.label} Coins)",
                    "amountCoins" to daySpec.coins,
                    "amountInr" to 0,
                    "txType" to "DAILY_TASK",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("notifications").document(),
                mapOf(
                    "userId" to uid,
                    "title" to "Day ${daySpec.day} Daily Task Reward!",
                    "body" to "You claimed ${daySpec.label} (${formatIndianCoins(daySpec.coins)}) Coins from 7-Day Daily Tasks!",
                    "category" to "REWARD",
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(daySpec)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${user.userId}")
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        displayName: String,
        country: String,
        photoUrl: String,
        gender: String,
        activeRoomId: String? = null,
        mySeatIndex: Int? = null
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(60)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty." }
            val cleanCountry = country.trim().take(30).ifEmpty { "India" }
            require(cleanCountry.length >= 2) { "Please choose a valid country." }
            val cleanPhoto = photoUrl.trim().take(500)
            val cleanGender = if (gender in listOf("MALE", "FEMALE", "OTHER")) gender else "MALE"

            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "displayName" to cleanName,
                    "country" to cleanCountry,
                    "photoUrl" to cleanPhoto,
                    "gender" to cleanGender,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "displayName" to cleanName,
                    "country" to cleanCountry,
                    "photoUrl" to cleanPhoto,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (!activeRoomId.isNullOrBlank() && mySeatIndex != null && mySeatIndex in 0 until VOICE_ROOM_SEAT_COUNT) {
                batch.update(
                    db.collection("rooms").document(activeRoomId)
                        .collection("seats").document(mySeatIndex.toString()),
                    mapOf(
                        "occupantName" to cleanName,
                        "occupantPhotoUrl" to cleanPhoto,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users")
            Result.failure(e)
        }
    }

    suspend fun updateRoomHostSettings(
        roomId: String,
        title: String,
        country: String,
        category: String
    ): Result<Unit> {
        return try {
            requireUserId()
            val cleanTitle = title.trim().take(60)
            require(cleanTitle.length >= 2) { "Room title must be at least 2 characters." }
            val cleanCountry = country.trim().take(30).ifEmpty { "India" }
            val cleanCategory = category.trim().take(30).ifEmpty { "Party" }
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "title" to cleanTitle,
                    "country" to cleanCountry,
                    "category" to cleanCategory,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId")
            Result.failure(e)
        }
    }

    companion object {
        fun calculateLevelFromXp(xp: Long): Int {
            // Smooth progression up to Level 100 (each level ~150 XP)
            return ((xp / 150L) + 1L).toInt().coerceIn(1, 100)
        }
    }
}
