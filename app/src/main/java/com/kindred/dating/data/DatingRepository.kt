package com.kindred.dating.data

import android.content.Context
import com.kindred.dating.model.CallRecord
import com.kindred.dating.model.ChatMessage
import com.kindred.dating.model.DatingProfile
import com.kindred.dating.model.DiscoveryFilters
import com.kindred.dating.model.FinancialTransaction
import com.kindred.dating.model.PersistedAppState
import com.kindred.dating.model.RegisteredUserSummary
import com.kindred.dating.model.SubscriptionPlan
import com.kindred.dating.model.TransactionCategory
import com.kindred.dating.model.UserProfile
import com.kindred.dating.model.UserRole
import com.kindred.dating.model.WithdrawalRequest
import com.kindred.dating.model.WithdrawalStatus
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
        if (senderIsMe && !canUserChat(current)) return current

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
        isSignUp: Boolean,
        role: UserRole = current.userRole,
        referralCode: String = ""
    ): PersistedAppState {
        val trimmedId = emailOrPhone.trim()
        val now = clock()
        val cleanRef = referralCode.trim().uppercase()
        val isEligibleReferral = isSignUp &&
            role == UserRole.MALE &&
            cleanRef.isNotEmpty() &&
            cleanRef != current.maleReferralCode &&
            cleanRef !in current.usedReferralCodes

        val bonusMinutes = if (isEligibleReferral) 60 else 0
        val newUsedRefs = if (isEligibleReferral) current.usedReferralCodes + cleanRef else current.usedReferralCodes
        val newRefCount = if (isEligibleReferral) current.referralCount + 1 else current.referralCount
        val newTxns = if (isEligibleReferral) {
            listOf(
                FinancialTransaction(
                    id = UUID.randomUUID().toString(),
                    role = UserRole.MALE,
                    userLabel = trimmedId.ifEmpty { current.userProfile.name },
                    category = TransactionCategory.CHAT_REFERRAL_CREDIT,
                    minutesDelta = 60,
                    description = "Referral bonus: +60 free chat mins (code $cleanRef)",
                    referenceId = cleanRef,
                    timestamp = now
                )
            ) + current.transactions
        } else {
            current.transactions
        }

        val existingUser = current.registeredUsers.any { it.emailOrPhone.equals(trimmedId, ignoreCase = true) }
        val updatedUsers = if (!existingUser && trimmedId.isNotEmpty() && role != UserRole.ADMIN) {
            current.registeredUsers + RegisteredUserSummary(
                id = UUID.randomUUID().toString(),
                name = trimmedId.substringBefore("@").ifBlank { "Member" },
                role = role,
                emailOrPhone = trimmedId,
                isVerified = true,
                createdAt = now
            )
        } else {
            current.registeredUsers
        }

        val updated = current.copy(
            isAuthenticated = true,
            authEmail = trimmedId,
            authMethod = method,
            userRole = role,
            hasCompletedOnboarding = if (isSignUp) false else current.hasCompletedOnboarding,
            maleChatMinutesRemaining = current.maleChatMinutesRemaining + bonusMinutes,
            usedReferralCodes = newUsedRefs,
            referralCount = newRefCount,
            transactions = newTxns,
            registeredUsers = updatedUsers
        )
        store.save(updated)
        return updated
    }

    fun canUserChat(state: PersistedAppState): Boolean {
        return when (state.userRole) {
            UserRole.MALE -> state.maleChatMinutesRemaining > 0 || isSubscriptionActive(state)
            UserRole.FEMALE -> true
            UserRole.ADMIN -> true
        }
    }

    fun rechargeMaleChat(current: PersistedAppState, packs: Int, txnId: String): PersistedAppState {
        if (packs < 1 || txnId.isBlank() || txnId in current.processedTxnIds) return current
        val amount = packs * 12
        val minutes = packs * 60
        val txn = FinancialTransaction(
            id = UUID.randomUUID().toString(),
            role = UserRole.MALE,
            userLabel = current.userProfile.name,
            category = TransactionCategory.CHAT_PAYMENT,
            amountInr = amount,
            minutesDelta = minutes,
            description = "Chat pack: ₹$amount for $minutes mins",
            referenceId = txnId,
            timestamp = clock()
        )
        val updated = current.copy(
            maleChatMinutesRemaining = current.maleChatMinutesRemaining + minutes,
            transactions = listOf(txn) + current.transactions,
            processedTxnIds = current.processedTxnIds + txnId
        )
        store.save(updated)
        return updated
    }

    fun consumeMaleChatMinute(current: PersistedAppState, minutes: Int = 1): PersistedAppState {
        if (current.userRole != UserRole.MALE || current.maleChatMinutesRemaining <= 0) return current
        val updated = current.copy(
            maleChatMinutesRemaining = (current.maleChatMinutesRemaining - minutes).coerceAtLeast(0)
        )
        store.save(updated)
        return updated
    }

    fun recordFemaleChatMinutes(current: PersistedAppState, minutes: Int): PersistedAppState {
        if (minutes <= 0) return current
        val totalMins = current.femaleChatEligibleMinutes + minutes
        val earnedPoints = totalMins / 60
        val leftoverMins = totalMins % 60
        val newTxns = if (earnedPoints > 0) {
            listOf(
                FinancialTransaction(
                    id = UUID.randomUUID().toString(),
                    role = UserRole.FEMALE,
                    userLabel = current.userProfile.name,
                    category = TransactionCategory.CHAT_REWARD_EARNING,
                    pointsDelta = earnedPoints,
                    minutesDelta = earnedPoints * 60,
                    description = "Earned $earnedPoints reward pt${if (earnedPoints == 1) "" else "s"} (${earnedPoints * 60} eligible chat mins)",
                    timestamp = clock()
                )
            ) + current.transactions
        } else {
            current.transactions
        }
        val updated = current.copy(
            femaleChatEligibleMinutes = leftoverMins,
            femaleRewardPoints = current.femaleRewardPoints + earnedPoints,
            transactions = newTxns
        )
        store.save(updated)
        return updated
    }

    fun redeemFemalePoints(current: PersistedAppState, pointsToRedeem: Int): PersistedAppState {
        val payoutInr = when (pointsToRedeem) {
            100 -> 1000
            500 -> 6500
            else -> return current
        }
        if (current.femaleRewardPoints < pointsToRedeem) return current
        val txn = FinancialTransaction(
            id = UUID.randomUUID().toString(),
            role = UserRole.FEMALE,
            userLabel = current.userProfile.name,
            category = TransactionCategory.CHAT_REWARD_REDEMPTION,
            amountInr = payoutInr,
            pointsDelta = -pointsToRedeem,
            description = "Redeemed $pointsToRedeem pts for ₹$payoutInr",
            timestamp = clock()
        )
        val updated = current.copy(
            femaleRewardPoints = current.femaleRewardPoints - pointsToRedeem,
            femaleWalletBalanceInr = current.femaleWalletBalanceInr + payoutInr,
            transactions = listOf(txn) + current.transactions
        )
        store.save(updated)
        return updated
    }

    fun rechargeMaleVideo(current: PersistedAppState, amountInr: Int, txnId: String): PersistedAppState {
        if (amountInr < 10 || txnId.isBlank() || txnId in current.processedTxnIds) return current
        val txn = FinancialTransaction(
            id = UUID.randomUUID().toString(),
            role = UserRole.MALE,
            userLabel = current.userProfile.name,
            category = TransactionCategory.VIDEO_CALL_RECHARGE,
            amountInr = amountInr,
            minutesDelta = amountInr,
            description = "Video call recharge: ₹$amountInr ($amountInr mins)",
            referenceId = txnId,
            timestamp = clock()
        )
        val updated = current.copy(
            maleVideoBalanceInr = current.maleVideoBalanceInr + amountInr,
            transactions = listOf(txn) + current.transactions,
            processedTxnIds = current.processedTxnIds + txnId
        )
        store.save(updated)
        return updated
    }

    fun completeVideoCall(
        current: PersistedAppState,
        profileId: String,
        durationSeconds: Int
    ): PersistedAppState {
        if (durationSeconds <= 0) return current
        val profile = findProfile(profileId) ?: return current
        val billedMinutes = ((durationSeconds + 59) / 60).coerceAtLeast(1)
        val now = clock()

        return if (current.userRole == UserRole.MALE) {
            val charge = minOf(billedMinutes, current.maleVideoBalanceInr)
            val call = CallRecord(
                id = UUID.randomUUID().toString(),
                profileId = profileId,
                profileName = profile.name,
                durationSeconds = durationSeconds,
                billedMinutes = billedMinutes,
                amountInr = charge,
                isMaleCaller = true,
                timestamp = now
            )
            val txn = FinancialTransaction(
                id = UUID.randomUUID().toString(),
                role = UserRole.MALE,
                userLabel = current.userProfile.name,
                category = TransactionCategory.VIDEO_CALL_CHARGE,
                amountInr = -charge,
                minutesDelta = -billedMinutes,
                description = "Video call with ${profile.name} ($billedMinutes min${if (billedMinutes == 1) "" else "s"})",
                timestamp = now
            )
            val updated = current.copy(
                maleVideoBalanceInr = (current.maleVideoBalanceInr - charge).coerceAtLeast(0),
                callHistory = listOf(call) + current.callHistory,
                transactions = listOf(txn) + current.transactions
            )
            store.save(updated)
            updated
        } else {
            val totalMins = current.femaleVideoEligibleMinutes + billedMinutes
            val completedBlocks = totalMins / 6
            val leftoverMins = totalMins % 6
            val earnedInr = completedBlocks * 5
            val call = CallRecord(
                id = UUID.randomUUID().toString(),
                profileId = profileId,
                profileName = profile.name,
                durationSeconds = durationSeconds,
                billedMinutes = billedMinutes,
                amountInr = earnedInr,
                isMaleCaller = false,
                timestamp = now
            )
            val newTxns = if (earnedInr > 0) {
                listOf(
                    FinancialTransaction(
                        id = UUID.randomUUID().toString(),
                        role = UserRole.FEMALE,
                        userLabel = current.userProfile.name,
                        category = TransactionCategory.VIDEO_CALL_EARNING,
                        amountInr = earnedInr,
                        minutesDelta = completedBlocks * 6,
                        description = "Video call earning: ₹$earnedInr (${completedBlocks * 6} mins)",
                        timestamp = now
                    )
                ) + current.transactions
            } else {
                current.transactions
            }
            val updated = current.copy(
                femaleVideoEligibleMinutes = leftoverMins,
                femaleWalletBalanceInr = current.femaleWalletBalanceInr + earnedInr,
                callHistory = listOf(call) + current.callHistory,
                transactions = newTxns
            )
            store.save(updated)
            updated
        }
    }

    fun requestWithdrawal(current: PersistedAppState, amountInr: Int, upiId: String): PersistedAppState {
        val cleanUpi = upiId.trim()
        if (amountInr <= 0 || amountInr > current.femaleWalletBalanceInr || cleanUpi.isEmpty()) return current
        val now = clock()
        val req = WithdrawalRequest(
            id = UUID.randomUUID().toString(),
            userLabel = current.userProfile.name,
            amountInr = amountInr,
            upiId = cleanUpi,
            status = WithdrawalStatus.PENDING,
            requestedAt = now
        )
        val txn = FinancialTransaction(
            id = UUID.randomUUID().toString(),
            role = UserRole.FEMALE,
            userLabel = current.userProfile.name,
            category = TransactionCategory.WITHDRAWAL,
            amountInr = -amountInr,
            description = "Withdrawal requested to $cleanUpi",
            referenceId = req.id,
            timestamp = now
        )
        val updated = current.copy(
            femaleWalletBalanceInr = current.femaleWalletBalanceInr - amountInr,
            withdrawalRequests = listOf(req) + current.withdrawalRequests,
            transactions = listOf(txn) + current.transactions
        )
        store.save(updated)
        return updated
    }

    fun approveWithdrawal(current: PersistedAppState, requestId: String): PersistedAppState {
        val now = clock()
        val updatedReqs = current.withdrawalRequests.map {
            if (it.id == requestId && it.status == WithdrawalStatus.PENDING) {
                it.copy(status = WithdrawalStatus.APPROVED, processedAt = now)
            } else it
        }
        val updated = current.copy(withdrawalRequests = updatedReqs)
        store.save(updated)
        return updated
    }

    fun rejectWithdrawal(current: PersistedAppState, requestId: String): PersistedAppState {
        val target = current.withdrawalRequests.firstOrNull {
            it.id == requestId && it.status == WithdrawalStatus.PENDING
        } ?: return current
        val now = clock()
        val updatedReqs = current.withdrawalRequests.map {
            if (it.id == requestId) it.copy(status = WithdrawalStatus.REJECTED, processedAt = now) else it
        }
        val updated = current.copy(
            femaleWalletBalanceInr = current.femaleWalletBalanceInr + target.amountInr,
            withdrawalRequests = updatedReqs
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
