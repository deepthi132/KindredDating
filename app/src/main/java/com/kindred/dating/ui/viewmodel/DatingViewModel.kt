package com.kindred.dating.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kindred.dating.data.DatingRepository
import com.kindred.dating.data.SampleData
import com.kindred.dating.model.ChatMessage
import com.kindred.dating.model.DatingProfile
import com.kindred.dating.model.DiscoveryFilters
import com.kindred.dating.model.MatchRecord
import com.kindred.dating.model.PersistedAppState
import com.kindred.dating.model.SwipeDirection
import com.kindred.dating.model.UserProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MatchViewItem(
    val record: MatchRecord,
    val profile: DatingProfile,
    val messages: List<ChatMessage>,
    val lastMessage: ChatMessage?
)

data class KindredUiState(
    val appState: PersistedAppState = PersistedAppState(),
    val deck: List<DatingProfile> = emptyList(),
    val matchItems: List<MatchViewItem> = emptyList(),
    val activeMatchCelebration: DatingProfile? = null,
    val detailProfile: DatingProfile? = null,
    val typingMatchId: String? = null,
    val searchQuery: String = "",
    val snackbarMessage: String? = null
) {
    val unreadMatchesCount: Int
        get() = appState.matches.count { it.hasUnread }

    val canRewind: Boolean
        get() = appState.swipes.isNotEmpty()

    val totalLikesSent: Int
        get() = appState.swipes.count { it.direction == SwipeDirection.RIGHT || it.direction == SwipeDirection.SUPER_LIKE }
}

