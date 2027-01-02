package com.kindred.dating.data

import android.content.Context
import com.kindred.dating.model.ChatMessage
import com.kindred.dating.model.DatingProfile
import com.kindred.dating.model.DiscoveryFilters
import com.kindred.dating.model.PersistedAppState
import com.kindred.dating.model.SubscriptionPlan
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
            matches = SampleData.initialMatches.map { it.copy(matchedAt = clock() - 1000L * 60 * 60 * 5) },
            messages = SampleData.initialMessages.map { it.copy(timestamp = clock() - 1000L * 60 * 60 * 4) },
            filters = DiscoveryFilters(),
            userProfile = UserProfile()
        )
    }

    fun getAllProfiles(): List<DatingProfile> = allProfiles

    fun getFilteredUsers(state: PersistedAppState, query: String = ""): List<DatingProfile> {
        val f = state.filters
        val trimmed = query.trim()
        return allProfiles.filter { p ->
            val matchesFilters = p.age in f.minAge..f.maxAge &&
                p.distanceKm <= f.maxDistanceKm &&
                (!f.verifiedOnly || p.isVerified) &&
                (f.lookingForFilter == "All" || p.lookingFor.equals(f.lookingForFilter, ignoreCase = true))
            val matchesQuery = trimmed.isEmpty() ||
                p.name.contains(trimmed, ignoreCase = true) ||
                p.city.contains(trimmed, ignoreCase = true) ||
                p.occupation.contains(trimmed, ignoreCase = true) ||
                p.interests.any { it.contains(trimmed, ignoreCase = true) }
            matchesFilters && matchesQuery
        }
    }

    fun isSubscriptionActive(state: PersistedAppState): Boolean {
        return state.isSubscriptionActive(clock())
    }

    fun subscriptionDaysRemaining(state: PersistedAppState): Int {
        return state.subscriptionDaysRemaining(clock())
    }

    fun subscribe(
        current: PersistedAppState,
        plan: SubscriptionPlan,
        txnId: String
    ): PersistedAppState {
        if (plan == SubscriptionPlan.FREE) return cancelSubscription(current)
        val now = clock()
        val base = maxOf(current.subscriptionExpiresAt, now)
        val durationMs = plan.durationDays.toLong() * 24L * 60 * 60 * 1000
        val updated = current.copy(
            subscriptionPlan = plan,
            subscriptionExpiresAt = base + durationMs,
            subscriptionTxnId = txnId
        )
        store.save(updated)
        return updated
    }

    fun cancelSubscription(current: PersistedAppState): PersistedAppState {
        val updated = current.copy(
            subscriptionPlan = SubscriptionPlan.FREE,
            subscriptionExpiresAt = 0L,
            subscriptionTxnId = ""
        )
        store.save(updated)
        return updated
    }

    fun sendMessage(
        current: PersistedAppState,
        profileId: String,
        text: String,
        senderIsMe: Boolean
    ): PersistedAppState {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return current
        if (allProfiles.none { it.id == profileId }) return current
        if (senderIsMe && !isSubscriptionActive(current)) return current

        val now = clock()
        val msg = ChatMessage(
            id = UUID.randomUUID().toString(),
            matchId = profileId,
            senderIsMe = senderIsMe,
            text = trimmed,
            timestamp = now
        )
        val existing = current.matches.any { it.profileId == profileId }
        val updatedMatches = if (existing) {
            current.matches.map { match ->
                if (match.profileId == profileId) {
                    match.copy(hasUnread = !senderIsMe)
                } else {
                    match
                }
            }
        } else {
            listOf(
                com.kindred.dating.model.MatchRecord(
                    profileId = profileId,
                    matchedAt = now,
                    isSuperLike = false,
                    hasUnread = !senderIsMe
                )
            ) + current.matches
        }
        val updated = current.copy(
            messages = current.messages + msg,
            matches = updatedMatches
        )
        store.save(updated)
        return updated
    }

    fun markConversationRead(current: PersistedAppState, profileId: String): PersistedAppState {
        val updatedMatches = current.matches.map {
            if (it.profileId == profileId) it.copy(hasUnread = false) else it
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

    fun deleteConversation(current: PersistedAppState, profileId: String): PersistedAppState {
        val updated = current.copy(
            matches = current.matches.filterNot { it.profileId == profileId },
            messages = current.messages.filterNot { it.matchId == profileId }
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

    fun findProfile(id: String): DatingProfile? = allProfiles.firstOrNull { it.id == id }
}
