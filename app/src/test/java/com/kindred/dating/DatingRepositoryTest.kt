package com.kindred.dating

import com.kindred.dating.data.DatingRepository
import com.kindred.dating.data.InMemoryStateStore
import com.kindred.dating.data.SampleData
import com.kindred.dating.model.DiscoveryFilters
import com.kindred.dating.model.SubscriptionPlan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DatingRepositoryTest {

    private lateinit var store: InMemoryStateStore
    private lateinit var repository: DatingRepository
    private var fakeClock = 1_700_000_000_000L

    @Before
    fun setUp() {
        store = InMemoryStateStore()
        repository = DatingRepository(
            store = store,
            allProfiles = SampleData.profiles,
            clock = { fakeClock }
        )
    }

    @Test
    fun initialState_returnsAllUsersAndDefaultFreePlan() {
        val state = repository.loadState()
        assertEquals(SampleData.profiles.size, repository.getFilteredUsers(state).size)
        assertFalse(repository.isSubscriptionActive(state))
        assertEquals(SubscriptionPlan.FREE, state.subscriptionPlan)
    }

    @Test
    fun filtersAndSearch_narrowUsersDirectory() {
        val initial = repository.loadState()
        val filtered = repository.updateFilters(
            initial,
            DiscoveryFilters(minAge = 24, maxAge = 28, maxDistanceKm = 10, verifiedOnly = true)
        )
        val users = repository.getFilteredUsers(filtered)
        assertTrue(users.all { it.age in 24..28 && it.distanceKm <= 10 && it.isVerified })
        assertTrue(users.any { it.id == "meera" })
        assertTrue(users.any { it.id == "diya" })

        val searched = repository.getFilteredUsers(filtered, query = "meera")
        assertEquals(1, searched.size)
        assertEquals("meera", searched.first().id)
    }

    @Test
    fun sendMessage_requiresActiveSubscription() {
        val initial = repository.loadState()
        val blocked = repository.sendMessage(initial, "meera", "Hey Meera!", senderIsMe = true)
        assertEquals(initial.messages.size, blocked.messages.size)
        assertFalse(blocked.matches.any { it.profileId == "meera" })

        val subscribed = repository.subscribe(initial, SubscriptionPlan.WEEKLY, "SUB12345")
        assertTrue(repository.isSubscriptionActive(subscribed))
        assertEquals(7, repository.subscriptionDaysRemaining(subscribed))

        val sent = repository.sendMessage(subscribed, "meera", "Hey Meera!", senderIsMe = true)
        assertEquals(initial.messages.size + 1, sent.messages.size)
        assertTrue(sent.matches.any { it.profileId == "meera" })
        assertFalse(sent.matches.first { it.profileId == "meera" }.hasUnread)

        fakeClock += 5_000L
        val afterReply = repository.sendMessage(sent, "meera", "Hey!", senderIsMe = false)
        assertTrue(afterReply.matches.first { it.profileId == "meera" }.hasUnread)
    }

    @Test
    fun subscription_expiresAfterDuration() {
        val initial = repository.loadState()
        val subscribed = repository.subscribe(initial, SubscriptionPlan.WEEKLY, "SUB999")
        assertTrue(repository.isSubscriptionActive(subscribed))

        fakeClock += 8L * 24 * 60 * 60 * 1000
        assertFalse(repository.isSubscriptionActive(subscribed))
        assertEquals(0, repository.subscriptionDaysRemaining(subscribed))
    }

    @Test
    fun deleteConversation_removesThreadAndMessages() {
        val initial = repository.loadState()
        val updated = repository.deleteConversation(initial, "ananya")
        assertTrue(updated.matches.isEmpty())
        assertTrue(updated.messages.isEmpty())
    }

    @Test
    fun authAndProfileCreation_updatesStateAndPersists() {
        val initial = repository.loadState()
        assertFalse(initial.isAuthenticated)
        assertFalse(initial.hasCompletedOnboarding)

        val signedUp = repository.signIn(initial, "deepthi@kindred.app", "email", isSignUp = true)
        assertTrue(signedUp.isAuthenticated)
        assertFalse(signedUp.hasCompletedOnboarding)
        assertEquals("deepthi@kindred.app", signedUp.authEmail)

        val customProfile = signedUp.userProfile.copy(name = "Deepthi", city = "Hyderabad")
        val onboarded = repository.completeProfileCreation(signedUp, customProfile)
        assertTrue(onboarded.hasCompletedOnboarding)
        assertEquals("Deepthi", onboarded.userProfile.name)
        assertEquals("Hyderabad", onboarded.userProfile.city)

        val signedOut = repository.signOut(onboarded)
        assertFalse(signedOut.isAuthenticated)
        assertTrue(signedOut.hasCompletedOnboarding)
    }
}
