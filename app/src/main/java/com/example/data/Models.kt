package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class VipTier(val label: String, val upgradeCostCoins: Long, val badgeEmoji: String) {
    NONE("Guest", 0L, "🎵"),
    VIP("VIP", 800L, "💎"),
    SVIP("SVIP", 2500L, "👑");

    companion object {
        fun fromRaw(raw: String?): VipTier =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class RoomCategory(val label: String, val emoji: String) {
    MUSIC("Music", "🎵"),
    CHILL("Chill", "🌙"),
    GAMING("Gaming", "🎮"),
    VIP_LOUNGE("VIP Lounge", "💎"),
    KARAOKE("Karaoke", "🎤");

    companion object {
        fun fromRaw(raw: String?): RoomCategory =
            entries.firstOrNull { it.label == raw } ?: MUSIC
    }
}

enum class RoomVisibility(val raw: String) {
    PUBLIC("PUBLIC"),
    PRIVATE("PRIVATE");

    companion object {
        fun fromRaw(raw: String?): RoomVisibility =
            entries.firstOrNull { it.raw == raw } ?: PUBLIC
    }
}

enum class RoomStatus(val raw: String, val label: String) {
    LIVE("LIVE", "LIVE"),
    LOCKED("LOCKED", "LOCKED"),
    ENDED("ENDED", "ENDED");

    companion object {
        fun fromRaw(raw: String?): RoomStatus =
            entries.firstOrNull { it.raw == raw } ?: LIVE
    }
}

enum class MessageType {
    CHAT,
    EMOJI,
    GIFT;

    companion object {
        fun fromRaw(raw: String?): MessageType =
            entries.firstOrNull { it.name == raw } ?: CHAT
    }
}

enum class TxKind {
    TOPUP,
    GIFT,
    VIP_UPGRADE,
    BONUS;

    companion object {
        fun fromRaw(raw: String?): TxKind =
            entries.firstOrNull { it.name == raw } ?: BONUS
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Party Guest",
    val bio: String = "",
    val avatarEmoji: String = "🎤",
    val coins: Long = 1500L,
    val vipTier: String = "NONE",
    val giftsSentCount: Long = 0L,
    val totalCoinsSpent: Long = 0L,
    val ownerBadge: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedVipTier: VipTier get() = VipTier.fromRaw(vipTier)
}

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val kind: String = "BONUS",
    val title: String = "",
    val deltaCoins: Long = 0L,
    val targetLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val resolvedKind: TxKind get() = TxKind.fromRaw(kind)
}

@Keep
@IgnoreExtraProperties
data class VoiceRoom(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val title: String = "",
    val category: String = "Music",
    val visibility: String = "PUBLIC",
    val status: String = "LIVE",
    val seatLimit: Long = 8L,
    val activeSpeakers: List<String> = emptyList(),
    val activeSpeakerUids: List<String> = emptyList(),
    val totalGiftsCoins: Long = 0L,
    val announcement: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedCategory: RoomCategory get() = RoomCategory.fromRaw(category)
    val resolvedVisibility: RoomVisibility get() = RoomVisibility.fromRaw(visibility)
    val resolvedStatus: RoomStatus get() = RoomStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class RoomMessage(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val roomOwnerId: String = "",
    val roomVisibility: String = "PUBLIC",
    val senderId: String = "",
    val senderName: String = "",
    val senderVipTier: String = "NONE",
    val messageType: String = "CHAT",
    val text: String = "",
    val giftEmoji: String = "",
    val giftCoins: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val resolvedType: MessageType get() = MessageType.fromRaw(messageType)
    val resolvedSenderVip: VipTier get() = VipTier.fromRaw(senderVipTier)
}

@Keep
@IgnoreExtraProperties
data class PartyAnnouncement(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val title: String = "",
    val body: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class GiftCatalogItem(
    val id: String,
    val name: String,
    val emoji: String,
    val coinCost: Long,
    val tierTag: String
)

data class CoinPack(
    val id: String,
    val title: String,
    val coins: Long,
    val bonusLabel: String
)

object PariCatalog {
    val gifts = listOf(
        GiftCatalogItem("rose", "Velvet Rose", "🌹", 50L, "Starter"),
        GiftCatalogItem("mic", "Golden Mic", "🎤", 150L, "Stage"),
        GiftCatalogItem("diamond", "Amethyst Gem", "💎", 400L, "Luxury"),
        GiftCatalogItem("crown", "Royal Crown", "👑", 800L, "VIP"),
        GiftCatalogItem("rocket", "Starlight Rocket", "🚀", 1500L, "Mega"),
        GiftCatalogItem("castle", "Crystal Palace", "🏰", 3000L, "SVIP")
    )

    val coinPacks = listOf(
        CoinPack("pack_500", "Starter Pouch", 500L, "+500 Coins"),
        CoinPack("pack_1500", "Party Chest", 1500L, "+1,500 Coins"),
        CoinPack("pack_5000", "Royal Vault", 5000L, "+5,000 Coins"),
        CoinPack("pack_12000", "Sovereign Treasury", 12000L, "+12,000 Coins")
    )

    val avatarEmojis = listOf("👑", "🎤", "🎧", "💎", "🦋", "🔥", "🌟", "🎭", "🎶", "🥂")

    val quickEmojis = listOf("🔥", "👑", "💖", "🎉", "🎤", "💎", "👏", "✨", "🥂", "🎶")
}
