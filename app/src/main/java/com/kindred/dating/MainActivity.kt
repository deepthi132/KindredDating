package com.kindred.dating

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kindred.dating.model.DatingProfile
import com.kindred.dating.model.UserRole
import com.kindred.dating.ui.components.FilterBottomSheet
import com.kindred.dating.ui.components.ProfileDetailSheet
import com.kindred.dating.ui.components.SubscriptionSheet
import com.kindred.dating.ui.components.VideoCallOverlay
import com.kindred.dating.ui.screens.AdminScreen
import com.kindred.dating.ui.screens.AuthScreen
import com.kindred.dating.ui.screens.ChatScreen
import com.kindred.dating.ui.screens.EditProfileSheet
import com.kindred.dating.ui.screens.MatchesScreen
import com.kindred.dating.ui.screens.ProfileCreationScreen
import com.kindred.dating.ui.screens.ProfileScreen
import com.kindred.dating.ui.screens.UsersScreen
import com.kindred.dating.ui.screens.WalletScreen
import com.kindred.dating.ui.theme.CoralPrimary
import com.kindred.dating.ui.theme.KindredTheme
import com.kindred.dating.ui.viewmodel.DatingViewModel

private sealed class TabRoute(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Users : TabRoute("users", "Users", Icons.Rounded.Explore)
    data object Chats : TabRoute("chats", "Chats", Icons.Rounded.ChatBubble)
    data object Wallet : TabRoute("wallet", "Wallet", Icons.Rounded.AccountBalanceWallet)
    data object Profile : TabRoute("profile", "Profile", Icons.Rounded.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as KindredApp).repository
        setContent {
            val viewModel: DatingViewModel = viewModel(factory = DatingViewModel.Factory(repository))
            val uiState by viewModel.uiState.collectAsState()
            KindredTheme(darkTheme = uiState.appState.userProfile.darkMode) {
                when {
                    !uiState.appState.isAuthenticated -> {
                        AuthScreen(
                            onSignIn = { emailOrPhone, isSignUp, role, referralCode ->
                                viewModel.signIn(emailOrPhone, isSignUp, role, referralCode)
                            },
                            onDemoSignIn = { role -> viewModel.signInDemo(role) }
                        )
                    }
                    uiState.appState.userRole == UserRole.ADMIN -> {
                        AdminScreen(
                            appState = uiState.appState,
                            onApproveWithdrawal = { viewModel.approveWithdrawal(it) },
                            onRejectWithdrawal = { viewModel.rejectWithdrawal(it) },
                            onSignOut = { viewModel.signOut() }
                        )
                    }
                    !uiState.appState.hasCompletedOnboarding -> {
                        ProfileCreationScreen(
                            initialProfile = uiState.appState.userProfile,
                            onComplete = { profile ->
                                viewModel.completeProfileCreation(profile)
                            }
                        )
                    }
                    else -> {
                        KindredRootApp(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun KindredRootApp(viewModel: DatingViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }

    var showFilters by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showSubscription by remember { mutableStateOf(false) }
    var activeVideoCallProfile by remember { mutableStateOf<DatingProfile?>(null) }

    val tabs = remember { listOf(TabRoute.Users, TabRoute.Chats, TabRoute.Wallet, TabRoute.Profile) }
    val showBottomBar = currentRoute in tabs.map { it.route }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    val userInterests = remember(uiState.appState.userProfile.interests) {
        uiState.appState.userProfile.interests.toSet()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(tab.route) {
                                            popUpTo(TabRoute.Users.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    if (tab == TabRoute.Chats && uiState.unreadMatchesCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = CoralPrimary) {
                                                    Text("${uiState.unreadMatchesCount}")
                                                }
                                            }
                                        ) {
                                            Icon(tab.icon, contentDescription = tab.label)
                                        }
                                    } else {
                                        Icon(tab.icon, contentDescription = tab.label)
                                    }
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CoralPrimary,
                                    selectedTextColor = CoralPrimary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = TabRoute.Users.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable(TabRoute.Users.route) {
                    UsersScreen(
                        users = uiState.users,
                        userInterests = userInterests,
                        cityLabel = uiState.appState.userProfile.city,
                        maxDistanceKm = uiState.appState.filters.maxDistanceKm,
                        searchQuery = uiState.usersSearchQuery,
                        isSubscribed = uiState.isSubscribed,
                        activePlan = uiState.appState.subscriptionPlan,
                        daysRemaining = uiState.subscriptionDaysRemaining,
                        onSearchChange = { viewModel.updateUsersSearchQuery(it) },
                        onOpenDetail = { viewModel.openProfileDetail(it) },
                        onChatClick = { profile ->
                            viewModel.markConversationRead(profile.id)
                            navController.navigate("chat/${profile.id}")
                        },
                        onOpenFilters = { showFilters = true },
                        onOpenSubscription = { showSubscription = true }
                    )
                }

                composable(TabRoute.Chats.route) {
                    MatchesScreen(
                        matches = uiState.matchItems,
                        searchQuery = uiState.searchQuery,
                        onSearchChange = { viewModel.updateSearchQuery(it) },
                        onOpenChat = { profileId ->
                            viewModel.markConversationRead(profileId)
                            navController.navigate("chat/$profileId")
                        }
                    )
                }

                composable(TabRoute.Wallet.route) {
                    WalletScreen(
                        appState = uiState.appState,
                        onRechargeMaleChat = { packs, txnId -> viewModel.rechargeMaleChat(packs, txnId) },
                        onRechargeMaleVideo = { amt, txnId -> viewModel.rechargeMaleVideo(amt, txnId) },
                        onRedeemFemalePoints = { pts -> viewModel.redeemFemalePoints(pts) },
                        onRequestWithdrawal = { amt, upi -> viewModel.requestWithdrawal(amt, upi) }
                    )
                }

                composable(TabRoute.Profile.route) {
                    ProfileScreen(
                        userProfile = uiState.appState.userProfile,
                        chatsCount = uiState.matchItems.size,
                        isSubscribed = uiState.isSubscribed,
                        subscriptionPlanName = uiState.appState.subscriptionPlan.displayName,
                        daysRemaining = uiState.subscriptionDaysRemaining,
                        onOpenSubscription = { showSubscription = true },
                        onEditProfile = { showEditProfile = true },
                        onOpenFilters = { showFilters = true },
                        onToggleDarkMode = { viewModel.toggleDarkMode(it) },
                        onToggleDiscoveryPaused = { viewModel.toggleDiscoveryPaused(it) },
                        onResetAll = { viewModel.resetAllData() }
                    )
                }

                composable(
                    route = "chat/{profileId}",
                    arguments = listOf(navArgument("profileId") { type = NavType.StringType })
                ) { entry ->
                    val profileId = entry.arguments?.getString("profileId").orEmpty()
                    val conversationItem = viewModel.getConversationItem(profileId)
                    val chatStatusLabel = when (uiState.appState.userRole) {
                        UserRole.MALE -> if (uiState.isSubscribed) {
                            "✓ ${uiState.appState.subscriptionPlan.displayName} • ${uiState.subscriptionDaysRemaining}d left"
                        } else {
                            "⏱️ ${uiState.appState.maleChatMinutesRemaining} chat mins left • Video: ₹${uiState.appState.maleVideoBalanceInr}"
                        }
                        UserRole.FEMALE -> "✨ Free chat • ${uiState.appState.femaleRewardPoints} pts (${uiState.appState.femaleChatEligibleMinutes}/60m)"
                        UserRole.ADMIN -> "Admin"
                    }
                    ChatScreen(
                        matchItem = conversationItem,
                        isTyping = uiState.typingMatchId == profileId,
                        isSubscribed = uiState.canChat,
                        activePlanName = uiState.appState.subscriptionPlan.displayName,
                        daysRemaining = uiState.subscriptionDaysRemaining,
                        chatStatusLabel = chatStatusLabel,
                        onOpenSubscription = { showSubscription = true },
                        onStartVideoCall = {
                            if (uiState.appState.userRole == UserRole.MALE && uiState.appState.maleVideoBalanceInr < 1) {
                                viewModel.showMessage("Recharge Video Wallet (min ₹10 = 10 mins) to start a video call")
                            } else {
                                activeVideoCallProfile = conversationItem.profile
                            }
                        },
                        onBack = { navController.popBackStack() },
                        onSendMessage = { viewModel.sendMessage(profileId, it) },
                        onOpenProfile = { viewModel.openProfileDetail(conversationItem.profile) },
                        onDeleteConversation = {
                            viewModel.deleteConversation(profileId)
                            navController.popBackStack()
                        }
                    )
                }
            }
        }

        // Profile detail bottom sheet
        uiState.detailProfile?.let { profile ->
            ProfileDetailSheet(
                profile = profile,
                sharedInterests = profile.interests.intersect(userInterests),
                isSubscribed = uiState.isSubscribed,
                onChatClick = {
                    viewModel.closeProfileDetail()
                    viewModel.markConversationRead(profile.id)
                    navController.navigate("chat/${profile.id}")
                },
                onDismiss = { viewModel.closeProfileDetail() }
            )
        }

        // Filters bottom sheet
        if (showFilters) {
            FilterBottomSheet(
                current = uiState.appState.filters,
                onApply = { filters ->
                    viewModel.updateFilters(filters)
                    showFilters = false
                },
                onDismiss = { showFilters = false }
            )
        }

        // Edit profile bottom sheet
        if (showEditProfile) {
            EditProfileSheet(
                current = uiState.appState.userProfile,
                onSave = { updated ->
                    viewModel.updateUserProfile(updated)
                    showEditProfile = false
                },
                onDismiss = { showEditProfile = false }
            )
        }

        // Subscription bottom sheet
        if (showSubscription) {
            SubscriptionSheet(
                currentPlan = uiState.appState.subscriptionPlan,
                onDismiss = { showSubscription = false },
                onSubscribed = { plan, txnId ->
                    viewModel.subscribe(plan, txnId)
                    showSubscription = false
                }
            )
        }

        // Real-time Video Call overlay
        activeVideoCallProfile?.let { callProfile ->
            VideoCallOverlay(
                profile = callProfile,
                userRole = uiState.appState.userRole,
                maleVideoBalanceInr = uiState.appState.maleVideoBalanceInr,
                onEndCall = { durationSeconds ->
                    viewModel.completeVideoCall(callProfile.id, durationSeconds)
                    activeVideoCallProfile = null
                }
            )
        }
    }
}
