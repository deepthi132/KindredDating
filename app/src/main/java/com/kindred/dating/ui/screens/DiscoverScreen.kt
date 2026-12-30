package com.kindred.dating.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kindred.dating.model.DatingProfile
import com.kindred.dating.model.SwipeDirection
import com.kindred.dating.ui.components.ProfileCardContent
import com.kindred.dating.ui.components.SwipeCardController
import com.kindred.dating.ui.components.SwipeableProfileCard
import com.kindred.dating.ui.theme.AmberSuper
import com.kindred.dating.ui.theme.CoralDeep
import com.kindred.dating.ui.theme.CoralGlow
import com.kindred.dating.ui.theme.CoralPrimary
import com.kindred.dating.ui.theme.MintLike
import com.kindred.dating.ui.theme.SlatePass

@Composable
fun DiscoverScreen(
    deck: List<DatingProfile>,
    userInterests: Set<String>,
    cityLabel: String,
    maxDistanceKm: Int,
    superLikesRemaining: Int,
    canRewind: Boolean,
    discoveryPaused: Boolean,
    onSwipe: (String, SwipeDirection) -> Unit,
    onRewind: () -> Unit,
    onOpenDetail: (DatingProfile) -> Unit,
    onOpenFilters: () -> Unit,
    onResetDeck: () -> Unit,
    onResumeDiscovery: () -> Unit
) {
    val controller = remember { SwipeCardController() }
    var dragProgress by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        // Top header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(CoralGlow, CoralPrimary, CoralDeep))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(9.dp))
                Column {
                    Text(
                        text = "kindred",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.8).sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "$cityLabel • within $maxDistanceKm km",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Super Like counter badge
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = AmberSuper,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$superLikesRemaining",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                IconButton(
                    onClick = onOpenFilters,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Filters",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Main card stack or empty/paused state
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                discoveryPaused -> {
                    EmptyDeckState(
                        title = "Discovery is paused",
                        subtitle = "Take your time. When you're ready to meet new people again, jump right back in.",
                        primaryLabel = "Resume Discovery",
                        onPrimary = onResumeDiscovery,
                        secondaryLabel = null,
                        onSecondary = null
                    )
                }
                deck.isEmpty() -> {
                    EmptyDeckState(
                        title = "You're all caught up!",
                        subtitle = "No more profiles match your current preferences. Refresh the deck or widen your filters.",
                        primaryLabel = "Refresh Deck",
                        onPrimary = onResetDeck,
                        secondaryLabel = "Adjust Filters",
                        onSecondary = onOpenFilters
                    )
                }
                else -> {
                    val topProfile = deck[0]
                    val nextProfile = deck.getOrNull(1)

                    if (nextProfile != null) {
                        val nextScale by animateFloatAsState(
                            targetValue = 0.93f + (dragProgress * 0.07f),
                            label = "next_card_scale"
                        )
                        val nextAlpha by animateFloatAsState(
                            targetValue = 0.72f + (dragProgress * 0.28f),
                            label = "next_card_alpha"
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .scale(nextScale)
                                .alpha(nextAlpha)
                        ) {
                            ProfileCardContent(
                                profile = nextProfile,
                                sharedInterests = nextProfile.interests.intersect(userInterests)
                            )
                        }
                    }

                    SwipeableProfileCard(
                        profile = topProfile,
                        sharedInterests = topProfile.interests.intersect(userInterests),
                        controller = controller,
                        onSwiped = { direction ->
                            dragProgress = 0f
                            onSwipe(topProfile.id, direction)
                        },
                        onOpenDetail = { onOpenDetail(topProfile) },
                        onDragProgress = { dragProgress = it },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Bottom floating action buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DeckActionButton(
                icon = Icons.Rounded.Replay,
                contentDescription = "Rewind",
                size = 48.dp,
                iconSize = 22.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = if (canRewind) AmberSuper else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                enabled = canRewind,
                onClick = onRewind
            )
            DeckActionButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Pass",
                size = 60.dp,
                iconSize = 30.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = SlatePass,
                enabled = deck.isNotEmpty() && !discoveryPaused,
                onClick = { controller.swipe(SwipeDirection.LEFT) }
            )
            DeckActionButton(
                icon = Icons.Rounded.Star,
                contentDescription = "Super Like",
                size = 52.dp,
                iconSize = 26.dp,
                containerColor = AmberSuper,
                contentColor = Color.White,
                enabled = deck.isNotEmpty() && !discoveryPaused,
                onClick = { controller.swipe(SwipeDirection.SUPER_LIKE) }
            )
            DeckActionButton(
                icon = Icons.Rounded.Favorite,
                contentDescription = "Like",
                size = 60.dp,
                iconSize = 30.dp,
                containerColor = CoralPrimary,
                contentColor = Color.White,
                enabled = deck.isNotEmpty() && !discoveryPaused,
                onClick = { controller.swipe(SwipeDirection.RIGHT) }
            )
            DeckActionButton(
                icon = Icons.Rounded.AutoAwesome,
                contentDescription = "View Prompts",
                size = 48.dp,
                iconSize = 22.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MintLike,
                enabled = deck.isNotEmpty() && !discoveryPaused,
                onClick = { deck.firstOrNull()?.let(onOpenDetail) }
            )
        }
    }
}

@Composable
private fun DeckActionButton(
    icon: ImageVector,
    contentDescription: String,
    size: Dp,
    iconSize: Dp,
    containerColor: Color,
    contentColor: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .shadow(if (enabled) 8.dp else 2.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.14f))
            .clip(CircleShape)
            .background(if (enabled) containerColor else containerColor.copy(alpha = 0.55f))
            .border(
                width = 1.dp,
                color = if (containerColor == MaterialTheme.colorScheme.surface) {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                } else {
                    Color.Transparent
                },
                shape = CircleShape
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) contentColor else contentColor.copy(alpha = 0.5f),
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun EmptyDeckState(
    title: String,
    subtitle: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String?,
    onSecondary: (() -> Unit)?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(28.dp))
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                tint = CoralPrimary,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onPrimary,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(text = primaryLabel, fontWeight = FontWeight.Bold)
        }
        if (secondaryLabel != null && onSecondary != null) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onSecondary,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(text = secondaryLabel, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
