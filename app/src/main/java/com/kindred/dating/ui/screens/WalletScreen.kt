package com.kindred.dating.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kindred.dating.model.PersistedAppState
import com.kindred.dating.model.TransactionCategory
import com.kindred.dating.model.UserRole
import com.kindred.dating.ui.components.formatRelativeTime
import com.kindred.dating.ui.theme.AmberSuper
import com.kindred.dating.ui.theme.CoralPrimary
import com.kindred.dating.ui.theme.MintLike
import java.util.UUID

@Composable
fun WalletScreen(
    appState: PersistedAppState,
    onRechargeMaleChat: (packs: Int, txnId: String) -> Unit,
    onRechargeMaleVideo: (amountInr: Int, txnId: String) -> Unit,
    onRedeemFemalePoints: (points: Int) -> Unit,
    onRequestWithdrawal: (amountInr: Int, upiId: String) -> Unit
) {
    val context = LocalContext.current
    var videoRechargeText by remember { mutableStateOf("10") }
    var withdrawAmountText by remember { mutableStateOf("") }
    var withdrawUpiText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = if (appState.userRole == UserRole.MALE) "Male Wallet & Plans" else "Female Earnings Wallet",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (appState.userRole == UserRole.MALE) {
                    "Chat minutes, referrals, and ₹1/min video calling"
                } else {
                    "Earn points from chats, ₹5/6 mins from video calls, and withdraw"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (appState.userRole == UserRole.MALE) {
            // Male Chat Wallet
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ChatBubble, contentDescription = null, tint = CoralPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Chat Balance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "${appState.maleChatMinutesRemaining} mins remaining",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = CoralPrimary
                        )
                        Text(
                            text = "₹12 = 60 minutes of chat",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onRechargeMaleChat(1, "CHAT${UUID.randomUUID().toString().take(8).uppercase()}")
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("₹12 (60m)", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    onRechargeMaleChat(5, "CHAT${UUID.randomUUID().toString().take(8).uppercase()}")
                                },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("₹60 (300m)", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Male Referral Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Refer & Earn Free Chat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Every successful new-user registration = +60 free chat minutes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Your Code: ${appState.maleReferralCode} • Referrals: ${appState.referralCount}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MintLike
                        )
                        OutlinedButton(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Join Kindred Dating with my referral code ${appState.maleReferralCode} (https://kindred.app/join/${appState.maleReferralCode}) for 60 free chat minutes!"
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Referral Link"))
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Share Referral Link & Code")
                        }
                    }
                }
            }

            // Male Video Call Wallet
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Videocam, contentDescription = null, tint = AmberSuper)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Video Call Wallet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "₹${appState.maleVideoBalanceInr} (${appState.maleVideoBalanceInr} mins)",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmberSuper
                        )
                        Text(
                            text = "₹1/min • Minimum recharge ₹10 (₹10 = 10 mins)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = videoRechargeText,
                                onValueChange = { videoRechargeText = it.filter { c -> c.isDigit() }.take(4) },
                                label = { Text("Amount (min ₹10)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val amt = videoRechargeText.toIntOrNull() ?: 0
                                    if (amt >= 10) {
                                        onRechargeMaleVideo(amt, "VID${UUID.randomUUID().toString().take(8).uppercase()}")
                                    }
                                },
                                enabled = (videoRechargeText.toIntOrNull() ?: 0) >= 10,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AmberSuper),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text("Recharge", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else if (appState.userRole == UserRole.FEMALE) {
            // Female Wallet Summary
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = MintLike)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Available Earnings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "₹${appState.femaleWalletBalanceInr}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MintLike
                        )
                        Text(
                            text = "Video call progress: ${appState.femaleVideoEligibleMinutes}/6 mins (6m=₹5, 12m=₹10, 30m=₹25, 60m=₹50)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Female Chat Reward Points
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Chat Reward Points", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${appState.femaleRewardPoints} pts • ${appState.femaleChatEligibleMinutes}/60 mins to next pt",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = CoralPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onRedeemFemalePoints(100) },
                                enabled = appState.femaleRewardPoints >= 100,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("100 pts → ₹1,000", maxLines = 1)
                            }
                            Button(
                                onClick = { onRedeemFemalePoints(500) },
                                enabled = appState.femaleRewardPoints >= 500,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = AmberSuper),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("500 pts → ₹6,500", maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Female Withdrawal Request
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Request Withdrawal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = withdrawAmountText,
                            onValueChange = { withdrawAmountText = it.filter { c -> c.isDigit() }.take(6) },
                            label = { Text("Amount (₹)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = withdrawUpiText,
                            onValueChange = { withdrawUpiText = it },
                            label = { Text("UPI ID (e.g. ananya@upi)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val amt = withdrawAmountText.toIntOrNull() ?: 0
                                if (amt > 0 && amt <= appState.femaleWalletBalanceInr && withdrawUpiText.isNotBlank()) {
                                    onRequestWithdrawal(amt, withdrawUpiText)
                                    withdrawAmountText = ""
                                }
                            },
                            enabled = (withdrawAmountText.toIntOrNull() ?: 0) in 1..appState.femaleWalletBalanceInr && withdrawUpiText.isNotBlank(),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = MintLike),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Submit Withdrawal Request", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Separate Chat & Video Transaction Histories
        val chatTxns = appState.transactions.filter {
            it.category in listOf(
                TransactionCategory.CHAT_PAYMENT,
                TransactionCategory.CHAT_REFERRAL_CREDIT,
                TransactionCategory.CHAT_REWARD_EARNING,
                TransactionCategory.CHAT_REWARD_REDEMPTION
            )
        }
        val videoTxns = appState.transactions.filter {
            it.category in listOf(
                TransactionCategory.VIDEO_CALL_RECHARGE,
                TransactionCategory.VIDEO_CALL_CHARGE,
                TransactionCategory.VIDEO_CALL_EARNING
            )
        }

        item {
            Text(
                text = "CHAT TRANSACTIONS (${chatTxns.size})",
                style = MaterialTheme.typography.labelSmall,
                color = CoralPrimary
            )
        }
        items(chatTxns.take(15), key = { "chat_${it.id}" }) { txn ->
            TransactionRowCard(txn.description, formatRelativeTime(txn.timestamp), txn.amountInr)
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "VIDEO CALL TRANSACTIONS (${videoTxns.size})",
                style = MaterialTheme.typography.labelSmall,
                color = AmberSuper
            )
        }
        items(videoTxns.take(15), key = { "vid_${it.id}" }) { txn ->
            TransactionRowCard(txn.description, formatRelativeTime(txn.timestamp), txn.amountInr)
        }

        if (appState.withdrawalRequests.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "WITHDRAWAL REQUESTS (${appState.withdrawalRequests.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MintLike
                )
            }
            items(appState.withdrawalRequests, key = { "wd_${it.id}" }) { req ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("₹${req.amountInr} → ${req.upiId}", fontWeight = FontWeight.SemiBold)
                            Text(formatRelativeTime(req.requestedAt), style = MaterialTheme.typography.labelSmall)
                        }
                        Text(req.status.label, fontWeight = FontWeight.Bold, color = CoralPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionRowCard(description: String, timeLabel: String, amountInr: Int) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(description, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (amountInr != 0) {
                Text(
                    text = if (amountInr > 0) "+₹$amountInr" else "-₹${-amountInr}",
                    fontWeight = FontWeight.Bold,
                    color = if (amountInr > 0) MintLike else CoralPrimary
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    }
}
