package com.taskflow.ui.Entry

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskflow.R
import com.taskflow.ui.theme.SplashAccentSparkle
import com.taskflow.ui.theme.SplashBackgroundBase
import com.taskflow.ui.theme.SplashBlurCyan
import com.taskflow.ui.theme.SplashBlurIndigo
import com.taskflow.ui.theme.SplashBlurMagenta
import com.taskflow.ui.theme.SplashBlurPurple
import com.taskflow.ui.theme.SplashSubtitleColor
import com.taskflow.ui.theme.SplashTitleColor
import com.taskflow.ui.theme.TaskFlowTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@Immutable
data class SplashBlurConfig(
    val backgroundColor: Color = SplashBackgroundBase,
    val topLeftBlurColor: Color = SplashBlurPurple,
    val centerRightBlurColor: Color = SplashBlurCyan,
    val bottomLeftBlurColor: Color = SplashBlurIndigo,
    val bottomRightBlurColor: Color = SplashBlurMagenta,
    val blurRadius: Dp = 90.dp,
)

@Composable
fun TaskFlowSplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.splash_title),
    subtitle: String = stringResource(R.string.splash_subtitle),
    blurConfig: SplashBlurConfig = SplashBlurConfig(),
    displayDurationMillis: Long = 1900L,
) {
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.86f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(24f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
            )
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
            )
        }
        delay(160.milliseconds)
        launch {
            textAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
            )
        }
        launch {
            textOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
            )
        }
        delay(displayDurationMillis.milliseconds)
        onSplashFinished()
    }

    TaskFlowSplashContent(
        title = title,
        subtitle = subtitle,
        blurConfig = blurConfig,
        logoAlpha = logoAlpha.value,
        logoScale = logoScale.value,
        textAlpha = textAlpha.value,
        textOffsetY = textOffsetY.value,
        modifier = modifier,
    )
}

@Composable
fun TaskFlowSplashContent(
    title: String,
    subtitle: String,
    blurConfig: SplashBlurConfig,
    logoAlpha: Float,
    logoScale: Float,
    textAlpha: Float,
    textOffsetY: Float,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "SplashAmbientBlur")
    val driftProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "AmbientDrift",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(blurConfig.backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        // Multi-color blurred ambient glow orbs (uses RenderEffect blur on API 31+ and
        // smooth radial gradients for universal support on API 24+)
        val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier.blur(
                radius = blurConfig.blurRadius,
                edgeTreatment = BlurredEdgeTreatment.Unbounded,
            )
        } else {
            Modifier
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier),
        ) {
            val width = size.width
            val height = size.height

            // Top-left violet-purple blur orb
            val topLeftCenter = Offset(
                x = width * (0.18f + 0.08f * driftProgress),
                y = height * (0.20f + 0.04f * driftProgress),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        blurConfig.topLeftBlurColor.copy(alpha = 0.60f),
                        blurConfig.topLeftBlurColor.copy(alpha = 0.22f),
                        Color.Transparent,
                    ),
                    center = topLeftCenter,
                    radius = width * 0.68f,
                ),
                radius = width * 0.68f,
                center = topLeftCenter,
            )

            // Center-right cyan-blue blur orb
            val centerRight = Offset(
                x = width * (0.86f - 0.07f * driftProgress),
                y = height * (0.44f - 0.05f * driftProgress),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        blurConfig.centerRightBlurColor.copy(alpha = 0.45f),
                        blurConfig.centerRightBlurColor.copy(alpha = 0.14f),
                        Color.Transparent,
                    ),
                    center = centerRight,
                    radius = width * 0.62f,
                ),
                radius = width * 0.62f,
                center = centerRight,
            )

            // Bottom-left deep indigo blur orb
            val bottomLeft = Offset(
                x = width * (0.24f + 0.06f * driftProgress),
                y = height * (0.80f - 0.04f * driftProgress),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        blurConfig.bottomLeftBlurColor.copy(alpha = 0.55f),
                        blurConfig.bottomLeftBlurColor.copy(alpha = 0.18f),
                        Color.Transparent,
                    ),
                    center = bottomLeft,
                    radius = width * 0.65f,
                ),
                radius = width * 0.65f,
                center = bottomLeft,
            )

            // Bottom-right magenta accent blur orb
            val bottomRight = Offset(
                x = width * (0.78f - 0.05f * driftProgress),
                y = height * (0.86f + 0.03f * driftProgress),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        blurConfig.bottomRightBlurColor.copy(alpha = 0.36f),
                        blurConfig.bottomRightBlurColor.copy(alpha = 0.10f),
                        Color.Transparent,
                    ),
                    center = bottomRight,
                    radius = width * 0.52f,
                ),
                radius = width * 0.52f,
                center = bottomRight,
            )
        }

        // Subtle frosted scrim for crisp typography contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.12f),
                            Color.Black.copy(alpha = 0.22f),
                            Color.Black.copy(alpha = 0.30f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier.padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Logo badge with ambient halo
            Box(
                modifier = Modifier
                    .scale(logoScale)
                    .alpha(logoAlpha),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(132.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    blurConfig.topLeftBlurColor.copy(alpha = 0.45f),
                                    blurConfig.centerRightBlurColor.copy(alpha = 0.18f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )

                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.35f),
                                    Color.White.copy(alpha = 0.08f),
                                ),
                            ),
                            shape = RoundedCornerShape(28.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_splash_logo),
                        contentDescription = title,
                        modifier = Modifier.size(92.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // App Title: "TaskFlow"
            Text(
                text = title,
                color = SplashTitleColor,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset { IntOffset(0, textOffsetY.roundToInt()) }
                    .graphicsLayer { alpha = textAlpha },
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Subtitle Pill: "Plan smarter with AI"
            Surface(
                modifier = Modifier
                    .offset { IntOffset(0, textOffsetY.roundToInt()) }
                    .graphicsLayer { alpha = textAlpha },
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.10f),
                border = BorderStroke(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.18f),
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = SplashAccentSparkle,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = subtitle,
                        color = SplashSubtitleColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.2.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun TaskFlowSplashScreenPreview() {
    TaskFlowTheme {
        TaskFlowSplashContent(
            title = "TaskFlow",
            subtitle = "Plan smarter with AI",
            blurConfig = SplashBlurConfig(),
            logoAlpha = 1f,
            logoScale = 1f,
            textAlpha = 1f,
            textOffsetY = 0f,
        )
    }
}
