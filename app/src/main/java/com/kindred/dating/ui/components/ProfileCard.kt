package com.kindred.dating.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kindred.dating.model.DatingProfile
import com.kindred.dating.model.SwipeDirection
import com.kindred.dating.ui.theme.AmberSuper
import com.kindred.dating.ui.theme.CoralPrimary
import com.kindred.dating.ui.theme.MintLike
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

class SwipeCardController {
    internal var trigger: ((SwipeDirection) -> Unit)? = null
    fun swipe(direction: SwipeDirection) {
        trigger?.invoke(direction)
    }
}

@Composable
fun SwipeableProfileCard(
    profile: DatingProfile,
    sharedInterests: Set<String>,
    controller: SwipeCardController,
    onSwiped: (SwipeDirection) -> Unit,
    onOpenDetail: () -> Unit,
    onDragProgress: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 125.dp.toPx() }
    val flyOutX = with(density) { 620.dp.toPx() }
    val flyOutY = with(density) { -700.dp.toPx() }

    val offsetX = remember(profile.id) { Animatable(0f) }
    val offsetY = remember(profile.id) { Animatable(0f) }
    var activePhotoIndex by remember(profile.id) { mutableIntStateOf(0) }

    LaunchedEffect(profile.id) {
        controller.trigger = { dir ->
            scope.launch {
                when (dir) {
                    SwipeDirection.RIGHT -> {
                        launch { offsetX.animateTo(flyOutX, tween(280)) }
                        offsetY.animateTo(40f, tween(280))
                    }
                    SwipeDirection.LEFT -> {
                        launch { offsetX.animateTo(-flyOutX, tween(280)) }
                        offsetY.animateTo(40f, tween(280))
                    }
                    SwipeDirection.SUPER_LIKE -> {
                        offsetY.animateTo(flyOutY, tween(280))
                    }
                }
                onSwiped(dir)
            }
        }
    }

    val likeAlpha = ((offsetX.value / swipeThresholdPx).coerceIn(0f, 1f))
    val nopeAlpha = ((-offsetX.value / swipeThresholdPx).coerceIn(0f, 1f))
    val superAlpha = ((-offsetY.value / (swipeThresholdPx * 0.9f)).coerceIn(0f, 1f))
    val rotationDeg = (offsetX.value / 26f).coerceIn(-16f, 16f)

    LaunchedEffect(offsetX.value, offsetY.value) {
        val progress = maxOf(
            abs(offsetX.value) / swipeThresholdPx,
            abs(offsetY.value) / swipeThresholdPx
        ).coerceIn(0f, 1f)
        onDragProgress(progress)
    }

    Box(
        modifier = modifier
            .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
            .graphicsLayer { rotationZ = rotationDeg }
            .pointerInput(profile.id) {
                detectDragGestures(
                    onDragEnd = {
                        scope.launch {
                            when {
                                offsetX.value > swipeThresholdPx -> {
                                    launch { offsetX.animateTo(flyOutX, tween(240)) }
                                    offsetY.animateTo(offsetY.value + 50f, tween(240))
                                    onSwiped(SwipeDirection.RIGHT)
                                }
                                offsetX.value < -swipeThresholdPx -> {
                                    launch { offsetX.animateTo(-flyOutX, tween(240)) }
                                    offsetY.animateTo(offsetY.value + 50f, tween(240))
                                    onSwiped(SwipeDirection.LEFT)
                                }
                                offsetY.value < -swipeThresholdPx -> {
                                    offsetY.animateTo(flyOutY, tween(240))
                                    onSwiped(SwipeDirection.SUPER_LIKE)
                                }
                                else -> {
                                    launch {
                                        offsetX.animateTo(
                                            0f,
                                            spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                                        )
                                    }
                                    offsetY.animateTo(
                                        0f,
                                        spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                                    )
                                }
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            launch { offsetX.animateTo(0f, spring()) }
                            offsetY.animateTo(0f, spring())
                        }
                    }
                ) { change, dragAmount ->
                    change.consume()
                    scope.launch {
                        offsetX.snapTo(offsetX.value + dragAmount.x)
                        offsetY.snapTo(offsetY.value + dragAmount.y * 0.7f)
                    }
                }
            }
    ) {
        ProfileCardContent(
            profile = profile,
            photoIndex = activePhotoIndex,
            sharedInterests = sharedInterests,
            onPhotoChange = { delta ->
                val count = profile.photoTaglines.size.coerceAtLeast(1)
                activePhotoIndex = (activePhotoIndex + delta + count) % count
            },
            onOpenDetail = onOpenDetail
        )

        // LIKE stamp
        if (likeAlpha > 0.04f) {
            SwipeStampBadge(
                label = "LIKE",
                color = MintLike,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 56.dp, start = 24.dp)
                    .rotate(-14f)
                    .alpha(likeAlpha)
            )
        }

        // NOPE stamp
        if (nopeAlpha > 0.04f) {
            SwipeStampBadge(
                label = "NOPE",
                color = CoralPrimary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 56.dp, end = 24.dp)
                    .rotate(14f)
                    .alpha(nopeAlpha)
            )
        }

        // SUPER LIKE stamp
        if (superAlpha > 0.04f && likeAlpha < 0.4f && nopeAlpha < 0.4f) {
            SwipeStampBadge(
                label = "SUPER LIKE",
                color = AmberSuper,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 170.dp)
                    .rotate(-6f)
                    .alpha(superAlpha)
            )
        }
    }
}

