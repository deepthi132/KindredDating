package com.kindred.dating.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kindred.dating.ui.theme.CoralDeep
import com.kindred.dating.ui.theme.CoralGlow
import com.kindred.dating.ui.theme.CoralPrimary
import com.kindred.dating.ui.theme.MintLike
import com.kindred.dating.ui.theme.SkyVerified
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UserMonogramAvatar(
    name: String,
    size: Dp = 88.dp,
    modifier: Modifier = Modifier
) {
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "K"
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(CoralGlow, CoralPrimary, CoralDeep)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = Color.White,
            fontSize = (size.value * 0.42f).sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun VerifiedBadge(
    tint: Color = SkyVerified,
    size: Dp = 18.dp
) {
    Icon(
        imageVector = Icons.Rounded.Verified,
        contentDescription = "Verified profile",
        tint = tint,
        modifier = Modifier.size(size)
    )
}

@Composable
fun OnlineDot(
    size: Dp = 10.dp,
    borderColor: Color = Color.White
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(MintLike)
            .border(1.5.dp, borderColor, CircleShape)
    )
}

@Composable
fun CompatibilityPill(
    percent: Int,
    onDark: Boolean = false
) {
    val bg = if (onDark) Color.Black.copy(alpha = 0.45f) else MaterialTheme.colorScheme.primaryContainer
    val fg = if (onDark) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (onDark) CoralGlow else CoralPrimary)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = "$percent% match",
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InterestChipsRow(
    interests: List<String>,
    sharedInterests: Set<String> = emptySet(),
    onDarkCard: Boolean = false,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        interests.forEach { interest ->
            val isShared = interest in sharedInterests
            val bg = when {
                onDarkCard && isShared -> CoralPrimary.copy(alpha = 0.85f)
                onDarkCard -> Color.White.copy(alpha = 0.22f)
                isShared -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            val fg = when {
                onDarkCard -> Color.White
                isShared -> MaterialTheme.colorScheme.onPrimaryContainer
                else -> MaterialTheme.colorScheme.onSurface
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(bg)
                    .then(
                        if (onDarkCard) {
                            Modifier.border(0.8.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = interest,
                    color = fg,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isShared) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

fun formatRelativeTime(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val mins = diff / 60_000L
    val hours = mins / 60L
    val days = hours / 24L
    return when {
        mins < 1 -> "now"
        mins < 60 -> "${mins}m"
        hours < 24 -> "${hours}h"
        days == 1L -> "1d"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
    }
}

fun formatMessageTime(timestamp: Long): String {
    return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))
}
