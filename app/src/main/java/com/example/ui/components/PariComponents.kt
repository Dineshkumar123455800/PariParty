package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RoomCategory
import com.example.data.RoomVisibility
import com.example.data.VipTier
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MutedLilac
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftBorder

@Composable
fun VipTierBadge(vipTier: VipTier, modifier: Modifier = Modifier) {
    val (bgBrush, textColor, label) = when (vipTier) {
        VipTier.SVIP -> Triple(
            Brush.horizontalGradient(listOf(ChampagneGold, NeonMagenta)),
            Color.Black,
            "👑 SVIP"
        )
        VipTier.VIP -> Triple(
            Brush.horizontalGradient(listOf(GoldDark, ChampagneGold)),
            Color.Black,
            "💎 VIP"
        )
        VipTier.NONE -> Triple(
            Brush.horizontalGradient(listOf(MidnightSurfaceElevated, MidnightSurfaceElevated)),
            LavenderMist,
            "🎵 Guest"
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgBrush)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = textColor
        )
    }
}

@Composable
fun CoinBalancePill(
    coins: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MidnightSurfaceElevated,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .border(1.dp, ChampagneGold.copy(alpha = 0.55f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("coin_balance_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "🪙", fontSize = 14.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "%,d".format(coins),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = GoldLight
            )
        }
    }
}

@Composable
fun LiveWaveformBars(
    level: Float,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val multipliers = remember { listOf(0.55f, 0.95f, 0.72f, 1.0f, 0.65f) }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        multipliers.forEach { mult ->
            val targetFraction = if (active) (level * mult).coerceIn(0.18f, 1f) else 0.16f
            val heightFraction by animateFloatAsState(
                targetValue = targetFraction,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = 450f),
                label = "waveBar"
            )
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height((20 * heightFraction).dp)
                    .clip(CircleShape)
                    .background(if (active) EmeraldLive else MutedLilac.copy(alpha = 0.4f))
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MidnightSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, SoftBorder, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(RoyalPurple.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedLilac,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Text(actionLabel, color = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateRoomDialog(
    onDismiss: () -> Unit,
    onCreate: (
        title: String,
        category: RoomCategory,
        visibility: RoomVisibility,
        seatLimit: Int,
        announcement: String
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(RoomCategory.MUSIC) }
    var visibility by remember { mutableStateOf(RoomVisibility.PUBLIC) }
    var seatSlider by remember { mutableFloatStateOf(8f) }
    var notice by remember { mutableStateOf("Welcome! Grab a mic and say hello.") }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        titleContentColor = Color.White,
        title = {
            Text(
                text = "Host a Voice Room",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it.take(60)
                        validationError = null
                    },
                    label = { Text("Room Title") },
                    placeholder = { Text("e.g., Midnight Karaoke Lounge") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_room_title_input")
                )

                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelLarge,
                    color = LavenderMist
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RoomCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text("${cat.emoji} ${cat.label}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalPurple,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Text(
                    text = "Visibility",
                    style = MaterialTheme.typography.labelLarge,
                    color = LavenderMist
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoomVisibility.entries.forEach { vis ->
                        FilterChip(
                            selected = visibility == vis,
                            onClick = { visibility = vis },
                            label = { Text(if (vis == RoomVisibility.PUBLIC) "🌐 Public" else "🔒 Private") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricViolet,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Column {
                    Text(
                        text = "Stage Mic Seats: ${seatSlider.toInt()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold
                    )
                    Slider(
                        value = seatSlider,
                        onValueChange = { seatSlider = it },
                        valueRange = 2f..12f,
                        steps = 9,
                        colors = SliderDefaults.colors(
                            thumbColor = ChampagneGold,
                            activeTrackColor = RoyalPurple
                        )
                    )
                }

                OutlinedTextField(
                    value = notice,
                    onValueChange = { notice = it.take(140) },
                    label = { Text("Welcome Notice") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = title.trim()
                    if (trimmed.length < 2) {
                        validationError = "Please enter at least 2 characters for the room title."
                    } else {
                        onCreate(trimmed, category, visibility, seatSlider.toInt(), notice)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                modifier = Modifier.testTag("confirm_create_room_button")
            ) {
                Text("Go Live", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MutedLilac)
            }
        }
    )
}
