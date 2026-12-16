package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CoinPack
import com.example.data.GiftCatalogItem
import com.example.data.MessageType
import com.example.data.PariPartyRepository
import com.example.data.PartyAnnouncement
import com.example.data.RoomCategory
import com.example.data.RoomMessage
import com.example.data.RoomStatus
import com.example.data.RoomVisibility
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VipTier
import com.example.data.VoiceRoom
import com.example.data.WalletTransaction
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PariDestination(val label: String) {
    HOME("Lounge"),
    VOICE_ROOMS("Rooms"),
    GIFTS_COINS("Gifts"),
    VIP_HALL("VIP"),
    CHAT_EMOJI("Chat"),
    PROFILE("Profile"),
    OWNER_PANEL("Owner")
}

class PariPartyViewModel(
    private val repository: PariPartyRepository,
    val currentUserId: String,
    private val userDisplayName: String?,
    val userEmail: String?,
    val isEmailVerified: Boolean
) : ViewModel() {

    val isPlatformOwner: Boolean =
        userEmail == PariPartyRepository.PLATFORM_OWNER_EMAIL && isEmailVerified

    private val _selectedDestination = MutableStateFlow(PariDestination.HOME)
    val selectedDestination: StateFlow<PariDestination> = _selectedDestination.asStateFlow()

    private val _activeRoomId = MutableStateFlow<String?>(null)
    val activeRoomId: StateFlow<String?> = _activeRoomId.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isActionBusy = MutableStateFlow(false)
    val isActionBusy: StateFlow<Boolean> = _isActionBusy.asStateFlow()

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiStateFlow("Failed to load profile")

    val publicRoomsState: StateFlow<UiState<List<VoiceRoom>>> =
        repository.observePublicVoiceRooms(currentUserId)
            .toUiStateFlow("Failed to load voice rooms")

    val ownedRoomsState: StateFlow<UiState<List<VoiceRoom>>> =
        repository.observeOwnedVoiceRooms(currentUserId)
            .toUiStateFlow("Failed to load your hosted rooms")

    val transactionsState: StateFlow<UiState<List<WalletTransaction>>> =
        repository.observeTransactions(currentUserId)
            .toUiStateFlow("Failed to load wallet activity")

    val announcementsState: StateFlow<UiState<List<PartyAnnouncement>>> =
        repository.observeActiveAnnouncements(currentUserId)
            .toUiStateFlow("Failed to load announcements")

    val activeRoom: StateFlow<VoiceRoom?> = combine(
        _activeRoomId,
        publicRoomsState,
        ownedRoomsState
    ) { roomId, pubState, ownedState ->
        if (roomId == null) return@combine null
        val pubRooms = (pubState as? UiState.Success)?.data.orEmpty()
        val ownedRooms = (ownedState as? UiState.Success)?.data.orEmpty()
        (ownedRooms + pubRooms).firstOrNull { it.id == roomId }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = null
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeRoomMessagesState: StateFlow<UiState<List<RoomMessage>>> = activeRoom
        .flatMapLatest { room ->
            if (room == null) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeRoomMessages(
                    roomId = room.id,
                    roomVisibility = room.resolvedVisibility,
                    roomOwnerId = room.ownerId,
                    currentUserId = currentUserId
                ).toUiStateFlow("Failed to load room chat")
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Success(emptyList())
        )

    init {
        viewModelScope.launch {
            val result = repository.ensureUserProfile(userDisplayName)
            result.onFailure { error ->
                _feedbackMessage.value = error.message ?: "Unable to initialize profile."
            }
        }
    }

    fun navigateTo(destination: PariDestination) {
        _selectedDestination.value = destination
    }

    fun openVoiceRoom(roomId: String) {
        _activeRoomId.value = roomId
    }

    fun closeVoiceRoom() {
        _activeRoomId.value = null
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun createVoiceRoom(
        title: String,
        category: RoomCategory,
        visibility: RoomVisibility,
        seatLimit: Int,
        announcement: String,
        openAfterCreate: Boolean = true
    ) {
        val ownerName = (userProfileState.value as? UiState.Success)?.data?.displayName
            ?: userDisplayName
            ?: "Host"
        runAction("Voice room created!") {
            repository.createVoiceRoom(
                ownerName = ownerName,
                title = title,
                category = category,
                visibility = visibility,
                seatLimit = seatLimit,
                announcement = announcement
            ).onSuccess { newRoomId ->
                if (openAfterCreate) {
                    _activeRoomId.value = newRoomId
                    _selectedDestination.value = PariDestination.VOICE_ROOMS
                }
            }
        }
    }

    fun toggleMicSeat(room: VoiceRoom) {
        val displayName = (userProfileState.value as? UiState.Success)?.data?.displayName
            ?: userDisplayName
            ?: "Party Star"
        viewModelScope.launch {
            _isActionBusy.value = true
            repository.toggleMicSeat(room, displayName)
                .onSuccess { joined ->
                    _feedbackMessage.value = if (joined) "You took a live mic seat!" else "Left the stage mic."
                }
                .onFailure { error ->
                    _feedbackMessage.value = error.message ?: "Could not update mic seat."
                }
            _isActionBusy.value = false
        }
    }

    fun updateRoomOwnerSettings(
        roomId: String,
        title: String,
        category: RoomCategory,
        visibility: RoomVisibility,
        status: RoomStatus,
        seatLimit: Int,
        announcement: String,
        clearSpeakers: Boolean = false
    ) {
        runAction("Room settings saved") {
            repository.updateRoomOwnerSettings(
                roomId = roomId,
                title = title,
                category = category,
                visibility = visibility,
                status = status,
                seatLimit = seatLimit,
                announcement = announcement,
                clearSpeakers = clearSpeakers
            )
        }
    }

    fun deleteVoiceRoom(roomId: String) {
        runAction("Room deleted") {
            repository.deleteVoiceRoom(roomId).onSuccess {
                if (_activeRoomId.value == roomId) {
                    _activeRoomId.value = null
                }
            }
        }
    }

    fun sendRoomChat(room: VoiceRoom, text: String, type: MessageType = MessageType.CHAT) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            repository.sendRoomMessage(
                room = room,
                senderProfile = profile,
                messageType = type,
                rawText = text
            ).onFailure { error ->
                _feedbackMessage.value = error.message ?: "Failed to send message."
            }
        }
    }

    fun sendGift(gift: GiftCatalogItem, targetRoom: VoiceRoom?) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        if (profile == null) {
            _feedbackMessage.value = "Profile is still loading..."
            return
        }
        runAction("Sent ${gift.emoji} ${gift.name}!") {
            repository.sendGift(profile, gift, targetRoom)
        }
    }

    fun purchaseCoins(pack: CoinPack) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        if (profile == null) {
            _feedbackMessage.value = "Profile is still loading..."
            return
        }
        runAction("Added ${pack.coins} coins to your wallet!") {
            repository.purchaseCoins(profile, pack)
        }
    }

    fun upgradeVipTier(tier: VipTier) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        if (profile == null) {
            _feedbackMessage.value = "Profile is still loading..."
            return
        }
        runAction("Welcome to ${tier.label} status!") {
            repository.upgradeVipTier(profile, tier)
        }
    }

    fun updateProfile(displayName: String, bio: String, avatarEmoji: String) {
        runAction("Profile updated") {
            repository.updateProfile(displayName, bio, avatarEmoji)
        }
    }

    fun publishAnnouncement(title: String, body: String) {
        val authorName = (userProfileState.value as? UiState.Success)?.data?.displayName
            ?: userDisplayName
            ?: "Owner"
        runAction("Broadcast published to all party lounges!") {
            repository.publishAnnouncement(authorName, title, body)
        }
    }

    fun deactivateAnnouncement(announcementId: String) {
        runAction("Broadcast archived") {
            repository.deactivateAnnouncement(announcementId)
        }
    }

    private fun runAction(successMessage: String, block: suspend () -> Result<*>) {
        viewModelScope.launch {
            _isActionBusy.value = true
            block()
                .onSuccess { _feedbackMessage.value = successMessage }
                .onFailure { error ->
                    _feedbackMessage.value = error.message ?: "Action failed."
                }
            _isActionBusy.value = false
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(fallbackError: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackError, rootError)
                emit(UiState.Error(rootError.message ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private companion object {
        const val TAG = "PariPartyVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
