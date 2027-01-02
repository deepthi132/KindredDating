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
import com.kindred.dating.model.SubscriptionPlan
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
    val users: List<DatingProfile> = emptyList(),
    val matchItems: List<MatchViewItem> = emptyList(),
    val detailProfile: DatingProfile? = null,
    val typingMatchId: String? = null,
    val usersSearchQuery: String = "",
    val searchQuery: String = "",
    val snackbarMessage: String? = null,
    val isSubscribed: Boolean = false,
    val subscriptionDaysRemaining: Int = 0
) {
    val unreadMatchesCount: Int
        get() = appState.matches.count { it.hasUnread }
}

class DatingViewModel(
    private val repository: DatingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(buildUiState(repository.loadState()))
    val uiState: StateFlow<KindredUiState> = _uiState.asStateFlow()

    private fun buildUiState(
        appState: PersistedAppState,
        detailProfile: DatingProfile? = _uiStateOrNull()?.detailProfile,
        typingMatchId: String? = _uiStateOrNull()?.typingMatchId,
        usersSearchQuery: String = _uiStateOrNull()?.usersSearchQuery ?: "",
        searchQuery: String = _uiStateOrNull()?.searchQuery ?: "",
        snackbarMessage: String? = _uiStateOrNull()?.snackbarMessage
    ): KindredUiState {
        val users = repository.getFilteredUsers(appState, usersSearchQuery)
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
            users = users,
            matchItems = matchItems,
            detailProfile = detailProfile,
            typingMatchId = typingMatchId,
            usersSearchQuery = usersSearchQuery,
            searchQuery = searchQuery,
            snackbarMessage = snackbarMessage,
            isSubscribed = repository.isSubscriptionActive(appState),
            subscriptionDaysRemaining = repository.subscriptionDaysRemaining(appState)
        )
    }

    private fun _uiStateOrNull(): KindredUiState? = try {
        _uiState.value
    } catch (_: Throwable) {
        null
    }

    fun openProfileDetail(profile: DatingProfile) {
        _uiState.update { it.copy(detailProfile = profile) }
    }

    fun closeProfileDetail() {
        _uiState.update { it.copy(detailProfile = null) }
    }

    fun markConversationRead(profileId: String) {
        val updated = repository.markConversationRead(_uiState.value.appState, profileId)
        _uiState.value = buildUiState(updated)
    }

    fun sendMessage(profileId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val current = _uiState.value.appState
        if (!repository.isSubscriptionActive(current)) {
            _uiState.update { it.copy(snackbarMessage = "Subscribe to chat with anyone on Kindred") }
            return
        }
        val updated = repository.sendMessage(current, profileId, trimmed, senderIsMe = true)
        _uiState.value = buildUiState(updated, typingMatchId = profileId)

        val profile = repository.findProfile(profileId) ?: return
        viewModelScope.launch {
            delay(1100L)
            val reply = SampleData.simulatedReplyFor(profile, trimmed)
            val afterReply = repository.sendMessage(
                _uiState.value.appState,
                profileId,
                reply,
                senderIsMe = false
            )
            _uiState.value = buildUiState(
                appState = afterReply,
                typingMatchId = if (_uiState.value.typingMatchId == profileId) null else _uiState.value.typingMatchId
            )
        }
    }

    fun subscribe(plan: SubscriptionPlan, txnId: String) {
        val updated = repository.subscribe(_uiState.value.appState, plan, txnId)
        _uiState.value = buildUiState(
            appState = updated,
            snackbarMessage = "${plan.displayName} active! You can now chat with anyone."
        )
    }

    fun cancelSubscription() {
        val updated = repository.cancelSubscription(_uiState.value.appState)
        _uiState.value = buildUiState(
            appState = updated,
            snackbarMessage = "Subscription cancelled"
        )
    }

    fun updateFilters(filters: DiscoveryFilters) {
        val updated = repository.updateFilters(_uiState.value.appState, filters)
        _uiState.value = buildUiState(updated, snackbarMessage = "Preferences updated")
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
            snackbarMessage = if (paused) "Profile hidden from directory" else "You're visible to everyone again"
        )
    }

    fun deleteConversation(profileId: String) {
        val updated = repository.deleteConversation(_uiState.value.appState, profileId)
        _uiState.value = buildUiState(updated, detailProfile = null, snackbarMessage = "Conversation removed")
    }

    fun resetAllData() {
        val fresh = repository.resetAll()
        _uiState.value = buildUiState(
            appState = fresh,
            detailProfile = null,
            typingMatchId = null,
            usersSearchQuery = "",
            searchQuery = "",
            snackbarMessage = "App data reset to defaults"
        )
    }

    fun updateUsersSearchQuery(query: String) {
        val updated = buildUiState(_uiState.value.appState, usersSearchQuery = query)
        _uiState.value = updated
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
        _uiState.value = buildUiState(updated, snackbarMessage = "Profile ready! Browse all users.")
    }

    fun signOut() {
        val updated = repository.signOut(_uiState.value.appState)
        _uiState.value = buildUiState(
            appState = updated,
            detailProfile = null,
            typingMatchId = null,
            usersSearchQuery = "",
            searchQuery = "",
            snackbarMessage = "Signed out"
        )
    }

    fun getConversationItem(profileId: String): MatchViewItem {
        val existing = _uiState.value.matchItems.firstOrNull { it.profile.id == profileId }
        if (existing != null) return existing
        val profile = repository.findProfile(profileId) ?: SampleData.profiles.first()
        return MatchViewItem(
            record = MatchRecord(
                profileId = profile.id,
                matchedAt = System.currentTimeMillis(),
                isSuperLike = false,
                hasUnread = false
            ),
            profile = profile,
            messages = emptyList(),
            lastMessage = null
        )
    }

    class Factory(private val repository: DatingRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DatingViewModel(repository) as T
        }
    }
}
