package com.kindred.dating.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kindred.dating.model.DatingProfile
import com.kindred.dating.ui.theme.AmberSuper
import com.kindred.dating.ui.theme.CoralDeep
import com.kindred.dating.ui.theme.CoralGlow
import com.kindred.dating.ui.theme.CoralPrimary
import com.kindred.dating.ui.theme.MintLike
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiDot(
    val xFraction: Float,
    val startY: Float,
    val radius: Float,
    val color: Color,
    val speed: Float,
    val phase: Float
)

@Composable
fun MatchCelebrationOverlay(
    userName: String,
    matchedProfile: DatingProfile,
    onSendMessage: (String?) -> Unit,
    onKeepSwiping: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "match_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_drift"
    )

    val dots = remember {
        val rng = Random(42)
        val colors = listOf(CoralGlow, AmberSuper, MintLike, Color.White, Color(0xFFFFB4A2))
        List(32) {
            ConfettiDot(
                xFraction = rng.nextFloat(),
                startY = rng.nextFloat(),
                radius = rng.nextFloat() * 6f + 3f,
                color = colors[rng.nextInt(colors.size)].copy(alpha = 0.65f),
                speed = rng.nextFloat() * 0.6f + 0.4f,
                phase = rng.nextFloat() * 6.28f
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A0F14).copy(alpha = 0.96f),
                        CoralDeep.copy(alpha = 0.95f),
                        Color(0xFF180E12).copy(alpha = 0.98f)
                    )
                )
            )
            .clickable(enabled = true, onClick = {}),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            dots.forEach { d ->
                val y = ((d.startY + drift * d.speed) % 1f) * size.height
                val x = d.xFraction * size.width + sin(drift * 6.28f + d.phase) * 20f
                drawCircle(
                    color = d.color,
                    radius = d.radius,
                    center = Offset(x, y)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "MUTUAL SPARK",
                color = AmberSuper,
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 2.4.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "It's a Match!",
                color = Color.White,
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "You and ${matchedProfile.name} both liked each other.",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(34.dp))

            // Overlapping dual avatars with pulsing heart
            Box(
                modifier = Modifier.height(142.dp),
                contentAlignment = Alignment.Center
            ) {
                UserMonogramAvatar(
                    name = userName,
                    size = 118.dp,
                    modifier = Modifier
                        .offset(x = (-42).dp)
                        .border(4.dp, Color.White, CircleShape)
                )

                Image(
                    painter = painterResource(id = matchedProfile.primaryPhotoRes),
                    contentDescription = matchedProfile.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .offset(x = 42.dp)
                        .size(118.dp)
                        .clip(CircleShape)
                        .border(4.dp, Color.White, CircleShape)
                )

                Box(
                    modifier = Modifier
                        .scale(pulseScale)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = CoralPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Break the ice right away",
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Quick icebreaker pills
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf(
                    "Hey ${matchedProfile.name}! Best coffee spot near you?",
                    "Love your vibe — what made you smile this week?"
                ).forEach { prompt ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                            .clickable { onSendMessage(prompt) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "\"$prompt\"",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Button(
                onClick = { onSendMessage(null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = CoralDeep
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChatBubble,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Say Hi to ${matchedProfile.name}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(onClick = onKeepSwiping) {
                Text(
                    text = "Keep Swiping",
                    color = Color.White.copy(alpha = 0.85f),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}
