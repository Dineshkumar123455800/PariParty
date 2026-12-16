package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MessageType
import com.example.data.PariCatalog
import com.example.data.RoomMessage
import com.example.data.UiState
import com.example.data.VoiceRoom
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MutedLilac
import com.example.ui.theme.RoyalPurple

@Composable
fun ChatLoungeScreen(
    publicRoomsState: UiState<List<VoiceRoom>>,
    ownedRoomsState: UiState<List<VoiceRoom>>,
    activeRoom: VoiceRoom?,
    activeMessagesState: UiState<List<RoomMessage>>,
    onSelectRoom: (String) -> Unit,
    onSendChat: (VoiceRoom, String, MessageType) -> Unit,
    onGoToRooms: () -> Unit
) {
    val publicRooms = (publicRoomsState as? UiState.Success)?.data.orEmpty()
    val ownedRooms = (ownedRoomsState as? UiState.Success)?.data.orEmpty()
    val rooms = remember(publicRooms, ownedRooms) {
        (ownedRooms + publicRooms).distinctBy { it.id }
    }

    LaunchedEffect(rooms, activeRoom) {
        if (activeRoom == null && rooms.isNotEmpty()) {
            onSelectRoom(rooms.first().id)
        }
    }

    var messageDraft by remember { mutableStateOf("") }
    val messages = (activeMessagesState as? UiState.Success)?.data.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        Text(
            text = "💬 Chat & Emoji",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
        )
        Text(
            text = "Real-time party chat & emoji reactions across live rooms",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedLilac
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (rooms.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Filled.Forum,
                title = "No live chat rooms yet",
                subtitle = "Create a Voice Room first to start chatting and dropping emoji bursts.",
                actionLabel = "Go to Voice Rooms",
                onAction = onGoToRooms
            )
            return
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(rooms, key = { it.id }) { room ->
                FilterChip(
                    selected = activeRoom?.id == room.id,
                    onClick = { onSelectRoom(room.id) },
                    label = { Text("${room.resolvedCategory.emoji} ${room.title}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalPurple,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Forum,
                        title = "Quiet in ${activeRoom?.title ?: "here"}",
                        subtitle = "Tap an emoji below or send the first message!"
                    )
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    RoomChatBubble(msg = msg)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 6.dp)
        ) {
            items(PariCatalog.quickEmojis) { emoji ->
                Surface(
                    shape = CircleShape,
                    color = MidnightSurfaceElevated,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable {
                            activeRoom?.let { onSendChat(it, emoji, MessageType.EMOJI) }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(emoji, fontSize = 20.sp)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = messageDraft,
                onValueChange = { messageDraft = it.take(300) },
                placeholder = { Text("Type a message...") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("lounge_chat_input")
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    val room = activeRoom
                    if (room != null && messageDraft.isNotBlank()) {
                        onSendChat(room, messageDraft, MessageType.CHAT)
                        messageDraft = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(RoyalPurple)
                    .testTag("lounge_send_chat_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send message",
                    tint = Color.White
                )
            }
        }
    }
}
