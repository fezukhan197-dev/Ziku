package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ZikuGold
import kotlinx.coroutines.delay

@Composable
fun WelcomeSplashScreen(
    onFinished: () -> Unit
) {
    var entered by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        entered = true
        delay(3400L)
        onFinished()
    }

    val logoScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.72f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "splashLogoScale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "splashLogoAlpha"
    )

    val driftTransition = rememberInfiniteTransition(label = "skyCloudDrift")
    val cloudDrift by driftTransition.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloudHorizontalDrift"
    )
    val bobOffset by driftTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoBob"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF230848),
                        Color(0xFF4C1D95),
                        Color(0xFF7E22CE),
                        Color(0xFF3B0764)
                    )
                )
            )
            .testTag("welcome_splash_screen")
    ) {
        // Soft Royal Purple & Lavender Clouds & Glows
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val dx = cloudDrift.dp.toPx()

            fun drawSoftCloud(cx: Float, cy: Float, scale: Float, alpha: Float) {
                val c = Color(0xFFF3E8FF).copy(alpha = alpha * 0.65f)
                drawCircle(color = c, radius = 48.dp.toPx() * scale, center = Offset(cx, cy))
                drawCircle(color = c, radius = 36.dp.toPx() * scale, center = Offset(cx - 34.dp.toPx() * scale, cy + 10.dp.toPx() * scale))
                drawCircle(color = c, radius = 38.dp.toPx() * scale, center = Offset(cx + 36.dp.toPx() * scale, cy + 10.dp.toPx() * scale))
                drawCircle(color = c, radius = 30.dp.toPx() * scale, center = Offset(cx + 62.dp.toPx() * scale, cy + 18.dp.toPx() * scale))
                drawCircle(color = c, radius = 28.dp.toPx() * scale, center = Offset(cx - 60.dp.toPx() * scale, cy + 18.dp.toPx() * scale))
            }

            drawSoftCloud(w * 0.22f + dx * 0.6f, h * 0.16f, 0.95f, 0.28f)
            drawSoftCloud(w * 0.80f - dx * 0.8f, h * 0.23f, 1.05f, 0.32f)
            drawSoftCloud(w * 0.16f - dx * 0.5f, h * 0.72f, 1.15f, 0.36f)
            drawSoftCloud(w * 0.82f + dx * 0.7f, h * 0.78f, 1.2f, 0.42f)
            drawSoftCloud(w * 0.50f + dx * 0.3f, h * 0.92f, 1.55f, 0.52f)
        }

        // Top-right skip pill for quick entry if desired
        Surface(
            color = Color(0xFF1F0A3D).copy(alpha = 0.68f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, ZikuGold.copy(alpha = 0.55f)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 12.dp, end = 16.dp)
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onFinished)
                .testTag("splash_skip_button")
        ) {
            Text(
                text = "Enter App →",
                color = ZikuGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        // Center Official ZIKU PARTY Logo & Welcome Message
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .scale(logoScale)
                    .alpha(logoAlpha)
                    .graphicsLayer { translationY = bobOffset.dp.toPx() }
                    .size(216.dp)
                    .clip(RoundedCornerShape(36.dp))
                    .border(
                        width = 3.dp,
                        brush = Brush.linearGradient(listOf(ZikuGold, Color.White, ZikuGold)),
                        shape = RoundedCornerShape(36.dp)
                    )
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ziku_party_official_logo),
                    contentDescription = "Official ZIKU PARTY Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            AnimatedVisibility(
                visible = entered,
                enter = fadeIn(tween(700, delayMillis = 150)) + slideInVertically(tween(700, delayMillis = 150)) { it / 3 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        color = Color(0xFF280B4D).copy(alpha = 0.82f),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.5.dp, ZikuGold.copy(alpha = 0.85f))
                    ) {
                        Text(
                            text = "Welcome to ZIKU PARTY!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(horizontal = 22.dp, vertical = 12.dp)
                                .testTag("splash_welcome_text")
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Live Voice Rooms • Royal VIP Crowns • Party Games",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFFDE68A),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Bottom branding footer
        Text(
            text = "ZIKU PARTY OFFICIAL",
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFFE9D5FF).copy(alpha = 0.85f),
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
        )
    }
}