class DatingViewModel(
    private val repository: DatingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(buildUiState(repository.loadState()))
    val uiState: StateFlow<KindredUiState> = _uiState.asStateFlow()

    private fun buildUiState(
        appState: PersistedAppState,
        activeCelebration: DatingProfile? = _uiStateOrNull()?.activeMatchCelebration,
        detailProfile: DatingProfile? = _uiStateOrNull()?.detailProfile,
        typingMatchId: String? = _uiStateOrNull()?.typingMatchId,
        searchQuery: String = _uiStateOrNull()?.searchQuery ?: "",
        snackbarMessage: String? = _uiStateOrNull()?.snackbarMessage
    ): KindredUiState {
        val deck = repository.getDiscoveryDeck(appState)
        val matchItems = appState.matches.mapNotNull { record ->
            val profile = repository.findProfile(record.profileId) ?: return@mapNotNull null
            val msgs = appState.messages
                .filter { it.matchId == record.profileId }
                .sortedBy { it.timestamp }
            MatchViewItem(
                record = record,
                profile = profile,
                messages = msgs,
                lastMessage = msgs.lastOrNull()
            )
        }.sortedByDescending { item ->
            item.lastMessage?.timestamp ?: item.record.matchedAt
        }
        return KindredUiState(
            appState = appState,
            deck = deck,
            matchItems = matchItems,
            activeMatchCelebration = activeCelebration,
            detailProfile = detailProfile,
            typingMatchId = typingMatchId,
            searchQuery = searchQuery,
            snackbarMessage = snackbarMessage
        )
    }

    private fun _uiStateOrNull(): KindredUiState? = try {
        _uiState.value
    } catch (_: Throwable) {
        null
    }

    fun swipe(profileId: String, direction: SwipeDirection) {
        val current = _uiState.value.appState
        val hadNoSuperLikes = direction == SwipeDirection.SUPER_LIKE && current.superLikesRemaining <= 0
        val result = repository.swipe(current, profileId, direction)
        val msg = when {
            hadNoSuperLikes -> "Out of Super Likes — sent a regular Like!"
            direction == SwipeDirection.SUPER_LIKE && result.createdMatch == null -> "Super Like sent!"
            else -> null
        }
        _uiState.value = buildUiState(
            appState = result.state,
            activeCelebration = result.createdMatch,
            detailProfile = null,
            snackbarMessage = msg
        )
    }

    fun rewind() {
        val current = _uiState.value.appState
        if (current.swipes.isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "Nothing to rewind yet") }
            return
        }
        val updated = repository.rewindLastSwipe(current)
        _uiState.value = buildUiState(
            appState = updated,
            activeCelebration = null,
            snackbarMessage = "Brought back your last profile"
        )
    }

    fun dismissMatchCelebration() {
        _uiState.update { it.copy(activeMatchCelebration = null) }
    }

    fun openProfileDetail(profile: DatingProfile) {
        _uiState.update { it.copy(detailProfile = profile) }
    }

    fun closeProfileDetail() {
        _uiState.update { it.copy(detailProfile = null) }
    }

    fun markMatchRead(matchId: String) {
        val updated = repository.markMatchRead(_uiState.value.appState, matchId)
        _uiState.value = buildUiState(updated)
    }

    fun sendMessage(matchId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val updated = repository.sendMessage(_uiState.value.appState, matchId, trimmed, senderIsMe = true)
        _uiState.value = buildUiState(updated, typingMatchId = matchId)

        val matchedProfile = repository.findProfile(matchId) ?: return
        viewModelScope.launch {
            delay(1100L)
            val reply = SampleData.simulatedReplyFor(matchedProfile, trimmed)
            val afterReply = repository.sendMessage(
                _uiState.value.appState,
                matchId,
                reply,
                senderIsMe = false
            )
            _uiState.value = buildUiState(
                appState = afterReply,
                typingMatchId = if (_uiState.value.typingMatchId == matchId) null else _uiState.value.typingMatchId
            )
        }
    }

    fun updateFilters(filters: DiscoveryFilters) {
        val updated = repository.updateFilters(_uiState.value.appState, filters)
        _uiState.value = buildUiState(updated, snackbarMessage = "Discovery preferences updated")
    }

    fun updateUserProfile(profile: UserProfile) {
        val updated = repository.updateUserProfile(_uiState.value.appState, profile)
        _uiState.value = buildUiState(updated, snackbarMessage = "Profile saved")
    }

    fun toggleDarkMode(enabled: Boolean) {
        val current = _uiState.value.appState.userProfile
        val updated = repository.updateUserProfile(_uiState.value.appState, current.copy(darkMode = enabled))
        _uiState.value = buildUiState(updated)
    }

    fun toggleDiscoveryPaused(paused: Boolean) {
        val current = _uiState.value.appState.userProfile
        val updated = repository.updateUserProfile(_uiState.value.appState, current.copy(discoveryPaused = paused))
        _uiState.value = buildUiState(
            updated,
            snackbarMessage = if (paused) "Discovery paused" else "You're visible in Discovery again"
        )
    }

    fun unmatch(matchId: String) {
        val updated = repository.unmatch(_uiState.value.appState, matchId)
        _uiState.value = buildUiState(updated, detailProfile = null, snackbarMessage = "Unmatched")
    }

    fun resetDeckKeepMatches() {
        val updated = repository.resetDeckKeepMatches(_uiState.value.appState)
        _uiState.value = buildUiState(updated, snackbarMessage = "Discovery deck refreshed!")
    }

    fun resetAllData() {
        val fresh = repository.resetAll()
        _uiState.value = buildUiState(
            appState = fresh,
            activeCelebration = null,
            detailProfile = null,
            typingMatchId = null,
            searchQuery = "",
            snackbarMessage = "App data reset to defaults"
        )
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun signIn(emailOrPhone: String, isSignUp: Boolean) {
        val method = if (emailOrPhone.contains("@")) "email" else "phone"
        val updated = repository.signIn(
            current = _uiState.value.appState,
            emailOrPhone = emailOrPhone,
            method = method,
            isSignUp = isSignUp
        )
        val msg = if (isSignUp) "Account created! Let's set up your profile." else "Welcome back!"
        _uiState.value = buildUiState(updated, snackbarMessage = msg)
    }

    fun signInDemo() {
        val updated = repository.signIn(
            current = _uiState.value.appState,
            emailOrPhone = "aarav@kindred.app",
            method = "demo",
            isSignUp = false
        ).let { state ->
            if (!state.hasCompletedOnboarding) {
                repository.completeProfileCreation(state, state.userProfile)
            } else {
                state
            }
        }
        _uiState.value = buildUiState(updated, snackbarMessage = "Signed in with Demo Account")
    }

    fun completeProfileCreation(profile: UserProfile) {
        val updated = repository.completeProfileCreation(_uiState.value.appState, profile)
        _uiState.value = buildUiState(updated, snackbarMessage = "Profile ready! Start discovering.")
    }

    fun signOut() {
        val updated = repository.signOut(_uiState.value.appState)
        _uiState.value = buildUiState(
            appState = updated,
            activeCelebration = null,
            detailProfile = null,
            typingMatchId = null,
            searchQuery = "",
            snackbarMessage = "Signed out"
        )
    }

    fun unlockChatForMinutes(matchId: String, minutes: Int) {
        val updated = repository.unlockChatForMinutes(_uiState.value.appState, matchId, minutes)
        _uiState.value = buildUiState(
            appState = updated,
            snackbarMessage = "Chat unlocked for $minutes min${if (minutes == 1) "" else "s"}!"
        )
    }

    fun getMatchItem(matchId: String): MatchViewItem? {
        return _uiState.value.matchItems.firstOrNull { it.profile.id == matchId }
    }

    class Factory(private val repository: DatingRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DatingViewModel(repository) as T
        }
    }
}
