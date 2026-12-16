package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.MicLevelMonitor
import com.example.data.GiftCatalogItem
import com.example.data.MessageType
import com.example.data.PariCatalog
import com.example.data.RoomCategory
import com.example.data.RoomMessage
import com.example.data.RoomStatus
import com.example.data.RoomVisibility
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VoiceRoom
import com.example.ui.components.CreateRoomDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LiveWaveformBars
import com.example.ui.components.VipTierBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MutedLilac
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftBorder

@Composable
fun VoiceRoomsScreen(
    currentUserId: String,
    profile: UserProfile?,
    publicRoomsState: UiState<List<VoiceRoom>>,
    ownedRoomsState: UiState<List<VoiceRoom>>,
    activeRoom: VoiceRoom?,
    activeMessagesState: UiState<List<RoomMessage>>,
    onOpenRoom: (String) -> Unit,
    onLeaveRoom: () -> Unit,
    onCreateRoom: (String, RoomCategory, RoomVisibility, Int, String) -> Unit,
    onToggleMicSeat: (VoiceRoom) -> Unit,
    onSendChat: (VoiceRoom, String, MessageType) -> Unit,
    onSendGift: (GiftCatalogItem, VoiceRoom) -> Unit
) {
    if (activeRoom != null) {
        VoiceRoomStageView(
            room = activeRoom,
            currentUserId = currentUserId,
            profile = profile,
            messagesState = activeMessagesState,
            onBack = onLeaveRoom,
            onToggleMicSeat = { onToggleMicSeat(activeRoom) },
            onSendChat = { text, type -> onSendChat(activeRoom, text, type) },
            onSendGift = { gift -> onSendGift(gift, activeRoom) }
        )
        return
    }

    var selectedCategory by remember { mutableStateOf<RoomCategory?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val publicRooms = (publicRoomsState as? UiState.Success)?.data.orEmpty()
    val ownedRooms = (ownedRoomsState as? UiState.Success)?.data.orEmpty()
    val mergedRooms = remember(publicRooms, ownedRooms) {
        (ownedRooms + publicRooms).distinctBy { it.id }
    }
    val filteredRooms = remember(mergedRooms, selectedCategory) {
        if (selectedCategory == null) mergedRooms
        else mergedRooms.filter { it.category == selectedCategory?.label }
    }

    if (showCreateDialog) {
        CreateRoomDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, cat, vis, seats, notice ->
                showCreateDialog = false
                onCreateRoom(title, cat, vis, seats, notice)
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🎤 Voice Rooms",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Join live audio stages or host your own lounge",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedLilac
                    )
                }
                Button(
                    onClick = { showCreateDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                    modifier = Modifier.testTag("host_room_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Host", color = Color.White)
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All (${mergedRooms.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalPurple,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                items(RoomCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text("${cat.emoji} ${cat.label}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalPurple,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        when (publicRoomsState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ChampagneGold)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.MicOff,
                        title = "Unable to load rooms",
                        subtitle = publicRoomsState.message
                    )
                }
            }
            is UiState.Success -> {
                if (filteredRooms.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Mic,
                            title = "No live voice rooms yet",
                            subtitle = "Start the first party stage! Invite friends, take the mic, and receive gifts.",
                            actionLabel = "Host First Room",
                            onAction = { showCreateDialog = true }
                        )
                    }
                } else {
                    items(filteredRooms, key = { it.id }) { room ->
                        VoiceRoomCard(room = room, onClick = { onOpenRoom(room.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceRoomCard(
    room: VoiceRoom,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MidnightSurface,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, SoftBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("voice_room_card_${room.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = RoyalPurple.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${room.resolvedCategory.emoji} ${room.category}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LavenderMist,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (room.resolvedVisibility == RoomVisibility.PRIVATE) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Private room",
                            tint = ChampagneGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                val statusColor = when (room.resolvedStatus) {
                    RoomStatus.LIVE -> EmeraldLive
                    RoomStatus.LOCKED -> ChampagneGold
                    RoomStatus.ENDED -> CrimsonAlert
                }
                Text(
                    text = "● ${room.status}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = statusColor
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = room.title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (room.announcement.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = room.announcement,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLilac,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Host: ${room.ownerName} • ${room.activeSpeakerUids.size}/${room.seatLimit} on mic",
                    style = MaterialTheme.typography.labelLarge,
                    color = LavenderMist
                )
                Text(
                    text = "🎁 ${room.totalGiftsCoins}",
                    style = MaterialTheme.typography.labelLarge,
                    color = ChampagneGold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VoiceRoomStageView(
    room: VoiceRoom,
    currentUserId: String,
    profile: UserProfile?,
    messagesState: UiState<List<RoomMessage>>,
    onBack: () -> Unit,
    onToggleMicSeat: () -> Unit,
    onSendChat: (String, MessageType) -> Unit,
    onSendGift: (GiftCatalogItem) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val isUserOnMic = room.activeSpeakerUids.contains(currentUserId)
    var isMicMuted by remember { mutableStateOf(false) }
    var micPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var showGiftSheet by remember { mutableStateOf(false) }
    var chatDraft by remember { mutableStateOf("") }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        micPermissionGranted = granted
        isMicMuted = !granted
    }

    val micLevel by MicLevelMonitor.observeMicLevel(
        enabled = isUserOnMic && !isMicMuted && micPermissionGranted
    ).collectAsStateWithLifecycle(initialValue = 0f)

    val messages = (messagesState as? UiState.Success)?.data.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("leave_room_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Voice Rooms",
                        tint = Color.White
                    )
                }
                Column {
                    Text(
                        text = room.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${room.resolvedCategory.emoji} ${room.category} • Host: ${room.ownerName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                }
            }
            Surface(
                color = MidnightSurfaceElevated,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "🎁 ${room.totalGiftsCoins}",
                    style = MaterialTheme.typography.labelLarge,
                    color = ChampagneGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        if (room.announcement.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = RoyalPurple.copy(alpha = 0.22f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "📢 ${room.announcement}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LavenderMist,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Mic Stage Grid
        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SoftBorder, RoundedCornerShape(22.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Stage Mics (${room.activeSpeakerUids.size}/${room.seatLimit})",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    if (isUserOnMic) {
                        LiveWaveformBars(
                            level = if (isMicMuted) 0.1f else if (micPermissionGranted) micLevel else 0.45f,
                            active = !isMicMuted
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val seats = room.seatLimit.toInt().coerceIn(2, 12)
                    for (idx in 0 until seats) {
                        val speakerName = room.activeSpeakers.getOrNull(idx)
                        val speakerUid = room.activeSpeakerUids.getOrNull(idx)
                        val isMe = speakerUid == currentUserId
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(68.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (speakerName != null) {
                                            Brush.linearGradient(listOf(RoyalPurple, NeonMagenta))
                                        } else {
                                            Brush.linearGradient(listOf(MidnightSurfaceElevated, MidnightSurfaceElevated))
                                        }
                                    )
                                    .border(
                                        width = if (isMe) 2.dp else 1.dp,
                                        color = if (isMe) ChampagneGold else SoftBorder,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (speakerName != null) {
                                    Text(
                                        text = speakerName.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Mic,
                                        contentDescription = "Open seat",
                                        tint = MutedLilac.copy(alpha = 0.55f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = speakerName ?: "Seat ${idx + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (speakerName != null) Color.White else MutedLilac,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (!isUserOnMic && !micPermissionGranted) {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                            onToggleMicSeat()
                        },
                        enabled = room.resolvedStatus == RoomStatus.LIVE,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isUserOnMic) CrimsonAlert else RoyalPurple
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("toggle_mic_seat_button")
                    ) {
                        Icon(
                            imageVector = if (isUserOnMic) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isUserOnMic) "Leave Mic" else "Take Mic",
                            color = Color.White
                        )
                    }

                    if (isUserOnMic) {
                        Button(
                            onClick = {
                                if (!micPermissionGranted) {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                } else {
                                    isMicMuted = !isMicMuted
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MidnightSurfaceElevated)
                        ) {
                            Text(
                                text = if (!micPermissionGranted) "Enable Audio" else if (isMicMuted) "Unmute" else "Mute",
                                color = ChampagneGold
                            )
                        }
                    }

                    Button(
                        onClick = { showGiftSheet = !showGiftSheet },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        modifier = Modifier.testTag("room_gift_toggle_button")
                    ) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = "Gift", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gift", color = Color.White)
                    }
                }
            }
        }

        if (showGiftSheet) {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PariCatalog.gifts, key = { it.id }) { gift ->
                    Surface(
                        color = MidnightSurfaceElevated,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, ChampagneGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .clickable {
                                showGiftSheet = false
                                onSendGift(gift)
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(gift.emoji, fontSize = 22.sp)
                            Text(gift.name, style = MaterialTheme.typography.labelSmall, color = Color.White)
                            Text("🪙 ${gift.coinCost}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Live Room Chat Feed
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Text(
                        text = "Say hi or drop an emoji to kick off the stage chat!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedLilac,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    RoomChatBubble(msg = msg)
                }
            }
        }

        // Quick Emoji Strip
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 6.dp)
        ) {
            items(PariCatalog.quickEmojis) { emoji ->
                Surface(
                    shape = CircleShape,
                    color = MidnightSurfaceElevated,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable { onSendChat(emoji, MessageType.EMOJI) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(emoji, fontSize = 18.sp)
                    }
                }
            }
        }

        // Chat Input Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = chatDraft,
                onValueChange = { chatDraft = it.take(300) },
                placeholder = { Text("Message ${room.title}...") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("room_chat_input")
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (chatDraft.isNotBlank()) {
                        onSendChat(chatDraft, MessageType.CHAT)
                        chatDraft = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(RoyalPurple)
                    .testTag("send_room_chat_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send chat",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun RoomChatBubble(msg: RoomMessage) {
    val isGift = msg.resolvedType == MessageType.GIFT
    Surface(
        color = if (isGift) ChampagneGold.copy(alpha = 0.16f) else MidnightSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isGift) ChampagneGold.copy(alpha = 0.55f) else SoftBorder,
                shape = RoundedCornerShape(14.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VipTierBadge(msg.resolvedSenderVip)
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = msg.senderName,
                    style = MaterialTheme.typography.labelLarge,
                    color = ChampagneGold
                )
                Text(
                    text = msg.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }
            if (isGift && msg.giftEmoji.isNotBlank()) {
                Text(msg.giftEmoji, fontSize = 24.sp)
            }
        }
    }
}
