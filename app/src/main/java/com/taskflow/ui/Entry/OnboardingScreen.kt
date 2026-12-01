package com.taskflow.ui.Entry

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskflow.ui.theme.AccentCyan
import com.taskflow.ui.theme.AccentIndigo
import com.taskflow.ui.theme.AccentPurple
import com.taskflow.ui.theme.DarkBgBase
import com.taskflow.ui.theme.DarkCardBorder
import com.taskflow.ui.theme.DarkCardSurface
import com.taskflow.ui.theme.SplashSubtitleColor

data class OnboardingPage(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val containerBg: Color = DarkCardSurface,
    val iconTint: Color = AccentIndigo,
)

val onboardingPages = listOf(
    OnboardingPage(
        title = "Let AI plan your day",
        subtitle = "Type a sentence and TaskFlow sets the date, priority and reminder for you.",
        icon = Icons.Rounded.AutoAwesome,
        containerBg = DarkCardSurface,
        iconTint = AccentIndigo,
    ),
    OnboardingPage(
        title = "Smart Priority & Tagging",
        subtitle = "AI automatically categorizes tasks into Work, Personal, and urgent priorities.",
        icon = Icons.Rounded.Psychology,
        containerBg = DarkCardSurface,
        iconTint = AccentCyan,
    ),
    OnboardingPage(
        title = "Voice & Text Task Magic",
        subtitle = "Speak or type your goals and watch TaskFlow turn them into actionable tasks instantly.",
        icon = Icons.Rounded.ElectricBolt,
        containerBg = DarkCardSurface,
        iconTint = AccentPurple,
    ),
)

@Composable
fun OnboardingScreen(
    onSkip: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var currentPage by remember { mutableIntStateOf(0) }
    val page = onboardingPages[currentPage]

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBgBase)
            .padding(horizontal = 24.dp, vertical = 32.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Visual Card Container matching Dark Splash Theme
            AnimatedContent(
                targetState = page,
                transitionSpec = {
                    (fadeIn() + slideInHorizontally { width -> width }) togetherWith
                            (fadeOut() + slideOutHorizontally { width -> -width })
                },
                label = "OnboardingContainerTransition",
            ) { targetPage ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(32.dp))
                        .background(targetPage.containerBg)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(32.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = targetPage.icon,
                        contentDescription = targetPage.title,
                        tint = targetPage.iconTint,
                        modifier = Modifier.size(96.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Animated Text Content
            AnimatedContent(
                targetState = page,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "OnboardingTextTransition",
            ) { targetPage ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = targetPage.title,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = targetPage.subtitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal,
                        color = SplashSubtitleColor,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Page Indicator Dots
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                onboardingPages.indices.forEach { index ->
                    val isActive = index == currentPage
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(6.dp)
                            .width(if (isActive) 24.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (isActive) AccentIndigo else Color(0xFF334155)
                            ),
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Bottom Buttons (Skip & Next)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onSkip,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.5.dp, DarkCardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White,
                    ),
                ) {
                    Text(
                        text = "Skip",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Button(
                    onClick = {
                        if (currentPage < onboardingPages.lastIndex) {
                            currentPage++
                        } else {
                            onComplete()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentIndigo,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(
                        text = if (currentPage == onboardingPages.lastIndex) "Get Started" else "Next",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
