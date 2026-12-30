package com.kindred.dating.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kindred.dating.data.SampleData
import com.kindred.dating.model.ChatMessage
import com.kindred.dating.ui.components.OnlineDot
import com.kindred.dating.ui.components.UpiPaymentSheet
import com.kindred.dating.ui.components.VerifiedBadge
import com.kindred.dating.ui.components.formatMessageTime
import com.kindred.dating.ui.theme.CoralDeep
import com.kindred.dating.ui.theme.CoralGlow
import com.kindred.dating.ui.theme.CoralPrimary
import com.kindred.dating.ui.viewmodel.MatchViewItem

@Composable
fun ChatScreen(
    matchItem: MatchViewItem,
    isTyping: Boolean,
    unlockedUntilMs: Long = 0L,
    onUnlockChat: (Int) -> Unit = {},
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onUnmatch: () -> Unit
) {
    val profile = matchItem.profile
    var draft by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }
    var showUpiSheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    var remainingMs by remember(unlockedUntilMs) {
        androidx.compose.runtime.mutableLongStateOf((unlockedUntilMs - System.currentTimeMillis()).coerceAtLeast(0L))
    }

    LaunchedEffect(unlockedUntilMs) {
        while (true) {
            val left = (unlockedUntilMs - System.currentTimeMillis()).coerceAtLeast(0L)
            remainingMs = left
            if (left <= 0L) break
            kotlinx.coroutines.delay(1000L)
        }
    }

    LaunchedEffect(matchItem.messages.size, isTyping) {
        val total = matchItem.messages.size + if (isTyping) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .navigationBarsPadding()
    ) {
        // Chat top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenProfile)
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Image(
                        painter = painterResource(id = profile.primaryPhotoRes),
                        contentDescription = profile.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                    )
                    if (profile.isOnline) {
                        Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                            OnlineDot(size = 10.dp, borderColor = MaterialTheme.colorScheme.surface)
                        }
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (profile.isVerified) {
                            Spacer(modifier = Modifier.width(5.dp))
                            VerifiedBadge(size = 15.dp)
                        }
                    }
                    Text(
                        text = when {
                            isTyping -> "typing..."
                            profile.isOnline -> "Active now"
                            else -> profile.occupation
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isTyping || profile.isOnline) CoralPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "More options")
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("View profile") },
                        onClick = {
                            menuExpanded = false
                            onOpenProfile()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Unmatch ${profile.name}", color = CoralPrimary) },
                        onClick = {
                            menuExpanded = false
                            onUnmatch()
                        }
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (matchItem.messages.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = profile.primaryPhotoRes),
                            contentDescription = profile.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, CoralPrimary, CircleShape)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "You matched with ${profile.name}!",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap an icebreaker below or write something playful.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(matchItem.messages, key = { it.id }) { msg ->
                MessageBubble(message = msg)
            }

            if (isTyping) {
                item(key = "typing_indicator") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "${profile.name} is typing •••",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Icebreaker chips when thread is short
        if (matchItem.messages.size <= 1) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SampleData.icebreakers) { suggestion ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable { onSendMessage(suggestion) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = suggestion,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Composer bar or ₹10 for 10 mins unlock gate
        if (remainingMs <= 0L) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.Button(
                    onClick = { showUpiSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = CoralPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CurrencyRupee,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Unlock chat — ₹1 / min",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else {
            val mins = (remainingMs / 1000L) / 60L
            val secs = (remainingMs / 1000L) % 60L
            Text(
                text = "⏱️ Chat unlocked • %02d:%02d remaining".format(mins, secs),
                style = MaterialTheme.typography.labelMedium,
                color = CoralPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CoralPrimary.copy(alpha = 0.08f))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { showUpiSheet = true }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CurrencyRupee,
                        contentDescription = "Send via Local UPI",
                        tint = CoralPrimary
                    )
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Message ${profile.name}...") },
                    shape = RoundedCornerShape(28.dp),
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedBorderColor = CoralPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                val canSend = draft.isNotBlank()
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (canSend) Brush.linearGradient(listOf(CoralGlow, CoralPrimary, CoralDeep))
                            else Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                        )
                        .clickable(enabled = canSend) {
                            onSendMessage(draft)
                            draft = ""
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send",
                        tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    if (showUpiSheet) {
        UpiPaymentSheet(
            recipientName = profile.name,
            onDismiss = { showUpiSheet = false },
            onPaymentSuccess = { amount, note, txnId ->
                showUpiSheet = false
                if (amount >= 1) {
                    onUnlockChat(amount)
                }
                val notePart = if (note.isNotBlank()) " — \"$note\"" else ""
                onSendMessage("💸 Paid ₹$amount via Local UPI ($txnId)$notePart")
            }
        )
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.senderIsMe) Alignment.End else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (message.senderIsMe) 20.dp else 5.dp,
                        bottomEnd = if (message.senderIsMe) 5.dp else 20.dp
                    )
                )
                .then(
                    if (message.senderIsMe) {
                        Modifier.background(
                            Brush.linearGradient(listOf(CoralPrimary, CoralDeep))
                        )
                    } else {
                        Modifier
                            .background(MaterialTheme.colorScheme.surface)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(
                                    topStart = 20.dp,
                                    topEnd = 20.dp,
                                    bottomStart = 5.dp,
                                    bottomEnd = 20.dp
                                )
                            )
                    }
                )
                .padding(horizontal = 15.dp, vertical = 10.dp)
        ) {
            Text(
                text = message.text,
                color = if (message.senderIsMe) Color.White else MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = formatMessageTime(message.timestamp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
            modifier = Modifier.padding(horizontal = 6.dp)
        )
    }
}
