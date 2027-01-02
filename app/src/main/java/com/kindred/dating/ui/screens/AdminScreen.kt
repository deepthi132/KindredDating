package com.kindred.dating.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kindred.dating.model.PersistedAppState
import com.kindred.dating.model.TransactionCategory
import com.kindred.dating.model.UserRole
import com.kindred.dating.model.WithdrawalStatus
import com.kindred.dating.ui.components.formatRelativeTime
import com.kindred.dating.ui.theme.AmberSuper
import com.kindred.dating.ui.theme.CoralPrimary
import com.kindred.dating.ui.theme.MintLike

@Composable
fun AdminScreen(
    appState: PersistedAppState,
    onApproveWithdrawal: (String) -> Unit,
    onRejectWithdrawal: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val maleUsers = appState.registeredUsers.filter { it.role == UserRole.MALE }
    val femaleUsers = appState.registeredUsers.filter { it.role == UserRole.FEMALE }
    val chatPayments = appState.transactions.filter { it.category == TransactionCategory.CHAT_PAYMENT }
    val videoPayments = appState.transactions.filter { it.category == TransactionCategory.VIDEO_CALL_RECHARGE }
    val referralCredits = appState.transactions.filter { it.category == TransactionCategory.CHAT_REFERRAL_CREDIT }
    val femaleChatRewards = appState.transactions.filter { it.category == TransactionCategory.CHAT_REWARD_EARNING }
    val femaleVideoEarnings = appState.transactions.filter { it.category == TransactionCategory.VIDEO_CALL_EARNING }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Admin Dashboard",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Users, payments, rewards, and withdrawals",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(onClick = onSignOut, shape = RoundedCornerShape(50)) {
                    Text("Sign Out")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminMetricCard("Male Users", "${maleUsers.size}", Modifier.weight(1f))
                AdminMetricCard("Female Users", "${femaleUsers.size}", Modifier.weight(1f))
                AdminMetricCard("Referrals", "${referralCredits.size}", Modifier.weight(1f))
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminMetricCard("Chat ₹", "₹${chatPayments.sumOf { it.amountInr }}", Modifier.weight(1f))
                AdminMetricCard("Video ₹", "₹${videoPayments.sumOf { it.amountInr }}", Modifier.weight(1f))
                AdminMetricCard("F. Rewards", "${femaleChatRewards.sumOf { it.pointsDelta }} pts", Modifier.weight(1f))
            }
        }

        item {
            Text(
                text = "WITHDRAWAL REQUESTS (${appState.withdrawalRequests.size})",
                style = MaterialTheme.typography.labelSmall,
                color = CoralPrimary
            )
        }
        items(appState.withdrawalRequests, key = { "admin_wd_${it.id}" }) { req ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${req.userLabel} • ₹${req.amountInr}", fontWeight = FontWeight.Bold)
                        Text(req.status.label, color = CoralPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    Text("UPI: ${req.upiId}", style = MaterialTheme.typography.bodySmall)
                    if (req.status == WithdrawalStatus.PENDING) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onApproveWithdrawal(req.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = MintLike),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Approve")
                            }
                            OutlinedButton(
                                onClick = { onRejectWithdrawal(req.id) },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Reject")
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "FEMALE VIDEO EARNINGS (${femaleVideoEarnings.size}) • ₹${femaleVideoEarnings.sumOf { it.amountInr }}",
                style = MaterialTheme.typography.labelSmall,
                color = AmberSuper
            )
        }

        item {
            Text(
                text = "ALL FINANCIAL TRANSACTIONS (${appState.transactions.size})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(appState.transactions, key = { "admin_txn_${it.id}" }) { txn ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${txn.userLabel} • ${txn.category.label}", fontWeight = FontWeight.SemiBold)
                        Text(txn.description, style = MaterialTheme.typography.bodySmall)
                        Text(formatRelativeTime(txn.timestamp), style = MaterialTheme.typography.labelSmall)
                    }
                    if (txn.amountInr != 0) {
                        Text(
                            text = if (txn.amountInr > 0) "+₹${txn.amountInr}" else "-₹${-txn.amountInr}",
                            fontWeight = FontWeight.Bold,
                            color = if (txn.amountInr > 0) MintLike else CoralPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = CoralPrimary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