@Composable
private fun SwipeStampBadge(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.16f))
            .border(3.dp, color, RoundedCornerShape(10.dp))
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.6.sp
        )
    }
}

@Composable
fun ProfileCardContent(
    profile: DatingProfile,
    photoIndex: Int = 0,
    sharedInterests: Set<String> = emptySet(),
    onPhotoChange: ((Int) -> Unit)? = null,
    onOpenDetail: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val photoCount = profile.photoTaglines.size.coerceAtLeast(1)
    val safeIndex = photoIndex.coerceIn(0, photoCount - 1)
    val tagline = profile.photoTaglines.getOrNull(safeIndex).orEmpty()
    val accentColor = Color(profile.photoAccentHexes.getOrNull(safeIndex) ?: 0xFFE84A5F)

    val subtleMatrix = remember(safeIndex) {
        ColorMatrix().apply {
            when (safeIndex) {
                0 -> setToSaturation(1.02f)
                1 -> setToSaturation(0.86f)
                else -> setToSaturation(1.12f)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .shadow(14.dp, RoundedCornerShape(28.dp), ambientColor = Color.Black.copy(alpha = 0.18f))
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFF201D22))
    ) {
        // Portrait image
        Image(
            painter = painterResource(id = profile.primaryPhotoRes),
            contentDescription = "${profile.name}'s photo",
            contentScale = ContentScale.Crop,
            colorFilter = ColorFilter.colorMatrix(subtleMatrix),
            modifier = Modifier.fillMaxSize()
        )

        // Subtle atmospheric mood tint for alternate slides so cycling feels tactile
        if (safeIndex > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(accentColor.copy(alpha = 0.12f))
            )
        }

        // Top & bottom scrims for crisp readability
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.55f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.58f),
                            Color.Black.copy(alpha = 0.90f)
                        )
                    )
                )
        )

        // Invisible left/right tap zones for cycling photos
        if (onPhotoChange != null) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onPhotoChange(-1) }
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onPhotoChange(1) }
                )
            }
        }

        // Story-style photo progress bars
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                repeat(photoCount) { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (idx == safeIndex) Color.White else Color.White.copy(alpha = 0.35f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompatibilityPill(percent = profile.compatibility, onDark = true)
                if (profile.isOnline) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OnlineDot(size = 8.dp, borderColor = Color.Transparent)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Online",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }

        // Bottom info overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            if (tagline.isNotBlank()) {
                Text(
                    text = tagline,
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${profile.name}, ${profile.age}",
                            color = Color.White,
                            fontSize = 29.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        )
                        if (profile.isVerified) {
                            Spacer(modifier = Modifier.width(7.dp))
                            VerifiedBadge(size = 22.dp)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.WorkOutline,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = profile.occupation,
                            color = Color.White.copy(alpha = 0.92f),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${profile.city} • ${profile.distanceKm} km away",
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (onOpenDetail != null) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            .clickable(onClick = onOpenDetail),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "View full profile",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (safeIndex == 0) {
                    profile.bio
                } else {
                    profile.prompts.getOrNull(safeIndex - 1)?.let { "\"${it.answer}\"" } ?: profile.bio
                },
                color = Color.White.copy(alpha = 0.92f),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            InterestChipsRow(
                interests = profile.interests.take(4),
                sharedInterests = sharedInterests,
                onDarkCard = true
            )
        }
    }
}
