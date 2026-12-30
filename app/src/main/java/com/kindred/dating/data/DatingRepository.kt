package com.kindred.dating.data

import android.content.Context
import com.kindred.dating.model.ChatMessage
import com.kindred.dating.model.DatingProfile
import com.kindred.dating.model.DiscoveryFilters
import com.kindred.dating.model.MatchRecord
import com.kindred.dating.model.PersistedAppState
import com.kindred.dating.model.SwipeDirection
import com.kindred.dating.model.SwipeRecord
import com.kindred.dating.model.UserProfile
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

interface StateStore {
    fun load(): PersistedAppState?
    fun save(state: PersistedAppState)
    fun clear()
}

class SharedPrefsStateStore(context: Context) : StateStore {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override fun load(): PersistedAppState? {
        val raw = prefs.getString(KEY_STATE, null) ?: return null
        return runCatching { json.decodeFromString<PersistedAppState>(raw) }.getOrNull()
    }

    override fun save(state: PersistedAppState) {
        val encoded = json.encodeToString(state)
        prefs.edit().putString(KEY_STATE, encoded).apply()
    }

    override fun clear() {
        prefs.edit().remove(KEY_STATE).apply()
    }

    companion object {
        private const val PREFS_NAME = "kindred_dating_prefs"
        private const val KEY_STATE = "persisted_app_state_v1"
    }
}

class InMemoryStateStore : StateStore {
    private var snapshot: PersistedAppState? = null
    override fun load(): PersistedAppState? = snapshot
    override fun save(state: PersistedAppState) {
        snapshot = state
    }
    override fun clear() {
        snapshot = null
    }
}

data class SwipeResult(
    val state: PersistedAppState,
    val createdMatch: DatingProfile?
)

