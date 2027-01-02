package com.kindred.dating.model

import androidx.annotation.DrawableRes
import kotlinx.serialization.Serializable

@Serializable
data class PromptAnswer(
    val question: String,
    val answer: String
)

data class DatingProfile(
    val id: String,
    val name: String,
    val age: Int,
    val city: String,
    val distanceKm: Int,
    val occupation: String,
    val company: String,
    val education: String,
    val heightCm: Int,
    val lookingFor: String,
    val bio: String,
    val interests: List<String>,
    val prompts: List<PromptAnswer>,
    @DrawableRes val primaryPhotoRes: Int,
    val photoTaglines: List<String>,
    val photoAccentHexes: List<Long>,
    val isVerified: Boolean = true,
    val isOnline: Boolean = false,
    val compatibility: Int = 90,
    val likesYou: Boolean = false
)

@Serializable
enum class SubscriptionPlan(
    val displayName: String,
    val priceInr: Int,
    val durationDays: Int,
    val tagline: String,
    val badge: String? = null
) {
    FREE(
        displayName = "Free",
        priceInr = 0,
        durationDays = 0,
        tagline = "Browse all user profiles"
    ),
    WEEKLY(
        displayName = "Starter Weekly",
        priceInr = 49,
        durationDays = 7,
        tagline = "Unlimited chat with everyone for 7 days"
    ),
    MONTHLY(
        displayName = "Kindred Plus",
        priceInr = 149,
        durationDays = 30,
        tagline = "Unlimited chat with everyone for 30 days",
        badge = "POPULAR"
    ),
    QUARTERLY(
        displayName = "Kindred Pro",
        priceInr = 349,
        durationDays = 90,
        tagline = "Unlimited chat with everyone for 90 days",
        badge = "BEST VALUE"
    );

    companion object {
        val paidPlans: List<SubscriptionPlan> = listOf(WEEKLY, MONTHLY, QUARTERLY)
    }
}

@Serializable
data class ChatMessage(
    val id: String,
    val matchId: String,
    val senderIsMe: Boolean,
    val text: String,
    val timestamp: Long
)

@Serializable
data class MatchRecord(
    val profileId: String,
    val matchedAt: Long,
    val isSuperLike: Boolean = false,
    val hasUnread: Boolean = true
)

@Serializable
data class DiscoveryFilters(
    val minAge: Int = 21,
    val maxAge: Int = 35,
    val maxDistanceKm: Int = 25,
    val verifiedOnly: Boolean = false,
    val lookingForFilter: String = "All"
)

@Serializable
data class UserProfile(
    val name: String = "Aarav",
    val age: Int = 27,
    val city: String = "Bengaluru",
    val occupation: String = "Software Engineer",
    val bio: String = "Chasing specialty coffee, golden-hour runs, and spontaneous weekend road trips.",
    val lookingFor: String = "Long-term relationship",
    val heightCm: Int = 178,
    val interests: List<String> = listOf("Coffee", "Travel", "Photography", "Running", "Live Music", "Cooking"),
    val isVerified: Boolean = true,
    val discoveryPaused: Boolean = false,
    val darkMode: Boolean = false
) {
    fun completionPercent(): Int {
        var score = 20
        if (name.isNotBlank()) score += 10
        if (city.isNotBlank()) score += 10
        if (occupation.isNotBlank()) score += 15
        if (bio.length >= 20) score += 20
        if (lookingFor.isNotBlank()) score += 10
        if (interests.size >= 3) score += 15
        return score.coerceAtMost(100)
    }
}

@Serializable
data class PersistedAppState(
    val matches: List<MatchRecord> = emptyList(),
    val messages: List<ChatMessage> = emptyList(),
    val filters: DiscoveryFilters = DiscoveryFilters(),
    val userProfile: UserProfile = UserProfile(),
    val isAuthenticated: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val authEmail: String = "",
    val authMethod: String = "",
    val subscriptionPlan: SubscriptionPlan = SubscriptionPlan.FREE,
    val subscriptionExpiresAt: Long = 0L,
    val subscriptionTxnId: String = ""
) {
    fun isSubscriptionActive(nowMs: Long = System.currentTimeMillis()): Boolean {
        return subscriptionPlan != SubscriptionPlan.FREE && subscriptionExpiresAt > nowMs
    }

    fun subscriptionDaysRemaining(nowMs: Long = System.currentTimeMillis()): Int {
        if (!isSubscriptionActive(nowMs)) return 0
        val remainingMs = subscriptionExpiresAt - nowMs
        val dayMs = 24L * 60 * 60 * 1000
        return ((remainingMs + dayMs - 1) / dayMs).toInt().coerceAtLeast(1)
    }
}
