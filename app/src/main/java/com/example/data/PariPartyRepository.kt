package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PariPartyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun isOwnerAdminAccount(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email == PLATFORM_OWNER_EMAIL && user.isEmailVerified
    }

    suspend fun ensureUserProfile(displayNameHint: String?): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = (displayNameHint?.trim()?.takeIf { it.isNotEmpty() } ?: "Party Star")
                    .take(40)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "bio" to "Ready for voice parties & music!",
                    "avatarEmoji" to "👑",
                    "coins" to INITIAL_WELCOME_COINS,
                    "vipTier" to VipTier.NONE.name,
                    "giftsSentCount" to 0L,
                    "totalCoinsSpent" to 0L,
                    "ownerBadge" to isOwnerAdminAccount(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                recordTransaction(
                    uid = uid,
                    kind = TxKind.BONUS,
                    title = "Welcome Party Bonus",
                    deltaCoins = INITIAL_WELCOME_COINS,
                    targetLabel = "Pari Party"
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeTransactions(userId: String): Flow<List<WalletTransaction>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/transactions"
        emitAll(
            db.collection("users").document(userId).collection("transactions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WalletTransaction::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observePublicVoiceRooms(userId: String): Flow<List<VoiceRoom>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "voice_rooms"
        emitAll(
            db.collection("voice_rooms")
                .whereEqualTo("visibility", RoomVisibility.PUBLIC.raw)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        VoiceRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeOwnedVoiceRooms(userId: String): Flow<List<VoiceRoom>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "voice_rooms"
        emitAll(
            db.collection("voice_rooms")
                .whereEqualTo("ownerId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        VoiceRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeRoomMessages(
        roomId: String,
        roomVisibility: RoomVisibility,
        roomOwnerId: String,
        currentUserId: String
    ): Flow<List<RoomMessage>> = flow {
        if (roomId.isBlank() || currentUserId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "voice_rooms/$roomId/messages"
        val baseQuery = db.collection("voice_rooms").document(roomId).collection("messages")
        val filteredQuery = if (roomVisibility == RoomVisibility.PUBLIC) {
            baseQuery.whereEqualTo("roomVisibility", RoomVisibility.PUBLIC.raw)
        } else {
            baseQuery.whereEqualTo("roomOwnerId", roomOwnerId)
        }
        emitAll(
            filteredQuery
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RoomMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeActiveAnnouncements(userId: String): Flow<List<PartyAnnouncement>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "announcements"
        emitAll(
            db.collection("announcements")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PartyAnnouncement::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun createVoiceRoom(
        ownerName: String,
        title: String,
        category: RoomCategory,
        visibility: RoomVisibility,
        seatLimit: Int,
        announcement: String
    ): Result<String> {
        var docPath = "voice_rooms"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            require(cleanTitle.length in 2..60) { "Room title must be 2 to 60 characters." }
            val cleanOwnerName = ownerName.trim().ifEmpty { "Host" }.take(40)
            val safeSeats = seatLimit.coerceIn(2, 12).toLong()
            val cleanNotice = announcement.trim().take(140)
            val docRef = db.collection("voice_rooms").document()
            docPath = docRef.path

            val payload = mapOf(
                "ownerId" to uid,
                "ownerName" to cleanOwnerName,
                "title" to cleanTitle,
                "category" to category.label,
                "visibility" to visibility.raw,
                "status" to RoomStatus.LIVE.raw,
                "seatLimit" to safeSeats,
                "activeSpeakers" to listOf(cleanOwnerName),
                "activeSpeakerUids" to listOf(uid),
                "totalGiftsCoins" to 0L,
                "announcement" to cleanNotice,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleMicSeat(room: VoiceRoom, userDisplayName: String): Result<Boolean> {
        val docPath = "voice_rooms/${room.id}"
        return try {
            val uid = requireUserId()
            require(room.id.isNotBlank()) { "Room ID missing." }
            require(room.resolvedStatus == RoomStatus.LIVE) { "This voice room is currently ${room.status.lowercase()}." }

            val cleanName = userDisplayName.trim().ifEmpty { "Guest" }.take(40)
            val currentUids = room.activeSpeakerUids.toMutableList()
            val currentNames = room.activeSpeakers.toMutableList()
            val existingIndex = currentUids.indexOf(uid)
            val joinedNow: Boolean

            if (existingIndex >= 0) {
                currentUids.removeAt(existingIndex)
                if (existingIndex < currentNames.size) {
                    currentNames.removeAt(existingIndex)
                }
                joinedNow = false
            } else {
                require(currentUids.size < room.seatLimit.toInt()) {
                    "All ${room.seatLimit} stage seats are currently occupied."
                }
                currentUids.add(uid)
                currentNames.add(cleanName)
                joinedNow = true
            }

            db.collection("voice_rooms").document(room.id)
                .update(
                    mapOf(
                        "activeSpeakers" to currentNames.take(12),
                        "activeSpeakerUids" to currentUids.take(12),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(joinedNow)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateRoomOwnerSettings(
        roomId: String,
        title: String,
        category: RoomCategory,
        visibility: RoomVisibility,
        status: RoomStatus,
        seatLimit: Int,
        announcement: String,
        clearSpeakers: Boolean = false
    ): Result<Unit> {
        val docPath = "voice_rooms/$roomId"
        return try {
            requireUserId()
            require(roomId.isNotBlank()) { "Room ID missing." }
            val cleanTitle = title.trim()
            require(cleanTitle.length in 2..60) { "Room title must be 2 to 60 characters." }

            val updates = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "category" to category.label,
                "visibility" to visibility.raw,
                "status" to status.raw,
                "seatLimit" to seatLimit.coerceIn(2, 12).toLong(),
                "announcement" to announcement.trim().take(140),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (clearSpeakers) {
                updates["activeSpeakers"] = emptyList<String>()
                updates["activeSpeakerUids"] = emptyList<String>()
            }
            db.collection("voice_rooms").document(roomId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteVoiceRoom(roomId: String): Result<Unit> {
        val docPath = "voice_rooms/$roomId"
        return try {
            requireUserId()
            require(roomId.isNotBlank()) { "Room ID missing." }
            db.collection("voice_rooms").document(roomId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendRoomMessage(
        room: VoiceRoom,
        senderProfile: UserProfile?,
        messageType: MessageType,
        rawText: String,
        giftEmoji: String = "",
        giftCoins: Long = 0L
    ): Result<Unit> {
        var docPath = "voice_rooms/${room.id}/messages"
        return try {
            val uid = requireUserId()
            require(room.id.isNotBlank()) { "Select a voice room first." }
            val cleanText = rawText.trim().take(300)
            require(cleanText.isNotEmpty()) { "Message cannot be empty." }

            val msgRef = db.collection("voice_rooms").document(room.id)
                .collection("messages").document()
            docPath = msgRef.path

            val payload = mapOf(
                "roomId" to room.id,
                "roomOwnerId" to room.ownerId,
                "roomVisibility" to room.visibility,
                "senderId" to uid,
                "senderName" to (senderProfile?.displayName?.ifBlank { "Party Guest" } ?: "Party Guest").take(40),
                "senderVipTier" to (senderProfile?.vipTier ?: VipTier.NONE.name),
                "messageType" to messageType.name,
                "text" to cleanText,
                "giftEmoji" to giftEmoji.take(16),
                "giftCoins" to giftCoins.coerceAtLeast(0L),
                "createdAt" to FieldValue.serverTimestamp()
            )
            msgRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendGift(
        profile: UserProfile,
        gift: GiftCatalogItem,
        targetRoom: VoiceRoom?
    ): Result<Unit> {
        val userPath = "users/${profile.userId}"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId) { "Signed-in user mismatch." }
            val discountMultiplier = when (profile.resolvedVipTier) {
                VipTier.SVIP -> 0.85
                VipTier.VIP -> 0.92
                VipTier.NONE -> 1.0
            }
            val effectiveCost = (gift.coinCost * discountMultiplier).toLong().coerceAtLeast(1L)
            require(profile.coins >= effectiveCost) {
                "Not enough coins! Need $effectiveCost coins, you have ${profile.coins}."
            }

            val newBalance = profile.coins - effectiveCost
            val newGiftsCount = profile.giftsSentCount + 1L
            val newSpent = profile.totalCoinsSpent + effectiveCost

            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "coins" to newBalance,
                        "giftsSentCount" to newGiftsCount,
                        "totalCoinsSpent" to newSpent,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()

            val targetLabel = targetRoom?.title?.take(80) ?: "Pari Party Lounge"
            if (targetRoom != null && targetRoom.id.isNotBlank() && targetRoom.resolvedVisibility == RoomVisibility.PUBLIC) {
                db.collection("voice_rooms").document(targetRoom.id)
                    .update(
                        mapOf(
                            "totalGiftsCoins" to FieldValue.increment(effectiveCost),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()

                sendRoomMessage(
                    room = targetRoom,
                    senderProfile = profile,
                    messageType = MessageType.GIFT,
                    rawText = "Sent ${gift.emoji} ${gift.name} ($effectiveCost coins)!",
                    giftEmoji = gift.emoji,
                    giftCoins = effectiveCost
                )
            }

            recordTransaction(
                uid = uid,
                kind = TxKind.GIFT,
                title = "Sent ${gift.emoji} ${gift.name}",
                deltaCoins = -effectiveCost,
                targetLabel = targetLabel
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    suspend fun purchaseCoins(profile: UserProfile, pack: CoinPack): Result<Unit> {
        val userPath = "users/${profile.userId}"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId) { "Signed-in user mismatch." }
            val newBalance = (profile.coins + pack.coins).coerceAtMost(10_000_000L)
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "coins" to newBalance,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()

            recordTransaction(
                uid = uid,
                kind = TxKind.TOPUP,
                title = pack.title,
                deltaCoins = pack.coins,
                targetLabel = "Coin Wallet"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userPath)
            Result.failure(e)
        }
    }

    suspend fun upgradeVipTier(profile: UserProfile, targetTier: VipTier): Result<Unit> {
        val userPath = "users/${profile.userId}"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId) { "Signed-in user mismatch." }
            require(targetTier != VipTier.NONE) { "Select VIP or SVIP." }
            require(profile.resolvedVipTier != targetTier) { "You already hold ${targetTier.label} status." }
            val cost = targetTier.upgradeCostCoins
            require(profile.coins >= cost) {
                "Need $cost coins to unlock ${targetTier.label}. Top up in Gifts & Coins!"
            }

            val newBalance = profile.coins - cost
            val newSpent = profile.totalCoinsSpent + cost
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "coins" to newBalance,
                        "vipTier" to targetTier.name,
                        "totalCoinsSpent" to newSpent,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()

            recordTransaction(
                uid = uid,
                kind = TxKind.VIP_UPGRADE,
                title = "Unlocked ${targetTier.label} Membership",
                deltaCoins = -cost,
                targetLabel = "${targetTier.label} Hall"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        displayName: String,
        bio: String,
        avatarEmoji: String
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim()
            require(cleanName.length in 1..40) { "Display name must be 1 to 40 characters." }
            val cleanBio = bio.trim().take(160)
            val cleanEmoji = avatarEmoji.trim().ifEmpty { "👑" }.take(16)
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "displayName" to cleanName,
                    "bio" to cleanBio,
                    "avatarEmoji" to cleanEmoji,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishAnnouncement(
        authorName: String,
        title: String,
        body: String
    ): Result<Unit> {
        var docPath = "announcements"
        return try {
            val uid = requireUserId()
            require(isOwnerAdminAccount()) {
                "Global platform broadcasts require the verified Owner account ($PLATFORM_OWNER_EMAIL)."
            }
            val cleanTitle = title.trim()
            val cleanBody = body.trim()
            require(cleanTitle.length in 2..60) { "Headline must be 2 to 60 characters." }
            require(cleanBody.length in 2..240) { "Message must be 2 to 240 characters." }

            val docRef = db.collection("announcements").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to authorName.trim().ifEmpty { "Owner" }.take(40),
                    "title" to cleanTitle,
                    "body" to cleanBody,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deactivateAnnouncement(announcementId: String): Result<Unit> {
        val docPath = "announcements/$announcementId"
        return try {
            requireUserId()
            require(isOwnerAdminAccount()) {
                "Only the verified Owner account can remove global broadcasts."
            }
            require(announcementId.isNotBlank()) { "Announcement ID missing." }
            db.collection("announcements").document(announcementId)
                .update(
                    mapOf(
                        "active" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun recordTransaction(
        uid: String,
        kind: TxKind,
        title: String,
        deltaCoins: Long,
        targetLabel: String
    ) {
        val txRef = db.collection("users").document(uid).collection("transactions").document()
        txRef.set(
            mapOf(
                "userId" to uid,
                "kind" to kind.name,
                "title" to title.take(80),
                "deltaCoins" to deltaCoins.coerceIn(-1_000_000L, 1_000_000L),
                "targetLabel" to targetLabel.take(80),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    companion object {
        const val INITIAL_WELCOME_COINS = 1500L
        const val PLATFORM_OWNER_EMAIL = "dk1858733@gmail.com"
    }
}
