package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CoinPack
import com.example.data.GiftCatalogItem
import com.example.data.PariCatalog
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VipTier
import com.example.data.VoiceRoom
import com.example.data.WalletTransaction
import com.example.ui.components.CoinBalancePill
import com.example.ui.components.VipTierBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldDark
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.MutedLilac
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftBorder

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GiftsAndCoinsScreen(
    profile: UserProfile?,
    publicRoomsState: UiState<List<VoiceRoom>>,
    transactionsState: UiState<List<WalletTransaction>>,
    onSendGift: (GiftCatalogItem, VoiceRoom?) -> Unit,
    onPurchaseCoins: (CoinPack) -> Unit
) {
    val rooms = (publicRoomsState as? UiState.Success)?.data.orEmpty()
    val transactions = (transactionsState as? UiState.Success)?.data.orEmpty()
    var selectedRoomId by remember(rooms) { mutableStateOf(rooms.firstOrNull()?.id) }
    val selectedRoom = rooms.firstOrNull { it.id == selectedRoomId }

    val vipDiscountLabel = when (profile?.resolvedVipTier) {
        VipTier.SVIP -> "👑 SVIP 15% Gift Discount Active"
        VipTier.VIP -> "💎 VIP 8% Gift Discount Active"
        else -> "Upgrade to VIP/SVIP for gift discounts"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, SoftBorder, RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_gift_showcase_1797365930507),
                    contentDescription = "Pari Party Gift Treasury",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, MidnightVoid.copy(alpha = 0.9f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🎁 Gifts & Coins",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        CoinBalancePill(coins = profile?.coins ?: 0L, onClick = {})
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = vipDiscountLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold
                    )
                }
            }
        }

        if (rooms.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Send Gift To Stage",
                        style = MaterialTheme.typography.titleMedium,
                        color = LavenderMist
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(rooms, key = { it.id }) { room ->
                            FilterChip(
                                selected = selectedRoomId == room.id,
                                onClick = { selectedRoomId = room.id },
                                label = { Text("${room.resolvedCategory.emoji} ${room.title}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalPurple,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Luxury Gift Catalog",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                maxItemsInEachRow = 2,
                modifier = Modifier.fillMaxWidth()
            ) {
                PariCatalog.gifts.forEach { gift ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MidnightSurface,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, SoftBorder, RoundedCornerShape(18.dp))
                            .clickable { onSendGift(gift, selectedRoom) }
                            .testTag("gift_card_${gift.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(gift.emoji, fontSize = 34.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = gift.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = gift.tierTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedLilac
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                color = RoyalPurple,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "Send • 🪙 ${gift.coinCost}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Top Up Coin Packs",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PariCatalog.coinPacks.forEach { pack ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MidnightSurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ChampagneGold.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "🪙 ${pack.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = pack.bonusLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ChampagneGold
                                )
                            }
                            Button(
                                onClick = { onPurchaseCoins(pack) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                                modifier = Modifier.testTag("coin_pack_${pack.id}")
                            ) {
                                Text("Add Coins", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        if (transactions.isNotEmpty()) {
            item {
                Text(
                    text = "Recent Wallet Activity",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }
            items(transactions.take(8), key = { it.id }) { tx ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MidnightSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(tx.targetLabel, style = MaterialTheme.typography.labelSmall, color = MutedLilac)
                        }
                        val sign = if (tx.deltaCoins >= 0) "+" else ""
                        Text(
                            text = "$sign${tx.deltaCoins} 🪙",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (tx.deltaCoins >= 0) EmeraldLive else CrimsonAlert
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VipHallScreen(
    profile: UserProfile?,
    onUpgradeVip: (VipTier) -> Unit
) {
    val currentTier = profile?.resolvedVipTier ?: VipTier.NONE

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
                    .border(
                        1.dp,
                        Brush.horizontalGradient(listOf(ChampagneGold, NeonMagenta)),
                        RoundedCornerShape(24.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_vip_crest_1797365929660),
                        contentDescription = "VIP Crown Crest",
                        modifier = Modifier
                            .size(130.dp)
                            .clip(RoundedCornerShape(22.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "💎 VIP / SVIP ROYAL HALL",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VipTierBadge(currentTier)
                        CoinBalancePill(coins = profile?.coins ?: 0L, onClick = {})
                    }
                }
            }
        }

        item {
            VipPlanCard(
                tier = VipTier.VIP,
                currentTier = currentTier,
                accentBrush = Brush.horizontalGradient(listOf(GoldDark, ChampagneGold)),
                perks = listOf(
                    "Golden 💎 VIP Badge in Voice Rooms & Chat",
                    "8% automatic discount on all Luxury Gifts",
                    "Priority mic seat badge & custom profile aura"
                ),
                testTag = "unlock_vip_button",
                onUpgrade = { onUpgradeVip(VipTier.VIP) }
            )
        }

        item {
            VipPlanCard(
                tier = VipTier.SVIP,
                currentTier = currentTier,
                accentBrush = Brush.horizontalGradient(listOf(RoyalPurple, NeonMagenta, ChampagneGold)),
                perks = listOf(
                    "Sovereign 👑 SVIP Crown Badge & holographic frame",
                    "15% automatic discount on all Luxury Gifts",
                    "Up to 12 stage seats when hosting VIP Lounges",
                    "Highlighted stage entrance & royal gift flair"
                ),
                testTag = "unlock_svip_button",
                onUpgrade = { onUpgradeVip(VipTier.SVIP) }
            )
        }
    }
}

@Composable
private fun VipPlanCard(
    tier: VipTier,
    currentTier: VipTier,
    accentBrush: Brush,
    perks: List<String>,
    testTag: String,
    onUpgrade: () -> Unit
) {
    val isUnlocked = currentTier == tier || (currentTier == VipTier.SVIP && tier == VipTier.VIP)
    val isExactCurrent = currentTier == tier

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MidnightSurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accentBrush, RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${tier.badgeEmoji} ${tier.label} Membership",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Text(
                    text = "🪙 ${tier.upgradeCostCoins}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = ChampagneGold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            perks.forEach { perk ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldLive,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = perk,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavenderMist
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onUpgrade,
                enabled = !isUnlocked,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricViolet,
                    disabledContainerColor = MidnightSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag(testTag)
            ) {
                Text(
                    text = when {
                        isExactCurrent -> "Active ${tier.label} Plan"
                        isUnlocked -> "Included in SVIP"
                        else -> "Unlock ${tier.label} (${tier.upgradeCostCoins} Coins)"
                    },
                    color = if (isUnlocked) ChampagneGold else Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
