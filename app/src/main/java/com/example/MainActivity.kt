package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ArenaOrangeSoft
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaTextSecondary
import com.example.ui.theme.BattleArenaTheme
import com.example.ui.viewmodel.BattleArenaViewModel
import kotlinx.coroutines.launch

enum class ArenaTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    MATCHES("My Matches", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_matches"),
    WALLET("Wallet", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_wallet"),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BattleArenaTheme {
                BattleArenaRoot()
            }
        }
    }
}

@Composable
fun BattleArenaRoot(
    viewModel: BattleArenaViewModel = viewModel()
) {
    val loggedInUserId by viewModel.loggedInUserId.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val tournaments by viewModel.tournaments.collectAsStateWithLifecycle()
    val activeBanners by viewModel.activeBanners.collectAsStateWithLifecycle()
    val allBanners by viewModel.allBanners.collectAsStateWithLifecycle()
    val joinedTournamentIds by viewModel.joinedTournamentIds.collectAsStateWithLifecycle()
    val joinedTournaments by viewModel.joinedTournaments.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val matchAlerts by viewModel.matchAlertsEnabled.collectAsStateWithLifecycle()
    val roomSound by viewModel.roomSoundEnabled.collectAsStateWithLifecycle()

    // Admin state
    val totalUsersCount by viewModel.totalUsersCount.collectAsStateWithLifecycle()
    val totalEarnings by viewModel.totalEntryCollections.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val addMoneyRequests by viewModel.addMoneyRequests.collectAsStateWithLifecycle()
    val withdrawRequests by viewModel.withdrawRequests.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var currentTab by rememberSaveable { mutableStateOf(ArenaTab.HOME) }
    var showAdminConsole by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(currentUser?.isAdmin) {
        if (currentUser?.isAdmin == true) {
            showAdminConsole = true
        }
    }

    val showSnackbar: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ArenaBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (loggedInUserId != null && !showAdminConsole) {
                BoxWithConstraints {
                    if (maxWidth < 600.dp) {
                        NavigationBar(
                            containerColor = ArenaSurface,
                            tonalElevation = 2.dp
                        ) {
                            ArenaTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    modifier = Modifier.testTag(tab.testTag),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ArenaOrange,
                                        selectedTextColor = ArenaOrange,
                                        indicatorColor = ArenaOrangeSoft,
                                        unselectedIconColor = ArenaTextSecondary,
                                        unselectedTextColor = ArenaTextSecondary
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWideScreen = maxWidth >= 600.dp

            if (loggedInUserId == null) {
                AuthScreen(
                    authState = authState,
                    onPhoneChanged = viewModel::onPhoneChanged,
                    onOtpChanged = viewModel::onOtpChanged,
                    onSignupFieldsChanged = viewModel::onSignupFieldsChanged,
                    onSendOtp = viewModel::sendOtp,
                    onVerifyOtp = viewModel::verifyOtpAndProceed,
                    onChangePhone = viewModel::resetOtpStep,
                    onToggleAdminMode = viewModel::toggleAdminLoginMode,
                    onAdminPasscodeChanged = viewModel::onAdminPasscodeChanged,
                    onAdminLogin = viewModel::loginAsAdmin
                )
            } else if (showAdminConsole) {
                AdminScreen(
                    totalUsersCount = totalUsersCount,
                    totalEarnings = totalEarnings,
                    allUsers = allUsers,
                    tournaments = tournaments,
                    addMoneyRequests = addMoneyRequests,
                    withdrawRequests = withdrawRequests,
                    banners = allBanners,
                    onBack = {
                        if (currentUser?.isAdmin == true) {
                            showAdminConsole = false
                            currentTab = ArenaTab.HOME
                        } else {
                            showAdminConsole = false
                        }
                    },
                    onCreateTournament = viewModel::createTournament,
                    onUpdateRoom = viewModel::updateRoomDetails,
                    onSubmitResult = viewModel::submitPlayerResult,
                    onApproveAddMoney = viewModel::approveAddMoney,
                    onRejectAddMoney = viewModel::rejectAddMoney,
                    onApproveWithdraw = viewModel::approveWithdraw,
                    onRejectWithdraw = viewModel::rejectWithdraw,
                    onAddBanner = viewModel::addBanner,
                    onToggleBanner = viewModel::toggleBanner,
                    onDeleteBanner = viewModel::deleteBanner
                )
            } else {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (isWideScreen) {
                        NavigationRail(
                            containerColor = ArenaSurface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            ArenaTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ArenaOrange,
                                        selectedTextColor = ArenaOrange,
                                        indicatorColor = ArenaOrangeSoft,
                                        unselectedIconColor = ArenaTextSecondary,
                                        unselectedTextColor = ArenaTextSecondary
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
                                .widthIn(max = 720.dp)
                                .fillMaxSize()
                        ) {
                            when (currentTab) {
                                ArenaTab.HOME -> HomeScreen(
                                    user = currentUser,
                                    banners = activeBanners,
                                    tournaments = tournaments,
                                    joinedTournamentIds = joinedTournamentIds,
                                    onWalletClick = { currentTab = ArenaTab.WALLET },
                                    onJoinTournament = { match ->
                                        viewModel.joinTournament(match.id) {
                                            currentTab = ArenaTab.WALLET
                                        }
                                    }
                                )
                                ArenaTab.MATCHES -> MyMatchesScreen(
                                    joinedMatches = joinedTournaments,
                                    onShowMessage = showSnackbar
                                )
                                ArenaTab.WALLET -> WalletScreen(
                                    user = currentUser,
                                    transactions = transactions,
                                    onSubmitAddMoney = viewModel::submitAddMoney,
                                    onSubmitWithdraw = viewModel::submitWithdraw,
                                    onShowMessage = showSnackbar
                                )
                                ArenaTab.PROFILE -> ProfileScreen(
                                    user = currentUser,
                                    matchAlertsEnabled = matchAlerts,
                                    roomSoundEnabled = roomSound,
                                    onMatchAlertsChanged = viewModel::setMatchAlerts,
                                    onRoomSoundChanged = viewModel::setRoomSound,
                                    onOpenTransactions = { currentTab = ArenaTab.WALLET },
                                    onOpenAdminPanel = { showAdminConsole = true },
                                    onLogout = {
                                        showAdminConsole = false
                                        currentTab = ArenaTab.HOME
                                        viewModel.logout()
                                    },
                                    onShowMessage = showSnackbar
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