class DatingRepository(
    private val store: StateStore,
    private val allProfiles: List<DatingProfile> = SampleData.profiles,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    fun loadState(): PersistedAppState {
        return store.load() ?: defaultSeedState().also { store.save(it) }
    }

    private fun defaultSeedState(): PersistedAppState {
        return PersistedAppState(
            swipes = listOf(
                SwipeRecord(
                    profileId = "ananya",
                    direction = SwipeDirection.SUPER_LIKE,
                    timestamp = clock() - 1000L * 60 * 60 * 5
                )
            ),
            matches = SampleData.initialMatches.map { it.copy(matchedAt = clock() - 1000L * 60 * 60 * 5) },
            messages = SampleData.initialMessages.map { it.copy(timestamp = clock() - 1000L * 60 * 60 * 4) },
            filters = DiscoveryFilters(),
            userProfile = UserProfile(),
            superLikesRemaining = 5
        )
    }

    fun getDiscoveryDeck(state: PersistedAppState): List<DatingProfile> {
        val swipedIds = state.swipes.map { it.profileId }.toSet()
        val f = state.filters
        return allProfiles.filter { p ->
            p.id !in swipedIds &&
                p.age in f.minAge..f.maxAge &&
                p.distanceKm <= f.maxDistanceKm &&
                (!f.verifiedOnly || p.isVerified) &&
                (f.lookingForFilter == "All" || p.lookingFor.equals(f.lookingForFilter, ignoreCase = true))
        }
    }

    fun swipe(
        current: PersistedAppState,
        profileId: String,
        direction: SwipeDirection
    ): SwipeResult {
        val profile = allProfiles.firstOrNull { it.id == profileId }
            ?: return SwipeResult(current, null)

        val effectiveDirection = if (direction == SwipeDirection.SUPER_LIKE && current.superLikesRemaining <= 0) {
            SwipeDirection.RIGHT
        } else {
            direction
        }

        val now = clock()
        val record = SwipeRecord(profileId, effectiveDirection, now)
        val newSuperLikes = if (effectiveDirection == SwipeDirection.SUPER_LIKE) {
            (current.superLikesRemaining - 1).coerceAtLeast(0)
        } else {
            current.superLikesRemaining
        }

        val alreadyMatched = current.matches.any { it.profileId == profileId }
        val isMatch = !alreadyMatched &&
            (effectiveDirection == SwipeDirection.SUPER_LIKE ||
                (effectiveDirection == SwipeDirection.RIGHT && profile.likesYou))

        val newMatches = if (isMatch) {
            listOf(
                MatchRecord(
                    profileId = profileId,
                    matchedAt = now,
                    isSuperLike = effectiveDirection == SwipeDirection.SUPER_LIKE,
                    hasUnread = true
                )
            ) + current.matches
        } else {
            current.matches
        }

        val updated = current.copy(
            swipes = current.swipes + record,
            matches = newMatches,
            superLikesRemaining = newSuperLikes
        )
        store.save(updated)
        return SwipeResult(updated, if (isMatch) profile else null)
    }

    fun rewindLastSwipe(current: PersistedAppState): PersistedAppState {
        val last = current.swipes.lastOrNull() ?: return current
        val updatedSwipes = current.swipes.dropLast(1)
        val updatedMatches = current.matches.filterNot { it.profileId == last.profileId }
        val updatedMessages = current.messages.filterNot { it.matchId == last.profileId }
        val restoredSuperLikes = if (last.direction == SwipeDirection.SUPER_LIKE) {
            (current.superLikesRemaining + 1).coerceAtMost(5)
        } else {
            current.superLikesRemaining
        }
        val updated = current.copy(
            swipes = updatedSwipes,
            matches = updatedMatches,
            messages = updatedMessages,
            superLikesRemaining = restoredSuperLikes
        )
        store.save(updated)
        return updated
    }

    fun sendMessage(
        current: PersistedAppState,
        matchId: String,
        text: String,
        senderIsMe: Boolean
    ): PersistedAppState {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return current
        val msg = ChatMessage(
            id = UUID.randomUUID().toString(),
            matchId = matchId,
            senderIsMe = senderIsMe,
            text = trimmed,
            timestamp = clock()
        )
        val updatedMatches = current.matches.map { match ->
            if (match.profileId == matchId) {
                match.copy(hasUnread = !senderIsMe)
            } else {
                match
            }
        }
        val updated = current.copy(
            messages = current.messages + msg,
            matches = updatedMatches
        )
        store.save(updated)
        return updated
    }

    fun markMatchRead(current: PersistedAppState, matchId: String): PersistedAppState {
        val updatedMatches = current.matches.map {
            if (it.profileId == matchId) it.copy(hasUnread = false) else it
        }
        val updated = current.copy(matches = updatedMatches)
        store.save(updated)
        return updated
    }

    fun updateFilters(current: PersistedAppState, filters: DiscoveryFilters): PersistedAppState {
        val updated = current.copy(filters = filters)
        store.save(updated)
        return updated
    }

    fun updateUserProfile(current: PersistedAppState, profile: UserProfile): PersistedAppState {
        val updated = current.copy(userProfile = profile)
        store.save(updated)
        return updated
    }

    fun unmatch(current: PersistedAppState, matchId: String): PersistedAppState {
        val updated = current.copy(
            matches = current.matches.filterNot { it.profileId == matchId },
            messages = current.messages.filterNot { it.matchId == matchId }
        )
        store.save(updated)
        return updated
    }

    fun resetDeckKeepMatches(current: PersistedAppState): PersistedAppState {
        val matchedIds = current.matches.map { it.profileId }.toSet()
        val updated = current.copy(
            swipes = current.swipes.filter { it.profileId in matchedIds },
            superLikesRemaining = 5
        )
        store.save(updated)
        return updated
    }

    fun resetAll(): PersistedAppState {
        store.clear()
        val fresh = defaultSeedState()
        store.save(fresh)
        return fresh
    }

    fun signIn(
        current: PersistedAppState,
        emailOrPhone: String,
        method: String,
        isSignUp: Boolean
    ): PersistedAppState {
        val updated = current.copy(
            isAuthenticated = true,
            authEmail = emailOrPhone.trim(),
            authMethod = method,
            hasCompletedOnboarding = if (isSignUp) false else current.hasCompletedOnboarding
        )
        store.save(updated)
        return updated
    }

    fun completeProfileCreation(current: PersistedAppState, profile: UserProfile): PersistedAppState {
        val updated = current.copy(
            userProfile = profile,
            hasCompletedOnboarding = true
        )
        store.save(updated)
        return updated
    }

    fun signOut(current: PersistedAppState): PersistedAppState {
        val updated = current.copy(isAuthenticated = false)
        store.save(updated)
        return updated
    }

    fun unlockChatForMinutes(current: PersistedAppState, matchId: String, minutes: Int): PersistedAppState {
        val base = maxOf(current.chatUnlockedUntil[matchId] ?: 0L, clock())
        val expiresAt = base + minutes.coerceAtLeast(1) * 60 * 1000L
        val updated = current.copy(
            chatUnlockedUntil = current.chatUnlockedUntil + (matchId to expiresAt)
        )
        store.save(updated)
        return updated
    }

    fun findProfile(id: String): DatingProfile? = allProfiles.firstOrNull { it.id == id }
}
