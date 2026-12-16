package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PariCatalog
import com.example.data.PartyAnnouncement
import com.example.data.RoomCategory
import com.example.data.RoomStatus
import com.example.data.RoomVisibility
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VipTier
import com.example.data.VoiceRoom
import com.example.ui.components.CreateRoomDialog
import com.example.ui.components.EmptyStateCard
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile?,
    userEmail: String?,
    onSaveProfile: (displayName: String, bio: String, avatarEmoji: String) -> Unit,
    onSignOut: () -> Unit
) {
    var displayName by remember(profile?.displayName) {
        mutableStateOf(profile?.displayName ?: "")
    }
    var bio by remember(profile?.bio) {
        mutableStateOf(profile?.bio ?: "")
    }
    var selectedAvatar by remember(profile?.avatarEmoji) {
        mutableStateOf(profile?.avatarEmoji ?: "👑")
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MidnightSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SoftBorder, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(RoyalPurple, NeonMagenta))
                            )
                            .border(2.dp, ChampagneGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = selectedAvatar, fontSize = 38.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = profile?.displayName ?: "Party Star",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    if (!userEmail.isNullOrBlank()) {
                        Text(
                            text = userEmail,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedLilac
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VipTierBadge(profile?.resolvedVipTier ?: VipTier.NONE)
                        if (profile?.ownerBadge == true) {
                            Surface(
                                color = ChampagneGold.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "👑 Platform Owner",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatCounter("🪙 Coins", "%,d".format(profile?.coins ?: 0L))
                        StatCounter("🎁 Gifts Sent", "${profile?.giftsSentCount ?: 0L}")
                        StatCounter("💎 Spent", "%,d".format(profile?.totalCoinsSpent ?: 0L))
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MidnightSurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SoftBorder, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Customize Profile",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )

                    Text(
                        text = "Choose Avatar Badge",
                        style = MaterialTheme.typography.labelLarge,
                        color = LavenderMist
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PariCatalog.avatarEmojis.forEach { emoji ->
                            val isSelected = selectedAvatar == emoji
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) RoyalPurple else MidnightSurface,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) ChampagneGold else SoftBorder,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedAvatar = emoji }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(emoji, fontSize = 20.sp)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = displayName,
                        onValueChange = {
                            displayName = it.take(40)
                            validationError = null
                        },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )

                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it.take(160) },
                        label = { Text("Bio") },
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_bio_input")
                    )

                    if (validationError != null) {
                        Text(
                            text = validationError.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Button(
                        onClick = {
                            if (displayName.trim().isEmpty()) {
                                validationError = "Display name cannot be empty."
                            } else {
                                onSaveProfile(displayName, bio, selectedAvatar)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_profile_button")
                    ) {
                        Text("Save Profile", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = CrimsonAlert
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.sign_out),
                    color = CrimsonAlert,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun StatCounter(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = ChampagneGold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedLilac
        )
    }
}

@Composable
fun OwnerPanelScreen(
    isPlatformOwner: Boolean,
    ownedRoomsState: UiState<List<VoiceRoom>>,
    announcementsState: UiState<List<PartyAnnouncement>>,
    onCreateRoom: (String, RoomCategory, RoomVisibility, Int, String) -> Unit,
    onUpdateRoom: (
        roomId: String,
        title: String,
        category: RoomCategory,
        visibility: RoomVisibility,
        status: RoomStatus,
        seatLimit: Int,
        announcement: String,
        clearSpeakers: Boolean
    ) -> Unit,
    onDeleteRoom: (String) -> Unit,
    onPublishAnnouncement: (String, String) -> Unit,
    onDeactivateAnnouncement: (String) -> Unit
) {
    val ownedRooms = (ownedRoomsState as? UiState.Success)?.data.orEmpty()
    val announcements = (announcementsState as? UiState.Success)?.data.orEmpty()

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingRoom by remember { mutableStateOf<VoiceRoom?>(null) }

    var broadcastTitle by remember { mutableStateOf("") }
    var broadcastBody by remember { mutableStateOf("") }

    if (showCreateDialog) {
        CreateRoomDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, cat, vis, seats, notice ->
                showCreateDialog = false
                onCreateRoom(title, cat, vis, seats, notice)
            }
        )
    }

    editingRoom?.let { room ->
        EditRoomSettingsDialog(
            room = room,
            onDismiss = { editingRoom = null },
            onSave = { title, cat, vis, status, seats, notice, clearMics ->
                editingRoom = null
                onUpdateRoom(room.id, title, cat, vis, status, seats, notice, clearMics)
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "👑 Owner Panel",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGold
                    )
                    Text(
                        text = "Host controls, room moderation & party broadcasts",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedLilac
                    )
                }
                Button(
                    onClick = { showCreateDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                    modifier = Modifier.testTag("owner_create_room_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Room", color = Color.White)
                }
            }
        }

        item {
            Text(
                text = "My Hosted Rooms (${ownedRooms.size})",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        }

        if (ownedRooms.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.AdminPanelSettings,
                    title = "You haven't hosted a room yet",
                    subtitle = "Create a Voice Room to unlock host moderation controls: lock stage, clear mics, or pin notices.",
                    actionLabel = "Create Voice Room",
                    onAction = { showCreateDialog = true }
                )
            }
        } else {
            items(ownedRooms, key = { it.id }) { room ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MidnightSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SoftBorder, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = room.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "${room.resolvedCategory.emoji} ${room.category} • ${room.visibility} • ${room.status}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (room.status == "LIVE") EmeraldLive else ChampagneGold
                                )
                            }
                            Row {
                                if (room.resolvedStatus != RoomStatus.ENDED) {
                                    val isLocked = room.resolvedStatus == RoomStatus.LOCKED
                                    IconButton(
                                        onClick = {
                                            onUpdateRoom(
                                                room.id,
                                                room.title,
                                                room.resolvedCategory,
                                                room.resolvedVisibility,
                                                if (isLocked) RoomStatus.LIVE else RoomStatus.LOCKED,
                                                room.seatLimit.toInt(),
                                                room.announcement,
                                                false
                                            )
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isLocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                            contentDescription = if (isLocked) "Unlock room" else "Lock room",
                                            tint = ChampagneGold
                                        )
                                    }
                                }
                                IconButton(onClick = { editingRoom = room }) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "Edit room",
                                        tint = LavenderMist
                                    )
                                }
                                IconButton(onClick = { onDeleteRoom(room.id) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Delete room",
                                        tint = CrimsonAlert
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Speakers: ${room.activeSpeakerUids.size}/${room.seatLimit} • Gifts: 🪙 ${room.totalGiftsCoins}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLilac
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MidnightSurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ChampagneGold.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Campaign,
                            contentDescription = null,
                            tint = ChampagneGold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Global Party Broadcasts",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }

                    if (isPlatformOwner) {
                        OutlinedTextField(
                            value = broadcastTitle,
                            onValueChange = { broadcastTitle = it.take(60) },
                            label = { Text("Broadcast Headline") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("owner_broadcast_title_input")
                        )
                        OutlinedTextField(
                            value = broadcastBody,
                            onValueChange = { broadcastBody = it.take(240) },
                            label = { Text("Announcement Message") },
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("owner_broadcast_body_input")
                        )
                        Button(
                            onClick = {
                                if (broadcastTitle.trim().length >= 2 && broadcastBody.trim().length >= 2) {
                                    onPublishAnnouncement(broadcastTitle, broadcastBody)
                                    broadcastTitle = ""
                                    broadcastBody = ""
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("owner_publish_broadcast_button")
                        ) {
                            Text("Publish Global Broadcast", color = Color.White)
                        }
                    } else {
                        Text(
                            text = "Platform-wide broadcasts can only be published by the verified Platform Owner account. You have full host control over all Voice Rooms you create above.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLilac
                        )
                    }

                    announcements.forEach { ann ->
                        Surface(
                            color = MidnightSurface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ann.title, style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                    Text(ann.body, style = MaterialTheme.typography.bodyMedium, color = LavenderMist)
                                }
                                if (isPlatformOwner) {
                                    IconButton(onClick = { onDeactivateAnnouncement(ann.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Archive broadcast",
                                            tint = CrimsonAlert
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditRoomSettingsDialog(
    room: VoiceRoom,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        category: RoomCategory,
        visibility: RoomVisibility,
        status: RoomStatus,
        seatLimit: Int,
        announcement: String,
        clearSpeakers: Boolean
    ) -> Unit
) {
    var title by remember { mutableStateOf(room.title) }
    var category by remember { mutableStateOf(room.resolvedCategory) }
    var visibility by remember { mutableStateOf(room.resolvedVisibility) }
    var status by remember { mutableStateOf(room.resolvedStatus) }
    var seatSlider by remember { mutableFloatStateOf(room.seatLimit.toFloat()) }
    var notice by remember { mutableStateOf(room.announcement) }
    var clearSpeakers by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        titleContentColor = Color.White,
        title = { Text("Manage Voice Room") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(60) },
                    label = { Text("Room Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Status", style = MaterialTheme.typography.labelLarge, color = LavenderMist)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RoomStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalPurple,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Text(
                    text = "Mic Seats: ${seatSlider.toInt()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = ChampagneGold
                )
                Slider(
                    value = seatSlider,
                    onValueChange = { seatSlider = it },
                    valueRange = 2f..12f,
                    steps = 9,
                    colors = SliderDefaults.colors(thumbColor = ChampagneGold, activeTrackColor = RoyalPurple)
                )

                OutlinedTextField(
                    value = notice,
                    onValueChange = { notice = it.take(140) },
                    label = { Text("Pinned Notice") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = clearSpeakers,
                        onCheckedChange = { clearSpeakers = it }
                    )
                    Text("Clear all stage mic seats", color = LavenderMist)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().length >= 2) {
                        onSave(title, category, visibility, status, seatSlider.toInt(), notice, clearSpeakers)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
            ) {
                Text("Save", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MutedLilac)
            }
        }
    )
}
