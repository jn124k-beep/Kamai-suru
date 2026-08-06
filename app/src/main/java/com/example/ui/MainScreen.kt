package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AdsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OfferwallScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReferralScreen
import com.example.ui.screens.SurveysScreen
import com.example.ui.screens.WalletWithdrawalScreen
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

data class NavItem(
    val tab: AppTab,
    val icon: ImageVector
)

val primaryNavItems = listOf(
    NavItem(AppTab.DASHBOARD, Icons.Default.Dashboard),
    NavItem(AppTab.SURVEYS, Icons.Default.Poll),
    NavItem(AppTab.OFFERWALL, Icons.Default.Games),
    NavItem(AppTab.ADS, Icons.Default.OndemandVideo),
    NavItem(AppTab.WALLET, Icons.Default.AccountBalanceWallet),
    NavItem(AppTab.LEADERBOARD, Icons.Default.MilitaryTech),
    NavItem(AppTab.PROFILE, Icons.Default.Person)
)

@Composable
fun MainScreen(viewModel: RewardHubViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val authMode by viewModel.authMode.collectAsStateWithLifecycle()
    val authError by viewModel.authErrorMessage.collectAsStateWithLifecycle()
    val authSuccess by viewModel.authSuccessMessage.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val generatedOtp by viewModel.generatedOtpCode.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val isAdminAuth by viewModel.isAdminAuthenticated.collectAsStateWithLifecycle()

    val surveys by viewModel.surveys.collectAsStateWithLifecycle()
    val offers by viewModel.offers.collectAsStateWithLifecycle()
    val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()
    val transactions by viewModel.userTransactions.collectAsStateWithLifecycle()
    val withdrawals by viewModel.userWithdrawals.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val adsWatchedToday by viewModel.adsWatchedToday.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val allWithdrawals by viewModel.allWithdrawals.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val configuration = LocalConfiguration.current
    val isWideScreen = configuration.screenWidthDp >= 600

    var isNotificationsView by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMsg) {
        if (!snackbarMsg.isNullOrEmpty()) {
            snackbarHostState.showSnackbar(snackbarMsg!!)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = DarkBackground,
        contentWindowInsets = WindowInsets.navigationBars
    ) { innerPadding ->
        if (currentUser == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AuthScreen(
                    authMode = authMode,
                    errorMessage = authError,
                    successMessage = authSuccess,
                    isLoading = isLoading,
                    generatedOtp = generatedOtp,
                    onLoginSubmit = { email, pass, rem -> viewModel.login(email, pass, rem) },
                    onRegisterSubmit = { name, email, phone, country, pass, ref ->
                        viewModel.register(name, email, phone, country, pass, ref)
                    },
                    onRequestOtp = { email -> viewModel.requestOtp(email) },
                    onVerifyOtpAndReset = { otp, pass -> viewModel.verifyOtpAndReset(otp, pass) },
                    onSwitchMode = { mode -> viewModel.setAuthMode(mode) }
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = DarkSurface,
                        contentColor = TextPrimary,
                        modifier = Modifier.testTag("nav_rail")
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        primaryNavItems.forEach { item ->
                            val isSelected = currentTab == item.tab && !isNotificationsView
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = {
                                    isNotificationsView = false
                                    viewModel.selectTab(item.tab)
                                },
                                icon = {
                                    Icon(imageVector = item.icon, contentDescription = item.tab.label)
                                },
                                label = { Text(text = item.tab.label, fontSize = 10.sp) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = GoldLight,
                                    indicatorColor = GoldPrimary,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag(item.tab.testTag)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    // Top App Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkSurface)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isNotificationsView) "Notifications" else currentTab.label,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Welcome, ${currentUser!!.name}",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Balance Header Badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(GoldPrimary.copy(alpha = 0.15f))
                                        .border(1.dp, GoldPrimary, RoundedCornerShape(12.dp))
                                        .clickable {
                                            isNotificationsView = false
                                            viewModel.selectTab(AppTab.WALLET)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "$${String.format("%.2f", currentUser!!.walletBalanceUsd)}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = GoldLight
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Notifications Icon Button
                                IconButton(
                                    onClick = { isNotificationsView = !isNotificationsView },
                                    modifier = Modifier.testTag("top_notifications_btn")
                                ) {
                                    val unreadCount = notifications.count { !it.isRead }
                                    if (unreadCount > 0) {
                                        BadgedBox(badge = { Badge { Text("$unreadCount") } }) {
                                            Icon(
                                                imageVector = Icons.Default.Notifications,
                                                contentDescription = "Notifications",
                                                tint = GoldLight
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Notifications,
                                            contentDescription = "Notifications",
                                            tint = TextMuted
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                // User Profile Avatar
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(DarkSurfaceVariant)
                                        .clickable {
                                            isNotificationsView = false
                                            viewModel.selectTab(AppTab.PROFILE)
                                        }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Profile",
                                        tint = GoldLight,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Main Content Body with Crossfade transition
                    Box(modifier = Modifier.weight(1f)) {
                        if (isNotificationsView) {
                            NotificationsScreen(notifications = notifications)
                        } else {
                            Crossfade(targetState = currentTab, label = "TabTransition") { tab ->
                                when (tab) {
                                    AppTab.DASHBOARD -> DashboardScreen(
                                        user = currentUser!!,
                                        surveys = surveys,
                                        offers = offers,
                                        leaderboard = leaderboard,
                                        onNavigateTab = { t -> viewModel.selectTab(t) },
                                        onDailyClaimClick = { viewModel.claimDailyStreak() },
                                        onStartSurveyClick = { sId ->
                                            viewModel.selectTab(AppTab.SURVEYS)
                                        }
                                    )

                                    AppTab.SURVEYS -> SurveysScreen(
                                        surveys = surveys,
                                        onCompleteSurvey = { sId -> viewModel.completeSurvey(sId) }
                                    )

                                    AppTab.OFFERWALL -> OfferwallScreen(
                                        offers = offers,
                                        onClaimOffer = { oId -> viewModel.completeOffer(oId) }
                                    )

                                    AppTab.ADS -> AdsScreen(
                                        adsWatchedToday = adsWatchedToday,
                                        onAdCompleted = { net, amt -> viewModel.completeRewardedAd(net, amt) }
                                    )

                                    AppTab.REFERRAL -> ReferralScreen(
                                        user = currentUser!!,
                                        onApplyReferralCode = { code -> viewModel.applyReferralCode(code) },
                                        onSimulateInvite = { name -> viewModel.simulateInviteFriend(name) },
                                        onClaimMilestone = { lvl, amt -> viewModel.claimReferralMilestone(lvl, amt) },
                                        onShowSnackbar = { msg -> viewModel.clearSnackbar() }
                                    )

                                    AppTab.WALLET -> WalletWithdrawalScreen(
                                        user = currentUser!!,
                                        transactions = transactions,
                                        withdrawals = withdrawals,
                                        onSubmitWithdrawal = { amt, mth, dest ->
                                            viewModel.submitWithdrawal(amt, mth, dest)
                                        }
                                    )

                                    AppTab.LEADERBOARD -> LeaderboardScreen(
                                        currentUserId = currentUser?.id,
                                        leaderboard = leaderboard
                                    )

                                    AppTab.PROFILE -> ProfileScreen(
                                        user = currentUser!!,
                                        isAdminAuthenticated = isAdminAuth,
                                        onLogout = { viewModel.logout() },
                                        onAdminPinSubmit = { pin -> viewModel.authenticateAdmin(pin) },
                                        onOpenAdminPanel = { viewModel.selectTab(AppTab.ADMIN) }
                                    )

                                    AppTab.ADMIN -> AdminPanelScreen(
                                        allUsers = allUsers,
                                        allWithdrawals = allWithdrawals,
                                        onApproveWithdrawal = { wId, rem -> viewModel.approveWithdrawal(wId, rem) },
                                        onRejectWithdrawal = { wId, reas -> viewModel.rejectWithdrawal(wId, reas) },
                                        onToggleUserLock = { uId, st -> viewModel.toggleUserLock(uId, st) },
                                        onExportCsv = { viewModel.clearSnackbar() }
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Navigation Bar for phone screens
                    if (!isWideScreen) {
                        NavigationBar(
                            containerColor = DarkSurface,
                            contentColor = TextPrimary,
                            modifier = Modifier
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .testTag("bottom_nav_bar")
                        ) {
                            primaryNavItems.take(5).forEach { item ->
                                val isSelected = currentTab == item.tab && !isNotificationsView
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = {
                                        isNotificationsView = false
                                        viewModel.selectTab(item.tab)
                                    },
                                    icon = {
                                        Icon(imageVector = item.icon, contentDescription = item.tab.label)
                                    },
                                    label = {
                                        Text(text = item.tab.label, fontSize = 9.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.Black,
                                        selectedTextColor = GoldLight,
                                        indicatorColor = GoldPrimary,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag(item.tab.testTag)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
