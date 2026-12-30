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
import com.kindred.dating.ui.components.FilterBottomSheet
import com.kindred.dating.ui.components.MatchCelebrationOverlay
import com.kindred.dating.ui.components.ProfileDetailSheet
import com.kindred.dating.ui.screens.AuthScreen
import com.kindred.dating.ui.screens.ChatScreen
import com.kindred.dating.ui.screens.DiscoverScreen
import com.kindred.dating.ui.screens.EditProfileSheet
import com.kindred.dating.ui.screens.MatchesScreen
import com.kindred.dating.ui.screens.ProfileCreationScreen
import com.kindred.dating.ui.screens.ProfileScreen
import com.kindred.dating.ui.theme.CoralPrimary
import com.kindred.dating.ui.theme.KindredTheme
import com.kindred.dating.ui.viewmodel.DatingViewModel

private sealed class TabRoute(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Discover : TabRoute("discover", "Discover", Icons.Rounded.Explore)
    data object Matches : TabRoute("matches", "Matches", Icons.Rounded.ChatBubble)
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
                            onSignIn = { emailOrPhone, isSignUp ->
                                viewModel.signIn(emailOrPhone, isSignUp)
                            },
                            onDemoSignIn = { viewModel.signInDemo() }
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

    val tabs = remember { listOf(TabRoute.Discover, TabRoute.Matches, TabRoute.Profile) }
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
                                            popUpTo(TabRoute.Discover.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    if (tab == TabRoute.Matches && uiState.unreadMatchesCount > 0) {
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
                startDestination = TabRoute.Discover.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable(TabRoute.Discover.route) {
                    DiscoverScreen(
                        deck = uiState.deck,
                        userInterests = userInterests,
                        cityLabel = uiState.appState.userProfile.city,
                        maxDistanceKm = uiState.appState.filters.maxDistanceKm,
                        superLikesRemaining = uiState.appState.superLikesRemaining,
                        canRewind = uiState.canRewind,
                        discoveryPaused = uiState.appState.userProfile.discoveryPaused,
                        onSwipe = { id, dir -> viewModel.swipe(id, dir) },
                        onRewind = { viewModel.rewind() },
                        onOpenDetail = { viewModel.openProfileDetail(it) },
                        onOpenFilters = { showFilters = true },
                        onResetDeck = { viewModel.resetDeckKeepMatches() },
                        onResumeDiscovery = { viewModel.toggleDiscoveryPaused(false) }
                    )
                }

                composable(TabRoute.Matches.route) {
                    MatchesScreen(
                        matches = uiState.matchItems,
                        searchQuery = uiState.searchQuery,
                        onSearchChange = { viewModel.updateSearchQuery(it) },
                        onOpenChat = { matchId ->
                            viewModel.markMatchRead(matchId)
                            navController.navigate("chat/$matchId")
                        }
                    )
                }

                composable(TabRoute.Profile.route) {
                    ProfileScreen(
                        userProfile = uiState.appState.userProfile,
                        likesSent = uiState.totalLikesSent,
                        matchesCount = uiState.matchItems.size,
                        superLikesRemaining = uiState.appState.superLikesRemaining,
                        onEditProfile = { showEditProfile = true },
                        onOpenFilters = { showFilters = true },
                        onToggleDarkMode = { viewModel.toggleDarkMode(it) },
                        onToggleDiscoveryPaused = { viewModel.toggleDiscoveryPaused(it) },
                        onResetDeck = { viewModel.resetDeckKeepMatches() },
                        onResetAll = { viewModel.resetAllData() }
                    )
                }

                composable(
                    route = "chat/{matchId}",
                    arguments = listOf(navArgument("matchId") { type = NavType.StringType })
                ) { entry ->
                    val matchId = entry.arguments?.getString("matchId").orEmpty()
                    val matchItem = uiState.matchItems.firstOrNull { it.profile.id == matchId }
                    if (matchItem == null) {
                        LaunchedEffect(Unit) { navController.popBackStack() }
                    } else {
                        ChatScreen(
                            matchItem = matchItem,
                            isTyping = uiState.typingMatchId == matchId,
                            unlockedUntilMs = uiState.appState.chatUnlockedUntil[matchId] ?: 0L,
                            onUnlockChat = { minutes -> viewModel.unlockChatForMinutes(matchId, minutes) },
                            onBack = { navController.popBackStack() },
                            onSendMessage = { viewModel.sendMessage(matchId, it) },
                            onOpenProfile = { viewModel.openProfileDetail(matchItem.profile) },
                            onUnmatch = {
                                viewModel.unmatch(matchId)
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }

        // Full-screen Match celebration overlay
        AnimatedVisibility(
            visible = uiState.activeMatchCelebration != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            uiState.activeMatchCelebration?.let { matched ->
                MatchCelebrationOverlay(
                    userName = uiState.appState.userProfile.name,
                    matchedProfile = matched,
                    onSendMessage = { icebreaker ->
                        viewModel.dismissMatchCelebration()
                        viewModel.markMatchRead(matched.id)
                        if (!icebreaker.isNullOrBlank()) {
                            viewModel.sendMessage(matched.id, icebreaker)
                        }
                        navController.navigate("chat/${matched.id}")
                    },
                    onKeepSwiping = { viewModel.dismissMatchCelebration() }
                )
            }
        }

        // Profile detail bottom sheet
        uiState.detailProfile?.let { profile ->
            val isMatched = uiState.appState.matches.any { it.profileId == profile.id }
            val isTopDeck = uiState.deck.any { it.id == profile.id }
            ProfileDetailSheet(
                profile = profile,
                sharedInterests = profile.interests.intersect(userInterests),
                showSwipeActions = isTopDeck && !isMatched,
                isMatched = isMatched,
                onSwipe = { direction ->
                    viewModel.swipe(profile.id, direction)
                },
                onUnmatch = if (isMatched) {
                    {
                        viewModel.unmatch(profile.id)
                        if (currentRoute?.startsWith("chat/") == true) {
                            navController.popBackStack()
                        }
                    }
                } else null,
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
    }
}
