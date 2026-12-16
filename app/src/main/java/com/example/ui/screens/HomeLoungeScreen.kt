package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PartyAnnouncement
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VipTier
import com.example.data.VoiceRoom
import com.example.ui.PariDestination
import com.example.ui.components.CoinBalancePill
import com.example.ui.components.VipTierBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.MutedLilac
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftBorder

@Composable
fun HomeLoungeScreen(
    profileState: UiState<UserProfile?>,
    roomsState: UiState<List<VoiceRoom>>,
    announcementsState: UiState<List<PartyAnnouncement>>,
    onNavigate: (PariDestination) -> Unit,
    onOpenRoom: (String) -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    val publicRooms = (roomsState as? UiState.Success)?.data.orEmpty()
    val announcements = (announcementsState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(1.dp, SoftBorder, RoundedCornerShape(26.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_lounge_banner_1797365929829),
                    contentDescription = "Pari Party Lounge Stage",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MidnightVoid.copy(alpha = 0.25f),
                                    MidnightVoid.copy(alpha = 0.92f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VipTierBadge(profile?.resolvedVipTier ?: VipTier.NONE)
                    CoinBalancePill(
                        coins = profile?.coins ?: 0L,
                        onClick = { onNavigate(PariDestination.GIFTS_COINS) }
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Text(
                        text = "👑 PARI PARTY",
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 28.sp),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.tagline),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ChampagneGold,
                            letterSpacing = 1.6.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Welcome back, ${profile?.displayName ?: "Party Star"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavenderMist
                    )
                }
            }
        }

        if (announcements.isNotEmpty()) {
            item {
                val topNotice = announcements.first()
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MidnightSurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ChampagneGold.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(ChampagneGold.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Campaign,
                                contentDescription = "Announcement",
                                tint = ChampagneGold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = topNotice.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold
                            )
                            Text(
                                text = topNotice.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = LavenderMist,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Party Features",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PariFeatureActionCard(
                    title = "🎤 Voice Rooms",
                    subtitle = "${publicRooms.size} live public lounges • Grab a mic seat",
                    icon = Icons.Filled.Mic,
                    accentColor = RoyalPurple,
                    testTag = "feature_btn_voice_rooms",
                    onClick = { onNavigate(PariDestination.VOICE_ROOMS) }
                )
                PariFeatureActionCard(
                    title = "🎁 Gifts & Coins",
                    subtitle = "Send luxury gifts & top up your wallet (${profile?.coins ?: 0L} coins)",
                    icon = Icons.Filled.CardGiftcard,
                    accentColor = ElectricViolet,
                    testTag = "feature_btn_gifts",
                    onClick = { onNavigate(PariDestination.GIFTS_COINS) }
                )
                PariFeatureActionCard(
                    title = "💎 VIP / SVIP",
                    subtitle = "Current tier: ${(profile?.resolvedVipTier ?: VipTier.NONE).label} • Unlock royal perks",
                    icon = Icons.Filled.Diamond,
                    accentColor = Color(0xFF9C27B0),
                    testTag = "feature_btn_vip",
                    onClick = { onNavigate(PariDestination.VIP_HALL) }
                )
                PariFeatureActionCard(
                    title = "💬 Chat & Emoji",
                    subtitle = "Real-time room chat & instant emoji reactions",
                    icon = Icons.Filled.Forum,
                    accentColor = Color(0xFF6A1B9A),
                    testTag = "feature_btn_chat",
                    onClick = { onNavigate(PariDestination.CHAT_EMOJI) }
                )
                PariFeatureActionCard(
                    title = "👤 My Profile",
                    subtitle = "${profile?.avatarEmoji ?: "👑"} Customize avatar, bio & view gift stats",
                    icon = Icons.Filled.Person,
                    accentColor = Color(0xFF512DA8),
                    testTag = "feature_btn_profile",
                    onClick = { onNavigate(PariDestination.PROFILE) }
                )
                PariFeatureActionCard(
                    title = "👑 Owner Panel",
                    subtitle = "Host rooms, lock stages & broadcast party notices",
                    icon = Icons.Filled.AdminPanelSettings,
                    accentColor = Color(0xFF7B1FA2),
                    testTag = "feature_btn_owner",
                    onClick = { onNavigate(PariDestination.OWNER_PANEL) }
                )
            }
        }

        if (publicRooms.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Live On Stage Now",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "See all",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold,
                        modifier = Modifier
                            .clickable { onNavigate(PariDestination.VOICE_ROOMS) }
                            .padding(6.dp)
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(publicRooms.take(6), key = { it.id }) { room ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MidnightSurface,
                            modifier = Modifier
                                .width(220.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .border(1.dp, SoftBorder, RoundedCornerShape(20.dp))
                                .clickable {
                                    onOpenRoom(room.id)
                                    onNavigate(PariDestination.VOICE_ROOMS)
                                }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${room.resolvedCategory.emoji} ${room.category}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold
                                    )
                                    Text(
                                        text = "● ${room.status}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (room.status == "LIVE") EmeraldLive else MutedLilac
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = room.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Host: ${room.ownerName} • ${room.activeSpeakerUids.size}/${room.seatLimit} mics",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedLilac,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PariFeatureActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MidnightSurface,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(accentColor.copy(alpha = 0.7f), NeonMagenta.copy(alpha = 0.25f))
                ),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(listOf(accentColor, ElectricViolet))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLilac,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open $title",
                tint = ChampagneGold,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
