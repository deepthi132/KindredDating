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

    @Test
    fun maleChatPaymentAndReferral_creditsMinutesAndPreventsDuplicates() {
        val initial = repository.loadState()
        val recharged = repository.rechargeMaleChat(initial, packs = 1, txnId = "TXN_CHAT_1")
        assertEquals(60, recharged.maleChatMinutesRemaining)

        // Duplicate txnId should be ignored
        val duplicate = repository.rechargeMaleChat(recharged, packs = 1, txnId = "TXN_CHAT_1")
        assertEquals(60, duplicate.maleChatMinutesRemaining)

        // Referral on new male sign-up credits +60 mins once
        val referred = repository.signIn(
            current = duplicate,
            emailOrPhone = "newmale@kindred.app",
            method = "email",
            isSignUp = true,
            role = com.kindred.dating.model.UserRole.MALE,
            referralCode = "FRIEND99"
        )
        assertEquals(120, referred.maleChatMinutesRemaining)
        assertEquals(1, referred.referralCount)
    }

    @Test
    fun femaleChatRewardsAndRedemption_calculatesPointsAndPayouts() {
        val initial = repository.loadState()
        val after60 = repository.recordFemaleChatMinutes(initial, 60)
        assertEquals(1, after60.femaleRewardPoints)

        val after5940 = repository.recordFemaleChatMinutes(after60, 99 * 60)
        assertEquals(100, after5940.femaleRewardPoints)

        val redeemed = repository.redeemFemalePoints(after5940, 100)
        assertEquals(0, redeemed.femaleRewardPoints)
        assertEquals(1000, redeemed.femaleWalletBalanceInr)
    }

    @Test
    fun videoCallBillingAndEarnings_tracksDurationAccurately() {
        val initial = repository.loadState()
        // Min recharge ₹10
        val tooSmall = repository.rechargeMaleVideo(initial, 5, "VID_SMALL")
        assertEquals(0, tooSmall.maleVideoBalanceInr)

        val recharged = repository.rechargeMaleVideo(initial, 10, "VID_10")
        assertEquals(10, recharged.maleVideoBalanceInr)

        val afterCall = repository.completeVideoCall(recharged, "ananya", durationSeconds = 125) // 3 billed mins
        assertEquals(7, afterCall.maleVideoBalanceInr)
        assertEquals(1, afterCall.callHistory.size)

        // Female earning: 12 mins = ₹10
        val femaleState = repository.signIn(initial, "ananya@kindred.app", "email", false, com.kindred.dating.model.UserRole.FEMALE)
        val afterFemaleCall = repository.completeVideoCall(femaleState, "kabir", durationSeconds = 12 * 60)
        assertEquals(10, afterFemaleCall.femaleWalletBalanceInr)
    }

    @Test
    fun withdrawalAndAdminApproval_updatesBalanceAndStatus() {
        val initial = repository.loadState().copy(femaleWalletBalanceInr = 1000)
        val requested = repository.requestWithdrawal(initial, 400, "ananya@upi")
        assertEquals(600, requested.femaleWalletBalanceInr)
        assertEquals(1, requested.withdrawalRequests.size)

        val reqId = requested.withdrawalRequests.first().id
        val rejected = repository.rejectWithdrawal(requested, reqId)
        assertEquals(1000, rejected.femaleWalletBalanceInr)
        assertEquals(com.kindred.dating.model.WithdrawalStatus.REJECTED, rejected.withdrawalRequests.first().status)
    }
}
