package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.signOut
import com.example.data.UiState
import com.example.ui.screens.ChatLoungeScreen
import com.example.ui.screens.GiftsAndCoinsScreen
import com.example.ui.screens.HomeLoungeScreen
import com.example.ui.screens.OwnerPanelScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.VipHallScreen
import com.example.ui.screens.VoiceRoomsScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.MutedLilac
import com.example.ui.theme.RoyalPurple

private data class NavTab(
    val destination: PariDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val primaryBottomTabs = listOf(
    NavTab(PariDestination.HOME, "Lounge", Icons.Filled.Home, Icons.Outlined.Home),
    NavTab(PariDestination.VOICE_ROOMS, "Rooms", Icons.Filled.Mic, Icons.Outlined.Mic),
    NavTab(PariDestination.GIFTS_COINS, "Gifts", Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard),
    NavTab(PariDestination.VIP_HALL, "VIP", Icons.Filled.Diamond, Icons.Outlined.Diamond),
    NavTab(PariDestination.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

private val expandedRailTabs = listOf(
    NavTab(PariDestination.HOME, "Lounge", Icons.Filled.Home, Icons.Outlined.Home),
    NavTab(PariDestination.VOICE_ROOMS, "Rooms", Icons.Filled.Mic, Icons.Outlined.Mic),
    NavTab(PariDestination.GIFTS_COINS, "Gifts", Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard),
    NavTab(PariDestination.VIP_HALL, "VIP", Icons.Filled.Diamond, Icons.Outlined.Diamond),
    NavTab(PariDestination.CHAT_EMOJI, "Chat", Icons.Filled.Forum, Icons.Outlined.Forum),
    NavTab(PariDestination.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person),
    NavTab(PariDestination.OWNER_PANEL, "Owner", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings)
)

@Composable
fun PariPartyApp(
    viewModel: PariPartyViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedDestination by viewModel.selectedDestination.collectAsStateWithLifecycle()
    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val publicRoomsState by viewModel.publicRoomsState.collectAsStateWithLifecycle()
    val ownedRoomsState by viewModel.ownedRoomsState.collectAsStateWithLifecycle()
    val transactionsState by viewModel.transactionsState.collectAsStateWithLifecycle()
    val announcementsState by viewModel.announcementsState.collectAsStateWithLifecycle()
    val activeRoom by viewModel.activeRoom.collectAsStateWithLifecycle()
    val activeMessagesState by viewModel.activeRoomMessagesState.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearFeedback()
    }

    // Secondary/sub-screen back navigation returns cleanly to the Home Lounge
    BackHandler(enabled = selectedDestination != PariDestination.HOME && activeRoom == null) {
        viewModel.navigateTo(PariDestination.HOME)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(MidnightObsidian, MidnightVoid, Color(0xFF1A0E2E)))
            )
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MidnightSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        primaryBottomTabs.forEach { tab ->
                            val selected = selectedDestination == tab.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (tab.destination != PariDestination.VOICE_ROOMS) {
                                        viewModel.closeVoiceRoom()
                                    }
                                    viewModel.navigateTo(tab.destination)
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ChampagneGold,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = RoyalPurple.copy(alpha = 0.45f),
                                    unselectedIconColor = MutedLilac,
                                    unselectedTextColor = MutedLilac
                                ),
                                modifier = Modifier.testTag("bottom_nav_${tab.destination.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MidnightSurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        expandedRailTabs.forEach { tab ->
                            val selected = selectedDestination == tab.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (tab.destination != PariDestination.VOICE_ROOMS) {
                                        viewModel.closeVoiceRoom()
                                    }
                                    viewModel.navigateTo(tab.destination)
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ChampagneGold,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = RoyalPurple.copy(alpha = 0.45f),
                                    unselectedIconColor = MutedLilac,
                                    unselectedTextColor = MutedLilac
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxSize()
                    ) {
                        when (selectedDestination) {
                            PariDestination.HOME -> HomeLoungeScreen(
                                profileState = profileState,
                                roomsState = publicRoomsState,
                                announcementsState = announcementsState,
                                onNavigate = { dest ->
                                    if (dest != PariDestination.VOICE_ROOMS) {
                                        viewModel.closeVoiceRoom()
                                    }
                                    viewModel.navigateTo(dest)
                                },
                                onOpenRoom = viewModel::openVoiceRoom
                            )

                            PariDestination.VOICE_ROOMS -> VoiceRoomsScreen(
                                currentUserId = viewModel.currentUserId,
                                profile = profile,
                                publicRoomsState = publicRoomsState,
                                ownedRoomsState = ownedRoomsState,
                                activeRoom = activeRoom,
                                activeMessagesState = activeMessagesState,
                                onOpenRoom = viewModel::openVoiceRoom,
                                onLeaveRoom = viewModel::closeVoiceRoom,
                                onCreateRoom = { title, cat, vis, seats, notice ->
                                    viewModel.createVoiceRoom(title, cat, vis, seats, notice)
                                },
                                onToggleMicSeat = viewModel::toggleMicSeat,
                                onSendChat = viewModel::sendRoomChat,
                                onSendGift = viewModel::sendGift
                            )

                            PariDestination.GIFTS_COINS -> GiftsAndCoinsScreen(
                                profile = profile,
                                publicRoomsState = publicRoomsState,
                                transactionsState = transactionsState,
                                onSendGift = viewModel::sendGift,
                                onPurchaseCoins = viewModel::purchaseCoins
                            )

                            PariDestination.VIP_HALL -> VipHallScreen(
                                profile = profile,
                                onUpgradeVip = viewModel::upgradeVipTier
                            )

                            PariDestination.CHAT_EMOJI -> ChatLoungeScreen(
                                publicRoomsState = publicRoomsState,
                                ownedRoomsState = ownedRoomsState,
                                activeRoom = activeRoom,
                                activeMessagesState = activeMessagesState,
                                onSelectRoom = viewModel::openVoiceRoom,
                                onSendChat = viewModel::sendRoomChat,
                                onGoToRooms = { viewModel.navigateTo(PariDestination.VOICE_ROOMS) }
                            )

                            PariDestination.PROFILE -> ProfileScreen(
                                profile = profile,
                                userEmail = viewModel.userEmail,
                                onSaveProfile = viewModel::updateProfile,
                                onSignOut = {
                                    signOut(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                }
                            )

                            PariDestination.OWNER_PANEL -> OwnerPanelScreen(
                                isPlatformOwner = viewModel.isPlatformOwner,
                                ownedRoomsState = ownedRoomsState,
                                announcementsState = announcementsState,
                                onCreateRoom = { title, cat, vis, seats, notice ->
                                    viewModel.createVoiceRoom(
                                        title = title,
                                        category = cat,
                                        visibility = vis,
                                        seatLimit = seats,
                                        announcement = notice,
                                        openAfterCreate = false
                                    )
                                },
                                onUpdateRoom = viewModel::updateRoomOwnerSettings,
                                onDeleteRoom = viewModel::deleteVoiceRoom,
                                onPublishAnnouncement = viewModel::publishAnnouncement,
                                onDeactivateAnnouncement = viewModel::deactivateAnnouncement
                            )
                        }
                    }
                }
            }
        }
    }
}
