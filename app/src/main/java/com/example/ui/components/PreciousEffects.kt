package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.LocalSoundManager
import com.example.audio.SoundCue
import com.example.localization.tr
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Subtle, jewel-like diagonal metallic sheen micro-animation.
 */
fun Modifier.preciousShimmer(
    enabled: Boolean = true,
    tint: Color = Color(0xFFF6DFA8),
    intensity: Float = 0.14f
): Modifier = composed {
    if (!enabled) return@composed this
    val transition = rememberInfiniteTransition(label = "precious_shimmer")
    val progress by transition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, delayMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_sweep"
    )

    drawWithContent {
        drawContent()
        if (size.width > 0f && size.height > 0f) {
            val startX = size.width * progress - size.width * 0.35f
            val endX = startX + size.width * 0.55f
            val brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    tint.copy(alpha = intensity),
                    Color.White.copy(alpha = intensity * 0.85f),
                    tint.copy(alpha = intensity * 0.6f),
                    Color.Transparent
                ),
                start = Offset(startX, 0f),
                end = Offset(endX, size.height)
            )
            drawRect(brush = brush)
        }
    }
}

/**
 * Tactile jewel press scale + subtle sound cue + Material ripple.
 */
@Composable
fun PreciousSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    shimmerEnabled: Boolean = true,
    highlighted: Boolean = false,
    playSoundOnClick: Boolean = true,
    tonalElevation: Dp = 2.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val soundManager = LocalSoundManager.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.972f else 1f,
        animationSpec = spring(
            dampingRatio = 0.62f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "press_scale"
    )

    val transition = rememberInfiniteTransition(label = "border_gleam")
    val gleamPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gleam_phase"
    )

    val borderBrush = if (highlighted) {
        Brush.linearGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.85f),
                Color.White.copy(alpha = 0.45f + 0.25f * gleamPhase),
                accentColor.copy(alpha = 0.65f)
            ),
            start = Offset(0f, 0f),
            end = Offset(600f * (0.4f + gleamPhase), 400f)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.24f + 0.14f * gleamPhase),
                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                accentColor.copy(alpha = 0.18f)
            )
        )
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = accentColor.copy(alpha = 0.25f)),
                onClick = {
                    if (playSoundOnClick) soundManager?.play(SoundCue.TAP)
                    onClick()
                }
            ),
        shape = shape,
        color = containerColor,
        tonalElevation = tonalElevation,
        border = BorderStroke(
            width = if (highlighted) 1.35.dp else 1.dp,
            brush = borderBrush
        )
    ) {
        Box(
            modifier = if (highlighted && shimmerEnabled) {
                Modifier.preciousShimmer(enabled = true, tint = accentColor, intensity = 0.10f)
            } else if (shimmerEnabled) {
                Modifier.preciousShimmer(enabled = true, tint = accentColor, intensity = 0.045f)
            } else {
                Modifier
            },
            content = content
        )
    }
}

/**
 * Animated favorite star with spring bounce and golden sparkle burst particles.
 */
@Composable
fun SparkleBurstStarButton(
    isFavorite: Boolean,
    accentColor: Color,
    shimmerEnabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val soundManager = LocalSoundManager.current
    val burstProgress = remember { Animatable(1f) }
    val scale = remember { Animatable(1f) }

    LaunchedEffect(isFavorite) {
        if (isFavorite && shimmerEnabled) {
            burstProgress.snapTo(0f)
            scale.snapTo(0.75f)
            scale.animateTo(
                targetValue = 1.28f,
                animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium)
            )
            scale.animateTo(1f, spring(dampingRatio = 0.65f))
        }
    }

    LaunchedEffect(isFavorite) {
        if (isFavorite && shimmerEnabled) {
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }
    }

    Box(
        modifier = modifier.minimumInteractiveComponentSize(),
        contentAlignment = Alignment.Center
    ) {
        if (shimmerEnabled && burstProgress.value < 0.99f) {
            Canvas(modifier = Modifier.size(42.dp)) {
                val p = burstProgress.value
                val radius = (size.minDimension / 2f) * (0.4f + p * 0.65f)
                val alpha = (1f - p).coerceIn(0f, 1f)
                drawCircle(
                    color = accentColor.copy(alpha = alpha * 0.55f),
                    radius = radius,
                    style = Stroke(width = 1.6.dp.toPx() * (1f - p * 0.6f))
                )
                for (i in 0 until 6) {
                    val angle = (i * 60.0) * (PI / 180.0)
                    val px = center.x + cos(angle).toFloat() * radius
                    val py = center.y + sin(angle).toFloat() * radius
                    drawCircle(
                        color = accentColor.copy(alpha = alpha),
                        radius = 2.2.dp.toPx() * (1f - p * 0.5f),
                        center = Offset(px, py)
                    )
                }
            }
        }
        IconButton(
            onClick = {
                soundManager?.play(if (!isFavorite) SoundCue.FAVORITE else SoundCue.TAP)
                onToggle()
            },
            modifier = Modifier.size(44.dp)
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = if (isFavorite) tr(R.string.action_unfavorite) else tr(R.string.action_favorite),
                tint = if (isFavorite) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    rotationZ = if (isFavorite) (1f - burstProgress.value) * 28f else 0f
                }
            )
        }
    }
}

/**
 * Animated top-left Hamburger / Burger icon button with smooth rotation and jewel halo.
 */
@Composable
fun AnimatedBurgerButton(
    isOpen: Boolean,
    shimmerEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (isOpen) 90f else 0f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
        label = "burger_rotation"
    )
    val accent = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                shape = CircleShape
            )
            .then(
                if (shimmerEnabled) Modifier.preciousShimmer(tint = accent, intensity = 0.12f)
                else Modifier
            )
            .clickable(onClick = onClick)
            .testTag("burger_menu_button"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isOpen) Icons.Rounded.Close else Icons.Rounded.Menu,
            contentDescription = if (isOpen) tr(R.string.cd_close_menu) else tr(R.string.cd_open_menu),
            tint = accent,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer { rotationZ = rotation }
        )
    }
}

@Composable
fun BreathingJewelDot(
    color: Color,
    animated: Boolean = true,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "jewel_dot")
    val pulse by transition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_pulse"
    )
    val scale = if (animated) pulse else 1f
    Box(
        modifier = modifier
            .size(8.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(color = color, shape = CircleShape)
    )
}

@Composable
fun PreciousAtelierBackground(
    shimmerEnabled: Boolean,
    content: @Composable BoxScope.() -> Unit
) {
    val bg = MaterialTheme.colorScheme.background
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    val transition = rememberInfiniteTransition(label = "atelier_aura")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_drift"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .drawWithContent {
                val offsetShift = if (shimmerEnabled) drift * 120f else 0f
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.11f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f - offsetShift, size.height * 0.08f),
                        radius = size.maxDimension * 0.55f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            secondary.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.12f + offsetShift, size.height * 0.86f),
                        radius = size.maxDimension * 0.48f
                    )
                )
                drawContent()
            },
        content = content
    )
}
