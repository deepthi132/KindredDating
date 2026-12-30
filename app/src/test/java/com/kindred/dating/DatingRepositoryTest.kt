package com.kindred.dating

import com.kindred.dating.data.DatingRepository
import com.kindred.dating.data.InMemoryStateStore
import com.kindred.dating.data.SampleData
import com.kindred.dating.model.DiscoveryFilters
import com.kindred.dating.model.SwipeDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
    fun initialState_seedsMatchAndExcludesFromDeck() {
        val state = repository.loadState()
        assertEquals(1, state.matches.size)
        assertEquals("ananya", state.matches.first().profileId)
        assertEquals(1, state.messages.size)
        val deck = repository.getDiscoveryDeck(state)
        assertFalse(deck.any { it.id == "ananya" })
    }

    @Test
    fun swipeRight_onMutualLike_createsMatch() {
        val initial = repository.loadState()
        val result = repository.swipe(initial, "meera", SwipeDirection.RIGHT)
        assertNotNull(result.createdMatch)
        assertEquals("meera", result.createdMatch?.id)
        assertTrue(result.state.matches.any { it.profileId == "meera" })
        assertFalse(repository.getDiscoveryDeck(result.state).any { it.id == "meera" })
    }

    @Test
    fun swipeRight_onNonMutualLike_doesNotMatch() {
        val initial = repository.loadState()
        val result = repository.swipe(initial, "arjun", SwipeDirection.RIGHT)
        assertNull(result.createdMatch)
        assertFalse(result.state.matches.any { it.profileId == "arjun" })
    }

    @Test
    fun superLike_alwaysMatchesAndDecrementsCounter() {
        val initial = repository.loadState()
        val result = repository.swipe(initial, "arjun", SwipeDirection.SUPER_LIKE)
        assertNotNull(result.createdMatch)
        assertEquals("arjun", result.createdMatch?.id)
        assertEquals(initial.superLikesRemaining - 1, result.state.superLikesRemaining)
    }

    @Test
    fun rewindLastSwipe_restoresProfileAndSuperLike() {
        val initial = repository.loadState()
        val swiped = repository.swipe(initial, "arjun", SwipeDirection.SUPER_LIKE)
        assertEquals(4, swiped.state.superLikesRemaining)

        val rewound = repository.rewindLastSwipe(swiped.state)
        assertEquals(5, rewound.superLikesRemaining)
        assertFalse(rewound.matches.any { it.profileId == "arjun" })
        assertTrue(repository.getDiscoveryDeck(rewound).any { it.id == "arjun" })
    }

    @Test
    fun filters_narrowDeckByDistanceAgeAndVerified() {
        val initial = repository.loadState()
        val filtered = repository.updateFilters(
            initial,
            DiscoveryFilters(minAge = 24, maxAge = 28, maxDistanceKm = 10, verifiedOnly = true)
        )
        val deck = repository.getDiscoveryDeck(filtered)
        assertTrue(deck.all { it.age in 24..28 && it.distanceKm <= 10 && it.isVerified })
        assertTrue(deck.any { it.id == "meera" })
        assertTrue(deck.any { it.id == "diya" })
    }

    @Test
    fun sendMessage_marksUnreadBasedOnSenderAndPersists() {
        val initial = repository.loadState()
        val afterUserMsg = repository.sendMessage(initial, "ananya", "Definitely pour-over!", senderIsMe = true)
        assertFalse(afterUserMsg.matches.first { it.profileId == "ananya" }.hasUnread)
        assertEquals(2, afterUserMsg.messages.size)

        fakeClock += 5_000L
        val afterReply = repository.sendMessage(afterUserMsg, "ananya", "Love that!", senderIsMe = false)
        assertTrue(afterReply.matches.first { it.profileId == "ananya" }.hasUnread)
        assertEquals(3, afterReply.messages.size)
    }

    @Test
    fun unmatch_removesMatchAndMessages() {
        val initial = repository.loadState()
        val updated = repository.unmatch(initial, "ananya")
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
